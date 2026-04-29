# App 說明
串接台灣證券交易所（TWSE）公開 API
- `/exchangeReport/BWIBBU_ALL` 
- `/exchangeReport/STOCK_DAY_AVG_ALL` 
- `/exchangeReport/STOCK_DAY_ALL`

已實現功能
- 顯示取得的股票的開盤、最高、最低、收盤價及成交量
- 點擊個股後彈出 AlertDialog，顯示殖利率、本益比、股價淨值比，並附帶數值動畫
- 透過 BottomSheet Filter 選擇股票代號升冪、降冪排序
- 支援直向及橫向旋轉，且旋轉後不需要重新取得資料

---

## Tech Stack
| 類別 | 技術 |
|------|------|
| 語言 | Kotlin |
| UI | Jetpack Compose、Material 3 |
| 非同步 | Kotlin Coroutines、StateFlow、Flow |
| 網路 | Retrofit2、OkHttp、Gson |
| 依賴注入 | Hilt |

---

## Architecture

本專案採用 **MVVM + Repository Pattern**，分層責任明確：

```
┌─────────────────────────────────────┐
│           UI Layer                  │
│  InfoPage / ValuationAlertDialog    │  ← Jetpack Compose
│  (collectAsState、UiState 處理)      │
└──────────────┬──────────────────────┘
               │ StateFlow
┌──────────────▼──────────────────────┐
│          ViewModel Layer            │
│  InfoViewModel                      │  ← @HiltViewModel
│  (combine、map、catch、flowOn)       │
└──────────────┬──────────────────────┘
               │ Flow<T>
┌──────────────▼──────────────────────┐
│         Repository Layer            │
│  TwseRepository / TwseRepositoryImpl│  ← Interface + Impl
│  (combine 多 API、資料合併)           │
└──────────────┬──────────────────────┘
               │ suspend fun
┌──────────────▼──────────────────────┐
│           API Layer                 │
│  TwseService (Retrofit)             │
│  BWIBBU_ALL / STOCK_DAY_ALL /       │
│  STOCK_DAY_AVG_ALL                  │
└─────────────────────────────────────┘
```

---

## Project Structure

```
com.jed.twse
├── data/
│   ├── api/
│   │   ├── TwseService.kt          # Retrofit API 定義
│   │   └── model/                  # API Response Data Class
│   └── repository/
│       ├── TwseRepository.kt       # Repository Interface
│       └── TwseRepositoryImpl.kt   # 實作，合併多支 API 資料
├── di/
│   ├── NetworkModule.kt            # Retrofit、OkHttp Hilt 模組
│   └── RepositoryModule.kt         # Repository 綁定
├── ui/
│   ├── alert/
│   │   ├── ValuationAlertDialog.kt # 估值 AlertDialog + 動畫
│   │   └── ValuationViewModel.kt   # 估值資料的 ViewModel
│   ├── common/
│   │   ├── UiState.kt              # Loading / Success / Error 封裝
│   │   ├── FilterContentView.kt    # BottomSheet 排序控制元件
│   │   └── StockCard.kt            # 股票列表卡片元件
│   ├── page/
│   │   ├── InfoPage.kt             # 主要股票列表頁面
│   │   └── InfoViewModel.kt        # 列表資料與排序狀態管理
│   └── theme/                      # Material 3 主題設定
├── util/                           # StringEx、格式化工具
├── MainActivity.kt
└── TWSEApplication.kt
```
