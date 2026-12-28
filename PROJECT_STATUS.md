# PROJECT_STATUS — 待辦事項（APK-Todo）

- 目前版本：v0.4.0（android-auto-backup 1.2.0：桌面儀表板一鍵備份入口 BackupTriggerProvider，已合併 main，未打 v0.4.0 發版 tag）；v0.3.0（傳給 Claude＋語音動作 log_upload，已在 main）；v0.2.0（每日自動備份＋自選資料夾＋問題排查紀錄；分支 feat/logkit-backup，尚未合併、尚未發版）；v0.1.3 程式已 commit，尚未推 tag；v0.1.2 已推 tag
- 程式碼：`D:\dev\APK-Todo`；專案資料夾 `D:\01-Project\57-待辦事項`（CODE_LOCATION.txt 指過來）
- 套件：`tw.hoonsor.todo`（LAB：`tw.hoonsor.todo.lab`）
- 後端：Supabase 專案 Raphael_Evaluation（`nhjyucwvqdkihklbaleo`，東京），表 `todo_members`、`todo_lists`、`todo_tasks`、`todo_steps`
- 設計稿：https://claude.ai/artifact/JsZCDwjHePjyJ4wjSHv4Vs（方案 A）

## 任務
- [x] 意圖訪談、FEATURES.md 確認（2026-10-24）
- [x] 版面三方案 → 選定方案 A＋依到期分段；補清單總覽、多選、空狀態、網頁三欄
- [x] 資料表與 RLS 套用到 Supabase；RLS 用臨時帳號在交易內驗證 9 項後回滾
- [x] Android：清單、智慧清單、待辦、詳細頁（步驟、我的一天、提醒、到期、重複、移動、備註、刪除）、排序（含手動拖曳）、到期分段、已完成收合、長按多選、刪除復原、搜尋、空狀態建議
- [x] 離線優先同步（Room＋outbox、只送改過欄位、Realtime、WorkManager）
- [x] Email 驗證碼登入、Keystore 保存權杖、成員白名單提示
- [x] 提醒通知（精準鬧鐘、完成／延後 10 分鐘、開機重排）
- [x] Glance 桌面小工具（切換清單、打勾、新增、各自記住清單）＋設定頁「加入桌面」
- [x] Agent API（list_list、todo_list、todo_add、todo_complete、todo_delete）＋測試台；語音總控已能掃描到
- [x] 語音總控說明書收錄待辦事項（hoonsor/APK-VoiceHub 22f4e9a）
- [x] App 內更新（鬧鐘 APP 模組）、健康檢查頁
- [x] 單元測試 26 個（SortKey、Repeat、到期分段、名稱比對、智慧清單、建議、搜尋、JSON 對應、manifest 一致性）
- [x] 建立 public repo `hoonsor/APK-Todo`、CI 綠燈、發佈 latest（2026-10-24）
- [x] `hoonsor/APK-Todo` 已加進 `setup-hoonsor-signing.ps1` 的 `$Repos`
- [ ] 倬在電腦 A 執行 `setup-hoonsor-signing.ps1`（寫入共用簽章 Secrets 後重跑 CI，latest 才是正式簽章，才能和語音總控互相呼叫）
- [ ] Supabase 後台設定（倬，見下方）
- [ ] 倬第一次登入後，把帳號加進 `todo_members`
- [ ] 實機驗證
- [ ] 備份四件套（T62，P1）：v0.2.0 已有每日自動備份＋自選資料夾＋從備份檔補回；分享備份檔、匯入前自動備份還沒做
- [ ] 網頁版（另一個工作階段：`hoonsor/todo-web`）
- [ ] Obsidian 唯讀快照（第三階段）

## 倬要做的設定（Supabase 後台，Raphael_Evaluation 專案）
1. Authentication › Emails › Templates：**Magic Link** 範本內文加上 `{{ .Token }}`（驗證碼），否則信裡只有連結、APP 沒辦法輸入
2. Authentication › SMTP Settings：建議設自訂 SMTP（Gmail：`smtp.gmail.com`、Port 587、應用程式密碼）；預設寄信額度很低
3. 第一次在 APP 登入後，設定頁會顯示使用者 ID → 交給 Claude 執行：
   `insert into public.todo_members (user_id, email) values ('<使用者 ID>', '<Email>');`

## 版本歷程
| 版本 | 日期 | commit | 變更 | 為什麼 |
|---|---|---|---|---|
| v0.5.2 | 2026-12-29 | — | 小工具預覽圖：`todo_widget_info` 都補上 previewImage 與 previewLayout | 倬 2026-12-28「現在補上」：桌面的「新增小工具」只顯示 APP 圖示，分不出是哪一個小工具 |
| v0.5.1 | 2026-12-28 | — | 共用模組 android-auto-backup 1.4.0：上一份備份檔不見時會重存（不再假成功）、備份資料夾被刪會重建、超過 7 天的舊備份自動刪但至少留最新 3 份 | 倬 2026-12-28 清空統一備份資料夾後按桌面一鍵備份，顯示 15 個完成但資料夾只有 5 個 App 有檔案：舊模組只比內容雜湊、不檢查上一份還在不在 |
| v0.5.0 | 2026-12-24 | kit/backup-1.3.0 | 共用模組升級：android-auto-backup 1.3.0、android-logkit 1.2.0（kit-add -Force，原檔未改）。桌面「App 備份位置」可以一次把這個 App 的備份改到統一資料夾；App 沒在跑時被叫起來備份不再失敗；「傳給 Claude」的 Log 跟著寫進同一個子資料夾 | 倬要從桌面統一管理各 App 的備份位置（108 號 v0.24.0） |
| v0.4.0 | 2026-12-19 | feat/v0.4.0-backup-trigger | android-auto-backup 1.1.0 → 1.2.0（kit-add -Update，新增 `tw/hoonsor/backup/BackupTriggerProvider.java`）；manifest 加 provider `${applicationId}.hoonsorbackup`（AGENT signature 權限、action `tw.hoonsor.backup.TRIGGER`），同簽章 App 用 `run`／`status` 叫本 App 立即備份、回報狀態 | 桌面（108 號 HoonsorLauncher）儀表板要一鍵叫倬所有自己的 App 備份 |
| v0.3.0 | 2026-12-06 | feat/log-upload | android-logkit 升 1.1.0；設定頁「傳給 Claude」（寫進備份資料夾、只留 5 份）、上傳狀態、「自動傳」開關（每天一次＋閃退後）；Agent API 新增 log_upload（共 6 個動作） | 倬要省掉手機匯出→傳電腦→貼給 Claude 的步驟 |
| v0.2.0 | 2026-12-05 | feat/logkit-backup | 每日自動備份（hoonsor-kit android-auto-backup 1.1.0）：清單、待辦、步驟存 JSON 到 Documents/HoonsorBackup/Todo/ 或自選資料夾，設定頁開關、狀態、立即備份、選擇備份資料夾、改回預設、從備份檔補回（只補沒有或已刪除的，走 outbox 同步）。問題排查紀錄（android-logkit 1.0.0）：提醒排程與觸發、通知、同步、Supabase 錯誤、小工具、Agent API 動作，設定頁分享 Log／存成檔案／清除 | 倬要求每個 APP 都有每日自動備份、備份資料夾可自選，並能一鍵匯出 Log 給 AI 排查 |
| v0.1.3 | 2026-11-18 | 見 git log | 詳細頁的待辦標題與步驟太長會自動換行（原本單行、超出看不到）；圓圈和星號對齊第一行；按 Enter 仍是「完成」，不會插入斷行 | 倬回報：點進去看待辦，太長不會自動換列 |
| v0.1.2 | 2026-11-10 | （本次） | 清單可以「設為預設清單」：長按清單或清單頁的編輯視窗裡按一下；之後沒指定清單時（語音總控、APP 內智慧清單、小工具）都新增到這個清單。先取消舊預設再設新的，符合雲端「每人一個預設」索引；網頁版會跟著同步 | 倬：語音新增待辦預設要放「※個人事務」，不要放「工作」 |
| v0.1.1 | 2026-11-07 | 見 git log | 小工具：待辦列右側顯示到期日（今天／明天／昨天／10/30，逾期紅、今天清單色、其他灰）；標題「清單名稱▾」與「＋」改用該清單在 APP 設定的顏色（智慧清單用固定色），切換清單跟著換；清單選擇視窗的色點改成各清單顏色、標示「目前」。11/09 再改：版面仿 Microsoft To Do（✓ 標誌、名稱⌄、重新整理／＋／設定三鈕、細線分隔、清單色圓圈、星號可切換重要）；「＋」、設定、切換清單改成桌面上的底部浮動面板 | 倬實際使用小工具後回報：看不到到期日、右上角顏色和 APP 清單色不一致；11/09 附 To Do 小工具截圖要求照它的樣式 |
| v0.1.0 | 2026-10-24 | 初始 | 第一版：見上方任務 | 倬要 Microsoft To Do 的替代品，並能用語音總控新增、查詢、打勾 |

## 待實機驗證（OPPO Reno 14F，請用編號回報）
1. [ ] Email 驗證碼登入、開通後同步正常
2. [ ] 新增、打勾、星號、刪除＋復原、移動清單
3. [ ] 依到期分段、各段收合、手動排序拖曳 ≡
4. [ ] 長按多選：完成、我的一天、移動、刪除
5. [ ] 提醒準時響（螢幕關閉、APP 不在前景時），通知上「完成」「10 分鐘後再提醒」有效
6. [ ] 重複待辦打勾後產生下一次（每月 1/31 的情況）
7. [ ] 小工具：切換清單、打勾、＋新增、點名稱開詳細；APP 改了小工具立刻更新；到期日與清單色正確、星號切換重要、重新整理；＋／設定／清單名稱跳出底部面板，快速新增可選清單、到期日、提醒（v0.1.1）
8. [ ] 斷網時新增／打勾，連網後自動同步；兩支手機或手機＋網頁同時開，幾秒內互相更新
9. [ ] 語音總控：「待辦，明天下午三點前交人事月報」「我今天有哪些待辦」「交人事月報那件做完了」
10. [ ] ColorOS 開機後提醒仍會響
11. [ ] 深色畫面、字級、間距與設計稿一致
13. [ ] v0.2.0 備份：設定頁「立即備份」→ `Documents/HoonsorBackup/Todo/` 出現 `Todo-日期-時間.json`；再按一次顯示內容沒變不另存
14. [ ] v0.2.0 自選資料夾：「選擇備份資料夾」實際選一個資料夾 →「立即備份」檔案出現在那裡 →「改回預設」（模擬器選資料夾會讓 System UI ANR，只能實機驗）
15. [ ] v0.2.0 補回：在網頁版刪掉一筆待辦 → 手機「從備份檔補回」選剛才的備份 → 那筆回來、網頁版也看到
16. [ ] v0.2.0 Log：「問題排查紀錄 › 存成檔案」存到下載；「分享 Log」傳到 LINE／雲端硬碟；內容有提醒與同步紀錄、沒有待辦標題
12. [ ] 長按「※個人事務」→ 按「設為預設清單」→ 對語音總控說「待辦事項新增測試」→ 加到 ※個人事務；網頁版也看到 ※個人事務 排到最上面
17. [ ] v0.3.0 傳給 Claude：設定頁「問題排查紀錄」按「傳給 Claude」→ Toast 顯示檔名 → 備份資料夾（`Documents/HoonsorBackup/Todo/` 或自選資料夾）出現 `Todo-log-*.txt` 並同步到 Dropbox
18. [ ] v0.3.0 語音：對語音總控說「把待辦事項的 Log 傳上去」→ 唸出已傳上去、資料夾出現新檔

## 已知問題
- 模擬器（API 37）以 LAB 預覽模式驗證過：我的一天（空狀態與分段）、清單總覽、工作清單分段、詳細頁、完成重複待辦產生下一次、多選＋刪除＋復原、小工具切換清單與打勾、測試通知、語音總控掃描到 5 個動作並能呼叫。**登入、同步、Realtime、精準提醒實際響鈴尚未在裝置上驗證**（需要 Supabase 後台設定與倬的信箱）
- 手動排序拖曳以固定列高估算位置，列高差很多（兩行標題）時落點可能差一格
- 網頁版尚未開始

## 下一步
- [ ] 倬實機：更新到 v0.5.2 → 倬的桌面 → 新增小工具，看到小工具的樣子（不是 APP 圖示）就算成功
0. `v0.1.1` 已正式發版（2026-11-10，倬手機實測緊湊版 OK）；用 Obtainium 更新後，繼續實機驗證第 7 項的其餘項目
1. 倬執行 `setup-hoonsor-signing.ps1` → 重跑 CI（Actions 頁按 Re-run，或推一個 commit）
2. 倬完成 Supabase 後台設定 → 登入 → Claude 加入 todo_members → 實機驗證清單
3. 啟動網頁版工作階段（`todo-web`）
4. 備份四件套

## ♻️ 可回收候選
- [ ] Supabase Email 驗證碼登入＋Keystore 權杖保存（Android 版）｜app/src/main/java/tw/hoonsor/todo/sync/Supabase.kt｜模組庫的 supabase-email-otp 只有 Next.js 版
- [ ] 離線優先 outbox 同步引擎（PostgREST PATCH＋游標拉取）｜sync/SyncEngine.kt、sync/Mapping.kt｜任何「Android＋Supabase」APP 都能用
- [ ] SortKey 字串排序鍵｜domain/Rules.kt｜拖曳排序通用

## 交接紀錄
### 2026-12-29／電腦 A（v0.5.2 小工具預覽圖，由 42 號語音總控對話處理）
- 完成：`todo_widget_info` 補上預覽圖；debug 專用產圖器、`WidgetPreviewImageTest`；真的小工具放上桌面正常。
- 決定：小工具自己用虛構資料畫圖，不另外手刻版面，外觀才會和真的一樣；為此只把畫面函式拆出來，行為沒改。
- 放棄：直接用軟體畫布畫（圓角不會裁切、清單是空的）→ 改用透明視窗＋`AppWidgetHostView` 截圖。
- 驗證：單元測試 52 個全過；模擬器上「倬的桌面」0.22.1 的「新增小工具」頁看得到預覽圖。還沒在倬的手機上看。
- 下一步：倬更新後看一眼（見「下一步」）。

### 2026/12/28／電腦 A（v0.5.1 備份模組 1.4.0）
- 完成：共用模組 android-auto-backup 1.4.0：上一份備份檔不見時會重存（不再假成功）、備份資料夾被刪會重建、超過 7 天的舊備份自動刪但至少留最新 3 份。
- 原因：倬 2026-12-28 清空統一備份資料夾後按桌面一鍵備份，顯示 15 個完成但資料夾只有 5 個 App 有檔案：舊模組只比內容雜湊、不檢查上一份還在不在。
- 決定：清除規則是倬選的「超過 7 天就刪，至少留最新 3 份」（上限仍是 7 份）；不全刪是因為很少改資料的 App 會一份都不剩。
- 驗證：模擬器（桌面 debug 版）重現舊版假成功，1.4.0 在「資料夾清空／子資料夾被刪／選的資料夾整個被刪」都會重存，過期清除只動自己的檔；單元測試與編譯由 CI 跑。未驗證：OPPO 實機。
- 下一步：倬更新後在桌面按一次一鍵備份，確認每個 App 的子資料夾都有檔案。

### 2026-12-24／電腦 A（v0.5.0 共用模組升級，由 108 號桌面對話處理）
- 完成：共用模組升級：android-auto-backup 1.3.0、android-logkit 1.2.0（kit-add -Force，原檔未改）。桌面「App 備份位置」可以一次把這個 App 的備份改到統一資料夾；App 沒在跑時被叫起來備份不再失敗；「傳給 Claude」的 Log 跟著寫進同一個子資料夾
- 決定＋原因：次版本號＋1，沿用上次升模組的做法
- 驗證：本機單元測試 51 項全過、正式版編譯通過（版號調整前跑的，版號改後由 CI 再跑）；桌面叫它換位置的流程用待辦在模擬器驗過，這個 App 本身沒個別實測
- 未完成／下一步：實機確認：桌面設定 › App 備份位置，選統一資料夾、勾選這個 App、按「改到統一資料夾」，這一列變成 ✓
- 環境：用工作樹從 origin/main 開 kit/backup-1.3.0 分支合併，沒動到其他分支；合併前標籤 pre-merge-v0.5.0

### 2026-12-19／電腦 A（Claude 子代理，分支 `feat/v0.4.0-backup-trigger`）
- 完成：v0.4.0：android-auto-backup 1.1.0 → 1.2.0（`kit-add.ps1 -Update`，只新增 `BackupTriggerProvider.java`，沒有略過檔案）；manifest 加 provider `${applicationId}.hoonsorbackup`（`tw.hoonsor.permission.AGENT`，action `tw.hoonsor.backup.TRIGGER`），讓桌面（108 號）儀表板一鍵叫本 App 備份（`run`）、讀狀態（`status`）；AGENT signature 權限原本就有，沒另加；README「自動備份」加一句
- 驗證：本機 `:app:testProdDebugUnitTest :app:assembleProdDebug :app:assembleRelease` 成功（51 個測試全過）；合併後的 manifest 確認 prod／LAB 的 authority 分別是 `tw.hoonsor.todo.hoonsorbackup`、`tw.hoonsor.todo.lab.hoonsorbackup`。第一次編譯因電腦 A 同時有多個 Gradle 在跑、記憶體不足 JVM 當掉，重跑成功（崩潰紀錄移到 `_trash/`）
- 決定＋原因：一鍵備份走模組的 `runOnce`，內容與每日自動備份相同；沒登入時備份內容是空的，和每日備份一樣
- 未驗證：沒有在模擬器或實機用桌面儀表板實際呼叫 `run`／`status`（要等 108 號儀表板版本裝上後一起測）
- 下一步：裝新版後在桌面儀表板按「一鍵備份」，確認 `Documents/HoonsorBackup/Todo/` 出現新檔或顯示「內容沒變」；要發版再打 `v0.4.0` tag
- 環境注意：沒有新增環境變數或套件

### 2026-12-06／電腦 A（Claude 子代理，worktree `D:\dev\wt\APK-Todo-logkit`，分支 `feat/log-upload`）
- 完成：android-logkit 1.0.0 → 1.1.0（HLog.java、HLogTest.kt 直接覆蓋，專案原本沒改過 HLog）；`ui/BackupLogCards.kt` 的 LogCard 加「傳給 Claude」主要按鈕（進行中顯示整理中，完成後顯示檔名）、上傳狀態與位置、「自動傳」開關（沿用本頁的藥丸開關樣式）；`log_upload` 語音動作（`agent/TodoAgent.kt`，同步呼叫 `HLog.upload(REASON_VOICE)`，timeoutMs 15 秒，不需登入）；manifest 與 AGENT_API.md 同步；appVersion 0.3.0
- 決定＋原因：execute 已在 SDK 背景執行緒，所以同步呼叫 upload；log_upload 放在登入檢查之前，因為出問題時常常就是登不進去，更需要能傳 Log；Log 不含待辦內容，走備份資料夾不涉及個資
- 放棄＋原因：自己寫上傳雲端的程式（方案 A 決定用既有備份資料夾＋Dropsync）
- 未完成：未 push、未合併、未打 tag；未在模擬器或實機驗證；語音總控 MANUAL.md 由主線統一更新（正式版「待辦事項」`tw.hoonsor.todo`）；本次 git fetch 因網路無法連 github.com 失敗，分支是從本機的 origin/main（25ae31d）開的
- 下一步：主線驗證後合併 feat/log-upload、打 tag v0.3.0 發版
- 環境注意：沒有新增環境變數或套件；改 Agent API 後 manifest 用 `UPDATE_MANIFEST=1 gradlew testProdDebugUnitTest` 產生

### 2026-12-05／電腦 A（Claude 子代理，worktree `D:\dev\wt\APK-Todo-logkit`，分支 `feat/logkit-backup`）
- 完成：安裝 android-auto-backup 1.1.0、android-logkit 1.0.0；`data/TodoBackup.kt`（格式、TodoBackupSource）、`Repository.restoreBackup`、`TodoDao.allSteps`、`ui/BackupLogCards.kt`（每日自動備份卡、問題排查紀錄卡）放在設定頁 API 測試台之前；全 APP 記錄點；appVersion 0.2.0；TodoBackupTest 4 項
- 決定＋原因：
  - 備份格式用 Supabase 列（`Mapping.listRow` 等）：欄位名和雲端、網頁版一致，之後網頁版要讀也不用另外對照
  - 只備份沒刪除的資料、依 id 排序、不放 serverUpdatedAt 與匯出時間：輸出可重現，模組才能「內容沒變不另存」
  - 還原做成「補回」而不是「取代」：雲端是唯一來源，備份可能比雲端舊，覆寫會蓋掉網頁版的新修改；補回前先同步一次，避免把雲端已有的當成缺少；補回的清單一律不是預設清單（雲端每人一個預設的索引）
  - 沒登入不能補回：登入時會清空本機資料，補回的東西會不見
  - 原本只有 UpdateChecker／UpdateInstaller 用 `android.util.Log`，改成 HLog；Log 系統只有一套
- 放棄＋原因：備份 Prefs（排序方式、小工具清單）——都是可以重設的顯示偏好，放進去會讓每次切換排序就多一份備份；分享備份檔／匯入前自動備份（備份四件套其餘兩件，這次範圍外）
- 未完成：未 push、未合併、未打 tag；未在模擬器或實機驗證（主線統一驗），見待實機驗證 13～16
- 下一步：主線模擬器驗證（LAB 預覽模式可測備份與 Log 卡片，補回要登入）→ 實機 → 合併 main（先打 `pre-merge-v0.2.0`）→ push main 與 `v0.2.0` tag
- 環境注意：worktree 需要 `local.properties`（已從主資料夾複製）；沒有新增環境變數或套件

### 2026-11-18／電腦 A
- 完成：`DetailScreen.kt` 的 `EditableText` 改成 `singleLine = false`，非 multiline 欄位把換行換成空白（`lines().joinToString(" ")`），所以標題、步驟會換行但不能輸入斷行；標題列與步驟列改 `Alignment.Top`，圓圈／星號對齊第一行。appVersion 0.1.3
- 驗證：測試全過、assembleRelease 成功；模擬器 LAB 預覽開一筆 4 行長標題，換行正常，按 Enter 變空白、鍵盤顯示完成
- 未完成：推 `v0.1.3` tag 發版（要先問倬）
- 環境注意：在 bash heredoc 裡用 Python 寫含 `
`、`
` 的 Kotlin 程式碼會被展開成真的控制字元；改用不需要跳脫字元的寫法

### 2026-11-10（續）／電腦 A
- 完成：倬手機實測緊湊版沒問題，同意發正式版；推 `v0.1.1` tag（指向 051d911），CI 成功，Release 不是預先發行版，含 Todo-v0.1.1.apk、Todo-LAB-v0.1.1.apk，Obtainium 可自動更新
- 環境注意：D:\dev\APK-Todo 當時被另一個工作階段切到 `feat/default-list`，還有未提交的變更；這筆紀錄是在臨時 worktree 裡改 main，沒有碰那些變更


### 2026-11-10／電腦 A（v0.1.2 設定預設清單）
- 完成：Repository.setDefaultList、清單編輯視窗加「設為預設清單」；單元測試通過；沒有在模擬器測（要登入正式 Supabase）。
- 決定：做成通用的「設為預設清單」，不在語音總控寫死「※個人事務」，因為 APP 內與小工具也用同一個預設。
- 注意：網頁版 store.ts 在找不到預設清單時會自動建「工作」；手機同步時是先取消再設定，兩筆在同一次同步送出，空窗很短，理論上網頁剛好在中間載入才會多建一個。
- 下一步：倬實測待驗證 12。
### 2026-11-10／電腦 A
- 完成：倬要小工具多顯示幾筆。改成緊湊版：列高 52→40dp、待辦字 15→14sp、到期日 12→11sp、標題 17→16sp，圓圈 20dp、星號 18dp，標題列按鈕 40→36dp，外框上下內距 6→4dp
- 決定＋原因：圓圈與星號的點按區保留 40dp（倬說不要小到難點），所以列高不再往下壓
- 驗證：測試全過、assembleRelease 成功；模擬器 LAB 截圖確認版面
- 未完成：倬手機實測；推 `v0.1.1` tag 發版（要先問倬）

### 2026-11-09（續）／電腦 A
- 完成：倬在手機測了 latest（To Do 風格版面 OK），再附 To Do 截圖：按小工具的＋、設定會在桌面跳出底部浮動面板。新增 `widget/WidgetSheetActivity.kt`（透明 Activity＋底部面板，三種模式 add／settings／lists），取代舊的 `WidgetListPickerActivity`（同一檔案裡的類別，已移除；Manifest 一併換掉）
- 快速新增：圓圈＋輸入框（自動彈出鍵盤）＋↑送出；清單、設定到期日（今天／明天／下週一／選日期）、提醒我（重用 DetailScreen 的 `DueDatePicker`、`ReminderPicker`，改成 internal）；送出後清空可連續新增，`source = "widget"`
- 設定面板：倬說「選項維持原本設計」，所以不照搬 To Do 的不透明度、字型大小等選項；只放顯示的清單、同步狀態＋立即同步、開啟 APP 完整設定
- 驗證：34 個測試全過、assembleRelease 成功；模擬器 LAB 驗證三種面板、新增「明天到期」的待辦後小工具立刻出現
- 未完成：倬手機實測；推 `v0.1.1` tag 發版（要先問倬）

### 2026-11-09／電腦 A
- 完成：小工具版面改成仿 Microsoft To Do（倬附 To Do 小工具截圖）：標題列 ✓ 標誌＋清單名稱⌄＋件數，右邊重新整理、＋、設定；待辦列去掉卡片底改細線分隔、圓圈與星號用清單色、星號可直接切換重要；到期日保留在星號左邊
- 新增：`StarAction`（切換重要）、`RefreshAction`（已登入就立即同步，再重畫）、`MainActivity.EXTRA_SETTINGS`（小工具開設定頁）；手繪圖示 `ic_w_*`（標誌、下拉、重新整理、設定、星號空心／實心），`ic_plus`、`ic_circle` 改白色底圖由 ColorFilter 上色（只有小工具用）
- 驗證：34 個測試全過、assembleRelease 成功；模擬器 LAB 預覽看過版面、星號切換、設定鍵開設定頁、重新整理有觸發
- 決定＋原因：清單名稱仍用清單色（To Do 是白字，但 11/07 倬要求標題用清單色，兩者並存）；保留件數與到期日（To Do 小工具沒有，但是倬 11/07 要的資訊）
- 未完成：push 與推 `v0.1.1` tag（要先問倬）；實機驗證第 7 項
- 環境注意：模擬器 debug 版小工具點擊後約 3～4 秒才重畫，屬正常

### 2026-11-07／電腦 A
- 完成：v0.1.1 小工具到期日＋清單色（`widget/TodoWidget.kt`）；新增 `WidgetTest.kt`（8 個，總共 34 個測試全過）；模擬器 LAB 預覽模式驗證「我的一天」（金色、今天）與「日常生活」（綠色、昨天紅、明天灰、11/16 灰）
- 決定＋原因：
  - 日期文字重用 `ui/Common.kt` 的 `dayLabel`，加 `weekday` 參數；小工具省略星期（列寬小），APP 照舊顯示「10/30（五）」
  - 標題與＋用 `listColor`（清單標題色 75%／70%，與 APP 清單畫面一致）；選擇視窗的色點用新增的 `listDotColor`（點 60%／62%）
  - 「＋」的 drawable 原本把藍色寫死，改用 Glance `ColorFilter.tint`，不必為每個顏色做一個 drawable
  - 今天到期用清單色（對應 APP 依到期分段「今天（清單色）」）
- 放棄：在小工具另寫一套日期格式與顏色表（會跟 APP 分歧）
- 未完成：推 `v0.1.1` tag 發版（要先問倬）；實機驗證第 7 項
- 下一步：倬同意後 `git push` 與 `git tag v0.1.1 && git push origin v0.1.1`，手機用 Obtainium 更新後看小工具
- 環境注意：本機 Gradle daemon 曾在 G1 GC 閃退（EXCEPTION_ACCESS_VIOLATION），重跑一次就過，與程式無關

### 2026-10-24（續）／電腦 A
- 完成：建立 public repo、CI 綠燈並發佈 latest（debug 簽章）；修正相容檢查測試寫死語音總控動作的問題（兩個 repo 同步修正）
- 教訓：隨工具複製到各 APP 的測試不能讀所在 repo 的資料，要自帶範例

### 2026-10-24／電腦 A
- 完成：v0.1.0 全部程式、Supabase 資料表與 RLS、26 個單元測試、模擬器驗證、語音總控說明書、所有文件
- 決定＋原因：
  - Supabase 唯一來源、Obsidian 只看、電腦改待辦用網頁（倬 2026-10-24 決定；避免 Git 合併衝突）
  - 共用 Raphael_Evaluation（免費方案只能 2 個啟用專案；表名 todo_ 前綴＋RLS＋成員白名單隔開）
  - 只送改過欄位、伺服器設定 updated_at、重複待辦唯一索引去重（兩端同時操作也不會亂）
  - 語音總控透過 Agent API 操作，不直接連資料庫
  - LAB 預覽模式（adb 才能開、不同步、登入時清空本機）：讓模擬器能不登入就測完所有畫面
- 放棄＋原因：
  - Obsidian 插件直接改資料庫：倬改成用網頁改，Obsidian 只看
  - Obsidian MD＋Git 當資料庫：修改既有待辦（打勾）會一直衝突
  - 新建 Supabase 專案：要暫停既有專案或付費
- 未完成：GitHub repo、共用簽章、Supabase 後台設定、實機驗證、網頁版、備份
- 環境注意：本機建置用 `C:\Users\hoonsor\.jdks\jbr-21.0.11`；模擬器 `Medium_Phone_API_37.0`；沒有新增環境變數（publishable key 寫在 build.gradle.kts）
