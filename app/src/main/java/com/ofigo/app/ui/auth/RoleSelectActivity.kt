package com.ofigo.app.ui.auth

import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import com.ofigo.app.R
import com.ofigo.app.data.AppState
import com.ofigo.app.ui.BaseActivity
import com.ofigo.app.ui.kit.*

/** Pantalla 6 · "¿Cómo deseas usar OfiGo?" (elegir rol: cliente o trabajador). */
class RoleSelectActivity : BaseActivity() {

    private var choice = ""

    override fun build() {
        if (choice.isEmpty()) choice = AppState.role.ifEmpty { AppState.ROLE_CLIENT }

        val header = hbox(16, 14)
        val back = FrameLayout(this)
        back.background = oval(Pal.surface)
        back.contentDescription = "Regresar"
        back.isClickable = true
        back.setOnClickListener { onBackPressed() }
        back.addView(icon(R.drawable.ic_back, Pal.text, 22), FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER))
        header.add(back, dp(40), dp(40))
        val logo = ImageView(this)
        logo.setImageResource(R.drawable.logo_ofigo)
        logo.adjustViewBounds = true
        logo.contentDescription = "OfiGo"
        val mid = header.add(hbox(), 0, WRAP, 1f)
        mid.gravity = Gravity.CENTER
        mid.add(logo, WRAP, dp(30))
        header.add(space(), dp(40), 1)

        screen(header = header, bottom = {
            add(primaryButton("Continuar") {
                AppState.role = choice
                goRoleHome()
            }, MATCH, WRAP, b = 6)
        }) {
            add(txt("¿Cómo deseas usar\nOfiGo?", 26f, Pal.text, Fonts.bold, 2f), WRAP, WRAP, t = 16)
            add(body("Elige una opción para continuar."), WRAP, WRAP, t = 6, b = 22)
            add(option(AppState.ROLE_CLIENT, R.drawable.ic_home, "Busco un servicio",
                "Publica lo que necesitas y recibe cotizaciones de técnicos verificados."), MATCH, WRAP, b = 14)
            add(option(AppState.ROLE_WORKER, R.drawable.ic_work, "Ofrezco mis servicios",
                "Encuentra trabajos cerca de ti y envía propuestas."), MATCH, WRAP)
        }
    }

    private fun option(role: String, ic: Int, title: String, desc: String): LinearLayout {
        val on = choice == role
        val c = vbox(18, 18)
        c.background = rounded(if (on) Pal.primarySoft else Pal.surface, dpf(18f), if (on) Pal.primary else Pal.divider, dp(if (on) 2 else 1))
        c.isClickable = true
        c.contentDescription = "$title. ${if (on) "Seleccionado" else "No seleccionado"}"
        c.setOnClickListener { choice = role; build() }
        val top = c.add(hbox(), MATCH, WRAP)
        top.add(iconTile(ic, 36, Pal.primaryChip, Pal.primary), WRAP, WRAP)
        top.add(space(), 0, 1, 1f)
        val radio = View(this)
        // Botón de opción: anillo azul con punto central cuando está elegido.
        radio.background = if (on) android.graphics.drawable.LayerDrawable(arrayOf(
            oval(Pal.primary), oval(Pal.surface), oval(Pal.primary))).apply {
            setLayerInset(1, dp(2), dp(2), dp(2), dp(2))
            setLayerInset(2, dp(6), dp(6), dp(6), dp(6))
        } else rounded(Pal.surface, dpf(11f), Pal.border, dp(2))
        top.add(radio, dp(22), dp(22))
        c.add(txt(title, 16f, Pal.text, Fonts.bold), WRAP, WRAP, t = 14)
        c.add(body(desc).apply { textSize = 13f }, MATCH, WRAP, t = 4)
        return c
    }
}
