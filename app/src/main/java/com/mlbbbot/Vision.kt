package com.mlbbbot

import android.graphics.Bitmap
import android.graphics.Color

/** Распознавание по цвету. Кнопка атаки ищется сама (бирюзовый меч), остальное считается от неё. */
object Vision {
    data class Enemy(val x: Float, val y: Float)
    data class Layout(val ax: Float, val ay: Float, val h: Float) {
        fun s1() = Pair(ax + Config.skill1Off.x * h, ay + Config.skill1Off.y * h)
        fun s2() = Pair(ax + Config.skill2Off.x * h, ay + Config.skill2Off.y * h)
        fun s3() = Pair(ax + Config.skill3Off.x * h, ay + Config.skill3Off.y * h)
    }

    private fun cyan(c: Int) = Color.blue(c) > 170 && Color.green(c) > 150 && Color.red(c) < 170

    /** Ищет кнопку атаки в правом нижнем углу. null — боя нет. */
    fun findLayout(bmp: Bitmap): Layout? {
        val w = bmp.width; val h = bmp.height
        val xs = ArrayList<Float>(); val ys = ArrayList<Float>()
        var y = (h * 0.62f).toInt()
        while (y < h * 0.97f) {
            var x = (w * 0.70f).toInt()
            while (x < w * 0.93f) {
                if (cyan(bmp.getPixel(x, y))) { xs.add(x.toFloat()); ys.add(y.toFloat()) }
                x += 4
            }
            y += 4
        }
        if (xs.size < 60) return null
        var cx = xs.average().toFloat(); var cy = ys.average().toFloat()
        val r = 0.16f * h
        repeat(3) {                                  // уточняем центр по ближайшим точкам
            var sx = 0f; var sy = 0f; var n = 0
            for (i in xs.indices) if (Math.hypot((xs[i] - cx).toDouble(), (ys[i] - cy).toDouble()) < r) { sx += xs[i]; sy += ys[i]; n++ }
            if (n > 0) { cx = sx / n; cy = sy / n }
        }
        return Layout(cx, cy, h.toFloat())
    }

    private fun inHud(x: Float, y: Float, w: Int, h: Int, l: Layout): Boolean {
        val fx = x / w; val fy = y / h
        if (fx < 0.19f && fy < 0.33f) return true      // миникарта
        if (fy < 0.10f) return true                    // верхняя панель
        val pts = listOf(Pair(l.ax, l.ay), l.s1(), l.s2(), l.s3(),
            Pair(Config.recall.x * w, Config.recall.y * h), Pair(Config.heal.x * w, Config.heal.y * h),
            Pair(Config.flash.x * w, Config.flash.y * h), Pair(Config.joystick.x * w, Config.joystick.y * h))
        for (p in pts) if (Math.hypot((x - p.first).toDouble(), (y - p.second).toDouble()) < Config.hudRadius * h) return true
        return false
    }

    /** Ближайший к герою враг (красная полоска HP), координаты в пикселях. */
    fun nearestEnemy(bmp: Bitmap, l: Layout): Enemy? {
        val w = bmp.width; val h = bmp.height
        val cx = Config.heroCenter.x * w; val cy = Config.heroCenter.y * h
        val maxR = w * Config.enemyScanRadius
        var best: Enemy? = null; var bestD = Float.MAX_VALUE
        val step = 6
        var y = (h * 0.1f).toInt()
        while (y < h * 0.95f) {
            var x = (w * 0.05f).toInt()
            while (x < w * 0.97f) {
                if (inHud(x.toFloat(), y.toFloat(), w, h, l)) { x += step; continue }
                val c = bmp.getPixel(x, y)
                if (Color.red(c) > 190 && Color.green(c) < 70 && Color.blue(c) < 70) {
                    val d = Math.hypot((x - cx).toDouble(), (y - cy).toDouble()).toFloat()
                    if (d in 40f..maxR && d < bestD) { bestD = d; best = Enemy(x.toFloat(), y.toFloat()) }
                }
                x += step
            }
            y += step
        }
        return best
    }
}
