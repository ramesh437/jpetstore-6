#!/bin/bash
set -e
set -o pipefail

# Run from the repository root so the Docker build context is "."
cd "$(dirname "$0")/.."

echo "=== JPetStore - Build and Push Docker Image ==="

DEFAULT_PROJECT_NAME="Automation Contai2026120216221"
read -r -p "Project name [${DEFAULT_PROJECT_NAME}]: " PROJECT_NAME
PROJECT_NAME=${PROJECT_NAME:-$DEFAULT_PROJECT_NAME}
IMAGE_NAME=$(echo "$PROJECT_NAME" | tr '[:upper:]' '[:lower:]' | tr -cs 'a-z0-9' '-' | sed 's/^-*//;s/-*$//')
if [ -z "$IMAGE_NAME" ]; then
  echo "ERROR: project name produced an empty image name"
  exit 1
fi

read -r -p "Image tag [latest]: " IMAGE_TAG
IMAGE_TAG=$(echo "${IMAGE_TAG:-latest}" | tr '[:upper:]' '[:lower:]' | tr -cs 'a-z0-9' '-' | sed 's/^-*//;s/-*$//')
IMAGE_TAG=${IMAGE_TAG:-latest}

echo ""
echo "Select registry:"
echo "  1. AWS ECR"
echo "  2. Docker Hub"
read -r -p "Choice [1]: " REGISTRY_CHOICE
REGISTRY_CHOICE=${REGISTRY_CHOICE:-1}

if [ "$REGISTRY_CHOICE" = "1" ]; then
  command -v aws >/dev/null 2>&1 || { echo "ERROR: aws cli is required"; exit 1; }
  read -r -p "AWS region [us-east-1]: " AWS_REGION
  AWS_REGION=${AWS_REGION:-us-east-1}
  read -r -p "AWS account ID: " AWS_ACCOUNT_ID
  if ! echo "$AWS_ACCOUNT_ID" | grep -Eq '^[0-9]{12}$'; then
    echo "ERROR: AWS account ID must be 12 digits"
    exit 1
  fi
  read -r -p "ECR repository name [${IMAGE_NAME}]: " ECR_REPO
  ECR_REPO=${ECR_REPO:-$IMAGE_NAME}
  ECR_REPO=$(echo "$ECR_REPO" | tr '[:upper:]' '[:lower:]')
  REGISTRY_URL="${AWS_ACCOUNT_ID}.dkr.ecr.${AWS_REGION}.amazonaws.com"
  FULL_IMAGE_NAME="${REGISTRY_URL}/${ECR_REPO}:${IMAGE_TAG}"

  echo "Logging in to ECR ${REGISTRY_URL} ..."
  aws ecr get-login-password --region "$AWS_REGION" | docker login --username AWS --password-stdin "$REGISTRY_URL"

  echo "Ensuring ECR repository ${ECR_REPO} exists ..."
  aws ecr describe-repositories --repository-names "$ECR_REPO" --region "$AWS_REGION" >/dev/null 2>&1 || \
    aws ecr create-repository --repository-name "$ECR_REPO" --region "$AWS_REGION"
elif [ "$REGISTRY_CHOICE" = "2" ]; then
  read -r -p "Docker Hub username: " DOCKER_USERNAME
  read -r -s -p "Docker Hub password or access token: " DOCKER_PASSWORD
  echo ""
  if [ -z "$DOCKER_USERNAME" ] || [ -z "$DOCKER_PASSWORD" ]; then
    echo "ERROR: Docker Hub credentials are required"
    exit 1
  fi
  DOCKER_USERNAME=$(echo "$DOCKER_USERNAME" | tr '[:upper:]' '[:lower:]')
  read -r -p "Repository name [${IMAGE_NAME}]: " HUB_REPO
  HUB_REPO=${HUB_REPO:-$IMAGE_NAME}
  HUB_REPO=$(echo "$HUB_REPO" | tr '[:upper:]' '[:lower:]')
  FULL_IMAGE_NAME="${DOCKER_USERNAME}/${HUB_REPO}:${IMAGE_TAG}"

  echo "Logging in to Docker Hub ..."
  echo "$DOCKER_PASSWORD" | docker login --username "$DOCKER_USERNAME" --password-stdin
else
  echo "ERROR: invalid registry choice"
  exit 1
fi

echo ""
echo "Building image ${FULL_IMAGE_NAME} ..."
docker build -f Dockerfile -t "$FULL_IMAGE_NAME" .

echo "Pushing image ${FULL_IMAGE_NAME} ..."
docker push "$FULL_IMAGE_NAME"

echo ""
echo "SUCCESS: image pushed"
echo "IMAGE_URI=${FULL_IMAGE_NAME}"
echo "Use this URI when running scripts/deploy-image.sh"
