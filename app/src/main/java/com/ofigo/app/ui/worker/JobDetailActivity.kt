package com.ofigo.app.ui.worker

import android.view.Gravity
import com.ofigo.app.R
import com.ofigo.app.data.AppState
import com.ofigo.app.data.DemoData
import com.ofigo.app.ui.BaseActivity
import com.ofigo.app.ui.kit.*
import com.ofigo.app.ui.shared.fmtKm
import com.ofigo.app.ui.shared.jobCard

/** Pantalla 26 · "Detalle del trabajo" (vista del trabajador). */
class JobDetailActivity : BaseActivity() {

    override fun onRefresh() = build()

    override fun build() {
        val job = DemoData.job(intent.getStringExtra("job"))
        val sentHere = AppState.proposalSent && AppState.proposalJob == job.id
        screen("Detalle del trabajo", "Trabajador", tab = Tab.HOME, bottom = {
            if (sentHere) {
                add(primaryButton("Ver propuesta enviada", arrow = true) { go(ProposalSentActivity::class.java) }, MATCH, WRAP)
                add(small("Ya te postulaste a este trabajo.").apply { gravity = Gravity.CENTER }, MATCH, WRAP, t = 8)
            } else {
                add(primaryButton("Postularme", arrow = true) { startApplication(job.id) }, MATCH, WRAP)
                add(small("Envía tu propuesta en el siguiente paso.").apply { gravity = Gravity.CENTER }, MATCH, WRAP, t = 8)
            }
        }) {
            add(jobCard(job, "Estimado del cliente"), MATCH, WRAP, t = 12, b = 12)

            val a = add(card(), MATCH, WRAP, b = 12)
            a.add(h3("¿Qué se necesita?").apply { textSize = 17f }, WRAP, WRAP, b = 6)
            a.add(body(job.description), MATCH, WRAP)

            val client = add(hbox(16, 14), MATCH, WRAP, b = 12)
            client.background = rounded(Pal.surface, dpf(16f), Pal.border, dp(1))
            client.add(avatar(null, job.clientInitials, 40), dp(40), dp(40), r = 12)
            val col = client.add(vbox(), 0, WRAP, 1f)
            col.add(txt(job.clientName, 14f, Pal.text, Fonts.medium), WRAP, WRAP)
            col.add(small("Publicado ${job.postedAgo}"), WRAP, WRAP, t = 2)
            client.add(small("Disponible"), WRAP, WRAP)

            add(infoBox("La dirección exacta se comparte cuando tu postulación sea aceptada."), MATCH, WRAP, b = 12)

            val loc = add(card(), MATCH, WRAP, b = 12)
            val lr = loc.add(hbox(), MATCH, WRAP)
            lr.add(icon(R.drawable.ic_pin, Pal.text2, 20), WRAP, WRAP, r = 10)
            lr.add(h3("Ubicación del trabajo"), WRAP, WRAP)
            loc.add(body("${job.colonia} · a ${fmtKm(job.distanceKm)} de ti"), MATCH, WRAP, t = 6, l = 30)

            val w = add(card(), MATCH, WRAP, b = 8)
            val wr = w.add(hbox(), MATCH, WRAP)
            wr.add(icon(R.drawable.ic_event, Pal.text2, 20), WRAP, WRAP, r = 10)
            wr.add(h3("¿Cuándo?"), WRAP, WRAP)
            w.add(body("Esta semana · horario a convenir"), MATCH, WRAP, t = 6, l = 30)
        }
    }

    /** En este prototipo solo puede haber una postulación activa a la vez. */
    private fun startApplication(jobId: String) {
        if (AppState.proposalSent && AppState.proposalJob != jobId) {
            val other = DemoData.job(AppState.proposalJob)
            confirm("Postulación activa",
                "Ya tienes una propuesta para “${other.title}”. En este prototipo solo se maneja una postulación a la vez. ¿Quieres reemplazarla?",
                "Reemplazar") {
                AppState.proposalSent = false
                AppState.proposalAccepted = false
                go(SendProposalActivity::class.java) { putExtra("job", jobId) }
            }
            return
        }
        go(SendProposalActivity::class.java) { putExtra("job", jobId) }
    }
}
