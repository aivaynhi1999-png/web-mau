#!/usr/bin/env bash
# Tạo repo public aivaynhi1999-png/web-mau, đẩy nhánh main và bật GitHub Pages (nguồn: main, thư mục /).
# Chỉ chạy khi Li đã duyệt đăng công khai. Dùng gh đã đăng nhập sẵn; không đọc/in token.
set -euo pipefail
OWNER="aivaynhi1999-png"; REPO="web-mau"; SLUG="$OWNER/$REPO"
cd "$(dirname "$0")"
gh auth status >/dev/null 2>&1 || { echo "gh chưa đăng nhập -> dừng (không dùng đường khác)"; exit 2; }
git rev-parse --verify main >/dev/null 2>&1 || { echo "chưa có nhánh main"; exit 3; }
if gh repo view "$SLUG" >/dev/null 2>&1; then
  echo "Repo $SLUG đã tồn tại -> chỉ push"
  git remote get-url origin >/dev/null 2>&1 || git remote add origin "https://github.com/$SLUG.git"
  git push -u origin main
else
  gh repo create "$SLUG" --public --description "Website mẫu một trang (quán cà phê, spa, homestay) – nội dung minh họa" --source=. --remote=origin --push
fi
# bật Pages từ main (/). Nếu đã bật thì bỏ qua lỗi 409.
gh api -X POST "repos/$SLUG/pages" -f "source[branch]=main" -f "source[path]=/" >/dev/null 2>&1 || echo "(Pages có thể đã được bật)"
URL="https://$OWNER.github.io/$REPO"
echo "Chờ Pages build xong..."
for i in $(seq 1 40); do
  st=$(gh api "repos/$SLUG/pages/builds/latest" --jq .status 2>/dev/null || echo "none")
  code=$(curl -s -o /dev/null -w '%{http_code}' "$URL/" || true)
  echo "  [$i] build=$st http=$code"
  [ "$st" = "built" ] && [ "$code" = "200" ] && break
  sleep 10
done
for p in "" cafe/ spa/ homestay/; do printf '%s %s/%s\n' "$(curl -s -o /dev/null -w '%{http_code}' "$URL/$p")" "$URL" "$p"; done
