package com.ofigo.app.ui.client

import android.content.Intent
import com.ofigo.app.data.AppState
import com.ofigo.app.data.DemoData
import com.ofigo.app.ui.BaseActivity
import com.ofigo.app.ui.kit.*
import com.ofigo.app.ui.shared.photoRow

/** Pantalla 16 · "Revisa tu solicitud" (resumen antes de publicar). */
class ReviewRequestActivity : BaseActivity() {

    override fun build() {
        val cat = DemoData.category(AppState.reqCategory) ?: DemoData.categories[1]
        screen("Revisa tu solicitud", "Publicar trabajo", bottom = {
            add(primaryButton("Publicar solicitud") {
                AppState.reqPublished = true
                AppState.acceptedTech = ""
                AppState.visitConfirmed = false
                AppState.jobFinished = false
                AppState.ratingStars = 0
                AppState.chat = DemoData.initialChat
                goStack(ClientHomeActivity::class.java, RequestPublishedActivity::class.java)
            }, MATCH, WRAP)
            add(outlineButton("Editar solicitud") {
                startActivity(Intent(this@ReviewRequestActivity, PublishCategoryActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
            }, MATCH, WRAP, t = 12, b = 4)
        }) {
            val c = add(card(), MATCH, WRAP, t = 12, b = 14)
            c.add(overline("Resumen"), WRAP, WRAP, b = 10)
            c.add(h2(AppState.reqTitle), MATCH, WRAP)
            c.add(body("${cat.name} · ${AppState.reqPlace}"), WRAP, WRAP, t = 8)
            c.add(body(AppState.reqDescription), MATCH, WRAP, t = 10)
            if (AppState.reqPhotos.isNotEmpty()) c.add(photoRow(), MATCH, WRAP, t = 12)

            val k = add(card(), MATCH, WRAP, b = 8)
            k.add(h3("Condiciones del trabajo"), WRAP, WRAP, b = 8)
            k.add(bullet(if (AppState.reqBudgetUnknown || AppState.reqBudget.isBlank())
                "Presupuesto sin definir: recibirás propuestas" else "Presupuesto estimado ${AppState.reqBudgetLabel}"), MATCH, WRAP)
            k.add(bullet(if (AppState.reqInvoice) "Requiere factura CFDI" else "No requiere factura"), MATCH, WRAP)
            k.add(bullet("Tu dirección exacta no será pública."), MATCH, WRAP)
        }
    }
}
