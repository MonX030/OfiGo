package com.ofigo.app.ui.worker

import android.view.Gravity
import com.ofigo.app.R
import com.ofigo.app.data.AppState
import com.ofigo.app.data.ChatMessage
import com.ofigo.app.data.DemoData
import com.ofigo.app.data.Security
import com.ofigo.app.ui.BaseActivity
import com.ofigo.app.ui.kit.*
import com.ofigo.app.ui.shared.jobCard
import com.ofigo.app.ui.shared.visitInfo
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Pantalla 32 · "Confirmar dirección" (pedir la dirección exacta por mensaje). */
class ConfirmAddressActivity : BaseActivity() {

    override fun build() {
        val job = DemoData.job(AppState.proposalJob)
        val first = job.clientName.substringBefore(" ")
        lateinit var msg: Field
        screen("Confirmar dirección", "Tu visita", bottom = {
            add(primaryButton("Enviar mensaje", arrow = true) {
                hideKeyboard()
                if (!msg.setError(Security.text(msg.text, 10, 500, "el mensaje"))) return@primaryButton
                val time = SimpleDateFormat("H:mm", Locale.getDefault()).format(Date())
                AppState.addMessage(ChatMessage(false, msg.text.trim(), time))
                AppState.addressRequested = true
                toast("Mensaje enviado a $first.")
                finish()
            }, MATCH, WRAP)
            add(small("El mensaje aún no se ha enviado.").apply { gravity = Gravity.CENTER }, MATCH, WRAP, t = 8)
        }) {
            add(jobCard(job, "Tu propuesta aceptada", "$${AppState.proposalAmount} MXN"), MATCH, WRAP, t = 12, b = 12)
            add(visitInfo(), MATCH, WRAP, b = 16)
            add(h3("Pide la dirección").apply { textSize = 18f }, WRAP, WRAP)
            add(body("Pide a $first la dirección exacta antes de ir."), MATCH, WRAP, t = 4, b = 10)
            val st = add(hbox(), MATCH, WRAP, b = 14)
            st.add(icon(R.drawable.ic_pin, Pal.text2, 16), WRAP, WRAP, r = 6)
            st.add(small("Dirección exacta por confirmar"), 0, WRAP, 1f)
            st.add(pill("Pendiente", Pal.surfaceAlt, Pal.text2), WRAP, WRAP)
            msg = Field(this@ConfirmAddressActivity, "Mensaje para $first", hint = "Escribe tu mensaje",
                initial = "¡Hola, $first! Para la visita del jueves a las 16:00, ¿me compartes la calle, el número y alguna referencia para llegar? ¡Gracias!",
                multiline = true, maxLength = 500, helper = "Puedes editar el mensaje antes de enviarlo.", counter = true)
            add(msg.root, MATCH, WRAP, b = 8)
        }
    }
}
