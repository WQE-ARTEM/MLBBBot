package com.mlbbbot

import android.accessibilityservice.GestureDescription
import kotlinx.coroutines.*

/** Цикл бота: бой против ботов. Меню/результат — позже. */
object BotLoop {
    private var job: Job? = null
    @Volatile var log: (String) -> Unit = {}
    private var lastSkill = 0L
    private var lastSkill2 = 0L
    private var lastDbg = 0L
    private var dbgN = 0
    private var runId = 0

    fun running() = job?.isActive == true
    fun stop() { job?.cancel(); log("стоп") }

    fun start(scope: CoroutineScope) {
        if (running()) return
        runId = (System.currentTimeMillis() / 1000 % 100000).toInt(); dbgN = 0; lastDbg = 0
        job = scope.launch(Dispatchers.Default) {
            log("старт")
            while (isActive) {
                val svc = BotAccessibilityService.instance
                val frame = CaptureService.lastFrame
                if (svc == null) { log("служба спец. возможностей НЕ включена"); delay(1000); continue }
                if (frame == null) { log("нет кадра (захват экрана не запущен)"); delay(1000); continue }
                val w = frame.width.toFloat(); val h = frame.height.toFloat()
                val l = Vision.findLayout(frame)

                // раз в 20 секунд сохраняем кадр для отладки (Загрузки/MLBBBot), до 12 штук
                val now = System.currentTimeMillis()
                if (now - lastDbg > 20000 && dbgN < 12) {
                    lastDbg = now
                    CaptureService.ctx?.let { Util.savePng(it, frame, "dbg_${runId}_${dbgN}") }
                    dbgN++
                }
                if (l == null) { log("кнопка атаки не найдена (не в бою) ${frame.width}x${frame.height}"); delay(800); continue }

                val enemy = Vision.nearestEnemy(frame, l)
                val strokes = mutableListOf<GestureDescription.StrokeDescription>()
                val jx = Config.joystick.x * w; val jy = Config.joystick.y * h
                val rad = Config.joystickRadius * h

                var dx = Config.laneDir.x; var dy = Config.laneDir.y
                if (enemy != null) {
                    val ex = enemy.x - Config.heroCenter.x * w; val ey = enemy.y - Config.heroCenter.y * h
                    val len = Math.hypot(ex.toDouble(), ey.toDouble()).toFloat().coerceAtLeast(1f)
                    val sign = if (len < h * 0.28f) -1f else 1f   // слишком близко — отходим
                    dx = sign * ex / len; dy = sign * ey / len
                }
                val n = Math.hypot(dx.toDouble(), dy.toDouble()).toFloat().coerceAtLeast(0.001f)
                strokes += svc.dragStroke(jx, jy, jx + dx / n * rad, jy + dy / n * rad, 0, Config.tickMs)

                if (enemy != null) {
                    strokes += svc.tapStroke(l.ax, l.ay, 0, 80)
                    val ex = enemy.x - Config.heroCenter.x * w; val ey = enemy.y - Config.heroCenter.y * h
                    val ln = Math.hypot(ex.toDouble(), ey.toDouble()).toFloat().coerceAtLeast(1f)
                    val dr = Config.skillDragRadius * h
                    if (now - lastSkill > Config.skillCooldownMs) {
                        lastSkill = now
                        val (sx, sy) = l.s1()
                        strokes += svc.dragStroke(sx, sy, sx + ex / ln * dr, sy + ey / ln * dr, 100, 150)
                    } else if (now - lastSkill2 > Config.skillCooldownMs) {
                        lastSkill2 = now
                        val (sx, sy) = l.s2()
                        strokes += svc.dragStroke(sx, sy, sx + ex / ln * dr, sy + ey / ln * dr, 100, 150)
                    }
                }
                svc.gesture(strokes)
                log("бой: атака (${l.ax.toInt()},${l.ay.toInt()}), враг: ${if (enemy != null) "да" else "нет"}, жесты ок/сбой: ${BotAccessibilityService.ok}/${BotAccessibilityService.fail}")
                delay(Config.tickMs)
            }
        }
    }
}
