package com.mlbbbot

import kotlinx.coroutines.*

/** Цикл бота: бой против ботов. Меню/результат — по списку нажатий из Config (заполнить по записи). */
object BotLoop {
    private var job: Job? = null
    @Volatile var log: (String) -> Unit = {}
    private var lastSkill = 0L

    fun running() = job?.isActive == true
    fun stop() { job?.cancel(); log("стоп") }

    fun start(scope: CoroutineScope) {
        if (running()) return
        job = scope.launch(Dispatchers.Default) {
            log("старт")
            while (isActive) {
                val svc = BotAccessibilityService.instance
                val frame = CaptureService.lastFrame
                if (svc == null || frame == null) { log("нет службы или кадра"); delay(1000); continue }
                val w = frame.width.toFloat(); val h = frame.height.toFloat()
                fun px(p: P) = Pair(p.x * w, p.y * h)

                if (!Vision.isBattle(frame)) { log("не в бою (меню/выбор героев)"); delay(1000); continue }
                val enemy = Vision.nearestEnemy(frame)
                val strokes = mutableListOf<android.accessibilityservice.GestureDescription.StrokeDescription>()
                val (jx, jy) = px(Config.joystick)
                val rad = Config.joystickRadius * h

                // направление движения: к врагу, если виден (держим дистанцию), иначе по линии
                var dx = Config.laneDir.x; var dy = Config.laneDir.y
                if (enemy != null) {
                    val ex = enemy.x - Config.heroCenter.x * w; val ey = enemy.y - Config.heroCenter.y * h
                    val len = Math.hypot(ex.toDouble(), ey.toDouble()).toFloat().coerceAtLeast(1f)
                    val near = len < h * 0.28f
                    val sign = if (near) -1f else 1f     // слишком близко — отходим (маг)
                    dx = sign * ex / len; dy = sign * ey / len
                }
                val n = Math.hypot(dx.toDouble(), dy.toDouble()).toFloat().coerceAtLeast(0.001f)
                strokes += svc.dragStroke(jx, jy, jx + dx / n * rad, jy + dy / n * rad, 0, Config.tickMs)

                if (enemy != null) {
                    val (ax, ay) = px(Config.attack)
                    strokes += svc.tapStroke(ax, ay, 0, 80)
                    val now = System.currentTimeMillis()
                    if (now - lastSkill > Config.skillCooldownMs) {
                        lastSkill = now
                        val (sx, sy) = px(Config.skill1)
                        val ex = enemy.x - Config.heroCenter.x * w; val ey = enemy.y - Config.heroCenter.y * h
                        val l = Math.hypot(ex.toDouble(), ey.toDouble()).toFloat().coerceAtLeast(1f)
                        val dr = Config.skillDragRadius * h
                        strokes += svc.dragStroke(sx, sy, sx + ex / l * dr, sy + ey / l * dr, 100, 150)
                    }
                }
                svc.gesture(strokes)
                delay(Config.tickMs)
            }
        }
    }
}
