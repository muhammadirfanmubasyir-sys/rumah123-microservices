# hey benchmark: GET /api/listings, GET /api/users, POST /api/listings
param(
    [string]$BaseUrl = "http://localhost:8888",
    [int]$ReadConcurrency = 10,
    [int]$WriteConcurrency = 5,
    [string]$Duration = "60s"
)

$ErrorActionPreference = "Stop"

if (-not (Get-Command hey -ErrorAction SilentlyContinue)) {
    Write-Error "hey not found. Install: scoop install hey  (or: go install github.com/rakyll/hey@latest)"
}

Write-Host "=== hey: GET /api/listings (c=$ReadConcurrency, $Duration) ===" -ForegroundColor Cyan
hey -c $ReadConcurrency -z $Duration "$BaseUrl/api/listings?page_num=1&page_size=10"

Write-Host "=== hey: GET /api/users (c=$ReadConcurrency, $Duration) ===" -ForegroundColor Cyan
hey -c $ReadConcurrency -z $Duration "$BaseUrl/api/users?page_num=1&page_size=10"

Write-Host "=== hey: POST /api/listings (c=$WriteConcurrency, $Duration) ===" -ForegroundColor Cyan
hey -m POST -T "application/x-www-form-urlencoded" `
    -d "user_id=1&listing_type=rent&price=5000" `
    -c $WriteConcurrency -z $Duration "$BaseUrl/api/listings"
