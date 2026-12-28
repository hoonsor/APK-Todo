package tw.hoonsor.todo

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** 每個桌面小工具都要有預覽圖：倬的桌面只讀 previewImage，沒有就只顯示 APP 圖示（2026-12-28 倬要求）。 */
class WidgetPreviewImageTest {
    @Test fun everyWidgetHasPreviewImageAndLayout() {
        val res = File("src/main/res").takeIf { it.exists() } ?: File("app/src/main/res")
        val providers = File(res, "xml").listFiles()!!.filter { "<appwidget-provider" in it.readText() }
        assertTrue("找不到小工具設定檔", providers.isNotEmpty())
        providers.forEach { f ->
            val image = Regex("android:previewImage=\"@drawable/(\\w+)\"").find(f.readText())?.groupValues?.get(1)
            assertTrue("${f.name} 沒有 previewImage", image != null)
            assertTrue("$image.png 不存在", res.listFiles()!!.any { it.name.startsWith("drawable") && File(it, "$image.png").exists() })
            val layout = Regex("android:previewLayout=\"@layout/(\\w+)\"").find(f.readText())?.groupValues?.get(1)
            assertTrue("${f.name} 沒有 previewLayout", layout != null && File(res, "layout/$layout.xml").exists())
        }
    }
}
