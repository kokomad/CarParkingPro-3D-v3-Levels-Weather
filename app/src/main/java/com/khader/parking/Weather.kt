package com.khader.parking

/**
 * Automatic weather. Each entry is a *target*; GameView eases every value toward it so changes are smooth.
 * light  = colour multiplier on everything, fogScale = how much the view distance shrinks,
 * fogMix = how strongly the fog/clear colour is pulled toward (fogR,fogG,fogB),
 * rain / snow / dust = HUD particle density (0..1.6), grip = tyre grip (1 = dry road).
 */
enum class Weather(
    val label: String,
    val icon: String,
    val lightR: Float, val lightG: Float, val lightB: Float,
    val fogScale: Float,
    val fogMix: Float,
    val fogR: Float, val fogG: Float, val fogB: Float,
    val rain: Float,
    val snow: Float,
    val dust: Float,
    val lightning: Boolean,
    val grip: Float
) {
    CLEAR("صحو", "☀", 1f, 1f, 1f, 1f, 0f, 0.5f, 0.5f, 0.5f, 0f, 0f, 0f, false, 1f),
    RAIN("مطر", "🌧", 0.74f, 0.80f, 0.90f, 0.75f, 0.50f, 0.30f, 0.34f, 0.40f, 1f, 0f, 0f, false, 0.80f),
    STORM("عاصفة رعدية", "⛈", 0.52f, 0.57f, 0.72f, 0.60f, 0.60f, 0.12f, 0.14f, 0.20f, 1.6f, 0f, 0f, true, 0.68f),
    FOG("ضباب", "🌫", 0.90f, 0.92f, 0.94f, 0.42f, 0.90f, 0.70f, 0.74f, 0.78f, 0f, 0f, 0f, false, 1f),
    SNOW("ثلج", "❄", 0.96f, 0.99f, 1.06f, 0.62f, 0.70f, 0.80f, 0.86f, 0.92f, 0f, 1f, 0f, false, 0.55f),
    SAND("غبار", "🌪", 1.00f, 0.86f, 0.64f, 0.50f, 0.85f, 0.75f, 0.60f, 0.38f, 0f, 0f, 1f, false, 0.90f)
}
