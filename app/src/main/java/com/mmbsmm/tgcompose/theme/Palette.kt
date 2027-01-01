package com.mmbsmm.tgcompose.theme

import androidx.compose.ui.graphics.Color
import kotlin.math.abs

/**
 * The 7 built-in palettes, named after the 7 preset colour schemes
 * (cream / sakura / matcha / ocean / sunset / lavender / oat).
 *
 * paper / paper2 / accent / accent2 / olive / ink / ink2 follow the same
 * seven-role structure as the presets. Concrete hex values were filled in
 * from each preset's paper colour and its described main + secondary accent;
 * adjust them here if you have the original swatch list.
 */
enum class BuiltInPalette(
    val key: String,
    val label: String,
    val paper: Color,
    val paper2: Color,
    val accent: Color,
    val accent2: Color,
    val olive: Color,
    val ink: Color,
    val ink2: Color,
) {
    CREAM("cream", "奶油蓝", Color(0xFFF6EEDF), Color(0xFFFFF9EE), Color(0xFF6E93B8), Color(0xFFE8A87C), Color(0xFFA8B49A), Color(0xFF3A3731), Color(0xFF6E6A61)),
    SAKURA("sakura", "樱花粉", Color(0xFFFBF0EE), Color(0xFFFFF8F6), Color(0xFFE0899E), Color(0xFFB49BD0), Color(0xFFC3A9A6), Color(0xFF40363A), Color(0xFF75676C)),
    MATCHA("matcha", "抹茶绿", Color(0xFFF1EEDC), Color(0xFFFAF8EC), Color(0xFF7D9A6B), Color(0xFFC08B4E), Color(0xFF9AA47C), Color(0xFF35382E), Color(0xFF666B5B)),
    OCEAN("ocean", "海盐蓝", Color(0xFFEEF3F4), Color(0xFFF8FCFD), Color(0xFF4E8FA8), Color(0xFFE8877A), Color(0xFF8BA9A6), Color(0xFF2E3A3D), Color(0xFF5F7074)),
    SUNSET("sunset", "橘子汽水", Color(0xFFFBEEDD), Color(0xFFFFF8EC), Color(0xFFE8823C), Color(0xFFF0C86B), Color(0xFFC2A96B), Color(0xFF43362A), Color(0xFF77685A)),
    LAVENDER("lavender", "薰衣草", Color(0xFFF3EFF6), Color(0xFFFBF8FD), Color(0xFF9A87C4), Color(0xFFDBA0A8), Color(0xFFA79BB4), Color(0xFF383240), Color(0xFF6B6374)),
    OAT("oat", "燕麦极简", Color(0xFFEFEBE4), Color(0xFFF9F6F1), Color(0xFF9C8A6F), Color(0xFF4A4A48), Color(0xFFB3AA9A), Color(0xFF33322F), Color(0xFF6A6862));

    companion object {
        fun fromKey(key: String?): BuiltInPalette = entries.firstOrNull { it.key == key } ?: CREAM
    }
}

/** Colour-blending helpers in the spirit of ColorBlender's Classic / Analogue / Complementary algorithms. */
enum class BlendMode { CLASSIC, ANALOGUE, COMPLEMENTARY, TRIADIC, SPLIT_COMPLEMENTARY, SQUARE }

private fun Color.toHsv(): FloatArray {
    val r = red; val g = green; val b = blue
    val max = maxOf(r, g, b); val min = minOf(r, g, b); val d = max - min
    var h = 0f
    if (d != 0f) h = when (max) {
        r -> ((g - b) / d) % 6f
        g -> (b - r) / d + 2f
        else -> (r - g) / d + 4f
    }
    h = (h * 60f + 360f) % 360f
    return floatArrayOf(h, if (max == 0f) 0f else d / max, max)
}

private fun hsvToColor(h: Float, s: Float, v: Float): Color {
    val hh = ((h % 360f) + 360f) % 360f / 60f
    val i = hh.toInt()
    val f = hh - i
    val p = v * (1f - s); val q = v * (1f - f * s); val t = v * (1f - (1f - f) * s)
    val (r, g, b) = when (i % 6) {
        0 -> Triple(v, t, p); 1 -> Triple(q, v, p); 2 -> Triple(p, v, t)
        3 -> Triple(p, q, v); 4 -> Triple(t, p, v); else -> Triple(v, p, q)
    }
    return Color(r, g, b, 1f)
}

/** Derive a six-swatch harmony from one base colour, like ColorBlender does. */
fun blendPalette(base: Color, mode: BlendMode = BlendMode.CLASSIC): List<Color> {
    val (h, s, v) = base.toHsv()
    val offsets: List<Float> = when (mode) {
        BlendMode.CLASSIC -> listOf(0f, 30f, -30f, 60f, -60f, 180f)
        BlendMode.ANALOGUE -> listOf(0f, 20f, -20f, 40f, -40f, 60f)
        BlendMode.COMPLEMENTARY -> listOf(0f, 20f, 180f, 200f, 160f, -20f)
        BlendMode.TRIADIC -> listOf(0f, 120f, 240f, 20f, 140f, 260f)
        BlendMode.SPLIT_COMPLEMENTARY -> listOf(0f, 150f, 210f, 20f, 170f, 190f)
        BlendMode.SQUARE -> listOf(0f, 90f, 180f, 270f, 45f, 225f)
    }
    return offsets.map { off ->
        val sat = (s * (if (abs(off) > 100f) 0.92f else 1f)).coerceIn(0.18f, 0.85f)
        hsvToColor(h + off, sat, v.coerceIn(0.35f, 0.95f))
    }
}
