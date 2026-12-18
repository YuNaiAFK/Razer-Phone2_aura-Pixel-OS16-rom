# PixelOS 16.2 · Razer Phone 2

**1801 社群正式版 · Android 16 · 2026-12-19**
僅適用於第二代 Razer Phone（`aura`），不可用於第一代（`cheryl`）。已內建 Google 服務，無需另刷 GApps。公開版不含 Root、Magisk 模組或預先授權的 ADB 金鑰。

[下載 1801 正式版](https://github.com/YuNaiAFK/Razer-Phone2_aura-Pixel-OS16-rom/releases/tag/v16.2-20261219-fpc-gapps) · [已知限制與待驗證項目](#已知限制與待驗證項目) · [刷機教學](#刷機教學) · [原始碼](source/1801/)

> **刷機前請先備份。** 下方全新安裝流程會清除手機資料，並可能改寫兩個槽位。需要保留另一槽、現有 Root 或手機資料時，請勿照此流程操作。

## 1801 修正了什麼？

相較於 1028 版，這次主要修正待機後的指紋喚醒，並新增 Google 地圖。

- **指紋喚醒**：亮起螢幕時，若感測器仍有尚未處理的訊號，驅動會重新通知指紋服務，改善待機後第一次觸碰沒有反應的情況。測試機已記錄兩次辨識成功，尚未確認長時間待機後能否穩定解鎖。[查看核心修正](source/1801/patches/09-fpc.patch)
- **Google 應用程式**：新增 Google 地圖，保留 Play 商店、Google Play 服務、Google 服務架構、初始設定精靈、聯絡人與日曆。受系統分割區容量限制，[Gmail](https://play.google.com/store/apps/details?id=com.google.android.gm) 和 [Google 相簿](https://play.google.com/store/apps/details?id=com.google.android.apps.photos) 請從 Play 商店安裝。

### 沿用前版的修正

| 問題 | 修正內容與測試結果 |
| --- | --- |
| USB PD／PPS 升壓異常、充電中斷 | 依手機受電規格限制電流請求，避免將充電器提供的 5 A 直接交給驅動。保留溫控與電池保護。同一款充電器短測時，手機端輸入峰值由 4.43 W 提升至 18.90 W，並非持續功率。[查看補丁](source/1801/patches/10-pps.patch) |
| 開機卡在 Google 動畫 | 調整舊核心的 BPF 相容性，避免網路服務因缺少映射表而反覆崩潰。測試版已能進入桌面，觸控正常。 |
| Google 登入頁閃退或停在「正在核對資訊」 | 0830 測試版已能進入帳號輸入頁。1801 測試版已註冊聯絡人與日曆同步服務。 |
| Dolby 跨使用者權限錯誤、開關與引擎不同步 | 修正權限處理與音效狀態同步。0757 測試版切換開關後，介面與 AudioFlinger 回報一致；1801 測試版確認引擎已啟用。 |
| microSD 作為內部儲存時無法掛載 | 補上內部儲存設定選項，測試卡的 F2FS 私有磁碟區已能讀寫。 |

## 已知限制與待驗證項目

**已知限制**

- **安全性**：此版停用 AVB 驗證，請勿重新鎖定開機載入程式。因 Linux 4.9.337 核心的 BPF 相容性限制，未啟用 Android 16 的應用程式區域網路存取限制。這不代表 Wi-Fi 無法使用。
- **簽章與升級**：1801 沿用 1028 公開版的專案簽章，與測試版不同。同源測試版曾在 A 槽保留資料升級，但重新簽署的公開版尚未另行實機刷入，也未驗證從 1028 保留資料升級。

**仍待實測**

| 項目 | 尚未確認的部分 |
| --- | --- |
| 指紋與充電 | 長時間待機後第一次解鎖、持續快充穩定性、無線充電與關機充電。 |
| Google 帳戶 | 提交帳密、完成登入及實際同步資料的完整流程。 |
| 原廠相機 | 已整合 Razer Camera 2.8.613，系統能列出前後鏡頭；拍照、錄影及切換鏡頭仍待測試。 |
| 音效、燈效與儲存 | Dolby 各模式的聽感、Chroma 各模式的實際燈效，以及將應用程式完整移至 microSD 的流程。 |

## 刷機教學

以下為 **全新安裝**。從原廠系統、其他 ROM 或測試簽章版轉入時，請先將資料備份到電腦。若 microSD 已設為內部儲存，請先匯出卡內資料；格式化手機後可能無法再解密。A/B 兩槽共用使用者資料，切換槽位不能代替備份。

### 1. 下載並核對檔案

確認開機載入程式已解鎖，電腦已安裝 [Android Platform-Tools](https://developer.android.com/tools/releases/platform-tools)。從 [1801 發行頁的 Assets](https://github.com/YuNaiAFK/Razer-Phone2_aura-Pixel-OS16-rom/releases/tag/v16.2-20261219-fpc-gapps) 下載以下三個檔案，放在同一個資料夾：

- `PixelOS_aura-16.2-20261219-fpc-gapps-community.zip`：完整 ROM，保持壓縮狀態。**不要下載 GitHub 自動產生的 Source code 壓縮檔來刷機。**
- `boot.img`：含本版 Recovery 的開機映像檔。
- `SHA256SUMS`：檔案校驗清單。

在該資料夾開啟 PowerShell，執行以下指令。逐一比對兩個檔案的 SHA-256；若不一致，請停止並重新下載。

```powershell
Get-Content .\SHA256SUMS
Get-FileHash .\boot.img, .\PixelOS_aura-16.2-20261219-fpc-gapps-community.zip -Algorithm SHA256 | Format-List
```

### 2. 進入 Recovery

若已裝有相容的 Recovery，可直接進入第 3 步。否則，關機後按住 **音量下鍵＋電源鍵** 進入 Bootloader Fastboot，接上電腦。以下指令假設 `adb` 和 `fastboot` 已加入 PATH；若在工具資料夾執行，可改用 `.\adb.exe` 和 `.\fastboot.exe`。

```sh
fastboot devices
fastboot getvar product
fastboot getvar current-slot
```

確認只有一台裝置、產品代號為 `aura`，並記下目前槽位。若無法辨識、型號不符或仍處於鎖定狀態，請停止。下一步會覆寫目前槽位的開機映像檔，包含既有的 Magisk 修改。

```sh
fastboot flash boot boot.img
```

確認寫入成功後，在開機載入程式選取 **Recovery mode**，不要先啟動系統。也可在關機後按住 **音量上鍵＋電源鍵** 進入 Recovery。[機型按鍵與 Recovery 安裝參考](https://lineageos.github.io/lineage_wiki/devices/aura/install/)

### 3. 清除資料並安裝 ROM

> 這是含韌體分割區的完整 A/B OTA，通常會寫入另一槽。從 A 槽啟動 Recovery **不代表會刷入 A 槽**。若需要保留 B 槽，請勿執行此流程。

1. 再次確認備份可用。在 Recovery 選擇 **Factory reset → Format data / factory reset**，確認清除內部儲存空間。
2. 回到主選單，選擇 **Apply update → Apply from ADB**。
3. 在電腦執行 `adb devices`，確認唯一的裝置狀態為 `sideload`，再執行：

   ```sh
   adb sideload PixelOS_aura-16.2-20261219-fpc-gapps-community.zip
   ```

4. 以手機 Recovery 顯示的安裝結果為準。若簽章驗證失敗或出現安裝錯誤，請停止，核對機型、Recovery 版本及 ZIP 校驗值，不要略過驗證。
5. 安裝成功後選擇 **Reboot system now**。不需要再刷 GApps，也不需要手動切換槽位。

### 4. 確認版本

1801 是打包版本號，系統顯示 **1757** 屬正常現象。開啟 USB 偵錯並授權電腦後，可執行 `adb shell getprop ro.custom.version`，預期結果為 `PixelOS_aura-16.2-20261218-1757`。

## 常用功能在哪裡？

- **背蓋燈**：開啟「設定 → 雷蛇 Logo 燈」。提供純色、光譜、雙向波浪與呼吸模式。可輸入 `#RRGGBB` 色碼或調整 RGB 滑桿，亮度範圍為 0–255。開啟鎖定螢幕時關燈的選項可節省電力。
- **音效**：從應用程式清單開啟 **Dolby Atmos**，可選動態、電影、音樂或自訂模式。
- **microSD**：在「設定 → 儲存空間」選取記憶卡。**改成內部儲存空間會格式化整張卡**，請先備份。若原本已設為內部儲存卻無法掛載，請先保留手機資料與卡片原狀，不要重新格式化。

## 1801 原始碼

[裝置樹](source/1801/device/razer/aura/) · [完整核心](source/1801/kernel/razer/sdm845/) · [修正補丁](source/1801/patches/) · [建置說明](source/1801/)

## 回報問題

請在 [Issues](https://github.com/YuNaiAFK/Razer-Phone2_aura-Pixel-OS16-rom/issues) 附上組建編號、安裝方式、重現步驟、預期結果及實際現象。音效問題請註明輸出裝置與所選模式；充電問題請註明充電器、線材及開機狀態。

如需擷取近期錯誤，可在已授權的電腦上執行：

```sh
adb logcat -b crash -d > crash.txt
```

分享前請移除序號、帳號、網路資訊及其他個人資料，只貼出與問題相關的片段。

---

本專案由社群維護，並非 Razer、PixelOS 或 Dolby 的官方發行版本。感謝 PixelOS、AOSP、LineageOS 及 PixelExperience 社群的工作。
