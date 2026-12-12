package com.ofigo.app.ui.worker

import android.view.Gravity
import com.ofigo.app.R
import com.ofigo.app.data.AppState
import com.ofigo.app.data.DemoData
import com.ofigo.app.ui.BaseActivity
import com.ofigo.app.ui.kit.*
import com.ofigo.app.ui.shared.ChatActivity
import com.ofigo.app.ui.shared.jobCard

/** Pantalla 30 · "Propuesta aceptada" (vista del trabajador). */
class WorkerAcceptedActivity : BaseActivity() {

    override fun build() {
        val job = DemoData.job(AppState.proposalJob)
        val first = job.clientName.substringBefore(" ")
        screen("Propuesta aceptada", "Trabajador", tab = Tab.REQUESTS, bottom = {
            add(primaryButton("Contactar a ${job.clientName}", arrow = true) {
                go(ChatActivity::class.java) { putExtra(ChatActivity.EXTRA_MODE, ChatActivity.MODE_WORKER) }
            }, MATCH, WRAP)
            add(small("Acuerda los detalles por mensaje antes de ir.").apply { gravity = Gravity.CENTER }, MATCH, WRAP, t = 8)
        }) {
            val top = add(vbox(), MATCH, WRAP, t = 8, b = 16)
            top.gravity = Gravity.CENTER_HORIZONTAL
            top.add(successBadge(48), dp(48), dp(48), b = 14)
            top.add(txt("¡${job.clientName} aceptó tu propuesta!", 17f, Pal.text, Fonts.semibold).apply { gravity = Gravity.CENTER }, MATCH, WRAP)
            top.add(body("Ya puedes contactarla para coordinar el trabajo.").apply { gravity = Gravity.CENTER }, MATCH, WRAP, t = 6, b = 10)
            top.add(pill("Aceptada · Por coordinar", Pal.tealSoft, Pal.success), WRAP, WRAP)

            add(jobCard(job, "Tu propuesta aceptada", "$${AppState.proposalAmount} MXN"), MATCH, WRAP, b = 8)
            add(small("La dirección exacta te la comparte $first por mensaje privado."), MATCH, WRAP, b = 12)

            val c = add(card(), MATCH, WRAP, b = 8)
            c.add(h3("Ahora, coordina el trabajo"), WRAP, WRAP, b = 6)
            c.add(kv("Disponibilidad", AppState.proposalAvailability), MATCH, WRAP)
            c.add(small("Horario a convenir con ${job.clientName}"), WRAP, WRAP, b = 4)
            c.add(kv("Materiales", "Por acordar"), MATCH, WRAP)
            c.add(small("Confirma el día, la hora y los materiales por mensaje antes de ir."), MATCH, WRAP, t = 6)
        }
    }
}
