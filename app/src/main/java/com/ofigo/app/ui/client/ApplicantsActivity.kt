package com.ofigo.app.ui.client

import android.view.Gravity
import android.widget.LinearLayout
import com.ofigo.app.R
import com.ofigo.app.data.AppState
import com.ofigo.app.data.DemoData
import com.ofigo.app.data.Proposal
import com.ofigo.app.ui.BaseActivity
import com.ofigo.app.ui.kit.*
import com.ofigo.app.ui.shared.requestCard
import com.ofigo.app.ui.shared.sectionRow

/** Pantalla 18 · "Lista de postulantes" (comparar propuestas). */
class ApplicantsActivity : BaseActivity() {

    override fun onRefresh() = build()

    override fun build() {
        screen("Lista de postulantes", "Comparar propuestas", tab = Tab.REQUESTS) {
            add(h2("Lista de postulantes"), WRAP, WRAP, t = 4)
            add(body("Compara las propuestas y elige al profesional para tu trabajo."), MATCH, WRAP, t = 4, b = 14)
            add(requestCard {
                val chosen = AppState.acceptedTech
                add(if (chosen.isEmpty()) pill("Sin profesional elegido", Pal.primarySoft, Pal.primary)
                else pill("Elegiste a ${DemoData.tech(chosen).name}", Pal.tealSoft, Pal.teal, R.drawable.ic_check), WRAP, WRAP, t = 12)
            }, MATCH, WRAP, b = 18)
            add(sectionRow("${DemoData.proposals.size} propuestas recibidas", "Precios en MXN"), MATCH, WRAP, b = 10)
            DemoData.proposals.forEach { add(proposalCard(it), MATCH, WRAP, b = 12) }
        }
    }

    private fun proposalCard(p: Proposal): LinearLayout {
        val t = DemoData.tech(p.techId)
        val c = card(16)
        val row = c.add(hbox(), MATCH, WRAP)
        // Como en el diseño: foto para Javier y iniciales para los demás.
        row.add(avatar(if (t.id == "javier") t.photo else null, t.initials, 44), dp(44), dp(44), r = 12)
        val col = row.add(vbox(), 0, WRAP, 1f)
        col.add(txt(t.name, 16f, Pal.text, Fonts.bold), WRAP, WRAP)
        col.add(small("${DemoData.tradeFor(t)} · ★ ${t.rating} · ${t.reviews} reseñas"), WRAP, WRAP, t = 2)
        if (AppState.acceptedTech == t.id) row.add(pill("Aceptada", Pal.tealSoft, Pal.teal), WRAP, WRAP)
        c.add(small(p.availability), WRAP, WRAP, t = 10)
        c.add(small(p.scope), WRAP, WRAP, t = 2)
        val bottom = c.add(hbox(), MATCH, WRAP, t = 10)
        bottom.add(txt("$${p.amount}", 22f, Pal.primary, Fonts.bold), WRAP, WRAP)
        bottom.add(txt(" MXN", 12f, Pal.text2, Fonts.medium), 0, WRAP, 1f)
        val b = outlineButton("Ver propuesta", arrow = true) {
            go(ProposalDetailActivity::class.java) { putExtra("tech", t.id) }
        }
        b.minHeight = dp(40); b.textSize = 13f; b.setPadding(dp(14), dp(6), dp(14), dp(6))
        bottom.add(b, WRAP, WRAP)
        bottom.gravity = Gravity.CENTER_VERTICAL
        return c
    }
}
