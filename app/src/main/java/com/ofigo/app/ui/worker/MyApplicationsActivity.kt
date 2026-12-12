package com.ofigo.app.ui.worker

import android.view.Gravity
import com.ofigo.app.R
import com.ofigo.app.data.AppState
import com.ofigo.app.data.DemoData
import com.ofigo.app.ui.BaseActivity
import com.ofigo.app.ui.kit.*

/** Pantalla 29 · "Mis postulaciones". */
class MyApplicationsActivity : BaseActivity() {

    override fun onRefresh() = build()

    override fun build() {
        val sent = AppState.proposalSent
        val job = DemoData.job(AppState.proposalJob)
        val accepted = AppState.proposalAccepted
        screen("Mis postulaciones", "Trabajador", back = false, tab = Tab.REQUESTS, bottom = {
            add(primaryButton("Buscar más trabajos") { openTab(Tab.HOME) }, MATCH, WRAP)
        }) {
            if (!sent) {
                val e = add(card(24), MATCH, WRAP, t = 12)
                e.gravity = Gravity.CENTER_HORIZONTAL
                e.add(icon(R.drawable.ic_requests, Pal.text2, 28), WRAP, WRAP, b = 12)
                e.add(h3("Aún no te has postulado").apply { gravity = Gravity.CENTER }, MATCH, WRAP)
                e.add(body("Cuando envíes una propuesta, aquí podrás seguir su estado.").apply { gravity = Gravity.CENTER },
                    MATCH, WRAP, t = 6)
                return@screen
            }
            val a = add(card(), MATCH, WRAP, t = 12, b = 12)
            a.add(overline(if (accepted) "Aceptada · Por coordinar" else "Pendiente de revisión",
                if (accepted) Pal.success else Pal.primary), WRAP, WRAP, b = 8)
            a.add(h3(job.title).apply { textSize = 18f }, MATCH, WRAP)
            a.add(small("${job.clientName} · ${job.colonia}"), WRAP, WRAP, t = 4)
            a.add(txt("Tu propuesta: $${AppState.proposalAmount} MXN · Disponible ${AppState.proposalAvailability.lowercase()}",
                13f, Pal.primary, Fonts.medium), MATCH, WRAP, t = 8)

            val b = add(card(), MATCH, WRAP, b = 12)
            b.add(h3("¿Qué sigue?"), WRAP, WRAP, b = 6)
            if (accepted) {
                b.add(body("${job.clientName} aceptó tu propuesta. Coordina el día, la hora y los materiales por mensaje."), MATCH, WRAP, b = 14)
                b.add(primaryButton("Ver propuesta aceptada") { go(WorkerAcceptedActivity::class.java) }, MATCH, WRAP)
            } else {
                b.add(body("Si la persona que publicó el trabajo acepta tu propuesta, la dirección exacta se comparte al aceptar."),
                    MATCH, WRAP, b = 14)
                b.add(outlineButton("Ver propuesta enviada") { go(ProposalSentActivity::class.java) }, MATCH, WRAP)
            }

            if (!accepted) {
                // En el prototipo no hay otro usuario real: esta opción simula la respuesta del cliente.
                val d = add(vbox(14, 12), MATCH, WRAP, b = 8)
                d.background = rounded(Pal.surfaceAlt, dpf(14f))
                d.add(small("Modo demostración: no hay un cliente real que responda. Puedes simular su respuesta."), MATCH, WRAP)
                d.add(link("Simular que ${job.clientName.substringBefore(" ")} acepta") {
                    confirm("Simular respuesta", "Se marcará tu propuesta como aceptada por ${job.clientName}.", "Simular") {
                        AppState.proposalAccepted = true
                        go(WorkerAcceptedActivity::class.java)
                    }
                }, WRAP, WRAP, t = 2)
            }
        }
    }
}
