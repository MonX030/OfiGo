package com.ofigo.app.ui.client

import com.ofigo.app.R
import com.ofigo.app.data.AppState
import com.ofigo.app.data.DemoData
import com.ofigo.app.ui.BaseActivity
import com.ofigo.app.ui.kit.*
import com.ofigo.app.ui.shared.ChatActivity
import com.ofigo.app.ui.shared.agreedAmount

/** Pantalla 21 · "Propuesta aceptada" (vista del cliente). */
class ProposalAcceptedActivity : BaseActivity() {

    override fun build() {
        val t = DemoData.tech(AppState.acceptedTech)
        screen("Propuesta aceptada", "Tu servicio", bottom = {
            add(primaryButton("Coordinar visita") {
                go(ChatActivity::class.java) { putExtra(ChatActivity.EXTRA_MODE, ChatActivity.MODE_CLIENT) }
            }, MATCH, WRAP)
            add(outlineButton("Volver a mis solicitudes") { backTo(ApplicantsActivity::class.java) }, MATCH, WRAP, t = 12, b = 4)
        }) {
            val a = add(card(), MATCH, WRAP, t = 12, b = 12)
            a.add(pill("ACEPTADA", Pal.tealSoft, Pal.success, R.drawable.ic_check), WRAP, WRAP, b = 14)
            a.add(h2("Elegiste a ${t.name}"), MATCH, WRAP)
            a.add(body(AppState.reqTitle), MATCH, WRAP, t = 8)
            a.add(body("${AppState.reqPlace} · $${agreedAmount()} MXN"), MATCH, WRAP, t = 6)

            val b = add(card(), MATCH, WRAP, b = 8)
            b.add(h3("Siguiente: coordinar la visita"), MATCH, WRAP)
            b.add(body("Acuerda el día, la hora y los materiales con el profesional."), MATCH, WRAP, t = 8)
            b.add(body("La factura estará disponible al finalizar el servicio."), MATCH, WRAP, t = 8)
        }
    }
}
