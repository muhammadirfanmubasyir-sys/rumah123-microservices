# ab benchmark: GET /api/listings, GET /api/users, POST /api/listings
param(
    [string]$BaseUrl = "http://localhost:8888",
    [int]$Requests = 500,
    [int]$ReadConcurrency = 10,
    [int]$WriteConcurrency = 5
)

$ErrorActionPreference = "Stop"

if (-not (Get-Command ab -ErrorAction SilentlyContinue)) {
    Write-Error "ab not found. Install: choco install httpd  (provides ab.exe; add its bin folder to PATH)"
}

$bodyFile = Join-Path $PSScriptRoot "post-listing.txt"

Write-Host "=== ab: GET /api/listings (n=$Requests, c=$ReadConcurrency) ===" -ForegroundColor Cyan
ab -n $Requests -c $ReadConcurrency "$BaseUrl/api/listings?page_num=1&page_size=10"

Write-Host "=== ab: GET /api/users (n=$Requests, c=$ReadConcurrency) ===" -ForegroundColor Cyan
ab -n $Requests -c $ReadConcurrency "$BaseUrl/api/users?page_num=1&page_size=10"

Write-Host "=== ab: POST /api/listings (n=$Requests, c=$WriteConcurrency) ===" -ForegroundColor Cyan
ab -n $Requests -c $WriteConcurrency -p $bodyFile -T "application/x-www-form-urlencoded" "$BaseUrl/api/listings"
