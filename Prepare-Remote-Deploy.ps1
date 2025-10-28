param(
    [string]$DestFolder = "給遠端部屬用",
    [switch]$Zip
)

$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $MyInvocation.MyCommand.Path
if (-not $root) { $root = (Get-Location).Path }
$dest = Join-Path $root $DestFolder

Write-Host "Preparing remote deploy package at: $dest" -ForegroundColor Cyan

# Create or clean destination
if (!(Test-Path $dest)) {
    New-Item -ItemType Directory -Path $dest | Out-Null
} else {
    Get-ChildItem -Path $dest -Force | Remove-Item -Recurse -Force -ErrorAction SilentlyContinue
}

# Copy azure-deploy directory (includes Stage jar if present)
$azureDeploy = Join-Path $root 'azure-deploy'
if (Test-Path $azureDeploy) {
    Copy-Item -Path $azureDeploy -Destination $dest -Recurse -Force
}

# Copy top-level scripts and configs
$patterns = @(
    '*.sh','*.ps1','*.bat',
    'Dockerfile','DockerfileStage','docker-compose.yml',
    'nginx.conf','nginx-fix-config.txt',
    'application-azure.properties','ssh_config',
    'AZURE_DEPLOYMENT_GUIDE.md','AZURE_QUICK_DEPLOY.md','AZURE_VM_DLHU_DEPLOYMENT.md','AZURE_WINDOWS_VM_SETUP.md',
    'SSH_DEPLOY_GUIDE.md','web-server-quick-setup.md','DEPLOYMENT_GUIDE.md','README.md','swagger.json'
)
foreach ($p in $patterns) {
    Get-ChildItem -Path $root -Filter $p -File -ErrorAction SilentlyContinue | Copy-Item -Destination $dest -Force
}

# Generate manifest
$manifest = Join-Path $dest 'MANIFEST.txt'
$files = Get-ChildItem -Path $dest -Recurse -Force | Where-Object { -not $_.PSIsContainer }
$lines = @()
$lines += 'Remote Deploy Package Manifest'
$lines += 'Generated: ' + (Get-Date -Format 'yyyy-MM-dd HH:mm:ss')
$lines += 'Root: ' + $dest
$lines += ''
foreach ($f in $files) {
    $rel = $f.FullName.Substring($dest.Length).TrimStart('\\')
    $lines += ('{0}  {1,10}  {2}' -f $f.LastWriteTime.ToString('yyyy-MM-dd HH:mm:ss'), $f.Length, $rel)
}
Set-Content -Path $manifest -Value $lines -Encoding UTF8
Write-Host "Manifest generated: $manifest" -ForegroundColor Green

# Optionally create a zip
if ($Zip) {
    $stamp = Get-Date -Format 'yyyyMMdd_HH-mm-ss'
    $zipPath = Join-Path $root ("lhu-backend-deploy-" + $stamp + ".zip")
    if (Test-Path $zipPath) { Remove-Item $zipPath -Force }
    Compress-Archive -Path (Join-Path $dest '*') -DestinationPath $zipPath -Force
    Write-Host "Created zip: $zipPath" -ForegroundColor Green
}

Write-Host 'Remote deploy package is ready.' -ForegroundColor Cyan
