package com.ofigo.app.ui.shared

import android.view.Gravity
import com.ofigo.app.data.AppState
import com.ofigo.app.data.DemoData
import com.ofigo.app.ui.BaseActivity
import com.ofigo.app.ui.kit.*

/** Importes de la factura de ejemplo: el total es el monto acordado e incluye IVA del 16 %. */
object InvoiceMath {
    val total: Double get() = agreedAmount().toDouble()
    val subtotal: Double get() = Math.round(total / 1.16 * 100) / 100.0
    val iva: Double get() = Math.round((total - subtotal) * 100) / 100.0
    val issuer: String get() = DemoData.tech(AppState.acceptedTech).name
    val trade: String get() = DemoData.tradeFor(DemoData.tech(AppState.acceptedTech))
}

/** Pantalla 34 · "Factura generada" (comprobante del servicio). */
class InvoiceActivity : BaseActivity() {

    override fun build() {
        screen("Factura generada", "Documentos", bottom = {
            add(primaryButton("Volver al trabajo", arrow = true) { finish() }, MATCH, WRAP)
            add(small("Tu factura está disponible cuando la necesites.").apply { gravity = Gravity.CENTER }, MATCH, WRAP, t = 8)
        }) {
            val top = add(vbox(), MATCH, WRAP, t = 4, b = 14)
            top.gravity = Gravity.CENTER_HORIZONTAL
            top.add(successBadge(40, filled = false), dp(40), dp(40), b = 6)
            top.add(h2("Tu comprobante"), WRAP, WRAP)
            top.add(small("El comprobante de tu servicio ya está listo."), WRAP, WRAP, t = 6)

            val c = add(card(), MATCH, WRAP, b = 14)
            c.add(h3("Factura ${DemoData.INVOICE_FOLIO}").apply { textSize = 17f }, WRAP, WRAP)
            c.add(small("Emitida · ${DemoData.INVOICE_DATE}"), WRAP, WRAP, t = 4, b = 10)
            c.add(divider(), MATCH, dp(1), b = 10)
            c.add(small(InvoiceMath.trade), WRAP, WRAP, b = 6)
            c.add(small(AppState.reqTitle), WRAP, WRAP, b = 6)
            c.add(small(AppState.reqPlace), WRAP, WRAP, b = 6)
            c.add(small("Emisor: ${InvoiceMath.issuer}"), WRAP, WRAP)
            c.add(kv("Receptor", AppState.accountName), MATCH, WRAP, b = 6)
            c.add(divider(), MATCH, dp(1), b = 6)
            c.add(kv("Subtotal", money(InvoiceMath.subtotal)), MATCH, WRAP)
            c.add(kv("IVA (16 %)", money(InvoiceMath.iva)), MATCH, WRAP, b = 6)
            c.add(divider(), MATCH, dp(1), b = 6)
            c.add(kv("Total", "${money(InvoiceMath.total)} MXN", Pal.primary, bold = true), MATCH, WRAP)
            c.add(small("Vista de ejemplo del comprobante"), WRAP, WRAP, t = 6)

            val r = add(hbox(), MATCH, WRAP, b = 8)
            r.add(outlineButton("Descargar PDF") { go(InvoicePdfActivity::class.java) }, 0, WRAP, 1f, r = 6)
            r.add(outlineButton("Descargar XML") { go(InvoiceXmlActivity::class.java) }, 0, WRAP, 1f, l = 6)
        }
    }
}
