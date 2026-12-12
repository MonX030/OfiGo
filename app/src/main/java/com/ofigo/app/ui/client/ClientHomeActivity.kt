package com.ofigo.app.ui.client

import android.view.Gravity
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import com.ofigo.app.R
import com.ofigo.app.data.AppState
import com.ofigo.app.data.DemoData
import com.ofigo.app.data.Technician
import com.ofigo.app.ui.BaseActivity
import com.ofigo.app.ui.kit.*
import com.ofigo.app.ui.shared.fmtKm

/** Pantalla 11 · Inicio del cliente ("¿Qué servicio necesitas hoy?"). */
class ClientHomeActivity : BaseActivity() {

    private var onlyInvoice = false
    private lateinit var techList: LinearLayout

    override fun build() {
        screen(header = logoHeader("Cliente"), tab = Tab.HOME) {
            // Buscador de oficios
            val search = add(hbox(14, 0), MATCH, WRAP, b = 16)
            search.minimumHeight = dp(48)
            search.background = rounded(Pal.surface, dpf(14f), Pal.border, dp(1))
            search.add(icon(R.drawable.ic_search, Pal.text2, 20), WRAP, WRAP, r = 10)
            val q = EditText(this@ClientHomeActivity)
            q.background = null
            q.hint = "¿Qué servicio necesitas hoy?"
            q.setHintTextColor(Pal.text2)
            q.setTextColor(Pal.text)
            q.textSize = 14f
            q.typeface = Fonts.regular
            q.isSingleLine = true
            q.imeOptions = EditorInfo.IME_ACTION_SEARCH
            q.setOnEditorActionListener { _, actionId, event ->
                if (actionId == EditorInfo.IME_ACTION_SEARCH || event?.keyCode == KeyEvent.KEYCODE_ENTER) {
                    searchTrade(q.text.toString()); true
                } else false
            }
            search.add(q, 0, WRAP, 1f)

            // Tarjeta de urgencia
            val urgent = add(card(), MATCH, WRAP, b = 22)
            urgent.add(txt("¿Tienes una urgencia o\nreparación?", 19f, Pal.text, Fonts.medium, 2f), WRAP, WRAP, b = 14)
            urgent.add(primaryButton("+ Publicar nueva solicitud") { startNewRequest(null) }, MATCH, WRAP)

            // Explorar por oficio
            add(h3("Explorar por oficio").apply { textSize = 18f }, WRAP, WRAP, b = 10)
            for (rowIdx in 0..1) {
                val row = add(hbox(), MATCH, WRAP, b = 8)
                for (col in 0..1) {
                    val cat = DemoData.categories[rowIdx * 2 + col]
                    val tile = hbox(12, 12)
                    tile.background = rounded(Pal.surface, dpf(14f), Pal.border, dp(1))
                    tile.isClickable = true
                    tile.contentDescription = "Explorar ${cat.name}"
                    tile.add(iconTile(cat.icon, 32, Pal.primary, Pal.onPrimary), WRAP, WRAP, r = 10)
                    tile.add(txt(cat.name, 13f, Pal.text), 0, WRAP, 1f)
                    tile.setOnClickListener { startNewRequest(cat.key) }
                    row.add(tile, 0, WRAP, 1f, l = if (col == 1) 4 else 0, r = if (col == 0) 4 else 0)
                }
            }
            val invoice = CheckRow(this@ClientHomeActivity, "Solo técnicos con Facturación (CFDI)", checked = onlyInvoice, boxed = true) {
                onlyInvoice = it
                fillTechs()
            }
            add(invoice.root, MATCH, WRAP, t = 6, b = 22)

            add(h3("Técnicos recomendados").apply { textSize = 18f }, WRAP, WRAP)
            add(small("Disponibles cerca de ti"), WRAP, WRAP, t = 2, b = 10)
            techList = add(vbox(), MATCH, WRAP, b = 8)
            fillTechs()
        }
    }

    private fun fillTechs() {
        techList.removeAllViews()
        DemoData.technicians.filter { it.photo != null && (!onlyInvoice || it.invoice) }.forEach {
            techList.add(techCard(it), MATCH, WRAP, b = 12)
        }
    }

    private fun techCard(t: Technician): LinearLayout {
        val c = card(16)
        val row = c.add(hbox(), MATCH, WRAP)
        row.add(avatar(t.photo, t.initials, 52), dp(52), dp(52), r = 14)
        val col = row.add(vbox(), 0, WRAP, 1f)
        col.add(txt(t.name, 16f, Pal.text, Fonts.bold), WRAP, WRAP)
        col.add(small(t.trade), WRAP, WRAP, t = 2)
        col.add(small("${fmtKm(t.distanceKm)} · ★ ${t.rating}"), WRAP, WRAP, t = 2)
        if (t.invoice) {
            val p = pill("Factura", Pal.tealSoft, Pal.teal)
            row.add(p, WRAP, WRAP)
        }
        c.add(outlineButton("Ver perfil") {
            go(ProfessionalProfileActivity::class.java) { putExtra("tech", t.id) }
        }.apply { minHeight = dp(40); textSize = 13f }, MATCH, WRAP, t = 12)
        return c
    }

    /** Busca un oficio por nombre ("plomero", "electricidad", "jardín"...). */
    private fun searchTrade(query: String) {
        hideKeyboard()
        val q = query.trim().lowercase()
        if (q.isEmpty()) {
            toast("Escribe un oficio, por ejemplo: plomería.")
            return
        }
        val match = DemoData.categories.firstOrNull {
            val n = it.name.lowercase(); val t = it.trade.lowercase()
            n.contains(q) || t.contains(q) || q.contains(n.take(5)) || q.contains(t.take(5))
        }
        if (match == null) toast("No encontramos ese oficio. Prueba con Plomería, Electricidad, Carpintería o Jardinería.")
        else startNewRequest(match.key)
    }

    /** Inicia el asistente de 4 pasos. Si ya hay una solicitud publicada, pide confirmación. */
    private fun startNewRequest(categoryKey: String?) {
        fun begin() {
            if (AppState.reqPublished) AppState.resetDemoContent()
            if (categoryKey != null) AppState.reqCategory = categoryKey
            go(PublishCategoryActivity::class.java)
        }
        if (AppState.reqPublished) {
            confirm("Nueva solicitud",
                "Ya tienes una solicitud publicada. Si creas una nueva, la anterior y su seguimiento se reemplazarán.",
                "Crear nueva") { begin() }
        } else begin()
    }
}
