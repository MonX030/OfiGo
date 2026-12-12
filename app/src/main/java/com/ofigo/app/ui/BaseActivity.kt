package com.ofigo.app.ui

import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import com.ofigo.app.R
import com.ofigo.app.data.AppState
import com.ofigo.app.ui.auth.LoginActivity
import com.ofigo.app.ui.client.ApplicantsActivity
import com.ofigo.app.ui.client.ClientHomeActivity
import com.ofigo.app.ui.shared.AccountSettingsActivity
import com.ofigo.app.ui.shared.NotificationsActivity
import com.ofigo.app.ui.worker.MyApplicationsActivity
import com.ofigo.app.ui.worker.WorkerJobsActivity
import com.ofigo.app.ui.worker.WorkerProfileActivity
import com.ofigo.app.ui.kit.*

/**
 * Clase base de todas las pantallas.
 * Aplica el tema (claro/oscuro), arma la estructura común del diseño
 * (fondo con círculos, encabezado, contenido con desplazamiento, botones fijos y barra inferior)
 * y ofrece funciones de navegación.
 */
abstract class BaseActivity : Activity() {

    /** Pestañas de la barra inferior. */
    enum class Tab { HOME, REQUESTS, PROFILE, NOTIFICATIONS }

    /** true si la pantalla requiere sesión iniciada. */
    open val requiresSession = true

    private var builtDark: Boolean? = null
    private var firstResume = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Pal.resolve(this)
        if (requiresSession && !AppState.sessionActive) {
            startActivity(Intent(this, LoginActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
            finish()
            return
        }
        applyWindowColors()
        builtDark = Pal.dark
        build()
    }

    override fun onResume() {
        super.onResume()
        // Si el usuario cambió la apariencia en otra pantalla, esta se vuelve a dibujar.
        Pal.resolve(this)
        if (builtDark != null && builtDark != Pal.dark) {
            builtDark = Pal.dark
            applyWindowColors()
            build()
        } else if (!firstResume) {
            onRefresh()
        }
        firstResume = false
    }

    /** Construye la interfaz de la pantalla. */
    abstract fun build()

    /** Se llama al volver a la pantalla para actualizar datos que pudieron cambiar. */
    open fun onRefresh() {}

    @Suppress("DEPRECATION")
    private fun applyWindowColors() {
        window.statusBarColor = Pal.bg
        window.navigationBarColor = Pal.bg
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        var flags = 0
        if (!Pal.dark) {
            flags = flags or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
            if (Build.VERSION.SDK_INT >= 26) flags = flags or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        }
        window.decorView.systemUiVisibility = flags
    }

    // ------------------------------------------------------------------ Estructura de pantalla

    lateinit var content: LinearLayout
    lateinit var scroll: ScrollView

    /**
     * Arma la pantalla.
     * @param title título del encabezado (null = sin encabezado estándar)
     * @param overline texto azul pequeño sobre el título ("PUBLICAR TRABAJO")
     * @param back muestra la flecha para regresar
     * @param tab pestaña activa de la barra inferior (null = sin barra)
     * @param header encabezado personalizado (inicio, chat)
     * @param bottom botones fijos en la parte inferior
     * @param below vista fija entre el encabezado y el contenido (indicador de pasos)
     */
    fun screen(
        title: String? = null,
        overline: String? = null,
        back: Boolean = true,
        tab: Tab? = null,
        header: View? = null,
        below: View? = null,
        bottom: (LinearLayout.() -> Unit)? = null,
        centered: Boolean = false,
        fill: LinearLayout.() -> Unit
    ) {
        val root = FrameLayout(this)
        root.addView(BlobBackground(this), FrameLayout.LayoutParams(MATCH, MATCH))
        val column = vbox()
        root.addView(column, FrameLayout.LayoutParams(MATCH, MATCH))

        if (header != null) column.add(header, MATCH, WRAP)
        else if (title != null) column.add(standardHeader(title, overline, back), MATCH, WRAP)
        if (below != null) column.add(below, MATCH, WRAP)

        scroll = ScrollView(this)
        scroll.isFillViewport = true
        scroll.isVerticalScrollBarEnabled = false
        scroll.overScrollMode = View.OVER_SCROLL_NEVER
        content = vbox(16, 12)
        if (centered) content.gravity = Gravity.CENTER_VERTICAL
        scroll.addView(content, FrameLayout.LayoutParams(MATCH, WRAP))
        column.add(scroll, MATCH, 0, 1f)
        content.fill()

        if (bottom != null) {
            val bar = vbox(16, 10)
            bar.bottom()
            column.add(bar, MATCH, WRAP)
        }
        if (tab != null) column.add(bottomNav(tab), MATCH, WRAP)
        setContentView(root)
    }

    private fun standardHeader(title: String, overline: String?, back: Boolean): LinearLayout {
        val h = hbox(16, 14)
        if (back) {
            val b = FrameLayout(this)
            b.background = oval(Pal.surface)
            b.elevation = dpf(1f)
            b.contentDescription = "Regresar"
            b.isClickable = true
            b.setOnClickListener { onBackPressed() }
            b.addView(icon(R.drawable.ic_back, Pal.text, 22), FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER))
            h.add(b, dp(40), dp(40), r = 16)
        }
        val col = h.add(vbox(), 0, WRAP, 1f)
        if (overline != null) col.add(overline(overline), WRAP, WRAP, b = 2)
        col.add(h2(title), WRAP, WRAP)
        return h
    }

    /** Encabezado con el logo de OfiGo y la etiqueta del rol (Inicio y Trabajos). */
    fun logoHeader(roleLabel: String?): LinearLayout {
        val h = hbox(16, 12)
        val logo = ImageView(this)
        logo.setImageResource(R.drawable.logo_ofigo)
        logo.adjustViewBounds = true
        logo.contentDescription = "OfiGo"
        h.add(logo, WRAP, dp(30))
        h.add(space(), 0, 1, 1f)
        if (roleLabel != null) {
            val p = txt(roleLabel, 12f, Pal.primary, Fonts.semibold)
            p.setPadding(dp(14), dp(8), dp(14), dp(8))
            p.background = rounded(Pal.surface, dpf(18f))
            p.isClickable = true
            p.contentDescription = "Rol: $roleLabel. Toca para cambiarlo."
            p.setOnClickListener { go(AccountSettingsActivity::class.java) }
            h.add(p, WRAP, WRAP)
        }
        return h
    }

    /** Indicador "Paso n de 4" con 4 segmentos (publicar trabajo). */
    fun stepper(step: Int, label: String): LinearLayout {
        val v = vbox(16, 14)
        v.setBackgroundColor(Pal.surface)
        val row = v.add(hbox(), MATCH, WRAP)
        row.add(txt("Paso $step de 4", 14f, Pal.text), 0, WRAP, 1f)
        row.add(txt(label, 14f, Pal.text), WRAP, WRAP)
        val segs = v.add(hbox(), MATCH, WRAP, t = 12)
        for (i in 1..4) {
            val s = View(this)
            s.background = rounded(if (i <= step) Pal.primary else Pal.divider, dpf(2f))
            segs.add(s, 0, dp(4), 1f, l = if (i > 1) 4 else 0, r = if (i < 4) 4 else 0)
        }
        return v
    }

    // ------------------------------------------------------------------ Barra inferior

    private fun bottomNav(active: Tab): LinearLayout {
        val worker = AppState.role == AppState.ROLE_WORKER
        val items = if (worker) listOf(
            Triple(Tab.HOME, "Trabajos", R.drawable.ic_work),
            Triple(Tab.REQUESTS, "Postulaciones", R.drawable.ic_requests),
            Triple(Tab.PROFILE, "Perfil", R.drawable.ic_person),
            Triple(Tab.NOTIFICATIONS, "Notificaciones", R.drawable.ic_bell)
        ) else listOf(
            Triple(Tab.HOME, "Inicio", R.drawable.ic_home),
            Triple(Tab.REQUESTS, "Mis solicitudes", R.drawable.ic_requests),
            Triple(Tab.PROFILE, "Perfil", R.drawable.ic_person),
            Triple(Tab.NOTIFICATIONS, "Notificaciones", R.drawable.ic_bell)
        )
        val outer = vbox(12, 8)
        val bar = outer.add(hbox(4, 8), MATCH, WRAP)
        bar.background = rounded(Pal.surface, dpf(22f))
        bar.elevation = dpf(4f)
        for ((tab, label, ic) in items) {
            val on = tab == active
            val item = vbox()
            item.gravity = Gravity.CENTER_HORIZONTAL
            item.isClickable = true
            item.contentDescription = label + if (on) ", seleccionado" else ""
            val iconWrap = FrameLayout(this)
            if (on) iconWrap.background = rounded(Pal.tealSoft, dpf(14f))
            iconWrap.addView(icon(ic, if (on) Pal.teal else Pal.text2, 22), FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER))
            item.add(iconWrap, dp(52), dp(30))
            val t = txt(label, 11f, if (on) Pal.primary else Pal.text2, if (on) Fonts.semibold else Fonts.regular)
            t.maxLines = 1
            item.add(t, WRAP, WRAP, t = 3)
            item.setOnClickListener { if (!on) openTab(tab) }
            bar.add(item, 0, WRAP, 1f)
        }
        return outer
    }

    fun openTab(tab: Tab) {
        val worker = AppState.role == AppState.ROLE_WORKER
        val target: Class<*>? = when (tab) {
            Tab.HOME -> if (worker) WorkerJobsActivity::class.java else ClientHomeActivity::class.java
            Tab.REQUESTS -> if (worker) MyApplicationsActivity::class.java else {
                if (AppState.reqPublished) ApplicantsActivity::class.java else null
            }
            Tab.PROFILE -> if (worker) WorkerProfileActivity::class.java else AccountSettingsActivity::class.java
            Tab.NOTIFICATIONS -> NotificationsActivity::class.java
        }
        if (target == null) {
            toast("Aún no tienes solicitudes publicadas. Usa “Publicar nueva solicitud”.")
            return
        }
        startActivity(Intent(this, target).addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT))
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
    }

    // ------------------------------------------------------------------ Navegación

    fun go(cls: Class<*>, extras: Intent.() -> Unit = {}) {
        val i = Intent(this, cls)
        i.extras()
        startActivity(i)
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
    }

    /** Abre una pantalla y borra el historial (por ejemplo, al iniciar o cerrar sesión). */
    fun goClear(cls: Class<*>) {
        startActivity(Intent(this, cls).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
    }

    /** Reemplaza el historial por una pila de pantallas (la última queda visible). */
    fun goStack(vararg classes: Class<*>, extras: Intent.() -> Unit = {}) {
        val intents = classes.mapIndexed { i, c ->
            Intent(this, c).apply {
                if (i == 0) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                if (i == classes.size - 1) extras()
            }
        }
        startActivities(intents.toTypedArray())
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
    }

    /** Regresa a una pantalla que ya está abierta en el historial. */
    fun backTo(cls: Class<*>) {
        startActivity(Intent(this, cls).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }

    /** Abre la pantalla de inicio que corresponde al rol elegido. */
    fun goRoleHome() {
        goClear(if (AppState.role == AppState.ROLE_WORKER) WorkerJobsActivity::class.java else ClientHomeActivity::class.java)
    }

    override fun finish() {
        super.finish()
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }

    fun hideKeyboard() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        currentFocus?.let { imm.hideSoftInputFromWindow(it.windowToken, 0) }
    }

    /** Lleva la vista al área visible (para mostrar el primer error). */
    fun reveal(v: View) {
        var y = 0
        var cur: View? = v
        while (cur != null && cur !== content) {
            y += cur.top
            cur = cur.parent as? View
        }
        scroll.post { scroll.smoothScrollTo(0, (y - dp(24)).coerceAtLeast(0)) }
    }
}
