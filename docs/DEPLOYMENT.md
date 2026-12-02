# JPetStore - Container and AWS EKS Deployment Guide

## 1. Application overview
- Java 11, Maven, WAR packaging (`target/jpetstore.war`), Spring MVC 5.3 + MyBatis, embedded HSQLDB.
- Runs on Apache Tomcat 9 (copied from `tomcat:9.0-jre11-temurin`) on top of the runtime base image `eclipse-temurin:11-jre`.
- HTTP port: **8080**. Health endpoint: **`/health`** (returns `{"status":"UP"}`), used for all probes.
- HTTP sessions are stored in Redis (Amazon ElastiCache) via Spring Session. The application needs a reachable Redis.

| Environment variable | Default | Purpose |
|---|---|---|
| `REDIS_HOST` | `localhost` | Redis / ElastiCache endpoint |
| `REDIS_PORT` | `6379` | Redis port |
| `REDIS_SSL` | `false` | Enable TLS (set `true` for ElastiCache in-transit encryption) |
| `SESSION_TIMEOUT_SECONDS` | `1800` | Session lifetime |
| `SPRING_SESSION_NAMESPACE` | `jpetstore:session` | Redis key namespace |

## 2. Prerequisites
- Docker 20.10+ (BuildKit enabled)
- AWS CLI v2, `kubectl` (within one minor version of the cluster), optionally `eksctl`
- An AWS account with permissions for ECR (`ecr:*` on the repository) and EKS (`eks:DescribeCluster`, plus Kubernetes RBAC access to the cluster)
- An EKS cluster with the **AWS Load Balancer Controller** installed (required by the Ingress)
- A Redis / ElastiCache endpoint reachable from the cluster's pods (same VPC, security group allows 6379)

## 3. Local development with Docker Compose
```bash
# optional: point to a Redis instance (default: host.docker.internal:6379)
export REDIS_HOST=host.docker.internal
docker compose up --build
curl http://localhost:8080/health
```
Open http://localhost:8080/. Stop with `docker compose down`.
`docker-compose.yml` contains only the application service; start Redis separately, for example `docker run -d -p 6379:6379 redis:7`.

## 4. Build and push the image
Run from anywhere (the scripts switch to the repository root):
```bash
./scripts/build-push.sh        # Linux / macOS
scripts\build-push.bat         # Windows
```
The script prompts for the project name, tag (default `latest`), and registry:
1. **AWS ECR** - region, account ID, repository (created automatically if missing)
2. **Docker Hub** - username and password/token

Names and tags are lower-cased and sanitized (non-alphanumeric characters become hyphens). The script prints the final `IMAGE_URI`.

The Dockerfile is multi-stage: Tomcat distribution -> Maven build (`mvn clean package -DskipTests`, no wrapper) -> runtime. The container runs as non-root user `app` (UID 10001) and has no HEALTHCHECK instruction; Kubernetes probes handle health.

## 5. EKS cluster setup
```bash
eksctl create cluster --name my-cluster --region us-east-1 --nodes 2   # if you do not have one yet
aws eks update-kubeconfig --region us-east-1 --name my-cluster
kubectl cluster-info
```
Install the AWS Load Balancer Controller following the AWS documentation (IAM OIDC provider, IAM policy, Helm chart).

## 6. Deploy to EKS
```bash
./scripts/deploy-image.sh      # Linux / macOS
scripts\deploy-image.bat       # Windows
```
The script prompts for region, cluster name, image URI, and the application variables above (Enter keeps the default). It replaces the `{{PLACEHOLDER}}` values in a temporary copy of the manifests (the files in `kubernetes/` are not modified), configures kubectl, applies the manifests in order, waits for the rollout, lists the resources, and prints the load balancer address.

| Manifest | Description |
|---|---|
| `kubernetes/namespace.yaml` | Namespace `automation-contai2026120216221` |
| `kubernetes/deployment.yaml` | 2 replicas, rolling updates, requests 250m/512Mi, limits 500m/1Gi, startup/liveness/readiness probes on `/health:8080`, non-root security context |
| `kubernetes/service.yaml` | ClusterIP service, port 80 -> 8080 |
| `kubernetes/ingress.yaml` | ALB ingress (internet-facing, `target-type: ip`, health check `/health`) |

Manual deployment: replace the `{{...}}` placeholders yourself and run `kubectl apply -f kubernetes/` in the order namespace, deployment, service, ingress.

Check the result:
```bash
kubectl get pods,svc,ingress -n automation-contai2026120216221
kubectl get ingress -n automation-contai2026120216221 -o jsonpath='{.items[0].status.loadBalancer.ingress[0].hostname}'
```

## 7. Scaling and management
```bash
kubectl scale deployment/automation-contai2026120216221 -n automation-contai2026120216221 --replicas=4
kubectl autoscale deployment/automation-contai2026120216221 -n automation-contai2026120216221 --cpu-percent=70 --min=2 --max=6   # needs metrics-server
kubectl set image deployment/automation-contai2026120216221 automation-contai2026120216221=<new-image-uri> -n automation-contai2026120216221
kubectl rollout status deployment/automation-contai2026120216221 -n automation-contai2026120216221
kubectl rollout undo deployment/automation-contai2026120216221 -n automation-contai2026120216221
```
Because sessions live in Redis, replicas are stateless and no sticky sessions are needed.

## 8. Troubleshooting
| Symptom | Checks |
|---|---|
| `ImagePullBackOff` | Wrong image URI/tag; node IAM role needs `AmazonEC2ContainerRegistryReadOnly`; for Docker Hub private repos create an image pull secret |
| `CrashLoopBackOff` / probe failures | `kubectl logs <pod> -n <ns>`; `kubectl describe pod`; check Redis connectivity (`REDIS_HOST`, security groups, `REDIS_SSL`) |
| `OOMKilled` | Raise the memory limit; the JVM uses 75% of the container limit (`MaxRAMPercentage`) |
| Pods `Pending` | `kubectl describe pod`: insufficient CPU/memory, add nodes |
| Service unreachable | `kubectl get endpoints -n <ns>`; selector must match `app: automation-contai2026120216221` |
| Ingress has no address | AWS Load Balancer Controller installed? `kubectl logs -n kube-system deployment/aws-load-balancer-controller`; subnets need `kubernetes.io/role/elb=1` tag |
| 502/503 from ALB | Target group health check path `/health` must return 200; verify pods are Ready |
| Sessions lost / errors on login | Redis unreachable or TLS mismatch; ElastiCache with in-transit encryption requires `REDIS_SSL=true` |

## 9. Configuration management
- Non-sensitive settings are plain env vars in `deployment.yaml`. If your Redis requires secrets, store them in a Kubernetes Secret and reference with `secretKeyRef`.
- The embedded HSQLDB is in-memory and recreated at each pod start; data is not shared between replicas or persisted. Use an external database for real workloads.

## 10. Security considerations
- Non-root container (UID 10001) and `runAsNonRoot` in the pod security context.
- Do not bake credentials into the image; use environment variables or Secrets (consider AWS Secrets Manager CSI driver).
- Enable ECR image scanning, use private subnets for pods and ElastiCache, restrict security groups to port 6379 from the node/pod security group.
- Add HTTPS: request an ACM certificate and add annotations `alb.ingress.kubernetes.io/certificate-arn`, `alb.ingress.kubernetes.io/listen-ports: '[{"HTTP":80},{"HTTPS":443}]'`, and `alb.ingress.kubernetes.io/ssl-redirect: '443'`.

## 11. Java-specific notes
- JVM flags (in the image `JAVA_OPTS`): `-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -XX:InitialRAMPercentage=50.0 -Dfile.encoding=UTF-8 -Duser.timezone=UTC`. Override by setting `JAVA_OPTS` in the Deployment.
- Tomcat runs in the foreground (`catalina.sh run`) and shuts down gracefully on SIGTERM (`terminationGracePeriodSeconds: 30`).
- The WAR is deployed as the ROOT context, so the application is served at `/` and health at `/health`.
- Maven wrapper files (`mvnw`, `.mvn/`) are excluded by `.dockerignore`; the image build uses the system `mvn`.
