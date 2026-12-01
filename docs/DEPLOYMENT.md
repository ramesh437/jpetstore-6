# JPetStore – Deployment Guide (AWS EKS)

## Table of Contents
1. [Overview](#overview)
2. [Prerequisites](#prerequisites)
3. [Project Structure](#project-structure)
4. [Local Development with Docker Compose](#local-development-with-docker-compose)
5. [Build & Push Docker Image](#build--push-docker-image)
6. [AWS EKS Deployment](#aws-eks-deployment)
7. [Kubernetes Manifest Reference](#kubernetes-manifest-reference)
8. [Configuration & Environment Variables](#configuration--environment-variables)
9. [Health Checks](#health-checks)
10. [Scaling & Rolling Updates](#scaling--rolling-updates)
11. [Troubleshooting](#troubleshooting)
12. [Security Considerations](#security-considerations)

---

## Overview

**Application**: JPetStore Demo 6  
**Framework**: Spring MVC 5.3 + MyBatis 3.6 (WAR on Apache Tomcat 9)  
**Java Version**: 11  
**Build Tool**: Maven 3.9.x  
**Package Type**: WAR  
**Runtime Base Image**: `mcr.microsoft.com/openjdk/jdk:11-ubuntu`  
**Application Port**: 8080  
**Health Endpoint**: `GET /health` → `{"status":"UP","application":"jpetstore"}`  
**Session Store**: Amazon ElastiCache (Redis) via Spring Session  
**Target Platform**: AWS EKS (Elastic Kubernetes Service)

---

## Prerequisites

### Local Development
| Tool | Version | Purpose |
|------|---------|---------|
| Docker | 24+ | Build & run containers |
| Docker Compose | 2.x | Local multi-container orchestration |
| Java JDK | 11 | Local builds (optional) |
| Maven | 3.9+ | Local builds (optional) |

### AWS EKS Deployment
| Tool | Version | Purpose |
|------|---------|---------|
| AWS CLI | 2.x | AWS authentication & ECR |
| kubectl | 1.28+ | Kubernetes cluster management |
| eksctl | 0.170+ | EKS cluster creation (optional) |

### AWS IAM Permissions Required
```
ecr:GetAuthorizationToken
ecr:BatchCheckLayerAvailability
ecr:GetDownloadUrlForLayer
ecr:BatchGetImage
ecr:CreateRepository
ecr:DescribeRepositories
ecr:PutImage
ecr:InitiateLayerUpload
ecr:UploadLayerPart
ecr:CompleteLayerUpload
eks:DescribeCluster
eks:ListClusters
```

---

## Project Structure

```
Ramesh11/
├── Dockerfile                  # Multi-stage build (Maven builder + Tomcat runtime)
├── docker-compose.yml          # Local development (app only)
├── .dockerignore               # Excludes wrapper scripts, IDE files, etc.
├── pom.xml                     # Maven build descriptor (Java 11, WAR)
├── src/
│   └── main/
│       ├── java/               # Spring MVC controllers, services, mappers
│       └── webapp/
│           └── WEB-INF/        # web.xml, spring-mvc.xml, applicationContext.xml
├── kubernetes/
│   ├── namespace.yaml          # Namespace: jpetstore
│   ├── deployment.yaml         # Deployment (2 replicas, health probes)
│   ├── service.yaml            # ClusterIP Service (port 80 → 8080)
│   └── ingress.yaml            # ALB Ingress (AWS Load Balancer Controller)
├── scripts/
│   ├── build-push.sh           # Linux/macOS: build & push to ECR or Docker Hub
│   ├── build-push.bat          # Windows: build & push to ECR or Docker Hub
│   ├── deploy-image.sh         # Linux/macOS: deploy to EKS
│   └── deploy-image.bat        # Windows: deploy to EKS
└── docs/
    └── DEPLOYMENT.md           # This file
```

---

## Local Development with Docker Compose

### 1. Start a local Redis instance (required for session store)
```bash
docker run -d --name redis -p 6379:6379 redis:7-alpine
```

### 2. Build and start the application
```bash
# From repository root
docker compose up --build
```

### 3. Access the application
```
http://localhost:8080
```

### 4. Health check
```bash
curl http://localhost:8080/health
# Expected: {"status":"UP","application":"jpetstore"}
```

### 5. Stop the application
```bash
docker compose down
```

### Environment Variables for Local Development
Create a `.env` file in the project root:
```env
REDIS_HOST=host.docker.internal   # Points to local Redis on host
REDIS_PORT=6379
```

---

## Build & Push Docker Image

### Linux / macOS
```bash
chmod +x scripts/build-push.sh
bash scripts/build-push.sh
```

### Windows
```cmd
scripts\build-push.bat
```

The script will prompt you to:
1. Select registry type (AWS ECR or Docker Hub)
2. Enter registry credentials / details
3. Enter an image tag (defaults to `latest`)

### Manual Build (ECR example)
```bash
# Authenticate
aws ecr get-login-password --region us-east-1 | \
  docker login --username AWS --password-stdin \
  123456789012.dkr.ecr.us-east-1.amazonaws.com

# Create repository (first time only)
aws ecr create-repository --repository-name jpetstore --region us-east-1

# Build
docker build -f Dockerfile -t 123456789012.dkr.ecr.us-east-1.amazonaws.com/jpetstore:latest .

# Push
docker push 123456789012.dkr.ecr.us-east-1.amazonaws.com/jpetstore:latest
```

---

## AWS EKS Deployment

### Step 1 – Configure AWS CLI
```bash
aws configure
# Enter: AWS Access Key ID, Secret Access Key, Region, Output format
```

### Step 2 – Create or connect to an EKS cluster
```bash
# Create a new cluster (if needed)
eksctl create cluster \
  --name jpetstore-cluster \
  --region us-east-1 \
  --nodegroup-name standard-workers \
  --node-type t3.medium \
  --nodes 2 \
  --nodes-min 1 \
  --nodes-max 4

# Or connect to an existing cluster
aws eks update-kubeconfig --region us-east-1 --name jpetstore-cluster
```

### Step 3 – Install AWS Load Balancer Controller (for Ingress)
```bash
# Add IAM policy
curl -O https://raw.githubusercontent.com/kubernetes-sigs/aws-load-balancer-controller/v2.7.2/docs/install/iam_policy.json
aws iam create-policy \
  --policy-name AWSLoadBalancerControllerIAMPolicy \
  --policy-document file://iam_policy.json

# Install via Helm
helm repo add eks https://aws.github.io/eks-charts
helm repo update
helm install aws-load-balancer-controller eks/aws-load-balancer-controller \
  -n kube-system \
  --set clusterName=jpetstore-cluster \
  --set serviceAccount.create=true
```

### Step 4 – Set up Amazon ElastiCache (Redis)
```bash
# Create a Redis cluster in the same VPC as EKS
aws elasticache create-cache-cluster \
  --cache-cluster-id jpetstore-redis \
  --cache-node-type cache.t3.micro \
  --engine redis \
  --num-cache-nodes 1 \
  --region us-east-1
```
Note the ElastiCache endpoint (e.g., `jpetstore-redis.abc123.ng.0001.use1.cache.amazonaws.com`).

### Step 5 – Run the deployment script

#### Linux / macOS
```bash
chmod +x scripts/deploy-image.sh
bash scripts/deploy-image.sh
```

#### Windows
```cmd
scripts\deploy-image.bat
```

The script will prompt for:
- AWS Region
- EKS Cluster Name
- Full Docker image URI (with tag)
- `REDIS_HOST` (ElastiCache endpoint)
- `REDIS_PORT` (default: 6379)

### Step 6 – Verify deployment
```bash
kubectl get pods -n jpetstore
kubectl get svc -n jpetstore
kubectl get ingress -n jpetstore

# Check pod logs
kubectl logs -l app=jpetstore -n jpetstore --tail=50

# Get application URL
kubectl get ingress jpetstore-ingress -n jpetstore \
  -o jsonpath='{.status.loadBalancer.ingress[0].hostname}'
```

---

## Kubernetes Manifest Reference

### namespace.yaml
Creates the `jpetstore` namespace to isolate all application resources.

### deployment.yaml
| Field | Value |
|-------|-------|
| Replicas | 2 |
| Image | `{{IMAGE_URI}}` (replaced at deploy time) |
| Container Port | 8080 |
| CPU Request | 250m |
| CPU Limit | 500m |
| Memory Request | 512Mi |
| Memory Limit | 1Gi |
| Liveness Probe | `GET /health` (initial delay: 60s, period: 30s) |
| Readiness Probe | `GET /health` (initial delay: 45s, period: 15s) |

### service.yaml
Exposes the deployment internally as `ClusterIP` on port 80, forwarding to container port 8080.

### ingress.yaml
Uses the AWS Load Balancer Controller to provision an internet-facing ALB.  
Update the `host` field (`jpetstore.example.com`) to your actual domain.

---

## Configuration & Environment Variables

| Variable | Default | Description |
|----------|---------|-------------|
| `REDIS_HOST` | `localhost` | Amazon ElastiCache Redis endpoint |
| `REDIS_PORT` | `6379` | Redis port |
| `JAVA_OPTS` | `-Xms256m -Xmx512m ...` | JVM tuning flags |
| `TZ` | `UTC` | Container timezone |

### Using Kubernetes Secrets for Redis credentials
```bash
kubectl create secret generic jpetstore-redis-secret \
  --from-literal=REDIS_HOST=my-cluster.abc123.ng.0001.use1.cache.amazonaws.com \
  --from-literal=REDIS_PORT=6379 \
  -n jpetstore
```

Then reference in `deployment.yaml`:
```yaml
env:
  - name: REDIS_HOST
    valueFrom:
      secretKeyRef:
        name: jpetstore-redis-secret
        key: REDIS_HOST
  - name: REDIS_PORT
    valueFrom:
      secretKeyRef:
        name: jpetstore-redis-secret
        key: REDIS_PORT
```

---

## Health Checks

The application exposes a custom health endpoint:

```
GET /health
Content-Type: application/json

{"status":"UP","application":"jpetstore"}
```

This endpoint is used by:
- **Kubernetes liveness probe** – restarts the container if it returns non-200
- **Kubernetes readiness probe** – removes the pod from the service load balancer if unhealthy
- **AWS ALB health check** – configured via `alb.ingress.kubernetes.io/healthcheck-path: /health`

---

## Scaling & Rolling Updates

### Manual scaling
```bash
kubectl scale deployment jpetstore --replicas=4 -n jpetstore
```

### Horizontal Pod Autoscaler (HPA)
```bash
kubectl autoscale deployment jpetstore \
  --cpu-percent=70 \
  --min=2 \
  --max=10 \
  -n jpetstore
```

### Rolling update (new image)
```bash
kubectl set image deployment/jpetstore \
  jpetstore=123456789012.dkr.ecr.us-east-1.amazonaws.com/jpetstore:v2.0 \
  -n jpetstore

kubectl rollout status deployment/jpetstore -n jpetstore
```

### Rollback
```bash
kubectl rollout undo deployment/jpetstore -n jpetstore
# Or to a specific revision:
kubectl rollout undo deployment/jpetstore --to-revision=2 -n jpetstore
```

---

## Troubleshooting

### Pod not starting
```bash
kubectl describe pod -l app=jpetstore -n jpetstore
kubectl logs -l app=jpetstore -n jpetstore --previous
```

### Redis connection errors
```bash
# Verify REDIS_HOST is reachable from within the pod
kubectl exec -it <pod-name> -n jpetstore -- bash
# Then test connectivity (if netcat is available):
# nc -zv $REDIS_HOST $REDIS_PORT
```
Ensure the EKS node security group allows outbound traffic to the ElastiCache security group on port 6379.

### Ingress / ALB not provisioning
```bash
kubectl describe ingress jpetstore-ingress -n jpetstore
kubectl logs -n kube-system -l app.kubernetes.io/name=aws-load-balancer-controller
```
Verify the AWS Load Balancer Controller is installed and the IAM policy is attached.

### OOMKilled (Out of Memory)
Increase memory limits in `deployment.yaml` and adjust `JAVA_OPTS`:
```yaml
resources:
  limits:
    memory: "2Gi"
env:
  - name: JAVA_OPTS
    value: "-Xms512m -Xmx1536m -XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"
```

### Image pull errors
```bash
kubectl describe pod -l app=jpetstore -n jpetstore | grep -A5 "Events"
```
Ensure the EKS node IAM role has `ecr:GetAuthorizationToken` and `ecr:BatchGetImage` permissions.

---

## Security Considerations

1. **Non-root container**: The Tomcat process runs as the `tomcat` user (non-root).
2. **Secrets management**: Store `REDIS_HOST`/`REDIS_PORT` in Kubernetes Secrets, not ConfigMaps.
3. **Network policies**: Restrict pod-to-pod traffic using Kubernetes NetworkPolicy.
4. **ECR image scanning**: Enable ECR image scanning on push to detect vulnerabilities.
5. **TLS termination**: Configure HTTPS on the ALB using ACM certificates:
   ```yaml
   annotations:
     alb.ingress.kubernetes.io/listen-ports: '[{"HTTPS": 443}]'
     alb.ingress.kubernetes.io/certificate-arn: arn:aws:acm:us-east-1:123456789012:certificate/...
   ```
6. **ElastiCache in-transit encryption**: Enable TLS on ElastiCache and configure Lettuce accordingly.
7. **RBAC**: Apply least-privilege RBAC roles for the application service account.
8. **Pod Security Standards**: Apply `restricted` or `baseline` pod security standards to the namespace.

---

## Java-Specific Notes

- **JVM Container Awareness**: `-XX:+UseContainerSupport` ensures the JVM respects container memory limits (Java 11+).
- **MaxRAMPercentage**: Set to 75% so the JVM heap uses at most 75% of the container memory limit.
- **Graceful Shutdown**: `terminationGracePeriodSeconds: 30` gives Tomcat time to drain active requests.
- **Entropy Source**: `-Djava.security.egd=file:/dev/./urandom` prevents slow startup due to `/dev/random` blocking.
- **Timezone**: `TZ=UTC` ensures consistent timestamp handling across all pods.
