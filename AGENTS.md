# AGENTS.md — 待辦事項（APK-Todo，57 號專案）

> 給接手的 AI（Claude、Antigravity、Codex、DeepSeek Harness、B 電腦）。不看對話紀錄也要能接手。

## 專案目的
Microsoft To Do 的替代品。Supabase 是**唯一資料來源**，入口有四個：本 Android APP（含可切換清單的桌面小工具）、
電腦網頁（另一個 repo `hoonsor/todo-web`，D:\dev\todo-web）、語音總控（`hoonsor/APK-VoiceHub` 透過本 APP 的 Agent API 新增／查詢／打勾）。
Obsidian 之後只會顯示由 N100 產生的唯讀快照（第三階段，未做）。

## 先讀這些（唯一來源）
| 文件 | 內容 |
|---|---|
| `docs/FEATURES.md` | 功能清單與倬的確認紀錄 |
| `docs/DATA_MODEL.md` | 資料表、同步、排序鍵、到期分段、重複待辦規則。**網頁版也照這份，兩端規則必須一致** |
| `docs/DESIGN.md` | 方案 A 色票、字級、元件規則；設計稿連結 |
| `docs/AGENT_API.md` ＋ `docs/agent-manifest.json` | 語音動作。協定本身見語音總控的 `docs/AGENT_PROTOCOL.md` |
| `supabase/migrations/` | 已套用的 SQL（含回滾檔 `.down.sql`） |

## 技術棧
- Kotlin、Compose＋Material3、Room（本機快取＋outbox）、WorkManager（同步）、Glance（小工具）、OkHttp（REST＋Realtime WebSocket）
- minSdk 30／targetSdk 35；AGP 8.7.3、Kotlin 2.1.0、Gradle 8.11.1；版本集中在 `gradle/libs.versions.toml`
- flavor：`prod`（tw.hoonsor.todo，「待辦事項」）、`lab`（tw.hoonsor.todo.lab，「待辦事項 LAB」）
- Supabase 專案 Raphael_Evaluation（與拉斐爾評估網站共用，表名一律 `todo_` 前綴）；APP 內嵌 publishable key（設計上可公開，權限靠 RLS）

## 建置與測試
```powershell
$env:JAVA_HOME="C:\Users\hoonsor\.jdks\jbr-21.0.11"; .\gradlew.bat testProdDebugUnitTest assembleRelease
```
- **不要用 Android Studio 內附的 JBR 25**（Gradle 8.11 不支援）；程式碼放英文路徑
- 改了 Agent API 動作：`$env:UPDATE_MANIFEST="1"; .\gradlew.bat testProdDebugUnitTest` 重新產生 `docs/agent-manifest.json`，並同步改語音總控的 `docs/manual/MANUAL.md`
- CI：`.github/workflows/build.yml`（相容檢查 → 單元測試 → 正式版＋LAB 版；main → latest、vX.Y.Z tag → Release）；共用簽章由 Secrets 提供
- **LAB 預覽模式**（模擬器測畫面用，不用登入、不同步、會放 21 筆示範資料）：
  `adb shell am start -n tw.hoonsor.todo.lab/tw.hoonsor.todo.ui.MainActivity --ez preview true`。正式登入時會先清掉本機資料，預覽資料不會上傳

## 目錄
```
app/src/main/java/
├─ tw/hoonsor/agent/HoonsorAgent.kt   共用 Agent SDK（從語音總控複製，不要在這裡改）
└─ tw/hoonsor/todo/
   ├─ App.kt            Graph 單例；前景時連 Realtime、背景交給 WorkManager
   ├─ domain/           Rules.kt（SortKey、Repeat、DueSection、NameMatcher）、Views.kt（智慧清單、排序、分段、建議、搜尋）— 純邏輯、有測試
   ├─ data/             Db.kt（Room：lists、tasks、steps、outbox）、Repository.kt（唯一寫入入口）、Prefs.kt（設定、Keystore 金庫）
   ├─ sync/             Supabase.kt（Email 驗證碼登入、REST）、Mapping.kt（實體↔JSON、只送改過欄位）、SyncEngine.kt（推送／拉取、Worker、Realtime）
   ├─ reminder/         精準鬧鐘、通知（完成／延後 10 分鐘）、開機重排
   ├─ widget/           Glance 小工具（TodoWidget：打勾、星號、重新整理 callback）、WidgetSheetActivity（＋新增／設定／切換清單的底部浮動面板）
   ├─ agent/            TodoAgentCatalog（describe）、AgentProvider（list_list、todo_list、todo_add、todo_complete、todo_delete）
   ├─ update/           App 內更新（從鬧鐘 APP 複製）
   └─ ui/               AppState（導覽、復原）、各畫面、Icons（手繪）、theme（唯一色票）
```

## 共用模組（hoonsor-kit，勿直接改，改模組庫 `D:\01-Project\44-共用模組庫`）
- `tw/hoonsor/backup/`（android-auto-backup 1.1.0）：每日自動備份、自選資料夾。來源 `data/TodoBackup.kt` 的 `TodoBackupSource`（appName `Todo`／`Todo-LAB`、json）；格式是 Supabase 列（`Mapping.*Row`）依 id 排序、不寫匯出時間、不放 `serverUpdatedAt`（輸出可重現，TodoBackupTest 驗）。還原是 `Repository.restoreBackup`：只補回沒有或已刪除的，不覆寫
- `tw/hoonsor/log/`（android-logkit 1.1.0）：`App.onCreate` 第一行 `HLog.init`（`Todo`／`Todo-LAB`），設定頁 `ui/BackupLogCards.kt` 的 `LogCard`（v0.3.0 起有「傳給 Claude」＋自動上傳開關）；語音動作 `log_upload` 在 `agent/TodoAgent.kt`（不需登入，timeoutMs 15 秒）

## Log 規則（android-logkit）
- 用 `HLog.i/w/e(tag, msg[, e])`，不要用 `android.util.Log`（HLog 會鏡像到 logcat，標籤 `H/<tag>`）
- **不記使用者內容**：待辦標題、備註、步驟、清單名稱、Email 不進 Log；待辦只記 `id.take(8)`
- 現有記錄點：`reminder/Reminders.kt`（重排提醒筆數與 id＠時間、精準鬧鐘權限不足、ReminderReceiver 收到觸發／完成／延後、通知沒權限或被關、顯示通知、例外、開機重排）、`sync/SyncEngine.kt`（同步成功送出幾筆、失敗原因、推送失敗、重複待辦衝突、SyncWorker 背景同步、Realtime 失敗）、`sync/Supabase.kt`（HTTP 錯誤只記方法＋路徑不含查詢、連不上、refresh token 失效自動登出）、`agent/TodoAgent.kt`（execute 動作名、dryRun、結果碼）、`widget/TodoWidget.kt`（更新、打勾、重新整理、失敗）、`ui/BackupLogCards.kt`（補回結果）
- 新增排程、背景工作、網路呼叫時照同樣方式補記錄點

## 關鍵設計決策（＋原因）
- **Supabase 是唯一來源，Obsidian 只看**：倬要 To Do 式的小工具、提醒、語音打勾，都是「改一筆的一個欄位」，資料庫天生適合；Git＋MD 會一直合併衝突（2026-10-24 與倬討論後決定）
- **只送改過的欄位（PATCH）**：兩端同時改同一筆的不同欄位都能保留；`updated_at` 由伺服器觸發器設定，不信手機時鐘
- **離線優先**：所有修改先寫 Room＋outbox，再背景推送；所以小工具、通知按鈕、語音在斷網時都能用
- **重複待辦由「完成的那一端」產生下一筆**，`(repeat_root, repeat_seq)` 唯一索引擋重複；收到 409 就丟掉本機那筆
- **語音總控不直接連 Supabase**，透過本 APP 的 Agent API（一份登入、一套權限）
- **提醒只由手機響**，網頁不推播，避免重複
- **小工具用 Glance＋狀態版本號**：Glance 小工具執行中時 `update` 只會重畫，不會重跑 `provideGlance`；所以每次 `refresh` 都在小工具狀態寫入新版本號，內容用 `LaunchedEffect(version)` 重新讀 Room
- **成員白名單 todo_members**：共用的 Supabase 專案裡還有其他應用，不能只靠「有登入」

## 絕對不要重踩的坑
- Glance 的 `background` 要 import `androidx.glance.background`（Compose 的同名函式會被誤用）
- Compose PathParser 不吃壓縮的弧線旗標（`a6 6 0 0112 0`），手繪圖示路徑要寫成 `0 0 1 12 0`
- 模擬器重裝 APP 後，桌面上的小工具可能被移除，要重新加入（設定頁有「加入桌面」）
- 用 adb 測「復原」時注意只有 10 秒
- `.gitignore` 已含 `*.jks`、`local.properties`；不要把任何 key 或 service role 金鑰放進 repo（publishable key 例外）

## 倬的偏好
繁體中文（台灣）、深色質感、HSL 色票、手繪圖示、長按多選、刪除可復原、每個設定有測試按鈕、做不到要直說。完整見 `36-Claude使用流程改善/AI-PROFILE.md`。

## Always／Ask／Never
- **Always**：改程式前 commit；改資料規則先改 `docs/DATA_MODEL.md` 並通知網頁版；改 Agent API 依語音總控 `AGENT_PROTOCOL.md` 的相容規則並更新說明書；每版更新 PROJECT_STATUS.md
- **Ask**：改資料表（新增 migration）、刪資料、對外公開 repo、改套件名、換簽章
- **Never**：在 APP 裡放 service role key；實體刪除資料（一律軟刪除）；用 `--force` push

## 小工具預覽圖（2026-12-28 倬要求，必做）

每個桌面小工具（含之後新增的）都要有 `android:previewImage`（PNG，小工具真正的樣子、虛構資料），並保留或補上 `android:previewLayout`。倬的桌面只讀 `previewImage`，沒有就只顯示 APP 圖示。外觀改了要同一版重產。完整規則與做法：`D:\01-Project\36-Claude使用流程改善\skills\hoonsor-android-app\SKILL.md`「桌面小工具」。

重產預覽圖（只在 debug 版，會用虛構資料讓小工具自己畫，不動真實資料）：
```
gradlew :app:assembleProdDebug   # 裝到模擬器（API 31 以上）後：
adb shell am instrument -w tw.hoonsor.todo/tw.hoonsor.todo.dev.WidgetPreviewRenderer
adb pull /sdcard/Android/data/tw.hoonsor.todo/files/<名稱>.png app/src/main/res/drawable-xxhdpi/
```
- 新增小工具：在 `app/src/debug/java/…/dev/WidgetPreviewRenderer.kt` 的 `shots()` 加一筆；`previewLayout` 用 `<圖名>_layout.xml`（直接顯示那張 PNG）。
- `WidgetPreviewImageTest` 會擋下沒有預覽圖的小工具。

## 編譯與發布：GitHub Actions 不能用時改用本機（2026-12-20）

- GitHub Actions 不能用（額度用完、CI 壞掉或被擋）時，不要乾等 CI，直接在本機編譯，也可以發布：
  ```powershell
  powershell -ExecutionPolicy Bypass -File "D:\01-Project\36-Claude使用流程改善\android-build\Build-HoonsorApk.ps1" -Repo <本 repo 或 worktree 路徑> [-Publish latest|release]
  ```
- 腳本讀本 repo 的 `.github/workflows/build.yml`，跑一樣的單元測試，產生一樣檔名的 APK，放在 `build\local-dist\`。
  - `-Publish latest`：發「最新版」，commit 要先進 origin/main。
  - `-Publish release`：發 HEAD 上 `vX.Y.Z` tag 的正式版。正式 tag 仍要先問倬。
- 簽章：倬每台電腦執行一次 `Set-HoonsorSigningPassword.ps1`，密碼會用 dotenvx 加密存在本機。沒設定時只能編 debug 版，腳本會拒絕發布。AI 不讀、不解密簽章密碼，也不碰金鑰。
- 說明、檢查項目與常見坑：`D:\01-Project\36-Claude使用流程改善\android-build\README.md`。
