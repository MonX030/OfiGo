package com.ofigo.app.ui.auth

import android.text.InputType
import android.view.Gravity
import android.widget.ImageView
import com.ofigo.app.R
import com.ofigo.app.data.AppState
import com.ofigo.app.data.DemoData
import com.ofigo.app.data.Security
import com.ofigo.app.ui.BaseActivity
import com.ofigo.app.ui.kit.*

/** Pantalla 1 · Inicio de sesión ("Bienvenido de nuevo"). Es la pantalla que abre la app. */
class LoginActivity : BaseActivity() {

    override val requiresSession = false

    override fun build() {
        // Con "Recordarme" activo, la sesión se conserva y se entra directo al inicio del rol.
        if (AppState.sessionActive) {
            if (AppState.role.isEmpty()) goClear(RoleSelectActivity::class.java) else goRoleHome()
            finish()
            return
        }

        lateinit var user: Field
        lateinit var pass: Field
        lateinit var remember: CheckRow

        screen(centered = true) {
            val logo = ImageView(this@LoginActivity)
            logo.setImageResource(R.drawable.logo_ofigo)
            logo.adjustViewBounds = true
            logo.contentDescription = "OfiGo"
            val logoRow = add(hbox(), MATCH, WRAP, b = 36)
            logoRow.gravity = Gravity.CENTER
            logoRow.add(logo, WRAP, dp(44))

            val c = add(card(), MATCH, WRAP, b = 24)
            c.add(h1("Bienvenido de nuevo"), WRAP, WRAP)
            c.add(body("Entra y continúa con tus trabajos."), WRAP, WRAP, t = 4, b = 18)

            val demoPassword = AppState.checkCredentials(AppState.accountEmail, DemoData.DEMO_PASSWORD)
            user = Field(this@LoginActivity, "Correo o usuario", R.drawable.ic_mail, "nombre@correo.com",
                AppState.accountEmail, InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS, maxLength = 80)
            c.add(user.root, MATCH, WRAP, b = 14)
            pass = Field(this@LoginActivity, "Contraseña", R.drawable.ic_lock, "Tu contraseña",
                if (demoPassword) DemoData.DEMO_PASSWORD else "", password = true, maxLength = 64)
            c.add(pass.root, MATCH, WRAP, b = 10)

            val row = c.add(hbox(), MATCH, WRAP)
            remember = CheckRow(this@LoginActivity, "Recordarme", checked = AppState.remember)
            row.add(remember.root, 0, WRAP, 1f)
            row.add(link("¿Olvidaste tu contraseña?", 12f) { go(RecoverAccessActivity::class.java) }, WRAP, WRAP)

            c.add(primaryButton("Entrar") { submit(user, pass, remember) }, MATCH, WRAP, t = 14)
            c.add(outlineButton("Crear cuenta") { go(RegisterActivity::class.java) }, MATCH, WRAP, t = 12)
            c.add(small("Datos de ejemplo para probar el recorrido.").apply { gravity = Gravity.CENTER }, MATCH, WRAP, t = 14)
        }
    }

    private fun submit(user: Field, pass: Field, remember: CheckRow) {
        hideKeyboard()
        val now = System.currentTimeMillis()
        if (AppState.loginLockedUntil > now) {
            val s = ((AppState.loginLockedUntil - now) / 1000) + 1
            pass.setError("Demasiados intentos. Espera $s segundos.")
            return
        }
        val okUser = user.setError(Security.emailOrUser(user.text))
        val okPass = pass.setError(if (pass.text.isEmpty()) "Escribe tu contraseña." else null)
        if (!okUser || !okPass) return

        if (!AppState.checkCredentials(user.text, pass.text)) {
            AppState.failedLogins = AppState.failedLogins + 1
            val left = 5 - AppState.failedLogins
            if (left <= 0) {
                AppState.loginLockedUntil = now + 30_000
                AppState.failedLogins = 0
                pass.setError("Demasiados intentos. Espera 30 segundos.")
            } else {
                pass.setError("Correo o contraseña incorrectos. Intentos restantes: $left.")
            }
            return
        }
        AppState.login(remember.checked)
        if (AppState.role.isEmpty()) goClear(RoleSelectActivity::class.java) else goRoleHome()
    }
}
