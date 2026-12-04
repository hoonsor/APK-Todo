package tw.hoonsor.todo.data

import android.content.Context
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import tw.hoonsor.backup.AutoBackup
import tw.hoonsor.todo.sync.Mapping
import java.io.InputStream
import java.io.OutputStream

/**
 * 備份檔格式（JSON）：清單、待辦、步驟，欄位與 Supabase 的列相同（[Mapping.listRow] 等）。
 * 只放沒有刪除的資料；不放登入權杖（Keystore 金庫）與同步游標。
 *
 * 輸出必須可重現（自動備份用 SHA-256 判斷內容沒變就不另存）：
 * 不寫匯出時間、各陣列依 id 排序、不放 serverUpdatedAt。
 */
object TodoBackup {
    const val FORMAT = "hoonsor-todo-backup"
    const val VERSION = 1

    data class Data(val lists: List<ListEntity>, val tasks: List<TaskEntity>, val steps: List<StepEntity>)

    fun encode(d: Data): String {
        val o = JSONObject()
            .put("format", FORMAT)
            .put("version", VERSION)
            .put("lists", JSONArray(d.lists.sortedBy { it.id }.map { Mapping.listRow(it) }))
            .put("tasks", JSONArray(d.tasks.sortedBy { it.id }.map { Mapping.taskRow(it) }))
            .put("steps", JSONArray(d.steps.sortedBy { it.id }.map { Mapping.stepRow(it) }))
        return o.toString(1)
    }

    fun decode(text: String): Data {
        val o = JSONObject(text)
        require(o.optString("format") == FORMAT) { "不是待辦事項的備份檔" }
        require(o.optInt("version") in 1..VERSION) { "備份檔版本 ${o.optInt("version")} 比這個 APP 新，請先更新 APP" }
        fun arr(k: String) = o.optJSONArray(k) ?: JSONArray()
        fun <T> map(a: JSONArray, f: (JSONObject) -> T) = (0 until a.length()).map { f(a.getJSONObject(it)) }
        return Data(
            lists = map(arr("lists")) { Mapping.listFrom(it) },
            tasks = map(arr("tasks")) { Mapping.taskFrom(it) },
            steps = map(arr("steps")) { Mapping.stepFrom(it) },
        )
    }

    fun read(input: InputStream): Data = decode(input.bufferedReader(Charsets.UTF_8).readText())

    /** 還原的結果（給設定頁顯示） */
    data class RestoreResult(val lists: Int, val tasks: Int, val steps: Int, val skipped: Int) {
        val text: String
            get() = if (lists + tasks + steps == 0) "沒有需要補回的資料（備份裡的都還在）" else buildString {
                append("已補回 ")
                append(listOf("$lists 個清單".takeIf { lists > 0 }, "$tasks 筆待辦".takeIf { tasks > 0 }, "$steps 個步驟".takeIf { steps > 0 })
                    .filterNotNull().joinToString("、"))
                if (skipped > 0) append("；$skipped 筆因所屬清單或待辦不存在而略過")
                append("，會自動同步到雲端")
            }
    }
}

/** 每日自動備份的來源（hoonsor-kit android-auto-backup）；LAB 版分開資料夾，兩邊才不會互刪 */
class TodoBackupSource : AutoBackup.Source {
    override fun appName(): String = NAME
    override fun extension(): String = "json"
    override fun mimeType(): String = "application/json"

    override fun write(c: Context, out: OutputStream) {
        // BackupJobService 在 APP 程序裡跑，Application.onCreate 已經建立 Graph
        val dao = tw.hoonsor.todo.Graph.db.dao()
        val data = runBlocking { TodoBackup.Data(dao.lists(), dao.tasks(), dao.allSteps()) }
        out.write(TodoBackup.encode(data).toByteArray(Charsets.UTF_8))
    }

    companion object {
        /** BackupJobService 在 APP 程序裡跑，用 BuildConfig 判斷 LAB 版 */
        val NAME: String get() = if (tw.hoonsor.todo.BuildConfig.APPLICATION_ID.endsWith(".lab")) "Todo-LAB" else "Todo"
    }
}
