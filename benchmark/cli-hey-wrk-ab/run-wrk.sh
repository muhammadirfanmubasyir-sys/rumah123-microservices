#!/usr/bin/env bash
# wrk benchmark: GET /api/listings, GET /api/users, POST /api/listings
set -euo pipefail

BASE_URL="${BASE_URL:-http://localhost:8888}"
DURATION="${DURATION:-60s}"
THREADS="${THREADS:-4}"
READ_CONNECTIONS="${READ_CONNECTIONS:-10}"
WRITE_CONNECTIONS="${WRITE_CONNECTIONS:-5}"
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

command -v wrk >/dev/null || { echo "wrk not found. Install: brew install wrk  |  scoop install wrk  |  use WSL"; exit 1; }

echo "=== wrk: GET /api/listings (t=$THREADS, c=$READ_CONNECTIONS, $DURATION) ==="
wrk -t"$THREADS" -c"$READ_CONNECTIONS" -d"$DURATION" \
    "$BASE_URL/api/listings?page_num=1&page_size=10"

echo "=== wrk: GET /api/users (t=$THREADS, c=$READ_CONNECTIONS, $DURATION) ==="
wrk -t"$THREADS" -c"$READ_CONNECTIONS" -d"$DURATION" \
    "$BASE_URL/api/users?page_num=1&page_size=10"

echo "=== wrk: POST /api/listings (t=$THREADS, c=$WRITE_CONNECTIONS, $DURATION) ==="
wrk -t"$THREADS" -c"$WRITE_CONNECTIONS" -d"$DURATION" \
    -s "$SCRIPT_DIR/post.lua" "$BASE_URL/api/listings"
