# JPetStore - Container and AWS EKS Deployment Guide

## 1. Application overview
- Java 11, Maven, WAR packaging (`target/jpetstore.war`), Spring MVC 5.3 + MyBatis, JSP views.
- Runs on Apache Tomcat 9 inside the container; the WAR is deployed as `ROOT.war`, so the app is served at `/`.
- Port: **8080**. Health endpoint: **`/health`** (returns `{"status":"UP"}`), used by Kubernetes probes and the ALB.
- HTTP sessions are stored in Redis (Amazon ElastiCache) through Spring Session, so replicas share sessions.
- Configuration (environment variables): `REDIS_HOST`, `REDIS_PORT`, `REDIS_PASSWORD`, `REDIS_SSL_ENABLED`.
- Note: the catalog/order data lives in an embedded HSQLDB that is recreated on every pod start. Each replica has its own copy of this data, so orders are not shared between pods. Move to an external database for real production use.

## 2. Prerequisites
Docker 20.10+, AWS CLI v2 (configured with `aws configure`), kubectl, eksctl (optional, to create clusters), and an EKS cluster with the AWS Load Balancer Controller installed. IAM permissions needed: `ecr:*` for the repository, `eks:DescribeCluster`, and Kubernetes RBAC rights to create namespaces, deployments, services, ingresses, and secrets.

## 3. Local run with Docker Compose
```bash
export REDIS_HOST=<redis-host>   # Redis must be reachable from the container
docker compose up --build
# open http://localhost:8080/  and  http://localhost:8080/health
```
Only the application is defined in `docker-compose.yml`; Redis is external. Without a reachable Redis the app will fail to start sessions.

## 4. Build and push the image
Run from the repository root:
```bash
./scripts/build-push.sh        # Linux/macOS
scripts\build-push.bat         # Windows
```
The script asks for the tag (default `latest`; sanitized to lowercase), the registry (1 = AWS ECR, 2 = Docker Hub) and credentials. For ECR it creates the repository if it does not exist. Note the resulting image URI.

Dockerfile summary: Maven 3.9.4 / Temurin 11 build stage (system `mvn`, no wrapper), Tomcat 9 files copied from `tomcat:9.0-jre11-temurin`, runtime on `eclipse-temurin:11-jre`, non-root user `app` (uid 1001), JVM flags via `CATALINA_OPTS` (`MaxRAMPercentage=75`, UTC time zone).

## 5. EKS setup
```bash
eksctl create cluster --name jpetstore-cluster --region us-east-1 --nodes 2
aws eks update-kubeconfig --region us-east-1 --name jpetstore-cluster
kubectl cluster-info
```
Install the AWS Load Balancer Controller (see the AWS documentation) so the `alb` Ingress is provisioned. Create an ElastiCache for Redis cluster in the same VPC and allow inbound port 6379 from the node/pod security group. Use `REDIS_SSL_ENABLED=true` if in-transit encryption is enabled.

## 6. Deploy
```bash
./scripts/deploy-image.sh      # or scripts\deploy-image.bat
```
It prompts for region, cluster name, image URI, Redis settings and an optional ingress host. It renders the manifests (placeholders `{{IMAGE_URI}}`, `{{REDIS_HOST}}`, `{{REDIS_PORT}}`, `{{REDIS_SSL_ENABLED}}`, `{{INGRESS_HOST}}`) into a temp directory, applies them in order (namespace, secret, deployment, service, ingress), waits for the rollout and prints the ALB address.

Manifests (`kubernetes/`):
- `namespace.yaml` - namespace `jpetstore`.
- `deployment.yaml` - 2 replicas, requests 250m/512Mi, limits 500m/1Gi, startup/liveness/readiness HTTP probes on `/health:8080`, Redis password from secret `jpetstore-redis`.
- `service.yaml` - ClusterIP, port 80 -> 8080.
- `ingress.yaml` - internet-facing ALB, `target-type: ip`, health check path `/health`.

## 7. Operations
```bash
kubectl get pods,svc,ingress -n jpetstore
kubectl logs deployment/jpetstore -n jpetstore
kubectl scale deployment/jpetstore -n jpetstore --replicas=4
kubectl set image deployment/jpetstore jpetstore=<new-image-uri> -n jpetstore
kubectl rollout status deployment/jpetstore -n jpetstore
kubectl rollout undo deployment/jpetstore -n jpetstore
kubectl autoscale deployment jpetstore -n jpetstore --cpu-percent=70 --min=2 --max=6   # HPA (needs metrics-server)
```

## 8. Troubleshooting
- **ImagePullBackOff**: check the image URI and that the node IAM role can read ECR.
- **CrashLoopBackOff / not ready**: `kubectl logs` and `kubectl describe pod`; usually Redis is unreachable (`REDIS_HOST`, security group, TLS setting). Startup can take up to ~3 minutes on slow nodes (startupProbe allows 180s).
- **OOMKilled**: raise the memory limit; the JVM heap is 75% of the container limit.
- **Ingress has no address**: verify the AWS Load Balancer Controller is running (`kubectl get pods -n kube-system`) and subnets are tagged for ELB.
- **ALB targets unhealthy**: confirm `curl http://<pod-ip>:8080/health` returns 200.

## 9. Security notes
- The container runs as non-root and the Redis password is stored as a Kubernetes Secret (consider AWS Secrets Manager / External Secrets).
- Add HTTPS by adding an ACM certificate ARN annotation and a 443 listener to the Ingress.
- Restrict ElastiCache access to the cluster security group; keep images in a private ECR repository with scan-on-push enabled.
