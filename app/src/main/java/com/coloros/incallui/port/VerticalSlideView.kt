package com.coloros.incallui.port

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import androidx.core.content.ContextCompat
import kotlin.math.abs

class VerticalSlideView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {
    var onAnswer: (() -> Unit)? = null
    var onReject: (() -> Unit)? = null
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val density = resources.displayMetrics.density
    private var downY = 0f
    private var tracking = false
    private var offset = 0f
    private val maxTravel get() = height * .34f
    private val declineIcon by lazy { ContextCompat.getDrawable(context, R.drawable.floating_window_btn_decline) }
    private val answerIcon by lazy { ContextCompat.getDrawable(context, R.drawable.floating_window_btn_voice_answer) }
    private val flagIcon by lazy { ContextCompat.getDrawable(context, R.drawable.icon_incall_up_flag) }
    private fun dp(value: Float) = value * density

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        paint.color = 0x22FFFFFF
        canvas.drawRoundRect(RectF(cx - dp(35f), cy - dp(48f), cx + dp(35f), cy + dp(48f)), dp(35f), dp(35f), paint)

        val iconSize = dp(42f).toInt()
        declineIcon?.setBounds((cx - iconSize / 2).toInt(), dp(1f).toInt(), (cx + iconSize / 2).toInt(), dp(1f).toInt() + iconSize)
        declineIcon?.draw(canvas)
        answerIcon?.setBounds((cx - iconSize / 2).toInt(), height - iconSize - dp(1f).toInt(), (cx + iconSize / 2).toInt(), height - dp(1f).toInt())
        answerIcon?.draw(canvas)

        paint.color = if (offset < 0) 0xFFED4040.toInt() else 0xFF00BD13.toInt()
        canvas.drawCircle(cx, cy + offset, dp(35f), paint)
        paint.color = -1
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = dp(22f)
        canvas.drawText("↕", cx, cy + offset + dp(8f), paint)
        paint.textSize = dp(10f)
        paint.color = 0xCCFFFFFF.toInt()
        canvas.drawText("SWIPE UP TO DECLINE  •  DOWN TO ANSWER", cx, height - dp(1f), paint)
        flagIcon?.setBounds((cx - dp(13f)).toInt(), dp(43f).toInt(), (cx + dp(13f)).toInt(), dp(51f).toInt())
        flagIcon?.draw(canvas)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downY = event.y
                tracking = true
                parent?.requestDisallowInterceptTouchEvent(true)
                return true
            }
            MotionEvent.ACTION_MOVE -> if (tracking) {
                offset = (event.y - downY).coerceIn(-maxTravel, maxTravel)
                invalidate()
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> if (tracking) {
                if (abs(offset) > maxTravel * .65f) {
                    if (offset > 0) onAnswer?.invoke() else onReject?.invoke()
                }
                offset = 0f
                tracking = false
                invalidate()
                return true
            }
        }
        return true
    }
}