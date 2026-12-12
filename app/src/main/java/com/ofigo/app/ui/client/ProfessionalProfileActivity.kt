package com.ofigo.app.ui.client

import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import com.ofigo.app.R
import com.ofigo.app.data.AppState
import com.ofigo.app.data.DemoData
import com.ofigo.app.ui.BaseActivity
import com.ofigo.app.ui.kit.*

/**
 * Pantalla 20 · "Perfil profesional" (perfil público del técnico).
 * Extras: "tech" = id del técnico; "preview" = true cuando el trabajador ve su propio perfil.
 */
class ProfessionalProfileActivity : BaseActivity() {

    override fun onRefresh() = build()

    override fun build() {
        val t = DemoData.tech(intent.getStringExtra("tech"))
        val preview = intent.getBooleanExtra("preview", false)
        val trade = if (preview) AppState.profilePrimary else DemoData.tradeFor(t)
        val bio = if (preview) AppState.profileBio else DemoData.bioFor(t)
        val invoice = if (preview) AppState.profileInvoice else t.invoice
        val firstName = t.name.substringBefore(" ")
        val isProposal = DemoData.proposals.any { it.techId == t.id }

        val bottom: (LinearLayout.() -> Unit)? = when {
            preview -> null
            AppState.reqPublished && AppState.acceptedTech.isEmpty() && isProposal -> ({
                add(primaryButton("Aceptar propuesta") { ProposalDetailActivity.acceptProposal(this@ProfessionalProfileActivity, t.id) },
                    MATCH, WRAP, b = 4)
            })
            !AppState.reqPublished -> ({
                add(primaryButton("Publicar nueva solicitud") {
                    AppState.reqCategory = t.categoryKey
                    go(PublishCategoryActivity::class.java)
                }, MATCH, WRAP, b = 4)
            })
            else -> null
        }

        screen("Perfil profesional", "Perfil público", bottom = bottom) {
            val a = add(card(), MATCH, WRAP, t = 12, b = 12)
            val row = a.add(hbox(), MATCH, WRAP)
            row.gravity = Gravity.TOP
            row.add(avatar(t.photo, t.initials, 64), dp(64), dp(64), r = 16)
            val col = row.add(vbox(), 0, WRAP, 1f)
            col.add(txt(t.name, 19f, Pal.text, Fonts.bold), WRAP, WRAP)
            col.add(small(trade), WRAP, WRAP, t = 2)
            col.add(small("★ ${t.rating} (${t.reviews} reseñas)"), WRAP, WRAP, t = 2)
            if (t.verified) col.add(pill("Identidad verificada", Pal.tealSoft, Pal.success, R.drawable.ic_check), WRAP, WRAP, t = 10)
            if (invoice) col.add(pill("Facturación disponible", Pal.tealSoft, Pal.success, R.drawable.ic_check), WRAP, WRAP, t = 6)
            a.add(placeLine(t.coverage), WRAP, WRAP, t = 14)

            val b = add(card(), MATCH, WRAP, b = 12)
            b.add(h3("Sobre $firstName"), WRAP, WRAP)
            b.add(body(bio), MATCH, WRAP, t = 6)

            val c = add(card(), MATCH, WRAP, b = 16)
            c.add(h3("Trabajos realizados"), WRAP, WRAP, b = 12)
            val photos = c.add(hbox(), MATCH, WRAP)
            listOf(R.drawable.work_tablero to "Tablero eléctrico", R.drawable.work_led to "Iluminación LED").forEachIndexed { i, (img, label) ->
                val v = vbox()
                val iv = ImageView(this@ProfessionalProfileActivity)
                iv.setImageResource(img)
                iv.scaleType = ImageView.ScaleType.CENTER_CROP
                iv.clipRounded(dpf(12f))
                iv.contentDescription = label
                v.add(iv, MATCH, dp(96))
                v.add(small(label), WRAP, WRAP, t = 6)
                photos.add(v, 0, WRAP, 1f, l = if (i == 1) 6 else 0, r = if (i == 0) 6 else 0)
            }

            val h = add(hbox(), MATCH, WRAP, b = 10)
            h.add(h3("Reseñas de clientes"), 0, WRAP, 1f)
            h.add(txt("★ ${t.rating}", 13f, Pal.primary, Fonts.semibold), WRAP, WRAP)
            DemoData.reviews.forEach { r ->
                val rc = add(card(16), MATCH, WRAP, b = 10)
                val rr = rc.add(hbox(), MATCH, WRAP)
                rr.add(txt(r.author, 14f, Pal.text, Fonts.semibold), 0, WRAP, 1f)
                rr.add(txt("★ ${r.stars}", 13f, Pal.text2, Fonts.medium), WRAP, WRAP)
                rc.add(small(r.service), WRAP, WRAP, t = 2)
                rc.add(body(r.text), MATCH, WRAP, t = 6)
            }
        }
    }
}
