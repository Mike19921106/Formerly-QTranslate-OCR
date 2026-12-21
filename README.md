# OCR.Space Plugin for QTranslate

這是一個為 **QTranslate** 開發的 OCR 外掛程式，整合了 [OCR.Space](https://ocr.space/) 的光學字元辨識引擎，讓使用者可以直接在 QTranslate 中截取螢幕圖片並辨識多國語言文字。

> **隱私與安全說明**：本外掛原始碼與打包檔**不包含任何寫死的 API Key**。所有金鑰皆由使用者自行於 QTranslate 介面設定，並儲存在本機的 DataStore 設定檔中。

---

## ✨ 功能特色

- 支援 OCR.Space 多種辨識引擎（Engine 1 / 2 / 3 / 5）。
- 自動對應 QTranslate 來源語言（支援繁體中文、簡體中文、英文、日文、韓文、法文、德文、西班牙文、俄文等）。
- 內建 DataStore 同步重試與 `.preferences_pb` 路徑反推備援機制，降低開機瞬間讀取不到設定的機率。
- 程式碼完全乾淨，適合公開分享與自行編譯。

---

## 📋 事前準備：取得 OCR.Space API Key

1. 前往 [OCR.Space Free OCR API 註冊頁面](https://ocr.space/ocrapi)。
2. 填寫 Email 申請免費（或付費）的 API Key。
3. 前往信箱收信，複製你的 **API Key** 備用。

---

## 🚀 安裝與設定說明

### 1. 安裝外掛
1. **完全結束 QTranslate**（請務必從右下角系統匣退出，並確認工作管理員中沒有殘留的 QTranslate 背景程序）。
2. 將編譯好的 `OCR-Space-Plugin-<版本>.jar` 複製到 QTranslate 的外掛資料夾中。
3. 重新啟動 QTranslate。

### 2. 設定 API Key 與辨識引擎
1. 開啟 QTranslate **設定**，切換到**外掛程式（Plugins）**分頁。
2. 找到 **OCR.Space**，確認狀態為**已啟用**，並點擊它的**設定**圖示。
3. 在 **Authentication** 區塊中填寫：
   - **OCR.Space API Key**（必填）：貼上你在 OCR.Space 取得的金鑰。
   - **OCR 引擎 (Engine)**：
     - `1`：適合一般英文與多數西方語言，速度較快。
     - `2`（預設）：適合亞洲語言（繁/簡中文、日文、韓文）與特殊字體，辨識率較佳。
     - `3` / `5`：其他進階引擎選項。
4. 點擊**儲存**，即可開始使用 OCR.Space 進行截圖辨識。

---

## 🔄 更新外掛的正確步驟

為了避免舊程序鎖住設定檔或殘留快取，更新外掛或更新 QTranslate 主程式時，請依循以下步驟：

1. 從右下角系統匣**完全退出 QTranslate**。
2. 打開「工作管理員」，確認沒有殘留的 QTranslate 背景程序。
3. 將新版的 `.jar` 檔案覆蓋至外掛資料夾（若有舊版不同檔名的 `.jar`，請一併刪除避免版本衝突）。
4. 重新啟動 QTranslate，並確認外掛列表上顯示的版本號正確。

---

## 🛠️ 常見問題排解 (FAQ)

### Q1：更新或開機後提示「請至外掛設定頁面輸入 OCR.Space API Key」，但設定頁裡明明有 Key？
- **原因**：通常是 QTranslate 背景程序殘留鎖住檔案，或開機瞬間 DataStore 尚未完成載入。
- **解決方式**：
  1. 從系統匣**完全結束 QTranslate**，確認工作管理員無殘留程序後重新啟動。
  2. 若開機自啟時偶發出現此問題，可改用 Windows 工作排程器設定延遲 `5～10` 秒再啟動 QTranslate。
  3. 若仍異常，請在設定頁隨意切換一次 Engine 再切回並按下「儲存」，確保設定已重新寫入 `plugin_com.qtranslate.plugin.ocrspace.preferences_pb`。

### Q2：點擊設定後顯示「此外掛程式沒有可設定的選項」？
- 請確認安裝的外掛版本是否正確，並檢查外掛資料夾內是否同時存在多個舊版 `OCR-Space-Plugin-*.jar`。
- 移除舊檔後，完全退出並重新啟動 QTranslate。

### Q3：為何這個外掛檔案比其他翻譯外掛大（約 3 MB）？
- 這是正常現象。OCR 外掛需要處理圖片上傳與 JSON 解析，打包時包含了 `OkHttp`、`Gson` 與 Kotlin 標準庫等必要依賴（Fat JAR），因此體積會大於單純呼叫輕量文字 API 的翻譯外掛。

---

## 💻 開發者自行編譯

如果你是從原始碼自行建置：

1. 確認已安裝 **JDK** 與 **Gradle 8.7**（或相容版本）。
2. 將 QTranslate 主程式提供的 API 檔案放到 `libs/QTranslate.jar`。
3. 確認 `src/main/resources/plugin.json` 與 `icon.png` 皆已就緒。
4. 在專案根目錄執行打包指令：
   ```powershell
   gradle clean shadowJar
   ```
5. 產生的 `.jar` 檔案位於 `build/libs/` 目錄下。
