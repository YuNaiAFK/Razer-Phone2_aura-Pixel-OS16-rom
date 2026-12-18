# Razer Phone 2（aura）｜PixelOS 16.2 · 1801

對應 [2026-12-19 正式版](https://github.com/YuNaiAFK/Razer-Phone2_aura-Pixel-OS16-rom/releases/tag/v16.2-20261219-fpc-gapps)。1801 是打包時間；系統版本字串中的 1757 是建置時間（兩者皆為前一天的 UTC 時間）。

## 閱讀修正內容

- [裝置樹](device/razer/aura/)：完整的裝置設定與原始碼，含 Chroma 燈效設定、相機與 Dolby 整合。基準為 LineageOS 的 lineage-23.0。
- [Linux 4.9.337 核心](https://github.com/YuNaiAFK/Razer-Phone2_aura-Pixel-OS16-rom/tree/0e2a3aeacce590952cdaea29107cc386d923ed4a)（[下載 tar.gz](https://github.com/YuNaiAFK/Razer-Phone2_aura-Pixel-OS16-rom/archive/0e2a3aeacce590952cdaea29107cc386d923ed4a.tar.gz)）：以 LineageOS 的 lineage-22.2 為基準。可分別檢視 [待機後指紋喚醒](patches/09-fpc.patch)、[USB PD／PPS 協商](patches/10-pps.patch) 與 [記憶體及 SELinux 相容性](patches/08-kernel-razer-sdm845.patch)。
- [補丁目錄](patches/)：01 為裝置樹差異，02 限制 Soong 記憶體用量，03–05 處理音效、點陣圖與圖形緩衝區，06–07 調整舊核心相容性矩陣，08–10 為核心修正，11 加入 microSD 內部儲存選項，12 處理 BPF 相容性。此版未啟用 Android 16 的應用程式區域網路存取限制。

## 從上游基準套用補丁

快照已含修正。若使用下列流程，請勿再複製裝置樹或切換到已修正的核心分支。

1. 在 Linux 準備 Android 建置環境、repo 與 Git LFS。使用 [manifest.xml](manifest.xml) 同步至新的空目錄。以下從本目錄執行，將清單放入獨立的本機 Git 儲存庫。
2. [series.tsv](series.tsv) 依序列出專案路徑、基準提交與補丁檔名。腳本會先檢查全部專案的版本、工作區及補丁，再開始套用。

```bash
src="$PWD"
manifest=$(mktemp -d)
git init -q "$manifest"
cp manifest.xml "$manifest/default.xml"
git -C "$manifest" add default.xml
git -C "$manifest" commit -m '固定 1801 上游版本'
mkdir ~/aura-1801 && cd ~/aura-1801
repo init -u "file://$manifest" -b "$(git -C "$manifest" branch --show-current)" --git-lfs
repo sync -j4
bash "$src/apply.sh" "$PWD"
```

3. 依 [原廠檔案清單](oem-files.txt) 將有權使用的檔案放入 `device/razer/aura/local-oem/blobs/`，保留相對路徑。確認供應商專案的 Git LFS 檔案已下載，再執行：

```bash
export SOONG_GO_MEMLIMIT=15GiB SOONG_LIMIT_JVM_JOBS=true
export NINJA_HIGHMEM_NUM_JOBS=2 GOMAXPROCS=6
source build/envsetup.sh
breakfast aura userdebug
m pixelos -j24
```

已從各專案基準提交逐一套用補丁，比對修正後的 Git 檔案樹。尚未從空目錄重新同步並完整編譯。此處不含原廠二進位檔或發行私鑰；自行建置的套件不能視為正式版的同簽章更新。
