package com.mmbsmm.tgcompose.theme

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private val Context.appearanceStore: DataStore<Preferences> by preferencesDataStore(name = "appearance")

enum class UiStyle(val key: String, val label: String) {
    MD3E("md3e", "Material 3 Expressive"),
    MIUIX("miuix", "Miuix (HyperOS)");
    companion object { fun fromKey(k: String?) = entries.firstOrNull { it.key == k } ?: MD3E }
}

/** Colour source: system Monet (wallpaper), or one of the 7 built-in palettes. */
enum class ColorSource(val key: String, val label: String) {
    MONET("monet", "系统莫奈取色"),
    BUILT_IN("built_in", "内置配色");
    companion object { fun fromKey(k: String?) = entries.firstOrNull { it.key == k } ?: BUILT_IN }
}

data class Appearance(
    val style: UiStyle = UiStyle.MD3E,
    val colorSource: ColorSource = ColorSource.BUILT_IN,
    val palette: BuiltInPalette = BuiltInPalette.CREAM,
    val dark: Boolean = false,
    val followSystemDark: Boolean = true,
    val blendMode: BlendMode = BlendMode.CLASSIC,
) {
    /** Android 12+ (API 31) is required for wallpaper-based dynamic colour. */
    val monetAvailable: Boolean get() = android.os.Build.VERSION.SDK_INT >= 31
    val effectiveMonet: Boolean get() = colorSource == ColorSource.MONET && monetAvailable
}

class AppearanceController(
    private val context: Context,
    private val scope: CoroutineScope,
    initial: Appearance,
) {
    private val _state: MutableState<Appearance> = androidx.compose.runtime.mutableStateOf(initial)
    val state: androidx.compose.runtime.State<Appearance> get() = _state

    fun set(transform: (Appearance) -> Appearance) {
        val next = transform(_state.value)
        _state.value = next
        scope.launch {
            context.appearanceStore.edit { p ->
                p[KEY_STYLE] = next.style.key
                p[KEY_SOURCE] = next.colorSource.key
                p[KEY_PALETTE] = next.palette.key
                p[KEY_DARK] = next.dark
                p[KEY_FOLLOW] = next.followSystemDark
                p[KEY_BLEND] = next.blendMode.name
            }
        }
    }

    companion object {
        val KEY_STYLE = stringPreferencesKey("style")
        val KEY_SOURCE = stringPreferencesKey("color_source")
        val KEY_PALETTE = stringPreferencesKey("palette")
        val KEY_DARK = booleanPreferencesKey("dark")
        val KEY_FOLLOW = booleanPreferencesKey("follow_system_dark")
        val KEY_BLEND = stringPreferencesKey("blend_mode")

        fun flow(context: Context) = context.appearanceStore.data.map { p ->
            Appearance(
                style = UiStyle.fromKey(p[KEY_STYLE]),
                colorSource = ColorSource.fromKey(p[KEY_SOURCE]),
                palette = BuiltInPalette.fromKey(p[KEY_PALETTE]),
                dark = p[KEY_DARK] ?: false,
                followSystemDark = p[KEY_FOLLOW] ?: true,
                blendMode = runCatching { BlendMode.valueOf(p[KEY_BLEND] ?: "CLASSIC") }.getOrDefault(BlendMode.CLASSIC),
            )
        }
    }
}

@Composable
fun rememberAppearanceController(context: Context): AppearanceController {
    val scope = rememberCoroutineScope()
    val initial = remember { Appearance() }
    return remember(context, scope) { AppearanceController(context, scope, initial) }
}
