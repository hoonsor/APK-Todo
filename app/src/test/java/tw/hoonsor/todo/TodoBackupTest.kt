package tw.hoonsor.todo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import tw.hoonsor.todo.data.ListEntity
import tw.hoonsor.todo.data.StepEntity
import tw.hoonsor.todo.data.TaskEntity
import tw.hoonsor.todo.data.TodoBackup

/** 自動備份格式：可重現（順序不同也輸出相同位元組）、能還原、擋掉別的檔案 */
class TodoBackupTest {
    private val l1 = ListEntity(id = "b-list", name = "工作", color = 2, isDefault = true, sortKey = "m", createdAt = 1_700_000_000_000)
    private val l2 = ListEntity(id = "a-list", name = "個人", sortKey = "t", createdAt = 1_700_000_001_000, serverUpdatedAt = "2026-12-01T00:00:00Z")
    private val t1 = TaskEntity(
        id = "t2", listId = "b-list", title = "繳費", note = "備註", important = true, dueDate = "2026-12-10",
        remindAt = 1_765_000_000_000, repeat = """{"freq":"weekly","interval":1}""", repeatRoot = "t0", repeatSeq = 3,
        myDayDate = "2026-12-05", sortKey = "i", createdAt = 1_700_000_002_000,
    )
    private val t2 = TaskEntity(id = "t1", listId = "a-list", title = "買牛奶", completedAt = 1_700_000_009_000, sortKey = "b", createdAt = 1_700_000_003_000)
    private val s1 = StepEntity(id = "s1", taskId = "t2", title = "準備帳單", done = true, sortKey = "i", createdAt = 1_700_000_004_000)

    @Test fun outputIsReproducible() {
        val a = TodoBackup.encode(TodoBackup.Data(listOf(l1, l2), listOf(t1, t2), listOf(s1)))
        val b = TodoBackup.encode(TodoBackup.Data(listOf(l2, l1), listOf(t2, t1), listOf(s1)))
        assertEquals(a, b)
        // 伺服器游標不放進備份（不然每次同步後內容都不同）
        val c = TodoBackup.encode(TodoBackup.Data(listOf(l1, l2.copy(serverUpdatedAt = "2026-12-05T00:00:00Z")), listOf(t1, t2), listOf(s1)))
        assertEquals(a, c)
        assertTrue(!a.contains("exported") && !a.contains("updated_at"))
    }

    @Test fun roundTrip() {
        val d = TodoBackup.decode(TodoBackup.encode(TodoBackup.Data(listOf(l1, l2), listOf(t1, t2), listOf(s1))))
        assertEquals(listOf(l2.copy(serverUpdatedAt = null), l1), d.lists)
        assertEquals(listOf(t2, t1), d.tasks)
        assertEquals(listOf(s1), d.steps)
    }

    @Test fun rejectsOtherFiles() {
        for (text in listOf("""{"format":"hoonsor-alarm"}""", """{"format":"hoonsor-todo-backup","version":99}""")) {
            try {
                TodoBackup.decode(text)
                fail("應該擋下：$text")
            } catch (_: IllegalArgumentException) {
            }
        }
    }

    @Test fun restoreText() {
        assertEquals("沒有需要補回的資料（備份裡的都還在）", TodoBackup.RestoreResult(0, 0, 0, 0).text)
        assertEquals("已補回 1 個清單、3 筆待辦；2 筆因所屬清單或待辦不存在而略過，會自動同步到雲端", TodoBackup.RestoreResult(1, 3, 0, 2).text)
    }
}
