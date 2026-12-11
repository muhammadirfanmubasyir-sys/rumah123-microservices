# hey benchmark: GET /api/listings, GET /api/users, POST /api/listings
# 100 concurrent, 60s per endpoint — output saved to ./result/
param(
    [string]$BaseUrl = "http://localhost:8888",
    [int]$Concurrency = 100,
    [string]$Duration = "60s"
)

$ErrorActionPreference = "Stop"

if (-not (Get-Command hey -ErrorAction SilentlyContinue)) {
    Write-Error "hey not found. Install: scoop install hey  (or: go install github.com/rakyll/hey@latest)"
}

$resultDir = Join-Path $PSScriptRoot "result"
New-Item -ItemType Directory -Force -Path $resultDir | Out-Null

Write-Host "=== hey: GET /api/listings (c=$Concurrency, $Duration) ===" -ForegroundColor Cyan
hey -c $Concurrency -z $Duration "$BaseUrl/api/listings?page_num=1&page_size=10" 2>&1 |
    Tee-Object -FilePath "$resultDir\read-listings.txt"

Write-Host "=== hey: GET /api/users (c=$Concurrency, $Duration) ===" -ForegroundColor Cyan
hey -c $Concurrency -z $Duration "$BaseUrl/api/users?page_num=1&page_size=10" 2>&1 |
    Tee-Object -FilePath "$resultDir\read-users.txt"

Write-Host "=== hey: POST /api/listings (c=$Concurrency, $Duration) ===" -ForegroundColor Cyan
hey -m POST -T "application/x-www-form-urlencoded" `
    -d "user_id=1&listing_type=rent&price=5000" `
    -c $Concurrency -z $Duration "$BaseUrl/api/listings" 2>&1 |
    Tee-Object -FilePath "$resultDir\create-listing.txt"

Write-Host "Done. Results in $resultDir" -ForegroundColor Green
