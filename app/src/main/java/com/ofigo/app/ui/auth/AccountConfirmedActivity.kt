package com.ofigo.app.ui.auth

import android.view.Gravity
import com.ofigo.app.data.AppState
import com.ofigo.app.ui.BaseActivity
import com.ofigo.app.ui.kit.*

/** Pantalla 5 · Registro, paso 3 de 3 ("¡Cuenta confirmada!"). */
class AccountConfirmedActivity : BaseActivity() {

    override val requiresSession = false

    override fun build() {
        screen("Cuenta confirmada", "Registro · Paso 3 de 3") {
            val c = add(card(24), MATCH, WRAP, t = 40, b = 24)
            c.gravity = Gravity.CENTER_HORIZONTAL
            c.add(successBadge(64), dp(64), dp(64), b = 20)
            c.add(h1("¡Cuenta confirmada!").apply { gravity = Gravity.CENTER }, MATCH, WRAP)
            c.add(body("Tu cuenta ya está verificada. Solo falta elegir cómo quieres usar OfiGo.").apply { gravity = Gravity.CENTER },
                MATCH, WRAP, t = 6, b = 24)
            c.add(txt(AppState.accountName, 14f, Pal.text, Fonts.semibold).apply { gravity = Gravity.CENTER }, MATCH, WRAP)
            c.add(small(AppState.accountEmail).apply { gravity = Gravity.CENTER }, MATCH, WRAP, t = 4, b = 24)
            c.add(primaryButton("Elegir tipo de cuenta") {
                AppState.login(AppState.remember)
                goClear(RoleSelectActivity::class.java)
            }, MATCH, WRAP)
            c.add(outlineButton("Ir a iniciar sesión") { goClear(LoginActivity::class.java) }, MATCH, WRAP, t = 12)
        }
    }

    @Deprecated("Compatibilidad con Android 7 a 12")
    override fun onBackPressed() {
        goClear(LoginActivity::class.java)
    }
}
