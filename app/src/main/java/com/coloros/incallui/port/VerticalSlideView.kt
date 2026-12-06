package com.coloros.incallui.port
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlin.math.abs
class VerticalSlideView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {
    var onAnswer: (() -> Unit)? = null
    var onReject: (() -> Unit)? = null
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var downY = 0f
    private var tracking = false
    private var offset = 0f
    private val maxTravel get() = height * .34f
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f; val cy = height / 2f
        paint.color = 0x33FFFFFF; canvas.drawRoundRect(RectF(cx - 35f, cy - 48f, cx + 35f, cy + 48f), 35f, 35f, paint)
        paint.color = if (offset < 0) 0xFFED4040.toInt() else 0xFF00BD13.toInt()
        canvas.drawCircle(cx, cy + offset, 30f, paint)
        paint.color = -1; paint.textAlign = Paint.Align.CENTER; paint.textSize = 22f
        canvas.drawText("↕", cx, cy + offset + 8f, paint)
        paint.textSize = 11f; paint.color = 0xCCFFFFFF.toInt()
        canvas.drawText("SWIPE UP TO REJECT  •  DOWN TO ANSWER", cx, height - 2f, paint)
    }
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> { downY = event.y; tracking = true; parent?.requestDisallowInterceptTouchEvent(true); return true }
            MotionEvent.ACTION_MOVE -> if (tracking) { offset = (event.y - downY).coerceIn(-maxTravel, maxTravel); invalidate() }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> if (tracking) {
                if (abs(offset) > maxTravel * .65f) { if (offset > 0) onAnswer?.invoke() else onReject?.invoke() }
                offset = 0f; tracking = false; invalidate(); return true
            }
        }
        return true
    }
}