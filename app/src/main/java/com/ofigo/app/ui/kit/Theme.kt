package com.ofigo.app.ui.kit

import android.content.Context
import android.content.res.Configuration
import android.graphics.Typeface
import com.ofigo.app.data.AppState

/**
 * Colores de la app tomados del diseño de Figma (modo claro) y su versión oscura.
 * Todas las pantallas leen sus colores de aquí, por eso el cambio de apariencia es inmediato.
 */
object Pal {
    var dark = false
        private set

    fun resolve(context: Context) {
        dark = when (AppState.themeMode) {
            AppState.THEME_DARK -> true
            AppState.THEME_AUTO -> (context.resources.configuration.uiMode and
                    Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
            else -> false
        }
    }

    private fun c(light: Long, night: Long) = (if (dark) night else light).toInt()

    val bg get() = c(0xFFF2F6FA, 0xFF0B1220)
    val surface get() = c(0xFFFFFFFF, 0xFF162033)
    val surfaceAlt get() = c(0xFFF1F5F9, 0xFF1E293B)
    val text get() = c(0xFF1E293B, 0xFFF1F5F9)
    val text2 get() = c(0xFF475569, 0xFFCBD5E1)
    val muted get() = c(0xFF64748B, 0xFF94A3B8)
    val border get() = c(0xFFCBD5E1, 0xFF334155)
    val divider get() = c(0xFFE2E8F0, 0xFF243247)
    val primary get() = c(0xFF2D68CC, 0xFF5B8DEF)
    val onPrimary get() = c(0xFFFFFFFF, 0xFFFFFFFF)
    val primarySoft get() = c(0xFFE8F0FC, 0xFF1C2F52)
    val primaryChip get() = c(0xFFD4E0F3, 0xFF23406E)
    val teal get() = c(0xFF1F8A70, 0xFF5EE0C0)
    val tealSoft get() = c(0xFFDFF5ED, 0xFF123B36)
    val success get() = c(0xFF15803D, 0xFF4ADE80)
    val error get() = c(0xFFDC2626, 0xFFF87171)
    val errorSoft get() = c(0xFFFEE2E2, 0xFF3B1518)
    val warning get() = c(0xFFB45309, 0xFFFBBF24)
    val star get() = c(0xFFF5A524, 0xFFFBBF24)
    val blob1 get() = c(0xFFD4E0F3, 0xFF14223A)
    val blob2 get() = c(0xFFB7D7E9, 0xFF132A3A)
    val blob3 get() = c(0xFFC1EDE3, 0xFF0F2E2A)
    val skeleton get() = c(0xFFE2E8F0, 0xFF243247)
    val bubbleIn get() = c(0xFFFFFFFF, 0xFF1E293B)
}

/** Tipografía Inter (incluida en assets/fonts, licencia SIL OFL). */
object Fonts {
    lateinit var regular: Typeface
    lateinit var medium: Typeface
    lateinit var semibold: Typeface
    lateinit var bold: Typeface

    fun load(context: Context) {
        fun f(name: String) = try {
            Typeface.createFromAsset(context.assets, "fonts/$name.otf")
        } catch (e: Exception) {
            Typeface.DEFAULT
        }
        regular = f("Inter-Regular")
        medium = f("Inter-Medium")
        semibold = f("Inter-SemiBold")
        bold = f("Inter-Bold")
    }
}
