# AQUOS R9 – iOS Home Indicator 模擬器（橫向專用極輕量版）

專為 **SHARP AQUOS R9**（支援 Android 14 / 15 / 16）設計的純視覺 iOS 底部 Home Indicator 模擬器，採用零第三方依賴與獨立常駐行程架構，實現極低 RAM 消耗。

## 核心特性

1. **僅於橫向螢幕顯示**
   - 手機直向使用時完全隱藏並卸載懸浮 View（直向佔用 0 繪圖緩衝記憶體）。
   - 手機旋轉至橫向（包含遊戲、影片與全螢幕 App 強制橫向）時，透過 `DisplayManager.DisplayListener` 與 `WindowContext` 即時偵測並自動顯示橫條。
   - 轉回直向立即自動隱藏，絕不改變其他 App 原本的螢幕方向（`SCREEN_ORIENTATION_UNSPECIFIED`）。
2. **高擬真 iPhone 比例與 AQUOS R9 自動適配**
   - 動態讀取 `WindowManager.maximumWindowMetrics` 解析度與 `displayMetrics.density` 密度，不寫死座標，無須手動調整參數。
   - 依真實 iPhone 橫向 Home Indicator 比例（橫向寬度 `24.53%`、粗細 `5.0 dp`、全圓角膠囊半徑 `height / 2`、底部邊距 `8.0 dp`）自動計算。
   - 背景完全透明，無底板、無陰影、無多餘圖示，並依系統深淺色主題與桌布明暗自動切換黑／白色。
3. **100% 觸控穿透**
   - 視窗尺寸僅貼合橫條本體，結合 `FLAG_NOT_TOUCHABLE | FLAG_NOT_FOCUSABLE | FLAG_LAYOUT_IN_SCREEN | FLAG_LAYOUT_NO_LIMITS`、`fitInsetsTypes = 0` 與 Android 14–16 `InputManager.maximumObscuringOpacityForTouch` 安全透明度規範。
   - 絕不攔截點擊、返回手勢、Home 手勢或最近使用程式手勢。
4. **極簡介面與極低 RAM 消耗**
   - 主畫面僅保留「啟動」按鈕、「關閉」按鈕與「目前狀態：已啟動／未啟動」。
   - 零 AndroidX / Material / Coroutines 第三方函式庫依賴；懸浮服務隔離於獨立行程 `:overlay`，關閉主介面後系統可完整回收 UI 記憶體。

## 開啟方式

1. 解壓縮 `AQUOS_R9_iOS_HomeIndicator.zip`。
2. 在 **Android Studio** 選擇 **Open** 開啟 `AQUOS_R9_iOS_HomeIndicator` 資料夾。
3. 等待 Gradle 同步完成後即可編譯並安裝至 SHARP AQUOS R9。
