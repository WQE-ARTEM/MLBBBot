package com.mlbbbot

import android.app.*
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Handler
import android.os.IBinder
import android.os.Looper

/** Держит MediaProjection и отдаёт последний кадр экрана. */
class CaptureService : Service() {
    companion object {
        @Volatile var lastFrame: Bitmap? = null
        @Volatile var width = 0
        @Volatile var height = 0
        @Volatile var ctx: Context? = null
    }
    private var projection: MediaProjection? = null
    private var reader: ImageReader? = null

    override fun onBind(i: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val ch = "cap"
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel(ch, "Захват экрана", NotificationManager.IMPORTANCE_LOW))
        val n = Notification.Builder(this, ch).setContentTitle("MLBB Bot").setSmallIcon(android.R.drawable.ic_menu_camera).build()
        startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION)

        ctx = applicationContext
        val code = intent?.getIntExtra("code", 0) ?: 0
        val data = intent?.getParcelableExtra<Intent>("data") ?: return START_NOT_STICKY
        val mpm = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        projection = mpm.getMediaProjection(code, data).also {
            it.registerCallback(object : MediaProjection.Callback() { override fun onStop() { stopSelf() } }, Handler(Looper.getMainLooper()))
        }
        val m = resources.displayMetrics
        // Игра идёт в ландшафте: захватываем всегда в ландшафтном размере, даже если приложение сейчас в портрете
        val (sw, sh) = if (android.os.Build.VERSION.SDK_INT >= 30) {
            val b = (getSystemService(Context.WINDOW_SERVICE) as android.view.WindowManager).maximumWindowMetrics.bounds
            Pair(b.width(), b.height())
        } else Pair(m.widthPixels, m.heightPixels)
        width = maxOf(sw, sh); height = minOf(sw, sh)
        reader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 2)
        projection!!.createVirtualDisplay("cap", width, height, m.densityDpi,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR, reader!!.surface, null, null)
        reader!!.setOnImageAvailableListener({ r ->
            val img = r.acquireLatestImage() ?: return@setOnImageAvailableListener
            val plane = img.planes[0]
            val rowPad = plane.rowStride - plane.pixelStride * width
            val bmp = Bitmap.createBitmap(width + rowPad / plane.pixelStride, height, Bitmap.Config.ARGB_8888)
            bmp.copyPixelsFromBuffer(plane.buffer)
            img.close()
            lastFrame = Bitmap.createBitmap(bmp, 0, 0, width, height)
        }, Handler(Looper.getMainLooper()))
        return START_NOT_STICKY
    }

    override fun onDestroy() { projection?.stop(); super.onDestroy() }
}
