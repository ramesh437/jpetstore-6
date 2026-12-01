#!/bin/bash
# Deploy JPetStore to AWS EKS (run from the repository root).
set -e
set -o pipefail

APP_NAME="jpetstore"
NAMESPACE="jpetstore"

echo "=== JPetStore - Deploy to AWS EKS ==="

for tool in aws kubectl; do
  command -v "$tool" >/dev/null 2>&1 || { echo "$tool is required but not installed"; exit 1; }
done

read -r -p "Enter AWS region [us-east-1]: " AWS_REGION
AWS_REGION=${AWS_REGION:-us-east-1}
read -r -p "Enter EKS cluster name: " CLUSTER_NAME
if [ -z "$CLUSTER_NAME" ]; then echo "EKS cluster name is required"; exit 1; fi
read -r -p "Enter Docker image URI (registry/repo:tag): " IMAGE_URI
if [ -z "$IMAGE_URI" ]; then echo "Image URI is required"; exit 1; fi

echo "--- Application configuration (HTTP sessions are stored in Redis / ElastiCache) ---"
read -r -p "Enter value for REDIS_HOST (or press Enter for localhost): " REDIS_HOST
REDIS_HOST=${REDIS_HOST:-localhost}
read -r -p "Enter value for REDIS_PORT (or press Enter for 6379): " REDIS_PORT
REDIS_PORT=${REDIS_PORT:-6379}
read -r -p "Enter value for REDIS_SSL_ENABLED true/false (or press Enter for false): " REDIS_SSL_ENABLED
REDIS_SSL_ENABLED=${REDIS_SSL_ENABLED:-false}
read -r -s -p "Enter value for REDIS_PASSWORD (or press Enter to skip): " REDIS_PASSWORD
echo
read -r -p "Enter ingress host name (or press Enter to accept any host): " INGRESS_HOST

echo "Configuring kubectl..."
aws eks update-kubeconfig --region "$AWS_REGION" --name "$CLUSTER_NAME"

echo "Verifying cluster connectivity..."
kubectl cluster-info || { echo "Cannot reach the cluster"; exit 1; }

# Render manifests into a temp directory so the templates stay untouched
RENDER_DIR=$(mktemp -d)
trap 'rm -rf "$RENDER_DIR"' EXIT
cp kubernetes/*.yaml "$RENDER_DIR/"

sed -i.bak \
  -e "s|{{IMAGE_URI}}|$IMAGE_URI|g" \
  -e "s|{{REDIS_HOST}}|$REDIS_HOST|g" \
  -e "s|{{REDIS_PORT}}|$REDIS_PORT|g" \
  -e "s|{{REDIS_SSL_ENABLED}}|$REDIS_SSL_ENABLED|g" \
  "$RENDER_DIR/deployment.yaml"

if [ -n "$INGRESS_HOST" ]; then
  sed -i.bak -e "s|{{INGRESS_HOST}}|$INGRESS_HOST|g" "$RENDER_DIR/ingress.yaml"
else
  sed -i.bak -e '/{{INGRESS_HOST}}/d' "$RENDER_DIR/ingress.yaml"
fi
rm -f "$RENDER_DIR"/*.bak

echo "Applying manifests..."
kubectl apply -f "$RENDER_DIR/namespace.yaml"

if [ -n "$REDIS_PASSWORD" ]; then
  kubectl create secret generic jpetstore-redis -n "$NAMESPACE" \
    --from-literal=REDIS_PASSWORD="$REDIS_PASSWORD" --dry-run=client -o yaml | kubectl apply -f -
fi

kubectl apply -f "$RENDER_DIR/deployment.yaml"
kubectl apply -f "$RENDER_DIR/service.yaml"
kubectl apply -f "$RENDER_DIR/ingress.yaml"

echo "Waiting for rollout..."
if ! kubectl rollout status deployment/$APP_NAME -n "$NAMESPACE" --timeout=300s; then
  echo "Rollout failed. To roll back run:"
  echo "  kubectl rollout undo deployment/$APP_NAME -n $NAMESPACE"
  echo "Inspect with: kubectl describe pods -n $NAMESPACE ; kubectl logs deployment/$APP_NAME -n $NAMESPACE"
  exit 1
fi

kubectl get pods,svc,ingress -n "$NAMESPACE"

echo "Waiting for the load balancer address (up to 5 minutes)..."
ALB_HOST=""
for _ in $(seq 1 30); do
  ALB_HOST=$(kubectl get ingress jpetstore-ingress -n "$NAMESPACE" -o jsonpath='{.status.loadBalancer.ingress[0].hostname}' 2>/dev/null || true)
  [ -n "$ALB_HOST" ] && break
  sleep 10
done

if [ -n "$ALB_HOST" ]; then
  echo "Application URL: http://${ALB_HOST}/"
  [ -n "$INGRESS_HOST" ] && echo "Point DNS for $INGRESS_HOST to $ALB_HOST"
else
  echo "Load balancer not ready yet. Check: kubectl get ingress -n $NAMESPACE"
fi
