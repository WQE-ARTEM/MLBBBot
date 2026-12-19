package com.mlbbbot

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.provider.Settings
import android.widget.*
import kotlinx.coroutines.*

class MainActivity : Activity() {
    private val scope = MainScope()
    private lateinit var status: TextView

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val l = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(40, 80, 40, 40) }
        fun btn(t: String, f: () -> Unit) = Button(this).apply { text = t; setOnClickListener { f() } }.also { l.addView(it) }
        btn("1. Включить службу спец. возможностей") { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        btn("2. Разрешить захват экрана") {
            val mpm = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
            startActivityForResult(mpm.createScreenCaptureIntent(), 1)
        }
        btn("3. СТАРТ бота") { BotLoop.start(scope) }
        btn("СТОП") { BotLoop.stop() }
        status = TextView(this).apply { setTextColor(Color.DKGRAY); setPadding(0, 30, 0, 0) }
        l.addView(status)
        setContentView(l)
        BotLoop.log = { s -> runOnUiThread { status.text = s } }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(req: Int, res: Int, data: Intent?) {
        super.onActivityResult(req, res, data)
        if (req == 1 && res == RESULT_OK && data != null) {
            startForegroundService(Intent(this, CaptureService::class.java).putExtra("code", res).putExtra("data", data))
            status.text = "Захват экрана включён"
        }
    }
}
