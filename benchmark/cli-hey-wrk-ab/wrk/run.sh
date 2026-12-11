#!/usr/bin/env bash
# wrk benchmark: GET /api/listings, GET /api/users, POST /api/listings
# 100 connections, 60s per endpoint — output saved to ./result/
# Run from WSL:  wsl -e bash /mnt/d/PROJECTS/rumah123-microservices/benchmark/cli-hey-wrk-ab/wrk/run.sh
set -uo pipefail

BASE_URL="${BASE_URL:-http://localhost:8888}"
DURATION="${DURATION:-60s}"
THREADS="${THREADS:-4}"
CONNECTIONS="${CONNECTIONS:-100}"
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
RESULT_DIR="$SCRIPT_DIR/result"
mkdir -p "$RESULT_DIR"

command -v wrk >/dev/null || { echo "wrk not found. Install: apt install wrk (WSL) | brew install wrk"; exit 1; }

echo "=== wrk: GET /api/listings (t=$THREADS, c=$CONNECTIONS, $DURATION) ==="
wrk -t"$THREADS" -c"$CONNECTIONS" -d"$DURATION" --latency --timeout 10s \
    "$BASE_URL/api/listings?page_num=1&page_size=10" 2>&1 | tee "$RESULT_DIR/read-listings.txt"

echo "=== wrk: GET /api/users (t=$THREADS, c=$CONNECTIONS, $DURATION) ==="
wrk -t"$THREADS" -c"$CONNECTIONS" -d"$DURATION" --latency --timeout 10s \
    "$BASE_URL/api/users?page_num=1&page_size=10" 2>&1 | tee "$RESULT_DIR/read-users.txt"

echo "=== wrk: POST /api/listings (t=$THREADS, c=$CONNECTIONS, $DURATION) ==="
wrk -t"$THREADS" -c"$CONNECTIONS" -d"$DURATION" --latency --timeout 10s \
    -s "$SCRIPT_DIR/post.lua" "$BASE_URL/api/listings" 2>&1 | tee "$RESULT_DIR/create-listing.txt"

echo "Done. Results in $RESULT_DIR"
