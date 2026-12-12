package com.ofigo.app.ui.client

import android.text.InputType
import android.view.Gravity
import com.ofigo.app.data.AppState
import com.ofigo.app.data.DemoData
import com.ofigo.app.data.Security
import com.ofigo.app.ui.BaseActivity
import com.ofigo.app.ui.kit.*

/** Pantalla 15 · Publicar trabajo, paso 4 de 4 ("¿Tienes un presupuesto?"). */
class PublishBudgetActivity : BaseActivity() {

    override fun build() {
        lateinit var amount: Field
        lateinit var unknown: CheckRow
        lateinit var invoice: CheckRow
        val cat = DemoData.category(AppState.reqCategory) ?: DemoData.categories[1]

        screen("Presupuesto", "Publicar trabajo", below = stepper(4, "Factura CFDI"), bottom = {
            add(primaryButton("Continuar", arrow = true) {
                hideKeyboard()
                if (!unknown.checked && !amount.setError(Security.amount(amount.text.trim()))) {
                    reveal(amount.root); return@primaryButton
                }
                AppState.reqBudgetUnknown = unknown.checked
                AppState.reqBudget = if (unknown.checked) "" else amount.text.trim().toInt().toString()
                AppState.reqInvoice = invoice.checked
                go(ReviewRequestActivity::class.java)
            }, MATCH, WRAP)
            add(small("Siguiente: revisar antes de publicar").apply { gravity = Gravity.CENTER }, MATCH, WRAP, t = 8)
        }) {
            add(h2("¿Tienes un presupuesto?").apply { textSize = 22f }, WRAP, WRAP, t = 8)
            add(body("Es opcional. Puedes dejarlo sin definir y recibir propuestas de profesionales."), MATCH, WRAP, t = 6, b = 16)
            val head = add(hbox(), MATCH, WRAP, b = 6)
            head.add(txt("Presupuesto estimado", 13f, Pal.text, Fonts.semibold), 0, WRAP, 1f)
            head.add(small("Opcional"), WRAP, WRAP)
            amount = Field(this@PublishBudgetActivity, null, hint = "0", initial = AppState.reqBudget,
                inputType = InputType.TYPE_CLASS_NUMBER, maxLength = 6, prefix = "$", suffix = "MXN",
                helper = "Un monto orientativo, no un precio definitivo.")
            add(amount.root, MATCH, WRAP, b = 14)
            unknown = CheckRow(this@PublishBudgetActivity, "Aún no lo sé", "Quiero recibir propuestas.",
                AppState.reqBudgetUnknown, boxed = true) { on ->
                amount.setEnabled(!on)
                if (on) amount.clearError()
            }
            amount.setEnabled(!unknown.checked)
            add(unknown.root, MATCH, WRAP, b = 10)
            invoice = CheckRow(this@PublishBudgetActivity, "Requiere Factura", "Necesito factura por este servicio.",
                AppState.reqInvoice, boxed = true)
            add(invoice.root, MATCH, WRAP, b = 16)

            val c = add(card(18), MATCH, WRAP, b = 8)
            c.add(h3("Tu trabajo hasta ahora"), WRAP, WRAP, b = 12)
            val row = c.add(hbox(), MATCH, WRAP)
            row.add(iconTile(cat.icon, 32), WRAP, WRAP, r = 12)
            val col = row.add(vbox(), 0, WRAP, 1f)
            col.add(small(cat.trade), WRAP, WRAP)
            col.add(txt(AppState.reqTitle, 14f, Pal.text, Fonts.semibold), WRAP, WRAP)
            c.add(placeLine(AppState.reqPlace), WRAP, WRAP, t = 10)
            c.add(kv("Presupuesto", AppState.reqBudgetLabel), MATCH, WRAP, t = 6)
        }
    }
}
