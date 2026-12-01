#!/usr/bin/env bash
# =============================================================================
# deploy-image.sh – Deploy JPetStore to AWS EKS
# Usage: bash scripts/deploy-image.sh   (run from repository root)
# =============================================================================
set -e
set -o pipefail

echo "============================================="
echo "  JPetStore – Deploy to AWS EKS"
echo "============================================="
echo ""

# ---------- Collect inputs ---------------------------------------------------
read -rp "Enter AWS Region (e.g. us-east-1): " AWS_REGION
if [ -z "${AWS_REGION}" ]; then
  echo "ERROR: AWS Region is required."
  exit 1
fi

read -rp "Enter EKS Cluster Name: " CLUSTER_NAME
if [ -z "${CLUSTER_NAME}" ]; then
  echo "ERROR: EKS Cluster Name is required."
  exit 1
fi

read -rp "Enter full Docker image URI (e.g. 123456789.dkr.ecr.us-east-1.amazonaws.com/jpetstore:latest): " IMAGE_URI
if [ -z "${IMAGE_URI}" ]; then
  echo "ERROR: Docker image URI is required."
  exit 1
fi

echo ""
echo "--- Application environment variables ---"
read -rp "Enter REDIS_HOST (Amazon ElastiCache endpoint, default: localhost): " REDIS_HOST_INPUT
REDIS_HOST="${REDIS_HOST_INPUT:-localhost}"

read -rp "Enter REDIS_PORT (default: 6379): " REDIS_PORT_INPUT
REDIS_PORT="${REDIS_PORT_INPUT:-6379}"

echo ""

# ---------- Configure kubectl ------------------------------------------------
echo ">>> Configuring kubectl for EKS cluster '${CLUSTER_NAME}' in '${AWS_REGION}' …"
aws eks update-kubeconfig --region "${AWS_REGION}" --name "${CLUSTER_NAME}"

echo ">>> Verifying cluster connectivity …"
kubectl cluster-info || { echo "ERROR: Cannot connect to cluster."; exit 1; }

# ---------- Substitute placeholders in manifests ----------------------------
echo ""
echo ">>> Updating Kubernetes manifests with deployment values …"

# Work on copies so originals keep their placeholders
cp kubernetes/deployment.yaml /tmp/jpetstore-deployment.yaml

sed -i 's|{{IMAGE_URI}}|'"${IMAGE_URI}"'|g'   /tmp/jpetstore-deployment.yaml
sed -i 's|{{REDIS_HOST}}|'"${REDIS_HOST}"'|g' /tmp/jpetstore-deployment.yaml
sed -i 's|{{REDIS_PORT}}|'"${REDIS_PORT}"'|g' /tmp/jpetstore-deployment.yaml

# ---------- Apply manifests --------------------------------------------------
echo ">>> Applying namespace …"
kubectl apply -f kubernetes/namespace.yaml

echo ">>> Applying deployment …"
kubectl apply -f /tmp/jpetstore-deployment.yaml

echo ">>> Applying service …"
kubectl apply -f kubernetes/service.yaml

echo ">>> Applying ingress …"
kubectl apply -f kubernetes/ingress.yaml

# ---------- Wait for rollout -------------------------------------------------
echo ""
echo ">>> Waiting for deployment rollout …"
kubectl rollout status deployment/jpetstore -n jpetstore --timeout=300s

# ---------- Verify resources -------------------------------------------------
echo ""
echo ">>> Deployed resources:"
kubectl get pods,svc,ingress -n jpetstore

# ---------- Display URL -------------------------------------------------------
echo ""
echo ">>> Fetching application URL …"
INGRESS_HOST=$(kubectl get ingress jpetstore-ingress -n jpetstore \
  -o jsonpath='{.status.loadBalancer.ingress[0].hostname}' 2>/dev/null || true)
if [ -n "${INGRESS_HOST}" ]; then
  echo "Application URL: http://${INGRESS_HOST}"
else
  echo "Ingress hostname not yet assigned. Run:"
  echo "  kubectl get ingress jpetstore-ingress -n jpetstore"
fi

echo ""
echo "============================================="
echo "  Deployment complete!"
echo "============================================="
echo ""
echo "Rollback command (if needed):"
echo "  kubectl rollout undo deployment/jpetstore -n jpetstore"
