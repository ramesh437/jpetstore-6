@echo off
setlocal enabledelayedexpansion

:: =============================================================================
:: deploy-image.bat – Deploy JPetStore to AWS EKS (Windows)
:: Usage: scripts\deploy-image.bat   (run from repository root)
:: =============================================================================

echo =============================================
echo   JPetStore - Deploy to AWS EKS
echo =============================================
echo.

:: ---------- Collect inputs ---------------------------------------------------
set /p "AWS_REGION=Enter AWS Region (e.g. us-east-1): "
if "!AWS_REGION!"=="" (
    echo ERROR: AWS Region is required.
    exit /b 1
)

set /p "CLUSTER_NAME=Enter EKS Cluster Name: "
if "!CLUSTER_NAME!"=="" (
    echo ERROR: EKS Cluster Name is required.
    exit /b 1
)

set /p "IMAGE_URI=Enter full Docker image URI (e.g. 123456789.dkr.ecr.us-east-1.amazonaws.com/jpetstore:latest): "
if "!IMAGE_URI!"=="" (
    echo ERROR: Docker image URI is required.
    exit /b 1
)

echo.
echo --- Application environment variables ---
set /p "REDIS_HOST_INPUT=Enter REDIS_HOST (Amazon ElastiCache endpoint, default: localhost): "
if "!REDIS_HOST_INPUT!"=="" (
    set "REDIS_HOST=localhost"
) else (
    set "REDIS_HOST=!REDIS_HOST_INPUT!"
)

set /p "REDIS_PORT_INPUT=Enter REDIS_PORT (default: 6379): "
if "!REDIS_PORT_INPUT!"=="" (
    set "REDIS_PORT=6379"
) else (
    set "REDIS_PORT=!REDIS_PORT_INPUT!"
)

echo.

:: ---------- Configure kubectl ------------------------------------------------
echo ^>^>^> Configuring kubectl for EKS cluster '!CLUSTER_NAME!' in '!AWS_REGION!' ...
aws eks update-kubeconfig --region !AWS_REGION! --name !CLUSTER_NAME!
if !ERRORLEVEL! neq 0 (
    echo ERROR: Failed to configure kubectl.
    exit /b 1
)

echo ^>^>^> Verifying cluster connectivity ...
kubectl cluster-info
if !ERRORLEVEL! neq 0 (
    echo ERROR: Cannot connect to cluster.
    exit /b 1
)

:: ---------- Substitute placeholders in manifests ----------------------------
echo.
echo ^>^>^> Updating Kubernetes manifests with deployment values ...

copy /Y kubernetes\deployment.yaml %TEMP%\jpetstore-deployment.yaml >nul

:: Use PowerShell for sed-like substitution on Windows
powershell -Command "(Get-Content '%TEMP%\jpetstore-deployment.yaml') -replace '\{\{IMAGE_URI\}\}', '!IMAGE_URI!' | Set-Content '%TEMP%\jpetstore-deployment.yaml'"
if !ERRORLEVEL! neq 0 (
    echo ERROR: Failed to substitute IMAGE_URI.
    exit /b 1
)

powershell -Command "(Get-Content '%TEMP%\jpetstore-deployment.yaml') -replace '\{\{REDIS_HOST\}\}', '!REDIS_HOST!' | Set-Content '%TEMP%\jpetstore-deployment.yaml'"
if !ERRORLEVEL! neq 0 (
    echo ERROR: Failed to substitute REDIS_HOST.
    exit /b 1
)

powershell -Command "(Get-Content '%TEMP%\jpetstore-deployment.yaml') -replace '\{\{REDIS_PORT\}\}', '!REDIS_PORT!' | Set-Content '%TEMP%\jpetstore-deployment.yaml'"
if !ERRORLEVEL! neq 0 (
    echo ERROR: Failed to substitute REDIS_PORT.
    exit /b 1
)

:: ---------- Apply manifests --------------------------------------------------
echo ^>^>^> Applying namespace ...
kubectl apply -f kubernetes\namespace.yaml
if !ERRORLEVEL! neq 0 (
    echo ERROR: Failed to apply namespace.
    exit /b 1
)

echo ^>^>^> Applying deployment ...
kubectl apply -f %TEMP%\jpetstore-deployment.yaml
if !ERRORLEVEL! neq 0 (
    echo ERROR: Failed to apply deployment.
    exit /b 1
)

echo ^>^>^> Applying service ...
kubectl apply -f kubernetes\service.yaml
if !ERRORLEVEL! neq 0 (
    echo ERROR: Failed to apply service.
    exit /b 1
)

echo ^>^>^> Applying ingress ...
kubectl apply -f kubernetes\ingress.yaml
if !ERRORLEVEL! neq 0 (
    echo ERROR: Failed to apply ingress.
    exit /b 1
)

:: ---------- Wait for rollout -------------------------------------------------
echo.
echo ^>^>^> Waiting for deployment rollout ...
kubectl rollout status deployment/jpetstore -n jpetstore --timeout=300s
if !ERRORLEVEL! neq 0 (
    echo ERROR: Deployment rollout failed.
    echo Run: kubectl rollout undo deployment/jpetstore -n jpetstore
    exit /b 1
)

:: ---------- Verify resources -------------------------------------------------
echo.
echo ^>^>^> Deployed resources:
kubectl get pods,svc,ingress -n jpetstore

echo.
echo =============================================
echo   Deployment complete!
echo =============================================
echo.
echo Rollback command (if needed):
echo   kubectl rollout undo deployment/jpetstore -n jpetstore

endlocal
