$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot
if (-not (Test-Path "keystore.properties")) {
    throw "Missing keystore.properties. Copy keystore.properties.template and complete it."
}
.\gradlew.bat clean test bundleRelease
New-Item -ItemType Directory -Force -Path "release-output" | Out-Null
Copy-Item "app\build\outputs\bundle\release\app-release.aab" "release-output\PoreCheck-1.0.5.aab" -Force
$hash = (Get-FileHash "release-output\PoreCheck-1.0.5.aab" -Algorithm SHA256).Hash.ToLower()
"$hash  PoreCheck-1.0.5.aab" | Set-Content "release-output\PoreCheck-1.0.5.aab.sha256"
Write-Host "Created release-output\PoreCheck-1.0.5.aab"
