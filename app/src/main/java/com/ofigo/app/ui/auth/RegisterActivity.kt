package com.ofigo.app.ui.auth

import android.text.InputType
import com.ofigo.app.R
import com.ofigo.app.data.AppState
import com.ofigo.app.data.DemoData
import com.ofigo.app.data.Security
import com.ofigo.app.ui.BaseActivity
import com.ofigo.app.ui.kit.*

/** Pantalla 2 · Registro, paso 1 de 3 ("Crea tu cuenta"). */
class RegisterActivity : BaseActivity() {

    override val requiresSession = false

    override fun build() {
        val ctx = this
        lateinit var name: Field
        lateinit var email: Field
        lateinit var phone: Field
        lateinit var pass: Field
        lateinit var terms: CheckRow

        screen("Registro", "Registro · Paso 1 de 3") {
            val c = add(card(), MATCH, WRAP, t = 12, b = 24)
            c.add(h1("Crea tu cuenta"), WRAP, WRAP)
            c.add(body("Completa tus datos."), WRAP, WRAP, t = 4, b = 18)
            name = Field(ctx, "Nombre completo", R.drawable.ic_person, "Nombre y apellido", DemoData.DEMO_NAME,
                InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS or InputType.TYPE_TEXT_VARIATION_PERSON_NAME, maxLength = 60)
            c.add(name.root, MATCH, WRAP, b = 12)
            email = Field(ctx, "Correo electrónico", R.drawable.ic_mail, "nombre@correo.com", DemoData.DEMO_EMAIL,
                InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS, maxLength = 80)
            c.add(email.root, MATCH, WRAP, b = 12)
            phone = Field(ctx, "Teléfono", R.drawable.ic_phone, "+52 55 1234 5678", DemoData.DEMO_PHONE,
                InputType.TYPE_CLASS_PHONE, maxLength = 18)
            c.add(phone.root, MATCH, WRAP, b = 12)
            pass = Field(ctx, "Contraseña", R.drawable.ic_lock, "Al menos 8 caracteres", DemoData.DEMO_PASSWORD,
                password = true, maxLength = 64)
            c.add(pass.root, MATCH, WRAP, b = 8)
            // Medidor de seguridad: se actualiza en vivo mientras se escribe la contraseña.
            c.add(PasswordStrengthMeter(ctx, pass).root, MATCH, WRAP, b = 12)
            terms = CheckRow(ctx, "Acepto términos y privacidad.", checked = true)
            c.add(terms.root, MATCH, WRAP)
            val termsError = c.add(txt("", 12f, Pal.error, Fonts.medium), MATCH, WRAP)
            termsError.visibility = android.view.View.GONE

            c.add(primaryButton("Registrarme") {
                hideKeyboard()
                val checks = listOf(
                    name.setError(Security.name(name.text)),
                    email.setError(Security.email(email.text)),
                    phone.setError(Security.phone(phone.text)),
                    pass.setError(Security.password(pass.text))
                )
                termsError.text = "Debes aceptar los términos y la privacidad para continuar."
                termsError.visibility = if (terms.checked) android.view.View.GONE else android.view.View.VISIBLE
                if (checks.all { it } && terms.checked) {
                    AppState.savePendingRegistration(name.text, email.text, phone.text, pass.text)
                    go(VerifyAccountActivity::class.java)
                }
            }, MATCH, WRAP, t = 14)
            c.add(textWithLink("¿Ya tienes cuenta?", "Iniciar sesión") { finish() }, MATCH, WRAP, t = 4)
        }
    }
}
