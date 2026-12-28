package tw.hoonsor.todo.dev

import android.app.Activity
import android.appwidget.AppWidgetHostView
import android.graphics.Bitmap
import android.graphics.Rect
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.PixelCopy
import android.widget.FrameLayout
import android.widget.RemoteViews
import android.content.Context
import android.os.Handler
import android.os.Looper

/** 產小工具預覽圖用的透明視窗（只在 debug 版）。用真的視窗畫，圓角裁切與捲動清單才會正確。 */
class WidgetPreviewActivity : Activity() {
    private lateinit var root: FrameLayout
    private lateinit var box: FrameLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        root = FrameLayout(this)
        setContentView(root)
    }

    fun show(ctx: Context, views: RemoteViews, w: Int, h: Int, backdrop: Drawable?) {
        root.removeAllViews()
        // 清單（setRemoteAdapter）只有放在 AppWidgetHostView 裡才會載入
        box = AppWidgetHostView(ctx).apply { background = backdrop }
        box.addView(views.apply(ctx, box), FrameLayout.LayoutParams(w, h))
        // 往下移，避開狀態列
        root.addView(box, FrameLayout.LayoutParams(w, h).apply { topMargin = TOP })
    }

    fun capture(done: (Bitmap?) -> Unit) {
        val at = IntArray(2).also(box::getLocationInWindow)
        val bmp = Bitmap.createBitmap(box.width, box.height, Bitmap.Config.ARGB_8888)
        PixelCopy.request(window, Rect(at[0], at[1], at[0] + box.width, at[1] + box.height), bmp, { r ->
            done(bmp.takeIf { r == PixelCopy.SUCCESS })
        }, Handler(Looper.getMainLooper()))
    }

    private companion object { const val TOP = 300 }
}
