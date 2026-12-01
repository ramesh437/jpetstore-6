@echo off
setlocal enabledelayedexpansion

REM Deploy JPetStore to AWS EKS (run from the repository root).
set "APP_NAME=jpetstore"
set "NAMESPACE=jpetstore"

echo === JPetStore - Deploy to AWS EKS ===

where aws >nul 2>&1
if !ERRORLEVEL! neq 0 (
  echo aws CLI is required but not installed
  exit /b 1
)
where kubectl >nul 2>&1
if !ERRORLEVEL! neq 0 (
  echo kubectl is required but not installed
  exit /b 1
)

set /p AWS_REGION="Enter AWS region [us-east-1]: "
if "!AWS_REGION!"=="" set "AWS_REGION=us-east-1"
set /p CLUSTER_NAME="Enter EKS cluster name: "
if "!CLUSTER_NAME!"=="" (
  echo EKS cluster name is required
  exit /b 1
)
set /p IMAGE_URI="Enter Docker image URI (registry/repo:tag): "
if "!IMAGE_URI!"=="" (
  echo Image URI is required
  exit /b 1
)

echo --- Application configuration - HTTP sessions are stored in Redis / ElastiCache ---
set /p REDIS_HOST="Enter value for REDIS_HOST (or press Enter for localhost): "
if "!REDIS_HOST!"=="" set "REDIS_HOST=localhost"
set /p REDIS_PORT="Enter value for REDIS_PORT (or press Enter for 6379): "
if "!REDIS_PORT!"=="" set "REDIS_PORT=6379"
set /p REDIS_SSL_ENABLED="Enter value for REDIS_SSL_ENABLED true/false (or press Enter for false): "
if "!REDIS_SSL_ENABLED!"=="" set "REDIS_SSL_ENABLED=false"
set /p REDIS_PASSWORD="Enter value for REDIS_PASSWORD (or press Enter to skip): "
set /p INGRESS_HOST="Enter ingress host name (or press Enter to accept any host): "

echo Configuring kubectl...
aws eks update-kubeconfig --region !AWS_REGION! --name !CLUSTER_NAME!
if !ERRORLEVEL! neq 0 (
  echo Failed to configure kubectl
  exit /b 1
)

echo Verifying cluster connectivity...
kubectl cluster-info
if !ERRORLEVEL! neq 0 (
  echo Cannot reach the cluster
  exit /b 1
)

REM Render manifests into a temp directory so the templates stay untouched
set "RENDER_DIR=%TEMP%\jpetstore-k8s"
if exist "!RENDER_DIR!" rmdir /s /q "!RENDER_DIR!"
mkdir "!RENDER_DIR!"
copy /y kubernetes\*.yaml "!RENDER_DIR!\" >nul

powershell -NoProfile -Command "$f = Join-Path $env:RENDER_DIR 'deployment.yaml'; $c = Get-Content -Raw $f; $c = $c.Replace('{{IMAGE_URI}}', $env:IMAGE_URI).Replace('{{REDIS_HOST}}', $env:REDIS_HOST).Replace('{{REDIS_PORT}}', $env:REDIS_PORT).Replace('{{REDIS_SSL_ENABLED}}', $env:REDIS_SSL_ENABLED); Set-Content -Path $f -Value $c"
if !ERRORLEVEL! neq 0 (
  echo Failed to render deployment.yaml
  exit /b 1
)

powershell -NoProfile -Command "$f = Join-Path $env:RENDER_DIR 'ingress.yaml'; if ($env:INGRESS_HOST) { $c = (Get-Content -Raw $f).Replace('{{INGRESS_HOST}}', $env:INGRESS_HOST); Set-Content -Path $f -Value $c } else { $c = Get-Content $f | Where-Object { $_ -notmatch 'INGRESS_HOST' }; Set-Content -Path $f -Value $c }"
if !ERRORLEVEL! neq 0 (
  echo Failed to render ingress.yaml
  exit /b 1
)

echo Applying manifests...
kubectl apply -f "!RENDER_DIR!\namespace.yaml"
if !ERRORLEVEL! neq 0 (
  echo Failed to apply namespace
  exit /b 1
)

if not "!REDIS_PASSWORD!"=="" (
  kubectl create secret generic jpetstore-redis -n !NAMESPACE! --from-literal=REDIS_PASSWORD="!REDIS_PASSWORD!" --dry-run=client -o yaml > "!RENDER_DIR!\secret.yml"
  kubectl apply -f "!RENDER_DIR!\secret.yml"
  if !ERRORLEVEL! neq 0 (
    echo Failed to create Redis secret
    exit /b 1
  )
)

kubectl apply -f "!RENDER_DIR!\deployment.yaml"
if !ERRORLEVEL! neq 0 (
  echo Failed to apply deployment
  exit /b 1
)
kubectl apply -f "!RENDER_DIR!\service.yaml"
if !ERRORLEVEL! neq 0 (
  echo Failed to apply service
  exit /b 1
)
kubectl apply -f "!RENDER_DIR!\ingress.yaml"
if !ERRORLEVEL! neq 0 (
  echo Failed to apply ingress
  exit /b 1
)

echo Waiting for rollout...
kubectl rollout status deployment/!APP_NAME! -n !NAMESPACE! --timeout=300s
if !ERRORLEVEL! neq 0 (
  echo Rollout failed. To roll back run:
  echo   kubectl rollout undo deployment/!APP_NAME! -n !NAMESPACE!
  echo Inspect with: kubectl describe pods -n !NAMESPACE!
  exit /b 1
)

kubectl get pods,svc,ingress -n !NAMESPACE!

echo Application URL - may take a few minutes to appear:
kubectl get ingress jpetstore-ingress -n !NAMESPACE! -o jsonpath="{.status.loadBalancer.ingress[0].hostname}"
echo.
echo Done.
endlocal
