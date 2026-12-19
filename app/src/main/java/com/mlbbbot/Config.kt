package com.mlbbbot

/**
 * Все координаты — доли экрана (0..1) в ЛАНДШАФТЕ (Samsung S25 FE ≈ 2340x1080).
 * ПРИМЕРНЫЕ значения: после записи экрана матча их нужно уточнить.
 */
data class P(val x: Float, val y: Float)

object Config {
    // --- бой (откалибровано по записи Samsung S25 FE, 2340x1080) ---
    val heroCenter = P(0.50f, 0.52f)     // где на экране стоит герой
    val joystick = P(0.202f, 0.781f)      // центр джойстика
    const val joystickRadius = 0.085f     // смещение, доля высоты
    val attack = P(0.824f, 0.844f)        // обычная атака (большой меч)
    val skill1 = P(0.708f, 0.875f)
    val skill2 = P(0.752f, 0.698f)
    val skill3 = P(0.836f, 0.583f)        // ульта
    val recall = P(0.508f, 0.896f)        // «Возвращение»
    val heal = P(0.570f, 0.890f)          // «Регенерация»
    val flash = P(0.632f, 0.890f)         // «Вспышка»
    const val skillDragRadius = 0.07f
    val minimapRegion = floatArrayOf(0.035f, 0.01f, 0.183f, 0.31f)
    // Направление «к вражеской башне» (вектор от джойстика). Зависит от стороны карты — уточнить.
    val laneDir = P(1f, -0.6f)
    // Кнопки HUD, вокруг которых красные пиксели не считаем врагами
    val hudButtons = listOf(attack, skill1, skill2, skill3, recall, heal, flash, joystick)
    // Смещения кнопок умений от найденной кнопки атаки, в долях высоты экрана (x тоже в долях высоты)
    val skill1Off = P(-0.262f, 0.031f)
    val skill2Off = P(-0.162f, -0.146f)
    val skill3Off = P(0.027f, -0.261f)
    const val hudRadius = 0.09f           // доля высоты

    // --- пороги ---
    const val tickMs = 350L
    const val skillCooldownMs = 6000L
    const val enemyScanRadius = 0.45f     // доля ширины вокруг героя, где ищем врагов

    // --- меню: последовательность нажатий для старта матча против ботов (заполнить по записи) ---
    val menuTaps: List<P> = emptyList()
    val resultTaps: List<P> = emptyList() // кнопки «продолжить» после боя
}
