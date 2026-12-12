package com.ofigo.app.ui.shared

import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import com.ofigo.app.data.AppState
import com.ofigo.app.data.DemoData
import com.ofigo.app.ui.BaseActivity
import com.ofigo.app.ui.client.ApplicantsActivity
import com.ofigo.app.ui.client.ProposalAcceptedActivity
import com.ofigo.app.ui.client.VisitConfirmedActivity
import com.ofigo.app.ui.kit.*
import com.ofigo.app.ui.worker.MyApplicationsActivity
import com.ofigo.app.ui.worker.WorkerAcceptedActivity

/**
 * Pantalla 37 · "Notificaciones".
 * Las notificaciones se generan a partir del estado actual del recorrido (no llegan de un servidor).
 */
class NotificationsActivity : BaseActivity() {

    override fun onRefresh() = build()

    override fun build() {
        screen("Notificaciones", "Actividad", tab = Tab.NOTIFICATIONS, bottom = {
            add(primaryButton("Volver al inicio de mi rol") { goRoleHome() }, MATCH, WRAP)
            add(outlineButton("Cuenta y apariencia") { go(AccountSettingsActivity::class.java) }, MATCH, WRAP, t = 12)
        }) {
            val head = add(card(), MATCH, WRAP, t = 12, b = 12)
            head.add(overline("OfiGo"), WRAP, WRAP, b = 6)
            head.add(h3("Novedades de tu servicio").apply { textSize = 18f }, WRAP, WRAP)
            head.add(body("Consulta las actualizaciones más recientes y el estado de tus postulaciones."), MATCH, WRAP, t = 6)

            items().forEach { (title, text, target) ->
                add(item(title, text, target), MATCH, WRAP, b = 12)
            }
            add(item("Tu cuenta", "Desde tu perfil puedes actualizar tu información y elegir la apariencia de la app.",
                AccountSettingsActivity::class.java, highlighted = false), MATCH, WRAP, b = 8)
        }
    }

    private fun items(): List<Triple<String, String, Class<*>>> {
        val list = mutableListOf<Triple<String, String, Class<*>>>()
        if (AppState.role == AppState.ROLE_WORKER) {
            val job = DemoData.job(AppState.proposalJob)
            if (AppState.visitConfirmed && AppState.proposalAccepted)
                list.add(Triple("Visita coordinada", "${DemoData.VISIT_LABEL}. Consulta los detalles acordados para tu servicio.", ChatActivity::class.java))
            if (AppState.proposalAccepted)
                list.add(Triple("${job.clientName} aceptó tu propuesta", "Ya puedes contactarla para coordinar el trabajo.", WorkerAcceptedActivity::class.java))
            else if (AppState.proposalSent)
                list.add(Triple("Propuesta enviada", "${job.clientName} revisará tu propuesta de $${AppState.proposalAmount} MXN.", MyApplicationsActivity::class.java))
        } else {
            if (AppState.visitConfirmed)
                list.add(Triple("Visita coordinada", "${DemoData.VISIT_LABEL}. Consulta los detalles acordados para tu servicio.", VisitConfirmedActivity::class.java))
            if (AppState.jobFinished)
                list.add(Triple("Factura disponible", "El comprobante ${DemoData.INVOICE_FOLIO} ya está listo.", InvoiceActivity::class.java))
            if (AppState.acceptedTech.isNotEmpty() && !AppState.visitConfirmed)
                list.add(Triple("Propuesta aceptada", "Coordina la visita con ${DemoData.tech(AppState.acceptedTech).name}.", ProposalAcceptedActivity::class.java))
            if (AppState.reqPublished && AppState.acceptedTech.isEmpty())
                list.add(Triple("Tienes ${DemoData.proposals.size} propuestas", "Compara precios y elige al profesional para tu trabajo.", ApplicantsActivity::class.java))
        }
        return list
    }

    private fun item(title: String, text: String, target: Class<*>, highlighted: Boolean = true): LinearLayout {
        val c = card(18)
        c.isClickable = true
        c.setOnClickListener {
            if (target == ChatActivity::class.java) go(target) { putExtra(ChatActivity.EXTRA_MODE, ChatActivity.MODE_WORKER) }
            else go(target)
        }
        val row = c.add(hbox(), MATCH, WRAP)
        val dot = View(this)
        dot.background = oval(if (highlighted) Pal.primary else Pal.muted)
        row.add(dot, dp(7), dp(7), r = 8)
        row.add(txt(title, 16f, Pal.text, Fonts.bold), 0, WRAP, 1f)
        c.add(body(text).apply { textSize = 13f }, MATCH, WRAP, t = 6)
        row.gravity = Gravity.CENTER_VERTICAL
        return c
    }
}
