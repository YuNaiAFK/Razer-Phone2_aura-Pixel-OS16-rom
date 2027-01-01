#!/usr/bin/env bash
set -euo pipefail
here=$(cd "$(dirname "$0")" && pwd)
root=$(realpath "${1:?請指定 Android 原始碼根目錄}")
while IFS=$'\t' read -r path rev patch; do
  dir="$root/$path"
  if [[ $(git -C "$dir" rev-parse HEAD) != "$rev" || -n $(git -C "$dir" status --porcelain) ]]; then
    echo "$path：版本不符或工作區有變更，未套用任何補丁。" >&2
    exit 1
  fi
  git -C "$dir" apply --check "$here/patches/$patch"
done < "$here/series.tsv"
while IFS=$'\t' read -r path rev patch; do
  echo "正在套用 $patch → $path"
  git -C "$root/$path" apply "$here/patches/$patch"
done < "$here/series.tsv"
