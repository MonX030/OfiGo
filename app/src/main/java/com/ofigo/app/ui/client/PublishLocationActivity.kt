package com.ofigo.app.ui.client

import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import com.ofigo.app.R
import com.ofigo.app.data.AppState
import com.ofigo.app.data.Colonia
import com.ofigo.app.data.DemoData
import com.ofigo.app.ui.BaseActivity
import com.ofigo.app.ui.kit.*
import java.text.Normalizer

/** Pantalla 14 · Publicar trabajo, paso 3 de 4 ("¿Dónde es el trabajo?"). */
class PublishLocationActivity : BaseActivity() {

    private var city = ""
    private var colonia = ""
    private var query: String? = null
    private var typed = false
    private lateinit var results: LinearLayout
    private lateinit var error: TextView

    override fun build() {
        if (city.isEmpty()) {
            city = AppState.reqCity
            colonia = AppState.reqColonia
        }
        if (query == null) query = colonia

        screen("Ubicación", "Publicar trabajo", below = stepper(3, "Ubicación"), bottom = {
            add(primaryButton("Continuar", arrow = true) {
                hideKeyboard()
                val list = DemoData.colonias[city].orEmpty()
                if (list.none { it.name == colonia }) {
                    error.visibility = View.VISIBLE
                    reveal(error)
                    return@primaryButton
                }
                AppState.reqCity = city
                AppState.reqColonia = colonia
                go(PublishBudgetActivity::class.java)
            }, MATCH, WRAP)
            add(small("Tu trabajo aún no se publicará").apply { gravity = Gravity.CENTER }, MATCH, WRAP, t = 8)
        }) {
            add(h2("¿Dónde es el trabajo?").apply { textSize = 22f }, WRAP, WRAP, t = 8)
            add(body("Elige la colonia para encontrar profesionales cerca de ti."), MATCH, WRAP, t = 6, b = 16)
            val citySel = SelectField(this@PublishLocationActivity, "Ciudad", DemoData.cities, city) {
                city = it
                colonia = ""
                query = ""
                typed = false
                build()
            }
            add(citySel.root, MATCH, WRAP, b = 14)

            val search = Field(this@PublishLocationActivity, "Colonia o código postal", R.drawable.ic_search,
                "Busca por colonia o C.P.", query ?: "", maxLength = 40)
            val clear = FrameLayout(this@PublishLocationActivity)
            clear.contentDescription = "Borrar búsqueda"
            clear.addView(icon(R.drawable.ic_close, Pal.text2, 18), FrameLayout.LayoutParams(dp(18), dp(18), Gravity.CENTER))
            clear.setOnClickListener { search.edit.setText("") }
            search.addTrailing(clear.also { it.layoutParams = LinearLayout.LayoutParams(dp(32), dp(32)) })
            search.edit.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                override fun afterTextChanged(s: Editable?) {
                    query = s.toString()
                    typed = true
                    renderResults()
                }
            })
            add(search.root, MATCH, WRAP, b = 14)

            add(txt("Selecciona tu colonia", 13f, Pal.text, Fonts.medium), WRAP, WRAP, b = 8)
            results = add(vbox(), MATCH, WRAP)
            error = add(txt("Selecciona una colonia de la lista para continuar.", 12f, Pal.error, Fonts.medium), MATCH, WRAP, t = 4)
            error.visibility = View.GONE
            add(infoBox("Solo mostraremos tu colonia. Tu dirección exacta no será pública.", R.drawable.ic_shield), MATCH, WRAP, t = 10, b = 8)
            renderResults()
        }
    }

    private fun norm(s: String) = Normalizer.normalize(s.lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{M}"), "")
        .replace("col.", "").trim()

    private fun matches(c: Colonia, q: String) = q.isEmpty() || norm(c.name).contains(q) || c.cp.startsWith(q)

    /**
     * Muestra las colonias de la localidad elegida que coinciden con la búsqueda.
     * Si se escribe algo, también busca en las demás localidades de la zona
     * (por ejemplo, escribir "73170" muestra el Centro de Huauchinango).
     */
    private fun renderResults() {
        results.removeAllViews()
        val q = norm(query ?: "")
        val here = DemoData.colonias[city].orEmpty().filter { matches(it, q) }
        here.forEach { results.add(row(it, city), MATCH, WRAP, b = 8) }
        val elsewhere = if (q.isEmpty() || !typed) emptyList() else DemoData.cities.filter { it != city }.flatMap { other ->
            DemoData.colonias[other].orEmpty().filter { matches(it, q) }.map { other to it }
        }
        if (here.isEmpty()) {
            results.add(small(if (elsewhere.isEmpty()) "No encontramos colonias con ese nombre o código postal en la zona."
                else "No hay coincidencias en $city."), MATCH, WRAP, b = 6)
        }
        if (elsewhere.isNotEmpty()) {
            results.add(txt("En otras localidades cercanas", 12f, Pal.text2, Fonts.semibold), MATCH, WRAP, t = 4, b = 6)
            elsewhere.take(8).forEach { (other, c) -> results.add(row(c, other), MATCH, WRAP, b = 8) }
        }
    }

    private fun row(c: Colonia, inCity: String): LinearLayout {
        val on = c.name == colonia && inCity == city
        val r = hbox(14, 12)
        r.background = rounded(Pal.surface, dpf(14f), if (on) Pal.primary else Pal.border, dp(if (on) 2 else 1))
        r.isClickable = true
        r.contentDescription = "${c.name}, $inCity, código postal ${c.cp}" + if (on) ", seleccionada" else ""
        r.add(icon(R.drawable.ic_pin, Pal.text2, 20), WRAP, WRAP, r = 12)
        val col = r.add(vbox(), 0, WRAP, 1f)
        col.add(txt(c.name, 14f, Pal.text), WRAP, WRAP)
        col.add(small(if (inCity == city) "${c.municipality} · C.P. ${c.cp}" else "$inCity · C.P. ${c.cp}"), WRAP, WRAP, t = 2)
        if (on) r.add(icon(R.drawable.ic_check_circle, Pal.primary, 20), WRAP, WRAP)
        r.setOnClickListener {
            if (inCity != city) {
                // Elegir una colonia de otra localidad cambia también la ciudad.
                city = inCity
                colonia = c.name
                query = c.name
                typed = false
                build()
                return@setOnClickListener
            }
            colonia = c.name
            error.visibility = View.GONE
            hideKeyboard()
            renderResults()
        }
        return r
    }
}
