package com.ofigo.app.ui.shared

import com.ofigo.app.data.AppState
import com.ofigo.app.data.DemoData
import com.ofigo.app.ui.BaseActivity
import com.ofigo.app.ui.client.RateJobActivity
import com.ofigo.app.ui.kit.*
import java.util.Locale

/**
 * Pantalla 36 · "Factura · XML".
 * Muestra los datos que tendría el XML; no incluye UUID ni sello del SAT y no es un CFDI válido.
 */
class InvoiceXmlActivity : BaseActivity() {

    override fun build() {
        screen("Factura · XML", "Vista previa de ejemplo", bottom = {
            add(primaryButton("Volver a la factura") { finish() }, MATCH, WRAP)
            add(outlineButton("Calificar servicio") { go(RateJobActivity::class.java) }, MATCH, WRAP, t = 12, b = 4)
        }) {
            val c = add(card(), MATCH, WRAP, t = 12, b = 16)
            c.add(h3("Datos del comprobante").apply { textSize = 18f }, WRAP, WRAP)
            c.add(txt("Comprobante XML 4.0", 13f, Pal.primary, Fonts.bold), WRAP, WRAP, t = 4, b = 6)
            val plain = { v: Double -> String.format(Locale.US, "%.2f", v) }
            listOf(
                "Emisor: ${InvoiceMath.issuer}",
                "Receptor: ${AppState.accountName}",
                "Folio: ${DemoData.INVOICE_FOLIO}",
                "Fecha: ${DemoData.INVOICE_DATE}",
                "Moneda: MXN",
                "Subtotal: ${plain(InvoiceMath.subtotal)}",
                "IVA: ${plain(InvoiceMath.iva)}"
            ).forEach { c.add(body(it), MATCH, WRAP, t = 6) }
            c.add(txt("Total: ${money(InvoiceMath.total)} MXN", 20f, Pal.primary, Fonts.bold), WRAP, WRAP, t = 8)
            add(small("Sin timbrado fiscal"), WRAP, WRAP, b = 4)
            add(small("No se incluye UUID ni sello SAT. Los datos son ilustrativos y no constituyen un CFDI válido."), MATCH, WRAP)
        }
    }
}
