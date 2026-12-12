package com.ofigo.app.ui.auth

import android.os.CountDownTimer
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import com.ofigo.app.ui.BaseActivity
import com.ofigo.app.ui.kit.*

/**
 * Bloque de verificación con código de 6 dígitos (registro y recuperación de acceso).
 * Reglas:
 *  - El código debe tener 6 dígitos.
 *  - Se permiten 3 intentos; después el botón se bloquea 30 segundos.
 *  - "Reenviar" muestra de nuevo el código de ejemplo y se puede usar cada 30 segundos.
 * No se envía ningún correo ni SMS: el código de ejemplo se muestra en pantalla.
 */
class CodeSection(
    private val activity: BaseActivity,
    parent: LinearLayout,
    private val expected: String,
    buttonText: String,
    private val onSuccess: () -> Unit
) {
    private val code = CodeInputView(activity)
    private val error: TextView
    private val button: TextView
    private val resend: LinearLayout
    private var attempts = 0
    private var locked = false
    private var timer: CountDownTimer? = null
    private var resendTimer: CountDownTimer? = null

    init {
        with(activity) {
            parent.add(txt("Código de 6 dígitos", 13f, Pal.text, Fonts.medium), WRAP, WRAP, t = 20, b = 8)
            parent.add(code, MATCH, WRAP)
            parent.add(small("Código de ejemplo: $expected"), WRAP, WRAP, t = 8)
            error = parent.add(txt("", 12f, Pal.error, Fonts.medium), MATCH, WRAP, t = 6)
            error.visibility = View.GONE
            button = parent.add(primaryButton(buttonText) { submit() }, MATCH, WRAP, t = 20)
            resend = parent.add(textWithLink("¿No recibiste el código?", "Reenviar") { resend() }, MATCH, WRAP, t = 4)
        }
        code.onChange = {
            if (error.visibility == View.VISIBLE && !locked) { error.visibility = View.GONE; code.error = false }
        }
    }

    private fun showError(msg: String) {
        error.text = msg
        error.visibility = View.VISIBLE
        code.error = true
    }

    private fun submit() {
        if (locked) return
        activity.hideKeyboard()
        val value = code.value
        if (value.length < 6) {
            showError("Escribe los 6 dígitos del código.")
            return
        }
        if (value == expected) {
            onSuccess()
            return
        }
        attempts++
        if (attempts >= 3) {
            lock()
        } else {
            val left = 3 - attempts
            showError("El código no es correcto. Te ${if (left == 1) "queda 1 intento" else "quedan $left intentos"}.")
            code.clear()
        }
    }

    private fun lock() {
        locked = true
        code.isEnabled = false
        button.setPrimaryEnabled(false)
        showError("Demasiados intentos. Espera 30 segundos para intentar de nuevo.")
        timer = object : CountDownTimer(30_000, 1_000) {
            override fun onTick(ms: Long) {
                button.text = "Espera ${(ms / 1000) + 1} s"
            }
            override fun onFinish() {
                locked = false
                attempts = 0
                code.isEnabled = true
                code.error = false
                code.clear()
                button.setPrimaryEnabled(true)
                button.text = "Intentar de nuevo"
                error.visibility = View.GONE
            }
        }.start()
    }

    private fun resend() {
        activity.toast("Código reenviado. Código de ejemplo: $expected")
        val label = (resend.getChildAt(1) as TextView)
        resend.isEnabled = false
        label.isEnabled = false
        resendTimer = object : CountDownTimer(30_000, 1_000) {
            override fun onTick(ms: Long) {
                label.text = "Reenviar en ${(ms / 1000) + 1} s"
                label.setTextColor(Pal.muted)
            }
            override fun onFinish() {
                label.text = "Reenviar"
                label.setTextColor(Pal.primary)
                label.isEnabled = true
                resend.isEnabled = true
            }
        }.start()
    }

    fun cancel() {
        timer?.cancel()
        resendTimer?.cancel()
    }

    init {
        resend.gravity = Gravity.CENTER
    }
}
