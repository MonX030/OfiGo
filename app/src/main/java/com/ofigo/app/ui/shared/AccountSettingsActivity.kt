package com.ofigo.app.ui.shared

import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import com.ofigo.app.R
import com.ofigo.app.data.AppState
import com.ofigo.app.ui.BaseActivity
import com.ofigo.app.ui.auth.LoginActivity
import com.ofigo.app.ui.kit.*

/** Pantalla 38 · "Cuenta y apariencia" (rol de la cuenta, modo claro/oscuro y cerrar sesión). */
class AccountSettingsActivity : BaseActivity() {

    private var roleAtOpen: String? = null

    override fun build() {
        if (roleAtOpen == null) roleAtOpen = AppState.role
        screen("Cuenta y apariencia", "Preferencias", bottom = {
            add(primaryButton("Volver al inicio de mi rol") { goRoleHome() }, MATCH, WRAP)
            add(dangerButton("Cerrar sesión") {
                confirm("Cerrar sesión", "¿Quieres salir de tu cuenta en este teléfono?", "Cerrar sesión") {
                    AppState.logout()
                    goClear(LoginActivity::class.java)
                }
            }, MATCH, WRAP, t = 12, b = 4)
        }) {
            val a = add(card(), MATCH, WRAP, t = 12, b = 12)
            a.add(h3("Tu cuenta OfiGo").apply { textSize = 18f }, WRAP, WRAP)
            a.add(body("Puedes cambiar entre Cliente y Trabajador para revisar ambos flujos.").apply { textSize = 13f }, MATCH, WRAP, t = 8)
            a.add(txt("Rol de la cuenta", 13f, Pal.text, Fonts.semibold), WRAP, WRAP, t = 12, b = 8)
            val roles = a.add(hbox(), MATCH, WRAP)
            roles.add(roleButton("Cliente", AppState.ROLE_CLIENT), 0, WRAP, 1f, r = 5)
            roles.add(roleButton("Trabajador", AppState.ROLE_WORKER), 0, WRAP, 1f, l = 5)

            val b = add(card(), MATCH, WRAP, b = 12)
            b.add(h3("Apariencia").apply { textSize = 18f }, WRAP, WRAP)
            b.add(body("Elige el modo visual de la app: tu preferencia se mantiene activa.").apply { textSize = 13f }, MATCH, WRAP, t = 6, b = 12)
            listOf(AppState.THEME_LIGHT to "Claro", AppState.THEME_DARK to "Oscuro", AppState.THEME_AUTO to "Automático").forEach { (mode, label) ->
                b.add(themeOption(mode, label), MATCH, WRAP, b = 8)
            }
        }
    }

    private fun roleButton(label: String, role: String): TextView {
        val on = AppState.role == role
        return txt(label, 14f, Pal.primary, if (on) Fonts.semibold else Fonts.medium).apply {
            gravity = Gravity.CENTER
            minHeight = dp(44)
            background = if (on) rounded(Pal.primarySoft, dpf(22f), Pal.primary, dp(2))
            else rounded(Pal.surface, dpf(22f), Pal.border, dp(1))
            setTextColor(if (on) Pal.primary else Pal.text2)
            contentDescription = "$label${if (on) ", seleccionado" else ""}"
            isClickable = true
            setOnClickListener {
                if (!on) {
                    AppState.role = role
                    toast("Ahora usas OfiGo como $label.")
                    build()
                }
            }
        }
    }

    private fun themeOption(mode: Int, label: String): LinearLayout {
        val on = AppState.themeMode == mode
        val r = hbox(16, 0)
        r.minimumHeight = dp(44)
        r.background = rounded(if (on) Pal.primarySoft else Pal.surface, dpf(22f), Pal.primary, dp(if (on) 2 else 1))
        r.isClickable = true
        r.contentDescription = "$label${if (on) ", seleccionado" else ""}"
        r.add(txt(label, 14f, Pal.primary, Fonts.semibold), 0, WRAP, 1f)
        if (on) r.add(icon(R.drawable.ic_check, Pal.primary, 20), WRAP, WRAP)
        r.setOnClickListener {
            if (!on) {
                AppState.themeMode = mode
                Pal.resolve(this)
                recreate()
            }
        }
        return r
    }

    @Deprecated("Compatibilidad con Android 7 a 12")
    override fun onBackPressed() {
        // Si cambió el rol, regresar llevaría a pantallas del otro rol: se abre el inicio del rol nuevo.
        if (roleAtOpen != null && roleAtOpen != AppState.role) goRoleHome()
        else super.onBackPressed()
    }
}
