# ab benchmark: GET /api/listings, GET /api/users, POST /api/listings
# 1000 requests at 100 concurrent per endpoint — output saved to ./result/
param(
    [string]$BaseUrl = "http://localhost:8888",
    [int]$Requests = 1000,
    [int]$Concurrency = 100
)

$ErrorActionPreference = "Continue"

if (-not (Get-Command ab -ErrorAction SilentlyContinue)) {
    Write-Error "ab not found. Install: choco install httpd  (provides ab.exe; add its bin folder to PATH)"
}

$resultDir = Join-Path $PSScriptRoot "result"
New-Item -ItemType Directory -Force -Path $resultDir | Out-Null
$bodyFile = Join-Path $PSScriptRoot "post-listing.txt"

Write-Host "=== ab: GET /api/listings (n=$Requests, c=$Concurrency) ===" -ForegroundColor Cyan
ab -n $Requests -c $Concurrency "$BaseUrl/api/listings?page_num=1&page_size=10" 2>&1 |
    Tee-Object -FilePath "$resultDir\read-listings.txt"

Write-Host "=== ab: GET /api/users (n=$Requests, c=$Concurrency) ===" -ForegroundColor Cyan
ab -n $Requests -c $Concurrency "$BaseUrl/api/users?page_num=1&page_size=10" 2>&1 |
    Tee-Object -FilePath "$resultDir\read-users.txt"

Write-Host "=== ab: POST /api/listings (n=$Requests, c=$Concurrency) ===" -ForegroundColor Cyan
ab -n $Requests -c $Concurrency -p $bodyFile -T "application/x-www-form-urlencoded" "$BaseUrl/api/listings" 2>&1 |
    Tee-Object -FilePath "$resultDir\create-listing.txt"

Write-Host "Done. Results in $resultDir" -ForegroundColor Green
