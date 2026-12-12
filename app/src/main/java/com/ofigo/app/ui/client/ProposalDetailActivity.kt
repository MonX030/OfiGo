package com.ofigo.app.ui.client

import com.ofigo.app.data.AppState
import com.ofigo.app.data.DemoData
import com.ofigo.app.ui.BaseActivity
import com.ofigo.app.ui.kit.*

/** Pantalla 19 · "Detalle de propuesta". */
class ProposalDetailActivity : BaseActivity() {

    override fun onRefresh() = build()

    override fun build() {
        val t = DemoData.tech(intent.getStringExtra("tech"))
        val p = DemoData.proposal(t.id)
        val chosen = AppState.acceptedTech
        screen("Detalle de propuesta", "Comparar propuestas", bottom = {
            if (chosen.isEmpty()) {
                add(primaryButton("Aceptar propuesta") { acceptProposal(this@ProposalDetailActivity, t.id) }, MATCH, WRAP)
            } else if (chosen == t.id) {
                add(primaryButton("Ver servicio contratado") { go(ProposalAcceptedActivity::class.java) }, MATCH, WRAP)
            } else {
                add(small("Ya elegiste a ${DemoData.tech(chosen).name} para este trabajo."), MATCH, WRAP, b = 6)
            }
            add(outlineButton("Volver a postulantes") { finish() }, MATCH, WRAP, t = 12, b = 4)
        }) {
            val a = add(card(), MATCH, WRAP, t = 12, b = 12)
            a.add(overline("Profesional"), WRAP, WRAP, b = 8)
            a.add(txt(t.name, 19f, Pal.text, Fonts.bold), WRAP, WRAP)
            a.add(small("${DemoData.tradeFor(t)} · ★ ${t.rating} (${t.reviews} reseñas)"), WRAP, WRAP, t = 4)
            a.add(small(p.availability), WRAP, WRAP, t = 4)

            val b = add(card(), MATCH, WRAP, b = 12)
            b.add(overline("Cotización"), WRAP, WRAP, b = 6)
            val price = b.add(hbox(), MATCH, WRAP)
            price.add(txt("$${p.amount} MXN", 28f, Pal.primary, Fonts.bold), WRAP, WRAP)
            b.add(body(p.scope), MATCH, WRAP, t = 6)
            b.add(small("Los materiales se confirman antes de la visita."), MATCH, WRAP, t = 8)

            val c = add(card(), MATCH, WRAP, b = 8)
            c.add(h3("Antes de elegir"), WRAP, WRAP)
            c.add(body("Consulta su experiencia y portafolio. Al aceptar podrás coordinar la visita."), MATCH, WRAP, t = 6, b = 14)
            c.add(outlineButton("Ver perfil y portafolio") {
                go(ProfessionalProfileActivity::class.java) { putExtra("tech", t.id) }
            }, MATCH, WRAP)
        }
    }

    companion object {
        /** Pide confirmación y registra la propuesta aceptada. */
        fun acceptProposal(a: BaseActivity, techId: String) {
            val t = DemoData.tech(techId)
            val p = DemoData.proposal(techId)
            a.confirm("Aceptar propuesta",
                "¿Quieres contratar a ${t.name} por $${p.amount} MXN? Después podrás coordinar la visita por mensaje.",
                "Aceptar") {
                AppState.acceptedTech = techId
                AppState.visitConfirmed = false
                AppState.jobFinished = false
                a.go(ProposalAcceptedActivity::class.java)
            }
        }
    }
}
