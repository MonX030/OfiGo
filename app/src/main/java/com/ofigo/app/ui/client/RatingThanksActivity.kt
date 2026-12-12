package com.ofigo.app.ui.client

import com.ofigo.app.data.AppState
import com.ofigo.app.ui.BaseActivity
import com.ofigo.app.ui.kit.*
import com.ofigo.app.ui.shared.InvoiceActivity

/** Pantalla 24 · "Gracias por tu valoración". */
class RatingThanksActivity : BaseActivity() {

    override fun build() {
        screen("Gracias por tu valoración", "Servicio cerrado", bottom = {
            add(primaryButton("Volver al inicio") { goRoleHome() }, MATCH, WRAP)
            add(outlineButton("Consultar factura") { go(InvoiceActivity::class.java) }, MATCH, WRAP, t = 12, b = 4)
        }) {
            val a = add(card(), MATCH, WRAP, t = 12, b = 12)
            a.add(overline("Valoración enviada", Pal.success), WRAP, WRAP, b = 10)
            a.add(h2("Tu opinión cuenta"), WRAP, WRAP)
            a.add(body("La valoración del servicio se ha registrado en este recorrido de ejemplo."), MATCH, WRAP, t = 6)
            val n = AppState.ratingStars
            a.add(txt("★".repeat(n) + "☆".repeat(5 - n) + "  $n de 5", 16f, Pal.star, Fonts.semibold), WRAP, WRAP, t = 12)
            if (AppState.ratingTags.isNotBlank()) a.add(small(AppState.ratingTags.replace("|", " · ")), MATCH, WRAP, t = 6)

            val b = add(card(), MATCH, WRAP, b = 8)
            b.add(h3("Todo en un lugar"), WRAP, WRAP, b = 6)
            b.add(body("Podrás volver a consultar tu factura y publicar una nueva solicitud desde Inicio."), MATCH, WRAP)
        }
    }
}
