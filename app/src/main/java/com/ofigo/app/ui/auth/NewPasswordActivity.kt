package com.ofigo.app.ui.auth

import android.view.Gravity
import com.ofigo.app.R
import com.ofigo.app.data.AppState
import com.ofigo.app.data.Security
import com.ofigo.app.ui.BaseActivity
import com.ofigo.app.ui.kit.*

/** Pantalla 9 · "Nueva contraseña". */
class NewPasswordActivity : BaseActivity() {

    override val requiresSession = false

    override fun build() {
        lateinit var p1: Field
        lateinit var p2: Field
        screen("Acceso", "Acceso", centered = true) {
            val c = add(card(), MATCH, WRAP, b = 40)
            c.add(h1("Nueva contraseña"), WRAP, WRAP)
            c.add(body("Elige una contraseña segura y repítela para confirmar el cambio."), MATCH, WRAP, t = 4, b = 18)
            p1 = Field(this@NewPasswordActivity, "Nueva contraseña", R.drawable.ic_lock, "Nueva contraseña", password = true, maxLength = 64)
            c.add(p1.root, MATCH, WRAP, b = 8)
            // Medidor de seguridad: se actualiza en vivo mientras se escribe la nueva contraseña.
            c.add(PasswordStrengthMeter(this@NewPasswordActivity, p1).root, MATCH, WRAP, b = 12)
            p2 = Field(this@NewPasswordActivity, "Confirmar contraseña", R.drawable.ic_lock, "Repite la contraseña", password = true,
                maxLength = 64, helper = "Al menos 8 caracteres, con letras y números.")
            c.add(p2.root, MATCH, WRAP)
            c.add(primaryButton("Guardar cambios") {
                hideKeyboard()
                val ok1 = p1.setError(Security.password(p1.text))
                val ok2 = p2.setError(when {
                    p2.text.isEmpty() -> "Repite la contraseña."
                    p2.text != p1.text -> "Las contraseñas no coinciden."
                    else -> null
                })
                if (ok1 && ok2) {
                    AppState.changePassword(p1.text)
                    AppState.logout()
                    goClear(PasswordUpdatedActivity::class.java)
                }
            }, MATCH, WRAP, t = 18)
            c.add(link("Cancelar y volver al inicio") { goClear(LoginActivity::class.java) }.apply { gravity = Gravity.CENTER },
                MATCH, WRAP, t = 6)
        }
    }
}
