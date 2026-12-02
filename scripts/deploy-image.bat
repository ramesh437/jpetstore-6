@echo off
setlocal enabledelayedexpansion

rem Run from the repository root so kubernetes\ is resolved correctly
cd /d "%~dp0.."

set "APP_NAME=automation-contai2026120216221"
set "NAMESPACE=automation-contai2026120216221"

echo === JPetStore - Deploy to AWS EKS ===

where aws >nul 2>&1
if !ERRORLEVEL! neq 0 (
  echo ERROR: aws cli is required but not installed
  exit /b 1
)
where kubectl >nul 2>&1
if !ERRORLEVEL! neq 0 (
  echo ERROR: kubectl is required but not installed
  exit /b 1
)

set "AWS_REGION="
set /p AWS_REGION="AWS region [us-east-1]: "
if "!AWS_REGION!"=="" set "AWS_REGION=us-east-1"

set "CLUSTER_NAME="
set /p CLUSTER_NAME="EKS cluster name: "
if "!CLUSTER_NAME!"=="" (
  echo ERROR: EKS cluster name is required
  exit /b 1
)

set "IMAGE_URI="
set /p IMAGE_URI="Docker image URI [registry/repo:tag]: "
if "!IMAGE_URI!"=="" (
  echo ERROR: image URI is required
  exit /b 1
)

echo.
echo Application configuration - press Enter to accept the default
set "REDIS_HOST="
set /p REDIS_HOST="REDIS_HOST - ElastiCache endpoint [localhost]: "
if "!REDIS_HOST!"=="" set "REDIS_HOST=localhost"
set "REDIS_PORT="
set /p REDIS_PORT="REDIS_PORT [6379]: "
if "!REDIS_PORT!"=="" set "REDIS_PORT=6379"
set "REDIS_SSL="
set /p REDIS_SSL="REDIS_SSL true or false [false]: "
if "!REDIS_SSL!"=="" set "REDIS_SSL=false"
set "SESSION_TIMEOUT_SECONDS="
set /p SESSION_TIMEOUT_SECONDS="SESSION_TIMEOUT_SECONDS [1800]: "
if "!SESSION_TIMEOUT_SECONDS!"=="" set "SESSION_TIMEOUT_SECONDS=1800"
set "SPRING_SESSION_NAMESPACE="
set /p SPRING_SESSION_NAMESPACE="SPRING_SESSION_NAMESPACE [jpetstore:session]: "
if "!SPRING_SESSION_NAMESPACE!"=="" set "SPRING_SESSION_NAMESPACE=jpetstore:session"
set "INGRESS_HOST="
set /p INGRESS_HOST="Ingress host name - leave empty for none: "

rem Work on a copy so the template manifests keep their placeholders
set "WORK_DIR=%TEMP%\eks-deploy-%RANDOM%"
mkdir "!WORK_DIR!"
copy /y kubernetes\*.yaml "!WORK_DIR!\" >nul
if !ERRORLEVEL! neq 0 (
  echo ERROR: could not copy kubernetes manifests
  exit /b 1
)

powershell -NoProfile -Command "Get-ChildItem -Path $env:WORK_DIR -Filter *.yaml | ForEach-Object { $c=[IO.File]::ReadAllText($_.FullName); foreach($k in 'IMAGE_URI','REDIS_HOST','REDIS_PORT','REDIS_SSL','SESSION_TIMEOUT_SECONDS','SPRING_SESSION_NAMESPACE','INGRESS_HOST'){ $c=$c.Replace('{{'+$k+'}}',[Environment]::GetEnvironmentVariable($k)) }; [IO.File]::WriteAllText($_.FullName,$c) }"
if !ERRORLEVEL! neq 0 (
  echo ERROR: placeholder replacement failed
  exit /b 1
)

if "!INGRESS_HOST!"=="" (
  rem No host rule: the ALB answers on its own DNS name
  findstr /v /c:"host: " "!WORK_DIR!\ingress.yaml" > "!WORK_DIR!\ingress.tmp"
  move /y "!WORK_DIR!\ingress.tmp" "!WORK_DIR!\ingress.yaml" >nul
)

echo Configuring kubectl for cluster !CLUSTER_NAME! ...
aws eks update-kubeconfig --region !AWS_REGION! --name !CLUSTER_NAME!
if !ERRORLEVEL! neq 0 (
  echo ERROR: aws eks update-kubeconfig failed
  exit /b 1
)

echo Verifying cluster connectivity ...
kubectl cluster-info
if !ERRORLEVEL! neq 0 (
  echo ERROR: cannot reach the cluster
  exit /b 1
)

echo Applying manifests ...
kubectl apply -f "!WORK_DIR!\namespace.yaml"
if !ERRORLEVEL! neq 0 exit /b 1
kubectl apply -f "!WORK_DIR!\deployment.yaml"
if !ERRORLEVEL! neq 0 exit /b 1
kubectl apply -f "!WORK_DIR!\service.yaml"
if !ERRORLEVEL! neq 0 exit /b 1
kubectl apply -f "!WORK_DIR!\ingress.yaml"
if !ERRORLEVEL! neq 0 exit /b 1

echo Waiting for rollout ...
kubectl rollout status deployment/!APP_NAME! -n !NAMESPACE! --timeout=300s
if !ERRORLEVEL! neq 0 (
  echo ERROR: rollout failed. Inspect with:
  echo   kubectl describe pods -n !NAMESPACE!
  echo   kubectl logs deployment/!APP_NAME! -n !NAMESPACE!
  echo Roll back with:
  echo   kubectl rollout undo deployment/!APP_NAME! -n !NAMESPACE!
  exit /b 1
)

echo.
kubectl get pods,svc,ingress -n !NAMESPACE!

echo.
echo Load balancer address - may take a few minutes to appear:
kubectl get ingress !APP_NAME!-ingress -n !NAMESPACE! -o jsonpath="{.status.loadBalancer.ingress[0].hostname}"
echo.
echo Rollback if needed: kubectl rollout undo deployment/!APP_NAME! -n !NAMESPACE!

rmdir /s /q "!WORK_DIR!" >nul 2>&1
endlocal
