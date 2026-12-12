package com.ofigo.app.ui.auth

import android.text.InputType
import android.view.Gravity
import com.ofigo.app.R
import com.ofigo.app.data.AppState
import com.ofigo.app.data.Security
import com.ofigo.app.ui.BaseActivity
import com.ofigo.app.ui.kit.*

/** Pantalla 7 · "Recupera tu acceso" (pedir código por correo). */
class RecoverAccessActivity : BaseActivity() {

    override val requiresSession = false

    override fun build() {
        lateinit var email: Field
        screen("Acceso", "Acceso", centered = true) {
            val c = add(card(), MATCH, WRAP, b = 40)
            c.add(h1("Recupera tu acceso"), WRAP, WRAP)
            c.add(body("Te enviaremos un código para comprobar que esta cuenta es tuya."), MATCH, WRAP, t = 4, b = 18)
            email = Field(this@RecoverAccessActivity, "Correo electrónico", R.drawable.ic_mail, "nombre@correo.com",
                AppState.accountEmail, InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,
                maxLength = 80, helper = "Usa el correo con el que te registraste en OfiGo.")
            c.add(email.root, MATCH, WRAP)
            c.add(primaryButton("Enviar código") {
                hideKeyboard()
                if (!email.setError(Security.email(email.text))) return@primaryButton
                if (!AppState.hasAccount(email.text)) {
                    email.setError("No encontramos una cuenta con ese correo.")
                    return@primaryButton
                }
                AppState.recoveryEmail = email.text.trim().lowercase()
                go(RecoverCodeActivity::class.java)
            }, MATCH, WRAP, t = 18)
            c.add(link("Volver a iniciar sesión") { finish() }.apply { gravity = Gravity.CENTER }, MATCH, WRAP, t = 6)
        }
    }
}
