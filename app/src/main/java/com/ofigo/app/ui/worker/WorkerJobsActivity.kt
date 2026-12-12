package com.ofigo.app.ui.worker

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import com.ofigo.app.R
import com.ofigo.app.data.DemoData
import com.ofigo.app.data.Job
import com.ofigo.app.ui.BaseActivity
import com.ofigo.app.ui.kit.*
import com.ofigo.app.ui.shared.jobCard

/**
 * Pantalla 25 · "Trabajos cerca de ti" (inicio del trabajador).
 * Incluye los estados de las pantallas 39, 40 y 41 del diseño:
 * cargando, sin trabajos disponibles y sin conexión.
 */
class WorkerJobsActivity : BaseActivity() {

    private enum class State { LOADING, LIST, OFFLINE }

    private var trade = "todos"
    private var radius = 5
    private var byPrice = false
    private var state = State.LOADING
    private val handler = Handler(Looper.getMainLooper())
    private val anims = mutableListOf<android.animation.ValueAnimator>()

    private lateinit var listArea: LinearLayout
    private lateinit var countLabel: TextView
    private lateinit var updatedLabel: TextView
    private lateinit var offlineArea: LinearLayout

    override fun build() {
        screen(header = logoHeader("Trabajador"), tab = Tab.HOME) {
            offlineArea = add(vbox(), MATCH, WRAP)
            add(txt("Trabajos cerca de ti", 24f, Pal.text, Fonts.bold), WRAP, WRAP, t = 4)
            add(body("Tu próximo trabajo, en tu zona."), WRAP, WRAP, t = 4, b = 14)

            val tradeSel = SelectField(this@WorkerJobsActivity, null, DemoData.tradeFilters.map { it.second },
                DemoData.tradeFilters.first { it.first == trade }.second, R.drawable.ic_grid) { label ->
                trade = DemoData.tradeFilters.first { it.second == label }.first
                load()
            }
            add(tradeSel.root, MATCH, WRAP, b = 10)

            val row = add(hbox(), MATCH, WRAP, b = 18)
            val dist = SelectField(this@WorkerJobsActivity, null, DemoData.distanceFilters.map { it.second },
                DemoData.distanceFilters.first { it.first == radius }.second, R.drawable.ic_target, filled = true) { label ->
                radius = DemoData.distanceFilters.first { it.second == label }.first
                load()
            }
            row.add(dist.root, dp(190), WRAP)
            row.add(space(), 0, 1, 1f)
            val sort = txt(if (byPrice) "Mejor pagados" else "Más cercanos", 13f, Pal.text2, Fonts.medium)
            sort.setPadding(dp(8), dp(10), 0, dp(10))
            sort.contentDescription = "Orden: ${sort.text}. Toca para cambiar."
            sort.setOnClickListener {
                byPrice = !byPrice
                sort.text = if (byPrice) "Mejor pagados" else "Más cercanos"
                renderList()
            }
            row.add(sort, WRAP, WRAP)

            val info = add(hbox(), MATCH, WRAP, b = 12)
            countLabel = info.add(txt("", 13f, Pal.text2), 0, WRAP, 1f)
            updatedLabel = info.add(link("Actualizado ahora", 12f) { load() }, WRAP, WRAP)
            listArea = add(vbox(), MATCH, WRAP, b = 8)
        }
        load()
    }

    override fun onRefresh() {
        renderList()
    }

    /** Hay conexión si el sistema reporta una red con acceso a internet. */
    private fun isOnline(): Boolean {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val net = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(net) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    /** Muestra el estado de carga (pantalla 39) y después la lista o el aviso sin conexión. */
    private fun load() {
        handler.removeCallbacksAndMessages(null)
        state = State.LOADING
        renderList()
        handler.postDelayed({
            state = if (isOnline()) State.LIST else State.OFFLINE
            renderList()
        }, 900)
    }

    private fun filtered(): List<Job> {
        val list = DemoData.jobs.filter { (trade == "todos" || it.tradeKey == trade) && it.distanceKm <= radius }
        return if (byPrice) list.sortedByDescending { it.minPrice } else list.sortedBy { it.distanceKm }
    }

    private fun renderList() {
        if (!::listArea.isInitialized) return
        anims.forEach { it.cancel() }
        anims.clear()
        listArea.removeAllViews()
        offlineArea.removeAllViews()

        if (state == State.LOADING) {
            countLabel.text = "Actualizando trabajos cerca de Xicotepec..."
            updatedLabel.visibility = View.GONE
            repeat(3) { listArea.add(skeletonRow(), MATCH, WRAP, b = 14) }
            return
        }
        updatedLabel.visibility = View.VISIBLE
        val jobs = filtered()
        if (state == State.OFFLINE) {
            offlineArea.add(offlineCard(), MATCH, WRAP, b = 16)
            updatedLabel.text = "Guardados en el dispositivo"
            updatedLabel.setTextColor(Pal.text2)
        } else {
            updatedLabel.text = "Actualizado ahora"
            updatedLabel.setTextColor(Pal.primary)
        }
        countLabel.text = "${jobs.size} ${if (jobs.size == 1) "trabajo disponible" else "trabajos disponibles"}"
        if (jobs.isEmpty()) {
            listArea.add(emptyCard(), MATCH, WRAP)
            return
        }
        jobs.forEach { job ->
            val c = jobCard(job, "Estimado · MXN")
            c.add(primaryButton("Ver detalles") {
                go(JobDetailActivity::class.java) { putExtra("job", job.id) }
            }, MATCH, WRAP, t = 12)
            listArea.add(c, MATCH, WRAP, b = 14)
        }
    }

    private fun skeletonRow(): LinearLayout {
        val r = hbox(4, 4)
        r.gravity = Gravity.TOP
        val sq = View(this); sq.background = rounded(Pal.skeleton, dpf(6f))
        r.add(sq, dp(24), dp(24), r = 14)
        val col = r.add(vbox(), 0, WRAP, 1f)
        listOf(0.7f, 0.85f, 0.45f).forEach { w ->
            val bar = hbox()
            val v = View(this); v.background = rounded(Pal.skeleton, dpf(4f))
            bar.add(v, 0, dp(9), w)
            bar.add(space(), 0, 1, 1f - w)
            col.add(bar, MATCH, WRAP, b = 9)
        }
        anims.add(r.pulse())
        return r
    }

    /** Estado de la pantalla 40: no hay trabajos con los filtros elegidos. */
    private fun emptyCard(): LinearLayout {
        val c = card(24)
        c.gravity = Gravity.CENTER_HORIZONTAL
        val circle = FrameLayout(this)
        circle.background = oval(Pal.surfaceAlt)
        circle.addView(icon(R.drawable.ic_work, Pal.text2, 24), FrameLayout.LayoutParams(dp(24), dp(24), Gravity.CENTER))
        c.add(circle, dp(52), dp(52), b = 16)
        c.add(h3("No hay trabajos disponibles\nen esta zona").apply { textSize = 17f; gravity = Gravity.CENTER }, MATCH, WRAP)
        c.add(body("Prueba con otra categoría o amplía la distancia de búsqueda.").apply { gravity = Gravity.CENTER }, MATCH, WRAP, t = 6, b = 18)
        c.add(primaryButton("Actualizar") {
            trade = "todos"; radius = 10
            build()
        }, MATCH, WRAP)
        return c
    }

    /** Estado de la pantalla 41: sin conexión, con los trabajos guardados en el teléfono. */
    private fun offlineCard(): LinearLayout {
        val c = card(18)
        c.gravity = Gravity.CENTER_HORIZONTAL
        val h = c.add(hbox(), WRAP, WRAP)
        h.add(icon(R.drawable.ic_wifi_off, Pal.text, 22), WRAP, WRAP, r = 8)
        h.add(txt("No tienes conexión", 17f, Pal.text, Fonts.bold), WRAP, WRAP)
        c.add(body("Revisa tu conexión. Tus trabajos guardados siguen disponibles.").apply { gravity = Gravity.CENTER }, MATCH, WRAP, t = 6, b = 12)
        c.add(primaryButton("Reintentar") {
            if (isOnline()) load() else toast("Sigues sin conexión.")
        }, MATCH, WRAP)
        return c
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        anims.forEach { it.cancel() }
        super.onDestroy()
    }
}
