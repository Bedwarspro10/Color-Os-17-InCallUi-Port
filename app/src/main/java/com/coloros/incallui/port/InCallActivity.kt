package com.coloros.incallui.port

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import android.os.SystemClock
import android.telecom.Call
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.airbnb.lottie.LottieAnimationView
import com.coloros.incall.bridge.CallStateData
import com.coloros.incall.bridge.IInCallBridge
import com.coloros.incall.bridge.IInCallCallback
import java.util.Locale

class InCallActivity : AppCompatActivity() {
    private var bridge: IInCallBridge? = null
    private var bound = false
    private var callState: CallStateData? = null
    private lateinit var status: TextView
    private lateinit var name: TextView
    private lateinit var number: TextView
    private lateinit var duration: TextView
    private lateinit var mute: Button
    private lateinit var speaker: Button
    private lateinit var incomingAnimation: LottieAnimationView

    private val callback = object : IInCallCallback.Stub() {
        override fun onCallStateChanged(state: CallStateData) = runOnUiThread { render(state) }
        override fun onCallEnded() = runOnUiThread { finish() }
    }

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName, service: IBinder) {
            bridge = IInCallBridge.Stub.asInterface(service)
            bound = true
            runCatching {
                bridge?.registerCallback(callback)
                bridge?.getCurrentCallState()?.let { render(it) }
            }
        }
        override fun onServiceDisconnected(name: ComponentName) {
            bridge = null
            bound = false
        }
    }

    private val ticker = object : Runnable {
        override fun run() {
            callState?.let { state ->
                if (state.connectTimeMillis > 0 && state.state == Call.STATE_ACTIVE) {
                    val seconds = ((SystemClock.elapsedRealtime() - state.connectTimeMillis) / 1000).coerceAtLeast(0)
                    duration.text = String.format(Locale.getDefault(), "%02d:%02d", seconds / 60, seconds % 60)
                    duration.postDelayed(this, 1000)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        setContentView(R.layout.activity_incall)
        status = findViewById(R.id.callStatus)
        name = findViewById(R.id.callerName)
        number = findViewById(R.id.phoneNumber)
        duration = findViewById(R.id.duration)
        mute = findViewById(R.id.mute)
        speaker = findViewById(R.id.speaker)
        incomingAnimation = findViewById(R.id.incomingAnimation)

        findViewById<Button>(R.id.hangup).setOnClickListener { runCatching { bridge?.disconnectCall() } }
        mute.setOnClickListener { runCatching { bridge?.toggleMute(!(callState?.isMuted ?: false)) } }
        speaker.setOnClickListener { runCatching { bridge?.setAudioRoute(if (callState?.audioRoute == 8) 1 else 8) } }
        findViewById<Button>(R.id.hold).setOnClickListener {
            runCatching { bridge?.toggleHold(!(callState?.canHold ?: false)) }
        }
        findViewById<Button>(R.id.keypad).setOnClickListener { showDtmfSheet() }
        findViewById<VerticalSlideView>(R.id.slideControl).apply {
            onAnswer = { runCatching { bridge?.answerCall() } }
            onReject = { runCatching { bridge?.rejectCall() } }
        }

        bound = bindService(
            Intent("com.coloros.incall.bridge.BIND_BRIDGE").setPackage("com.coloros.dialer.port"),
            connection,
            Context.BIND_AUTO_CREATE
        )
    }

    private fun render(state: CallStateData) {
        callState = state
        name.text = state.callerName.ifBlank { "Unknown caller" }
        number.text = state.phoneNumber
        val incoming = state.state == Call.STATE_RINGING
        status.text = if (incoming) "INCOMING CALL" else "CONNECTED"
        findViewById<VerticalSlideView>(R.id.slideControl).visibility = if (incoming) View.VISIBLE else View.GONE
        incomingAnimation.visibility = if (incoming) View.VISIBLE else View.GONE
        if (incoming) incomingAnimation.playAnimation() else incomingAnimation.cancelAnimation()
        duration.visibility = if (incoming) View.GONE else View.VISIBLE
        mute.text = if (state.isMuted) "Unmute" else "Mute"
        speaker.text = if (state.audioRoute == 8) "Speaker on" else "Speaker"
        findViewById<Button>(R.id.hold).text = if (state.canHold) "Hold" else "Hold unavailable"
        if (state.connectTimeMillis > 0 && state.state == Call.STATE_ACTIVE) {
            duration.removeCallbacks(ticker)
            duration.post(ticker)
        } else {
            duration.removeCallbacks(ticker)
        }
    }

    private fun showDtmfSheet() {
        val digits = arrayOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "*", "0", "#")
        val dialog = com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle("Keypad")
            .setItems(digits) { _, which -> runCatching { bridge?.playDtmfTone(digits[which].first()) } }
            .setNegativeButton("Close", null)
            .create()
        dialog.setOnDismissListener { runCatching { bridge?.stopDtmfTone() } }
        dialog.show()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }

    override fun onDestroy() {
        duration.removeCallbacks(ticker)
        if (bound) {
            runCatching { bridge?.unregisterCallback(callback) }
            unbindService(connection)
        }
        incomingAnimation.cancelAnimation()
        super.onDestroy()
    }
}