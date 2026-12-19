package com.mlbbbot

import android.graphics.Bitmap
import android.graphics.Color

/** Простое распознавание по цвету: красные полоски HP врагов вокруг героя. Заменить/дополнить после калибровки. */
object Vision {
    data class Enemy(val x: Float, val y: Float)

    /** Ближайший враг к центру экрана (герой ≈ в центре) или null. Координаты в пикселях. */
    /** Бой идёт, если вокруг кнопки атаки бирюзовые пиксели (на выборе героев и в меню их нет). */
    fun isBattle(bmp: Bitmap): Boolean {
        val w = bmp.width; val h = bmp.height
        var n = 0
        for (dx in -1..1) for (dy in -1..1) {
            val x = ((Config.attack.x + dx * 0.005f) * w).toInt()
            val y = ((Config.attack.y + dy * 0.012f) * h).toInt()
            val c = bmp.getPixel(x, y)
            if (Color.blue(c) > 170 && Color.green(c) > 150 && Color.red(c) < 170) n++
        }
        return n >= 4
    }

    private fun inHud(fx: Float, fy: Float, h: Int, w: Int): Boolean {
        if (fx < 0.19f && fy < 0.33f) return true      // миникарта
        if (fy < 0.10f) return true                    // верхняя панель
        for (b in Config.hudButtons) {
            val dx = (fx - b.x) * w; val dy = (fy - b.y) * h
            if (Math.hypot(dx.toDouble(), dy.toDouble()) < Config.hudRadius * h) return true
        }
        return false
    }

    fun nearestEnemy(bmp: Bitmap): Enemy? {
        val w = bmp.width; val h = bmp.height
        val cx = Config.heroCenter.x * w; val cy = Config.heroCenter.y * h
        val maxR = w * Config.enemyScanRadius
        var best: Enemy? = null; var bestD = Float.MAX_VALUE
        val step = 6
        var y = (h * 0.1f).toInt()
        while (y < h * 0.95f) {
            var x = (w * 0.05f).toInt()
            while (x < w * 0.97f) {
                if (inHud(x.toFloat() / w, y.toFloat() / h, h, w)) { x += step; continue }
                val c = bmp.getPixel(x, y)
                val r = Color.red(c); val g = Color.green(c); val b = Color.blue(c)
                if (r > 190 && g < 70 && b < 70) {
                    val d = Math.hypot((x - cx).toDouble(), (y - cy).toDouble()).toFloat()
                    if (d in 40f..maxR && d < bestD) { bestD = d; best = Enemy(x.toFloat(), y.toFloat()) }
                }
                x += step
            }
            y += step
        }
        return best
    }

    /** Доля зелёного в полоске HP героя — ориентировочно; регион уточнить по записи. */
    fun heroHpFraction(bmp: Bitmap): Float = 1f
}
