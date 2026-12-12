package com.ofigo.app.ui.client

import com.ofigo.app.data.AppState
import com.ofigo.app.data.DemoData
import com.ofigo.app.ui.BaseActivity
import com.ofigo.app.ui.kit.*
import com.ofigo.app.ui.shared.InvoiceActivity
import com.ofigo.app.ui.shared.agreedAmount

/** Pantalla 22 · "Visita confirmada" (vista del cliente). */
class VisitConfirmedActivity : BaseActivity() {

    override fun onRefresh() = build()

    override fun build() {
        val t = DemoData.tech(AppState.acceptedTech)
        val trade = DemoData.tradeFor(t)
        screen("Visita confirmada", "Tu servicio", bottom = {
            if (!AppState.jobFinished) {
                add(primaryButton("Confirmar trabajo finalizado") {
                    confirm("Confirmar trabajo finalizado",
                        "Confirma únicamente si ya recibiste el servicio. Después podrás calificarlo y consultar la factura.",
                        "Confirmar") {
                        AppState.jobFinished = true
                        go(RateJobActivity::class.java)
                    }
                }, MATCH, WRAP)
            } else {
                add(primaryButton("Calificar servicio") { go(RateJobActivity::class.java) }, MATCH, WRAP)
                add(outlineButton("Consultar factura") { go(InvoiceActivity::class.java) }, MATCH, WRAP, t = 12)
            }
            add(outlineButton("Volver al servicio") { finish() }, MATCH, WRAP, t = 12, b = 4)
        }) {
            val a = add(card(), MATCH, WRAP, t = 12, b = 12)
            a.add(pill(if (AppState.jobFinished) "FINALIZADO" else "CONFIRMADA", Pal.tealSoft, Pal.success), WRAP, WRAP, b = 12)
            a.add(h2(DemoData.VISIT_LABEL), WRAP, WRAP)
            a.add(body("${t.name} · $trade"), MATCH, WRAP, t = 6)
            a.add(body(AppState.reqTitle), MATCH, WRAP, t = 4)

            val b = add(card(), MATCH, WRAP, b = 12)
            b.add(h3("Detalles acordados"), WRAP, WRAP, b = 6)
            b.add(body("${AppState.reqPlace} · $${agreedAmount()} MXN"), MATCH, WRAP)
            b.add(body(if (AppState.reqCategory == "electricidad") "Ya tienes los 3 contactos." else "Los materiales se acordaron por mensaje."), MATCH, WRAP, t = 4)
            b.add(body("Confirma la dirección exacta de forma privada antes de la visita."), MATCH, WRAP, t = 4)

            val c = add(card(), MATCH, WRAP, b = 8)
            c.add(h3("Al terminar"), WRAP, WRAP, b = 6)
            c.add(body("Confirma únicamente cuando hayas recibido el servicio. Después podrás consultar la factura y calificar."), MATCH, WRAP)
        }
    }
}
