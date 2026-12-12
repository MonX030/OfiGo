package com.ofigo.app.ui.client

import android.view.Gravity
import com.ofigo.app.ui.BaseActivity
import com.ofigo.app.ui.kit.*

/** Pantalla 17 · "Solicitud publicada". */
class RequestPublishedActivity : BaseActivity() {

    override fun build() {
        screen("Publicación", "Publicar trabajo", centered = true) {
            val c = add(card(24), MATCH, WRAP, b = 60)
            c.gravity = Gravity.CENTER_HORIZONTAL
            c.add(successBadge(64), dp(64), dp(64), b = 20)
            c.add(h2("Solicitud publicada").apply { textSize = 22f; gravity = Gravity.CENTER }, MATCH, WRAP)
            c.add(body("Recibirás propuestas pronto").apply { gravity = Gravity.CENTER }, MATCH, WRAP, t = 6, b = 22)
            c.add(primaryButton("Ver propuestas") { go(ApplicantsActivity::class.java) }, MATCH, WRAP)
        }
    }
}
