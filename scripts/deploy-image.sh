#!/bin/bash
set -e
set -o pipefail

# Run from the repository root so kubernetes/ is resolved correctly
cd "$(dirname "$0")/.."

APP_NAME="automation-contai2026120216221"
NAMESPACE="automation-contai2026120216221"

echo "=== JPetStore - Deploy to AWS EKS ==="

for tool in aws kubectl; do
  command -v "$tool" >/dev/null 2>&1 || { echo "ERROR: $tool is required but not installed"; exit 1; }
done

read -r -p "AWS region [us-east-1]: " AWS_REGION
AWS_REGION=${AWS_REGION:-us-east-1}
if ! echo "$AWS_REGION" | grep -Eq '^[a-z]{2}(-[a-z]+)+-[0-9]+$'; then
  echo "ERROR: invalid AWS region '$AWS_REGION'"
  exit 1
fi

read -r -p "EKS cluster name: " CLUSTER_NAME
if [ -z "$CLUSTER_NAME" ]; then
  echo "ERROR: EKS cluster name is required"
  exit 1
fi

read -r -p "Docker image URI (registry/repo:tag): " IMAGE_URI
if [ -z "$IMAGE_URI" ]; then
  echo "ERROR: image URI is required"
  exit 1
fi

echo ""
echo "Application configuration (press Enter to accept the default)"
read -r -p "REDIS_HOST (Amazon ElastiCache endpoint) [localhost]: " REDIS_HOST
REDIS_HOST=${REDIS_HOST:-localhost}
read -r -p "REDIS_PORT [6379]: " REDIS_PORT
REDIS_PORT=${REDIS_PORT:-6379}
read -r -p "REDIS_SSL (true/false) [false]: " REDIS_SSL
REDIS_SSL=${REDIS_SSL:-false}
read -r -p "SESSION_TIMEOUT_SECONDS [1800]: " SESSION_TIMEOUT_SECONDS
SESSION_TIMEOUT_SECONDS=${SESSION_TIMEOUT_SECONDS:-1800}
read -r -p "SPRING_SESSION_NAMESPACE [jpetstore:session]: " SPRING_SESSION_NAMESPACE
SPRING_SESSION_NAMESPACE=${SPRING_SESSION_NAMESPACE:-jpetstore:session}
read -r -p "Ingress host name (leave empty for none): " INGRESS_HOST

# Work on a copy so the template manifests keep their placeholders
WORK_DIR=$(mktemp -d)
trap 'rm -rf "$WORK_DIR"' EXIT
cp kubernetes/*.yaml "$WORK_DIR"/

replace_placeholder() {
  local key="$1"
  local value="$2"
  local escaped
  escaped=$(printf '%s' "$value" | sed -e 's/[&|\\]/\\&/g')
  for f in "$WORK_DIR"/*.yaml; do
    sed -i.bak "s|{{${key}}}|${escaped}|g" "$f"
  done
  rm -f "$WORK_DIR"/*.bak
}

replace_placeholder "IMAGE_URI" "$IMAGE_URI"
replace_placeholder "REDIS_HOST" "$REDIS_HOST"
replace_placeholder "REDIS_PORT" "$REDIS_PORT"
replace_placeholder "REDIS_SSL" "$REDIS_SSL"
replace_placeholder "SESSION_TIMEOUT_SECONDS" "$SESSION_TIMEOUT_SECONDS"
replace_placeholder "SPRING_SESSION_NAMESPACE" "$SPRING_SESSION_NAMESPACE"

if [ -n "$INGRESS_HOST" ]; then
  replace_placeholder "INGRESS_HOST" "$INGRESS_HOST"
else
  # No host rule: the ALB answers on its own DNS name
  sed -i.bak '/host: {{INGRESS_HOST}}/d' "$WORK_DIR/ingress.yaml"
  rm -f "$WORK_DIR"/*.bak
fi

echo "Configuring kubectl for cluster ${CLUSTER_NAME} ..."
aws eks update-kubeconfig --region "$AWS_REGION" --name "$CLUSTER_NAME"

echo "Verifying cluster connectivity ..."
kubectl cluster-info || { echo "ERROR: cannot reach the cluster"; exit 1; }

echo "Applying manifests ..."
kubectl apply -f "$WORK_DIR/namespace.yaml"
kubectl apply -f "$WORK_DIR/deployment.yaml"
kubectl apply -f "$WORK_DIR/service.yaml"
kubectl apply -f "$WORK_DIR/ingress.yaml"

echo "Waiting for rollout ..."
if ! kubectl rollout status "deployment/${APP_NAME}" -n "$NAMESPACE" --timeout=300s; then
  echo "ERROR: rollout failed. Inspect with:"
  echo "  kubectl describe pods -n ${NAMESPACE}"
  echo "  kubectl logs deployment/${APP_NAME} -n ${NAMESPACE}"
  echo "Roll back with:"
  echo "  kubectl rollout undo deployment/${APP_NAME} -n ${NAMESPACE}"
  exit 1
fi

echo ""
kubectl get pods,svc,ingress -n "$NAMESPACE"

echo ""
echo "Waiting for the load balancer address (up to 3 minutes) ..."
LB_HOST=""
for _ in $(seq 1 18); do
  LB_HOST=$(kubectl get ingress "${APP_NAME}-ingress" -n "$NAMESPACE" -o jsonpath='{.status.loadBalancer.ingress[0].hostname}' 2>/dev/null || true)
  [ -n "$LB_HOST" ] && break
  sleep 10
done
if [ -n "$LB_HOST" ]; then
  echo "Application URL: http://${LB_HOST}/"
else
  echo "Load balancer not ready yet. Check later with: kubectl get ingress -n ${NAMESPACE}"
fi
echo "Rollback if needed: kubectl rollout undo deployment/${APP_NAME} -n ${NAMESPACE}"
