package com.ofigo.app.ui.auth

import android.view.Gravity
import com.ofigo.app.data.AppState
import com.ofigo.app.ui.BaseActivity
import com.ofigo.app.ui.kit.*

/** Pantalla 10 · "Contraseña actualizada". */
class PasswordUpdatedActivity : BaseActivity() {

    override val requiresSession = false

    override fun build() {
        screen("Acceso", "Acceso", centered = true) {
            val c = add(card(24), MATCH, WRAP, b = 40)
            c.gravity = Gravity.CENTER_HORIZONTAL
            c.add(successBadge(64), dp(64), dp(64), b = 20)
            c.add(h1("Contraseña actualizada").apply { gravity = Gravity.CENTER }, MATCH, WRAP)
            c.add(body("Tu contraseña se guardó. Ya puedes volver a entrar de forma segura.").apply { gravity = Gravity.CENTER },
                MATCH, WRAP, t = 6, b = 24)
            c.add(txt("Cuenta recuperada", 14f, Pal.text, Fonts.semibold).apply { gravity = Gravity.CENTER }, MATCH, WRAP)
            c.add(small(AppState.accountEmail).apply { gravity = Gravity.CENTER }, MATCH, WRAP, t = 4, b = 24)
            c.add(primaryButton("Iniciar sesión") { goClear(LoginActivity::class.java) }, MATCH, WRAP)
        }
    }

    @Deprecated("Compatibilidad con Android 7 a 12")
    override fun onBackPressed() {
        goClear(LoginActivity::class.java)
    }
}
