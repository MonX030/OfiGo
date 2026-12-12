package com.ofigo.app.ui.shared

import com.ofigo.app.data.AppState
import com.ofigo.app.data.DemoData
import com.ofigo.app.ui.BaseActivity
import com.ofigo.app.ui.client.RateJobActivity
import com.ofigo.app.ui.kit.*

/**
 * Pantalla 35 · "Factura · PDF".
 * Es una vista ilustrativa: la app no genera ni descarga un archivo PDF ni un comprobante fiscal real.
 */
class InvoicePdfActivity : BaseActivity() {

    override fun build() {
        screen("Factura · PDF", "Vista previa de ejemplo", bottom = {
            add(primaryButton("Volver a la factura") { finish() }, MATCH, WRAP)
            add(outlineButton("Calificar servicio") { go(RateJobActivity::class.java) }, MATCH, WRAP, t = 12, b = 4)
        }) {
            val c = add(card(), MATCH, WRAP, t = 12, b = 16)
            c.add(overline("Comprobante"), WRAP, WRAP, b = 6)
            c.add(h2("Factura ${DemoData.INVOICE_FOLIO}"), WRAP, WRAP)
            c.add(body("Emitida · ${DemoData.INVOICE_DATE}"), WRAP, WRAP, t = 8)
            c.add(body("Folio fiscal / CFDI · Receptor: ${AppState.accountName}"), MATCH, WRAP, t = 4, b = 8)
            c.add(divider(), MATCH, dp(1), b = 8)
            c.add(txt(AppState.reqTitle, 14f, Pal.text, Fonts.bold), MATCH, WRAP)
            c.add(body(AppState.reqPlace), WRAP, WRAP, t = 6)
            c.add(body("Subtotal: ${money(InvoiceMath.subtotal)}"), WRAP, WRAP, t = 6)
            c.add(body("IVA (16 %): ${money(InvoiceMath.iva)}"), WRAP, WRAP, t = 6)
            c.add(txt("Total: ${money(InvoiceMath.total)} MXN", 20f, Pal.primary, Fonts.bold), WRAP, WRAP, t = 8)
            add(small("Vista ilustrativa"), WRAP, WRAP, b = 4)
            add(small("Este prototipo muestra una vista previa. No genera ni descarga un comprobante fiscal real."), MATCH, WRAP)
        }
    }
}
