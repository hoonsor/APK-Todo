package tw.hoonsor.todo.ui

import android.app.Activity
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tw.hoonsor.backup.AutoBackup
import tw.hoonsor.log.HLog
import tw.hoonsor.todo.Graph
import tw.hoonsor.todo.data.TodoBackup
import tw.hoonsor.todo.data.TodoBackupSource
import tw.hoonsor.todo.sync.SyncStatus
import tw.hoonsor.todo.ui.theme.C

/** 設定頁卡片外框（跟設定頁其他項目同一個樣式） */
@Composable
private fun SectionBox(title: String, ok: Boolean?, content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(C.surface).border(1.dp, C.line, RoundedCornerShape(12.dp)).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            androidx.compose.foundation.layout.Box(
                Modifier.size(10.dp).clip(CircleShape).background(when (ok) { true -> C.ok; false -> C.overdue; null -> C.star }),
            )
            Text(title, color = C.text, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
        content()
    }
}

/**
 * 每日自動備份（hoonsor-kit android-auto-backup）：開關、上次備份狀態、立即備份、選擇備份資料夾、從備份檔補回。
 * 雲端（Supabase）仍是唯一資料來源；備份是雲端出事或帳號被誤刪時的保險。
 */
@Composable
fun AutoBackupCard() {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { tick++ }
    var on by remember { mutableStateOf(AutoBackup.isEnabled(ctx)) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val status = remember(tick, on, busy) { AutoBackup.statusText(ctx) }
    var folder by remember { mutableStateOf(AutoBackup.folderLabel(ctx, TodoBackupSource())) }
    var custom by remember { mutableStateOf(AutoBackup.customFolder(ctx) != null) }
    var restoreUri by remember { mutableStateOf<Uri?>(null) }
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> restoreUri = uri }
    val pickFolder = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { tree ->
        if (tree == null) return@rememberLauncherForActivityResult
        runCatching { AutoBackup.setCustomFolder(ctx, tree) }
            .onSuccess {
                folder = AutoBackup.folderLabel(ctx, TodoBackupSource())
                custom = true
                message = "之後備份到：$folder"
            }
            .onFailure { message = "無法使用這個資料夾：${it.message}" }
    }

    SectionBox("每日自動備份", if (!on) null else AutoBackup.lastError(ctx) == null) {
        Text(
            "每天把清單、待辦與步驟存一份到 $folder，用 Dropsync 同步到 Dropbox。內容沒變就不另存，只留最近 ${AutoBackup.KEEP} 份；登入權杖不備份。",
            color = C.muted, fontSize = 13.sp, lineHeight = 19.sp,
        )
        Text(status, color = C.muted, fontSize = 13.sp, lineHeight = 19.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PillButton(if (on) "已開啟" else "已關閉", color = if (on) C.ok else C.muted) {
                on = !on
                AutoBackup.setEnabled(ctx, on)
            }
            PillButton(if (busy) "備份中…" else "立即備份", color = C.accent) {
                if (busy) return@PillButton
                busy = true
                AutoBackup.runNowAsync(ctx) { err ->
                    (ctx as? Activity)?.runOnUiThread {
                        busy = false
                        message = err?.let { "備份失敗：$it" } ?: "已備份到 $folder"
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PillButton("選擇備份資料夾") { pickFolder.launch(null) }
            if (custom) PillButton("改回預設") {
                AutoBackup.setCustomFolder(ctx, null)
                folder = AutoBackup.folderLabel(ctx, TodoBackupSource())
                custom = false
                message = "改回預設資料夾：$folder"
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PillButton("從備份檔補回") { pick.launch(arrayOf("application/json", "application/octet-stream", "*/*")) }
        }
        message?.let { Text(it, color = C.text, fontSize = 13.sp, lineHeight = 19.sp) }
    }

    restoreUri?.let { uri ->
        AlertDialog(
            onDismissRequest = { restoreUri = null },
            containerColor = C.surfaceHi,
            title = { Text("從備份檔補回？", color = C.text) },
            text = {
                Text(
                    "只會加回目前沒有或已刪除的清單、待辦與步驟，已存在的不會被覆寫（雲端的比較新）。補回的資料會同步到雲端與網頁版。需要先登入。",
                    color = C.muted, lineHeight = 20.sp,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    restoreUri = null
                    if (!Graph.api.signedIn) {
                        message = "請先登入再補回（登入時會清掉本機資料）"
                        return@TextButton
                    }
                    busy = true
                    message = "先和雲端同步…"
                    scope.launch {
                        message = runCatching {
                            // 先同步，確保本機已有雲端最新資料，才不會把雲端已有的當成「缺少」
                            val s = Graph.sync.sync()
                            if (s !is SyncStatus.Ok) error("同步失敗，請連上網路後再試")
                            val data = withContext(Dispatchers.IO) { ctx.contentResolver.openInputStream(uri)!!.use { TodoBackup.read(it) } }
                            val r = Graph.repo.restoreBackup(data)
                            HLog.i("Backup", "從備份檔補回：清單 ${r.lists}、待辦 ${r.tasks}、步驟 ${r.steps}、略過 ${r.skipped}")
                            r.text
                        }.getOrElse {
                            HLog.e("Backup", "從備份檔補回失敗", it)
                            "補回失敗：${it.message}"
                        }
                        busy = false
                    }
                }) { Text("補回", color = C.accent) }
            },
            dismissButton = { TextButton(onClick = { restoreUri = null }) { Text("取消", color = C.muted) } },
        )
    }
}

/**
 * 問題排查紀錄（hoonsor-kit android-logkit）：出問題時匯出一個文字檔給 AI 看。
 * 內容含 APP 版本、手機型號、背景限制、精準鬧鐘權限、最近的結束原因，以及提醒、同步、小工具、語音動作的紀錄。
 */
@Composable
fun LogCard() {
    val ctx = LocalContext.current
    var tick by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { tick++ }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val status = remember(tick, busy) { HLog.statusText(ctx) }
    val uploadStatus = remember(tick, busy) { HLog.uploadStatusText(ctx) + "\n上傳到：" + HLog.uploadFolderLabel(ctx) }
    var auto by remember { mutableStateOf(HLog.isAutoUpload(ctx)) }
    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        busy = true
        background(ctx, { c -> c.contentResolver.openOutputStream(uri)!!.use { HLog.writeReport(c, it) }; "已存檔" }) { msg ->
            busy = false
            message = msg
        }
    }

    SectionBox("問題排查紀錄", null) {
        Text(
            "記錄提醒排程與觸發、通知、同步成功失敗、小工具與語音動作，出問題時匯出給 AI 排查。不記待辦標題與內容；" +
                "身分證、手機、Email、API key 會自動遮罩。只存在手機上，約 1 MB 後自動覆蓋舊的。",
            color = C.muted, fontSize = 13.sp, lineHeight = 19.sp,
        )
        Text(status, color = C.muted, fontSize = 13.sp, lineHeight = 19.sp)
        Text(uploadStatus, color = C.muted, fontSize = 13.sp, lineHeight = 19.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PillButton(if (busy) "整理中…" else "傳給 Claude", color = C.onAccent, border = C.accent, bg = C.accent) {
                if (busy) return@PillButton
                busy = true
                HLog.uploadAsync(ctx, HLog.REASON_MANUAL) { name, err ->
                    (ctx as? Activity)?.runOnUiThread {
                        busy = false
                        tick++
                        message = if (err == null) "已存成 $name，Dropsync 同步後 Claude 就能讀" else "上傳失敗：$err"
                    }
                }
            }
            PillButton(if (auto) "自動傳：開" else "自動傳：關", color = if (auto) C.ok else C.muted) {
                auto = !auto
                HLog.setAutoUpload(ctx, auto)
            }
        }
        Text(
            "「自動傳給 Claude」：每天一次，閃退或沒有回應後下次打開也會自動傳。存在跟每日備份同一個資料夾，只留最近 ${HLog.UPLOAD_KEEP} 份。",
            color = C.muted, fontSize = 12.sp, lineHeight = 17.sp,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PillButton("分享 Log") {
                if (busy) return@PillButton
                busy = true
                background(ctx, { c ->
                    val intent = HLog.shareIntent(c)
                    (ctx as? Activity)?.runOnUiThread { ctx.startActivity(intent) }
                    null
                }) { msg ->
                    busy = false
                    message = msg
                }
            }
            PillButton("存成檔案") { if (!busy) save.launch(HLog.exportName(ctx)) }
            PillButton("清除") {
                HLog.clear(ctx)
                tick++
                message = "已清除"
            }
        }
        message?.let { Text(it, color = C.text, fontSize = 13.sp, lineHeight = 19.sp) }
    }
}

/** 在背景執行 work，回主執行緒呼叫 done（work 回傳 null 時訊息也是 null） */
private fun background(ctx: Context, work: (Context) -> String?, done: (String?) -> Unit) {
    Thread {
        val msg = runCatching { work(ctx.applicationContext) }.fold({ it }, { "匯出失敗：${it.message}" })
        (ctx as? Activity)?.runOnUiThread { done(msg) }
    }.start()
}
