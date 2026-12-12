package com.ofigo.app.ui.worker

import android.view.Gravity
import com.ofigo.app.R
import com.ofigo.app.data.AppState
import com.ofigo.app.data.DemoData
import com.ofigo.app.ui.BaseActivity
import com.ofigo.app.ui.kit.*
import com.ofigo.app.ui.shared.jobCard

/** Pantalla 28 · "Propuesta enviada". */
class ProposalSentActivity : BaseActivity() {

    override fun onRefresh() = build()

    override fun build() {
        val job = DemoData.job(AppState.proposalJob)
        val accepted = AppState.proposalAccepted
        screen("Propuesta enviada", "Trabajador", tab = Tab.REQUESTS, bottom = {
            add(primaryButton("Ir a Mis postulaciones", arrow = true) { openTab(Tab.REQUESTS) }, MATCH, WRAP)
            add(small("Sigue el estado de tu propuesta desde ahí.").apply { gravity = Gravity.CENTER }, MATCH, WRAP, t = 8)
            add(outlineButton("Seguir buscando trabajos") { openTab(Tab.HOME) }, MATCH, WRAP, t = 12)
        }) {
            val top = add(vbox(), MATCH, WRAP, t = 8, b = 16)
            top.gravity = Gravity.CENTER_HORIZONTAL
            top.add(successBadge(48), dp(48), dp(48), b = 14)
            top.add(txt("¡Tu propuesta fue enviada!", 17f, Pal.text, Fonts.semibold).apply { gravity = Gravity.CENTER }, MATCH, WRAP)
            top.add(body("${job.clientName} revisará tu propuesta antes de aceptar. Aún no estás contratado.")
                .apply { gravity = Gravity.CENTER }, MATCH, WRAP, t = 8, b = 10)
            top.add(if (accepted) pill("Aceptada · Por coordinar", Pal.tealSoft, Pal.success, R.drawable.ic_check)
            else pill("Pendiente de revisión", Pal.primary, Pal.onPrimary, R.drawable.ic_clock), WRAP, WRAP)

            add(jobCard(job, "Estimado del cliente"), MATCH, WRAP, b = 12)
            val c = add(card(), MATCH, WRAP, b = 12)
            c.add(kv("Tu propuesta", "$${AppState.proposalAmount} MXN", Pal.primary), MATCH, WRAP)
            c.add(kv("Disponibilidad", AppState.proposalAvailability), MATCH, WRAP)
            c.add(small("Horario a convenir con ${job.clientName}"), WRAP, WRAP, b = 4)
            c.add(kv("Tiempo estimado", AppState.proposalDuration), MATCH, WRAP)
            c.add(kv("Materiales", "Por acordar"), MATCH, WRAP)
            add(infoBox("La dirección exacta se comparte cuando tu postulación sea aceptada."), MATCH, WRAP, b = 8)
        }
    }
}
