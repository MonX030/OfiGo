package com.ofigo.app.ui.client

import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import com.ofigo.app.data.AppState
import com.ofigo.app.data.Category
import com.ofigo.app.data.DemoData
import com.ofigo.app.ui.BaseActivity
import com.ofigo.app.ui.kit.*

/** Pantalla 12 · Publicar trabajo, paso 1 de 4 ("¿Qué servicio necesitas?"). */
class PublishCategoryActivity : BaseActivity() {

    private var selected = ""

    override fun build() {
        if (selected.isEmpty()) selected = AppState.reqCategory
        lateinit var error: View
        screen("Categoría", "Publicar trabajo", below = stepper(1, ""), bottom = {
            add(primaryButton("Continuar", arrow = true) {
                if (DemoData.category(selected) == null) {
                    error.visibility = View.VISIBLE
                    return@primaryButton
                }
                AppState.reqCategory = selected
                go(PublishDescriptionActivity::class.java)
            }, MATCH, WRAP)
            add(small("Tu trabajo aún no se publicará").apply { gravity = Gravity.CENTER }, MATCH, WRAP, t = 8)
        }) {
            add(h2("¿Qué servicio necesitas?").apply { textSize = 22f }, WRAP, WRAP, t = 8)
            add(body("Elige el oficio para encontrar a la persona indicada para tu trabajo."), MATCH, WRAP, t = 6, b = 18)
            add(txt("Categoría del trabajo", 13f, Pal.text, Fonts.medium), WRAP, WRAP, b = 10)
            for (r in 0..1) {
                val row = add(hbox(), MATCH, WRAP, b = 12)
                for (c in 0..1) {
                    val cat = DemoData.categories[r * 2 + c]
                    row.add(tile(cat), 0, dp(150), 1f, l = if (c == 1) 6 else 0, r = if (c == 0) 6 else 0)
                }
            }
            error = add(txt("Elige una categoría para continuar.", 12f, Pal.error, Fonts.medium), MATCH, WRAP)
            error.visibility = View.GONE
        }
    }

    private fun tile(cat: Category): LinearLayout {
        val on = cat.key == selected
        val t = vbox(8, 8)
        t.gravity = Gravity.CENTER
        t.background = rounded(if (on) Pal.tealSoft else Pal.surface, dpf(14f), if (on) Pal.primary else Pal.border, dp(1))
        t.isClickable = true
        t.contentDescription = cat.name + if (on) ", seleccionado" else ""
        t.add(iconTile(cat.icon, 58), WRAP, WRAP, b = 14)
        t.add(txt(cat.name, 14f, Pal.text), WRAP, WRAP)
        t.setOnClickListener { selected = cat.key; build() }
        return t
    }
}
