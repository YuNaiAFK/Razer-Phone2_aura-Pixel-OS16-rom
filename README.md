# PixelOS 16.2 · Razer Phone 2

適用於 **Razer Phone 2（`aura`）** 的非官方 Android 16 移植版。目標是在 PixelOS 上保留雷蛇原廠相機、Chroma 背蓋燈效與 Dolby Atmos，並支援將 microSD 卡用作內部儲存空間。

> **[下載正式版與查看安裝說明](https://github.com/YuNaiAFK/Razer-Phone2_aura-Pixel-OS16-rom/releases/latest)** · 僅適用於第二代 Razer Phone（`aura`），請勿用於第一代（`cheryl`）。

**1801 原始碼** · [裝置樹與建置說明](source/1801/) · [完整核心](https://github.com/YuNaiAFK/Razer-Phone2_aura-Pixel-OS16-rom/tree/kernel-1801) · [修正補丁](source/1801/patches/)

公開版使用獨立的專案金鑰簽署。**請勿從測試版或其他 ROM 直接保留資料升級**，請先將資料備份到手機以外的裝置。實機紀錄來自同一套原始碼的測試版，重新簽署的公開版尚未另行實機驗證。

## 如何辨認 1801 版

「1801」是打包時使用的版本號。此版的系統屬性 `ro.custom.version` 為 `PixelOS_aura-16.2-20261218-1757`，因此手機顯示「1757」是正常的。

同源測試簽章版已在 A 槽保留資料升級並進入桌面。確認 microSD 內部儲存已掛載、Dolby 音效引擎已啟用，Google 聯絡人與日曆同步服務均已註冊。這次測試未驗證跨簽章升級。

## Google 服務已內建

2026-12-19 指紋修正版包含 Google Play 商店、Google Play 服務、Google 服務架構、初始設定精靈、聯絡人、日曆及 Google 地圖。**不需另外刷入 GApps。** 受系統分割區容量限制，[Gmail](https://play.google.com/store/apps/details?id=com.google.android.gm) 和 [Google 相簿](https://play.google.com/store/apps/details?id=com.google.android.apps.photos) 請從 Play 商店安裝。

## 實機測試進度

| 功能 | 目前結果 |
| --- | --- |
| 開機與觸控 | 已進入桌面，觸控正常。 |
| 指紋辨識 | 修正亮屏時可能遺漏的感測器通知。測試機已記錄兩次辨識成功，長時間待機後的首次解鎖仍待驗證。 |
| Google 帳戶 | 0830 測試版已修正開啟登入頁時的閃退及卡在核對資訊的問題。已顯示電子郵件或電話號碼輸入欄位，未測試提交帳密。 |
| Chroma 背蓋燈 | 已確認「設定」首頁可開啟控制頁，提供純色、光譜、雙向波浪與呼吸模式。各模式的實際燈效仍待逐項確認。 |
| Dolby Atmos | 0757 測試版已載入 DAP FULL。關閉再開啟時，介面顯示與 AudioFlinger 回報的音效狀態一致。重新開啟應用程式後仍為啟用。實際音效差異待試聽。 |
| microSD 內部儲存 | 測試卡的 F2FS 私有磁碟區已成功以讀寫模式掛載。尚未驗證完整的應用程式搬移流程。 |
| 雷蛇原廠相機 | 已整合 Razer Camera 2.8.613，系統可列出前、後鏡頭。拍照、錄影與鏡頭切換仍待實測。 |
| USB PD／PPS 快充 | 使用同一款充電器，修正後手機端量得的輸入功率峰值由 4.43 W 提升至 18.90 W。這是單機短測，無線與關機充電仍待驗證。 |

### 在哪裡調整？

- **背蓋燈**：開啟「設定 → 雷蛇 Logo 燈」。可輸入 `#RRGGBB` 色碼或調整 RGB 滑桿，亮度範圍為 0–255。開啟鎖定螢幕時關燈的選項可節省電力。
- **音效**：從應用程式清單開啟 **Dolby Atmos**，可選動態、電影、音樂或自訂模式。
- **microSD**：在「設定 → 儲存空間」選取記憶卡。**改成內部儲存空間會格式化整張卡**，請先備份。若原本已設為內部儲存卻無法掛載，請先保留手機資料與卡片原狀，不要重新格式化。

## 刷機前請先閱讀

本機採用 A/B 分割區。**從 A 槽啟動 Recovery，不代表更新包會寫入 A 槽。** 標準 A/B OTA 通常會更新另一個槽位；若要保留該槽，請勿直接執行 Sideload。

以下指令只查詢目前狀態，不會刷寫分割區：

| 所在模式 | 指令 | 如何判讀 |
| --- | --- | --- |
| Android 或已啟用 ADB 的 Recovery | `adb shell getprop ro.boot.slot_suffix` | `_a` 或 `_b` 表示目前啟動的槽位。 |
| fastboot 或 fastbootd | `fastboot getvar current-slot` | 確認目前槽位為 `a` 或 `b`。 |
| fastbootd | `fastboot getvar is-userspace` | 回傳 `yes` 才是使用者空間的 fastbootd。 |

兩個槽位共用使用者資料。保留另一槽不能取代備份，也不保證舊版系統能解讀新版的加密資料。請勿混用不同組建的分割區映像檔。此版本停用 AVB 驗證，請勿重新鎖定開機載入程式。

## 相容性說明

**1028 版及後續版本均包含 PPS 修正。** 0830 版會把充電器提供的 5 A 直接交給充電驅動，超出其設定範圍。修正版改依手機的受電規格限制固定電壓與 PPS 請求，保留溫控及電池保護。充電功率會隨電量、溫度及線材而變化。

此移植版沿用 Linux 4.9.337 核心。為避免網路統計服務在開機時因缺少 BPF 映射表而反覆崩潰，目前未啟用 Android 16 的應用程式區域網路存取限制。這項限制與 Wi-Fi 是否能連線是兩件不同的事。

## 回報問題

請在 [Issues](https://github.com/YuNaiAFK/Razer-Phone2_aura-Pixel-OS16-rom/issues) 附上組建編號、安裝方式、重現步驟、預期結果及實際現象。音效問題請註明輸出裝置與所選模式；充電問題請註明充電器、線材及開機狀態。

如需擷取近期錯誤，可在已授權的電腦上執行：

```sh
adb logcat -b crash -d > crash.txt
```

分享前請移除序號、帳號、網路資訊及其他個人資料，只貼出與問題相關的片段。

---

本專案由社群維護，並非 Razer、PixelOS 或 Dolby 的官方發行版本。感謝 PixelOS、AOSP、LineageOS 及 PixelExperience 社群的工作。
