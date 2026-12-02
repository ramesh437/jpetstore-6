@echo off
setlocal enabledelayedexpansion

rem Run from the repository root so the Docker build context is "."
cd /d "%~dp0.."

echo === JPetStore - Build and Push Docker Image ===

set "DEFAULT_PROJECT_NAME=Automation Contai2026120216221"
set "PROJECT_NAME="
set /p PROJECT_NAME="Project name [!DEFAULT_PROJECT_NAME!]: "
if "!PROJECT_NAME!"=="" set "PROJECT_NAME=!DEFAULT_PROJECT_NAME!"

set "TMPF=%TEMP%\bp-name-%RANDOM%.txt"
powershell -NoProfile -Command "($env:PROJECT_NAME.ToLower() -replace '[^a-z0-9]+','-').Trim('-')" > "!TMPF!"
set "IMAGE_NAME="
set /p IMAGE_NAME=<"!TMPF!"
del "!TMPF!" >nul 2>&1
if "!IMAGE_NAME!"=="" (
  echo ERROR: project name produced an empty image name
  exit /b 1
)

set "IMAGE_TAG="
set /p IMAGE_TAG="Image tag [latest]: "
if "!IMAGE_TAG!"=="" set "IMAGE_TAG=latest"
set "TMPF=%TEMP%\bp-tag-%RANDOM%.txt"
powershell -NoProfile -Command "($env:IMAGE_TAG.ToLower() -replace '[^a-z0-9]+','-').Trim('-')" > "!TMPF!"
set "CLEAN_TAG="
set /p CLEAN_TAG=<"!TMPF!"
del "!TMPF!" >nul 2>&1
if "!CLEAN_TAG!"=="" set "CLEAN_TAG=latest"
set "IMAGE_TAG=!CLEAN_TAG!"

echo.
echo Select registry:
echo   1. AWS ECR
echo   2. Docker Hub
set "REGISTRY_CHOICE="
set /p REGISTRY_CHOICE="Choice [1]: "
if "!REGISTRY_CHOICE!"=="" set "REGISTRY_CHOICE=1"

if "!REGISTRY_CHOICE!"=="1" goto ecr
if "!REGISTRY_CHOICE!"=="2" goto dockerhub
echo ERROR: invalid registry choice
exit /b 1

:ecr
where aws >nul 2>&1
if !ERRORLEVEL! neq 0 (
  echo ERROR: aws cli is required
  exit /b 1
)
set "AWS_REGION="
set /p AWS_REGION="AWS region [us-east-1]: "
if "!AWS_REGION!"=="" set "AWS_REGION=us-east-1"
set "AWS_ACCOUNT_ID="
set /p AWS_ACCOUNT_ID="AWS account ID: "
if "!AWS_ACCOUNT_ID!"=="" (
  echo ERROR: AWS account ID is required
  exit /b 1
)
set "ECR_REPO="
set /p ECR_REPO="ECR repository name [!IMAGE_NAME!]: "
if "!ECR_REPO!"=="" set "ECR_REPO=!IMAGE_NAME!"
set "REGISTRY_URL=!AWS_ACCOUNT_ID!.dkr.ecr.!AWS_REGION!.amazonaws.com"
set "FULL_IMAGE_NAME=!REGISTRY_URL!/!ECR_REPO!:!IMAGE_TAG!"

echo Logging in to ECR !REGISTRY_URL! ...
aws ecr get-login-password --region !AWS_REGION! | docker login --username AWS --password-stdin !REGISTRY_URL!
if !ERRORLEVEL! neq 0 (
  echo ECR login failed
  exit /b 1
)

echo Ensuring ECR repository !ECR_REPO! exists ...
aws ecr describe-repositories --repository-names !ECR_REPO! --region !AWS_REGION! >nul 2>&1
if !ERRORLEVEL! neq 0 (
  echo Creating ECR repository ...
  aws ecr create-repository --repository-name !ECR_REPO! --region !AWS_REGION!
  if !ERRORLEVEL! neq 0 (
    echo Failed to create ECR repository
    exit /b 1
  )
)
goto build

:dockerhub
set "DOCKER_USERNAME="
set /p DOCKER_USERNAME="Docker Hub username: "
set "DOCKER_PASSWORD="
set /p DOCKER_PASSWORD="Docker Hub password or access token: "
if "!DOCKER_USERNAME!"=="" (
  echo ERROR: Docker Hub credentials are required
  exit /b 1
)
if "!DOCKER_PASSWORD!"=="" (
  echo ERROR: Docker Hub credentials are required
  exit /b 1
)
set "HUB_REPO="
set /p HUB_REPO="Repository name [!IMAGE_NAME!]: "
if "!HUB_REPO!"=="" set "HUB_REPO=!IMAGE_NAME!"
set "FULL_IMAGE_NAME=!DOCKER_USERNAME!/!HUB_REPO!:!IMAGE_TAG!"

echo Logging in to Docker Hub ...
echo !DOCKER_PASSWORD! | docker login --username !DOCKER_USERNAME! --password-stdin
if !ERRORLEVEL! neq 0 (
  echo Docker Hub login failed
  exit /b 1
)
goto build

:build
echo.
echo Building image !FULL_IMAGE_NAME! ...
docker build -f Dockerfile -t "!FULL_IMAGE_NAME!" .
if !ERRORLEVEL! neq 0 (
  echo Docker build failed
  exit /b 1
)

echo Pushing image !FULL_IMAGE_NAME! ...
docker push "!FULL_IMAGE_NAME!"
if !ERRORLEVEL! neq 0 (
  echo Docker push failed
  exit /b 1
)

echo.
echo SUCCESS - image pushed
echo IMAGE_URI=!FULL_IMAGE_NAME!
echo Use this URI when running scripts\deploy-image.bat
endlocal
