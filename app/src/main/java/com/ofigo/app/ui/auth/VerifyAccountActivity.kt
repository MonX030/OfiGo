package com.ofigo.app.ui.auth

import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import com.ofigo.app.data.AppState
import com.ofigo.app.data.DemoData
import com.ofigo.app.ui.BaseActivity
import com.ofigo.app.ui.kit.*

/**
 * Pantallas 3 y 4 · Verificación, paso 2 de 3.
 * Una sola pantalla con dos pestañas: "Correo" y "Teléfono".
 */
class VerifyAccountActivity : BaseActivity() {

    override val requiresSession = false
    private var byPhone = false
    private var section: CodeSection? = null

    override fun build() {
        section?.cancel()
        screen("Verificación", "Verificación · Paso 2 de 3") {
            val c = add(card(), MATCH, WRAP, t = 40, b = 24)

            // Selector Correo / Teléfono
            val seg = c.add(hbox(4, 4), MATCH, WRAP, b = 24)
            seg.background = rounded(Pal.surfaceAlt, dpf(22f))
            fun tab(label: String, on: Boolean, click: () -> Unit): TextView = txt(label, 14f, if (on) Pal.primary else Pal.text2,
                if (on) Fonts.semibold else Fonts.regular).apply {
                gravity = Gravity.CENTER
                minHeight = dp(40)
                background = if (on) rounded(Pal.surface, dpf(20f)) else null
                isClickable = true
                setOnClickListener { click() }
            }
            seg.add(tab("Correo", !byPhone) { if (byPhone) { byPhone = false; build() } }, 0, WRAP, 1f)
            seg.add(tab("Teléfono", byPhone) { if (!byPhone) { byPhone = true; build() } }, 0, WRAP, 1f)

            c.add(h1("Confirma tu cuenta"), WRAP, WRAP)
            c.add(body("Confirma tu correo o teléfono."), WRAP, WRAP, t = 4, b = 24)
            c.add(small(if (byPhone) "Enviado por SMS a" else "Enviado al correo"), WRAP, WRAP)
            c.add(txt(if (byPhone) AppState.pendingPhone else AppState.pendingEmail, 14f, Pal.text, Fonts.bold), WRAP, WRAP, t = 6)

            section = CodeSection(this@VerifyAccountActivity, c as LinearLayout, DemoData.ACCOUNT_CODE, "Confirmar cuenta") {
                AppState.confirmPendingRegistration()
                goClear(AccountConfirmedActivity::class.java)
            }
        }
    }

    override fun onDestroy() {
        section?.cancel()
        super.onDestroy()
    }
}
