# PixelOS 16.2 · Razer Phone 2（aura）· 0923

[社群正式版](https://github.com/YuNaiAFK/Razer-Phone2_aura-Pixel-OS16-rom/releases/tag/v16.2-20261220-sd-icons) · `PixelOS_aura-16.2-20261220-0923`

## 選擇適合的補丁

- **從乾淨的上游原始碼開始**：依下方流程使用 [12 份完整補丁](patches/)。本版與 1801 使用相同的上游提交和 [Linux 4.9.337 核心](../1801/kernel/razer/sdm845/)，已核對核心檔案樹一致。
- **已套用 0607 全部補丁**：將 `delta` 設為 [from-0607](from-0607/) 的絕對路徑，在 Android 原始碼根目錄執行下列指令，再依第 3 步準備原廠檔案。原始碼補丁不能在 Recovery 刷入。

```bash
git -C frameworks/base apply "$delta/frameworks-base.patch"
```

兩種方式已分別在暫存索引套用並比對檔案樹，請擇一使用。

## 0923：保留 microSD 應用程式的桌面圖示

本次只修改 [LauncherAppsService.java](frameworks/base/services/core/java/com/android/server/pm/LauncherAppsService.java) 的 `isPackageEnabled`。在 aura 上，若 Pixel Launcher 查詢的應用程式已安裝在外部儲存空間、未封存，且已有磁碟區識別碼但尚無 APK 路徑，服務會先回報不可用。桌面因此保留圖示，等候系統發出應用程式可用通知。未加入固定延遲，也不直接寫入桌面資料庫。

實機重啟後，3 個卡上應用程式的桌面位置均與重啟前一致。公開包的 `services.jar` DEX 已與實測映像比對。

## 延續 0607：Dolby 模式記憶

- [裝置樹](device/razer/aura/) 的 [準備腳本](device/razer/aura/local-oem/prepare-dax.py) 為 DMS 建立專用的 Android 9 訊息程式庫，調整 ELF 的 SONAME 與 NEEDED，不取代系統共用程式庫。
- [框架補丁](patches/04-frameworks-base.patch) 在主使用者的原廠 Dolby 服務中，以低優先權監聽音效參數。回讀有效模式（0 至 3）後只更新 `dap_settings_default` 的 `dsProfile`。不需要 Magisk、跨應用程式讀寫或直接修改資料庫。

## 從上游基準套用補丁

快照已含修正。若使用下列流程，請勿再複製裝置樹或另行覆蓋核心。

1. 在 Linux 準備 Android 建置環境、repo 與 Git LFS。使用 [manifest.xml](manifest.xml) 同步至新的空目錄。以下從本目錄執行，將清單放入獨立的本機 Git 儲存庫。
2. [series.tsv](series.tsv) 依序列出專案路徑、基準提交與補丁檔名。腳本會先檢查全部專案的版本、工作區及補丁，再開始套用。

```bash
src="$PWD"
manifest=$(mktemp -d)
git init -q "$manifest"
cp manifest.xml "$manifest/default.xml"
git -C "$manifest" add default.xml
git -C "$manifest" commit -m '固定 0923 上游版本'
mkdir ~/aura-0923 && cd ~/aura-0923
repo init -u "file://$manifest" -b "$(git -C "$manifest" branch --show-current)" --git-lfs
repo sync -j4
bash "$src/apply.sh" "$PWD"
```

3. 依 [原廠檔案清單](oem-files.txt) 將有權使用的檔案放入 `device/razer/aura/local-oem/blobs/`，保留相對路徑。確認供應商專案的 Git LFS 檔案已下載，再執行：

```bash
python3 device/razer/aura/local-oem/prepare-dax.py
export SOONG_GO_MEMLIMIT=15GiB SOONG_LIMIT_JVM_JOBS=true
export NINJA_HIGHMEM_NUM_JOBS=2 GOMAXPROCS=6
source build/envsetup.sh
breakfast aura userdebug
m pixelos -j24
```

已從各專案基準提交逐一套用補丁，比對修正後的 Git 檔案樹。尚未從空目錄重新同步並完整編譯。此處不含原廠二進位檔或發行私鑰；自行建置的套件不能視為正式版的同簽章更新。
