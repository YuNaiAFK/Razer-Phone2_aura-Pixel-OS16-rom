# PixelOS 16.2 · Razer Phone 2（aura）· 0419

[社群正式版](https://github.com/YuNaiAFK/Razer-Phone2_aura-Pixel-OS16-rom/releases/tag/v16.2-20261219-chroma-fullscreen) · `PixelOS_aura-16.2-20261219-0419`

## 選擇適合的補丁

- **從乾淨的上游原始碼開始**：依下方流程使用 [12 份完整補丁](patches/)。本版與 1801 使用相同的上游提交和 [Linux 4.9.337 核心](../1801/kernel/razer/sdm845/)，已核對核心檔案樹一致。
- **已套用 1801 全部補丁**：只需在 Android 原始碼根目錄執行下方三行。先將 `delta` 設為本目錄下 [from-1801](from-1801/) 的絕對路徑。這是原始碼差異，不能在 Recovery 刷入。

```bash
git -C device/razer/aura apply "$delta/01-AuraParts.patch"
git -C frameworks/base apply "$delta/02-SystemUI.patch"
git -C packages/apps/Settings apply "$delta/03-Settings.patch"
```

兩種方式已分別在暫存索引套用，結果與建置原始碼一致。請勿重複套用。

## 這版改了哪些檔案？

| 專案 | 作用 |
| --- | --- |
| [AuraParts](device/razer/aura/parts/src/org/lineageos/settings/LogoActivity.java) | 在[裝置樹](device/razer/aura/)加入鎖定狀態監聽權限，解鎖後依目前狀態恢復燈效。 |
| [SystemUI](frameworks/base/packages/SystemUI/src/com/android/systemui/navigationbar/gestural/NavigationHandle.java) | 監聽每位使用者的 `aura_hide_gesture_handle` 設定，控制系統繪製的手勢列。 |
| [設定](packages/apps/Settings/src/com/android/settings/gestures/GestureNavigationSettingsFragment.java) | [開關](packages/apps/Settings/res/xml/gesture_navigation_settings.xml)預設關閉。開啟時以資源覆寫調整 Pixel Launcher 的手勢列高度和顏色，重新啟動桌面以套用尺寸；關閉時停用覆寫。 |

裝置樹為完整快照；Settings 和 SystemUI 僅列出本次變更的原始檔，其餘請使用清單與完整補丁。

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
git -C "$manifest" commit -m '固定 0419 上游版本'
mkdir ~/aura-0419 && cd ~/aura-0419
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
