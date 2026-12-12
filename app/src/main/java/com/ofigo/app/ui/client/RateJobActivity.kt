package com.ofigo.app.ui.client

import android.view.Gravity
import android.widget.TextView
import com.ofigo.app.R
import com.ofigo.app.data.AppState
import com.ofigo.app.data.DemoData
import com.ofigo.app.ui.BaseActivity
import com.ofigo.app.ui.kit.*
import com.ofigo.app.ui.shared.agreedAmount
import com.ofigo.app.ui.shared.requestCard

/** Pantalla 23 · "Calificar trabajo". */
class RateJobActivity : BaseActivity() {

    private val labels = listOf("", "Muy malo", "Malo", "Regular", "Bueno", "Excelente")

    override fun build() {
        val t = DemoData.tech(AppState.acceptedTech)
        val trade = DemoData.tradeFor(t).lowercase()
        lateinit var stars: StarRatingView
        lateinit var send: TextView
        lateinit var hint: TextView
        lateinit var review: Field
        val chips = mutableListOf<Chip>()
        val savedTags = AppState.ratingTags.split("|").toSet()

        screen("Calificar trabajo", "Tu servicio", bottom = {
            send = add(primaryButton("Enviar valoración") {
                hideKeyboard()
                if (stars.rating == 0) { toast("Elige de 1 a 5 estrellas para enviar."); return@primaryButton }
                if (!review.setError(if (review.text.length > 500) "Usa máximo 500 caracteres." else null)) return@primaryButton
                AppState.ratingStars = stars.rating
                AppState.ratingTags = chips.filter { it.selectedChip }.joinToString("|") { it.text.toString() }
                AppState.ratingReview = review.text.trim()
                goStack(ClientHomeActivity::class.java, RatingThanksActivity::class.java)
            }, MATCH, WRAP)
            hint = add(small("Elige de 1 a 5 estrellas para enviar").apply { gravity = Gravity.CENTER }, MATCH, WRAP, t = 8)
        }) {
            val top = add(hbox(), MATCH, WRAP, t = 4)
            top.add(icon(R.drawable.ic_check, Pal.text2, 20), WRAP, WRAP, r = 8)
            top.add(txt("Trabajo finalizado", 17f, Pal.text, Fonts.bold), WRAP, WRAP)
            add(small("Solo falta tu valoración"), WRAP, WRAP, l = 28, t = 2, b = 12)

            add(requestCard {
                add(small("Importe acordado"), WRAP, WRAP, t = 10)
                add(txt("$${agreedAmount()} MXN", 20f, Pal.primary, Fonts.bold), WRAP, WRAP, t = 2)
            }, MATCH, WRAP, b = 12)

            val c = add(card(), MATCH, WRAP, b = 8)
            c.add(h3("Califica al $trade").apply { textSize = 17f }, WRAP, WRAP)
            c.add(small("¿Cómo fue tu experiencia con el servicio?"), WRAP, WRAP, t = 4, b = 14)
            stars = StarRatingView(this@RateJobActivity)
            c.add(stars, MATCH, WRAP)
            val rateLabel = c.add(small("Toca una estrella para calificar").apply { gravity = Gravity.CENTER }, MATCH, WRAP, t = 10, b = 16)
            stars.onRate = { n ->
                rateLabel.text = "${labels[n]} · $n de 5"
                rateLabel.setTextColor(Pal.primary)
                send.setPrimaryEnabled(true)
                hint.text = "Puedes agregar detalles opcionales antes de enviar."
            }
            val th = c.add(hbox(), MATCH, WRAP, b = 10)
            th.add(txt("¿Qué destacarías?", 13f, Pal.text, Fonts.medium), 0, WRAP, 1f)
            th.add(small("Opcional"), WRAP, WRAP)
            DemoData.ratingTags.chunked(2).forEach { pair ->
                val row = c.add(hbox(), MATCH, WRAP, b = 8)
                pair.forEach { label ->
                    val chip = Chip(this@RateJobActivity, label, label in savedTags)
                    chip.setOnClickListener { chip.selectedChip = !chip.selectedChip }
                    chips.add(chip)
                    row.add(chip, WRAP, WRAP, r = 8)
                }
            }
            review = Field(this@RateJobActivity, "Escribe tu reseña · Opcional", hint = "Cuéntanos cómo fue el trabajo realizado…",
                initial = AppState.ratingReview, multiline = true, maxLength = 500, counter = true)
            c.add(review.root, MATCH, WRAP, t = 8)
        }
        send.setPrimaryEnabled(false)
    }
}
