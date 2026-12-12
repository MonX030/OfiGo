package com.ofigo.app.ui.auth

import android.widget.LinearLayout
import com.ofigo.app.data.AppState
import com.ofigo.app.data.DemoData
import com.ofigo.app.ui.BaseActivity
import com.ofigo.app.ui.kit.*

/** Pantalla 8 · "Verifica tu identidad" (código de recuperación). */
class RecoverCodeActivity : BaseActivity() {

    override val requiresSession = false
    private var section: CodeSection? = null

    override fun build() {
        section?.cancel()
        screen("Acceso", "Acceso", centered = true) {
            val c = add(card(), MATCH, WRAP, b = 40)
            c.add(h1("Verifica tu identidad"), WRAP, WRAP)
            c.add(body("Confirma el código antes de cambiar tu contraseña."), MATCH, WRAP, t = 4, b = 18)
            val sent = c.add(vbox(14, 12), MATCH, WRAP)
            sent.background = rounded(Pal.surfaceAlt, dpf(14f))
            sent.add(small("Enviado al correo"), WRAP, WRAP)
            sent.add(txt(AppState.recoveryEmail, 14f, Pal.text, Fonts.bold), WRAP, WRAP, t = 4)
            section = CodeSection(this@RecoverCodeActivity, c as LinearLayout, DemoData.RECOVERY_CODE, "Verificar código") {
                go(NewPasswordActivity::class.java)
            }
        }
    }

    override fun onDestroy() {
        section?.cancel()
        super.onDestroy()
    }
}
