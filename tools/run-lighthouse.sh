#!/usr/bin/env bash
# usage: tools/run-lighthouse.sh <baseUrl> <tag>   ví dụ: tools/run-lighthouse.sh http://127.0.0.1:8099 local
# Lighthouse bản điện thoại (--form-factor=mobile, throttling mặc định) cho 3 site + trang tổng hợp. Lưu JSON+HTML.
set -euo pipefail
BASE="${1:?base url}"; TAG="${2:?tag}"; BASE="${BASE%/}"
cd "$(dirname "$0")/.."
export CHROME_PATH="${CHROME_PATH:-/usr/bin/google-chrome}"
run() { # url outdir
  mkdir -p "$2"
  npx -y lighthouse@13 "$1" --form-factor=mobile --only-categories=performance,accessibility,best-practices,seo \
    --chrome-flags="--headless=new --no-sandbox --disable-gpu" --output=json --output=html --output-path="$2/mobile-$TAG" --quiet >/dev/null 2>&1
}
for s in cafe spa homestay; do run "$BASE/$s/" "$s/lighthouse"; done
run "$BASE/" "lighthouse-hub"
node tools/lh-summary.mjs cafe/lighthouse/mobile-$TAG.report.json spa/lighthouse/mobile-$TAG.report.json homestay/lighthouse/mobile-$TAG.report.json lighthouse-hub/mobile-$TAG.report.json
