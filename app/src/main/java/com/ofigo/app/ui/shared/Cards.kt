package com.ofigo.app.ui.shared

import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import com.ofigo.app.R
import com.ofigo.app.data.AppState
import com.ofigo.app.data.DemoData
import com.ofigo.app.data.Job
import com.ofigo.app.data.PhotoStore
import com.ofigo.app.ui.BaseActivity
import com.ofigo.app.ui.kit.*
import java.util.Locale

/*
 * Tarjetas que se repiten en varias pantallas.
 */

private val MX = Locale("es", "MX")

fun money(v: Double): String = String.format(MX, "$%,.2f", v)
fun moneyInt(v: Int): String = String.format(MX, "$%,d", v)

/** Monto acordado del servicio (propuesta aceptada por el cliente). */
fun agreedAmount(): Int = DemoData.proposal(AppState.acceptedTech.ifEmpty { "javier" }).amount

/** Tarjeta con la solicitud del cliente: oficio, título y colonia. */
fun BaseActivity.requestCard(extra: (LinearLayout.() -> Unit)? = null): LinearLayout {
    val cat = DemoData.category(AppState.reqCategory) ?: DemoData.categories[1]
    val c = card(18)
    c.add(jobHeader(cat.icon, cat.trade, AppState.reqTitle, AppState.reqPlace), MATCH, WRAP)
    if (extra != null) c.extra()
    return c
}

/** Tarjeta con un trabajo publicado (vista del trabajador). */
fun BaseActivity.jobCard(job: Job, priceTitle: String, price: String = job.priceLabel): LinearLayout {
    val c = card(18)
    c.add(jobHeader(job.icon, job.trade, job.title, "${job.colonia} · ${fmtKm(job.distanceKm)}"), MATCH, WRAP)
    c.add(small(priceTitle).apply { textSize = 11f }, WRAP, WRAP, t = 8)
    c.add(txt(price, 20f, Pal.primary, Fonts.bold), WRAP, WRAP, t = 2)
    return c
}

fun fmtKm(km: Double) = String.format(MX, "%.1f km", km)

/** Fila horizontal con miniaturas de las fotos de la solicitud. */
fun BaseActivity.photoRow(sizeDp: Int = 88): LinearLayout {
    val row = hbox()
    AppState.reqPhotos.forEach { token ->
        val iv = ImageView(this)
        iv.scaleType = ImageView.ScaleType.CENTER_CROP
        iv.setImageBitmap(PhotoStore.thumbnail(this, token, dp(sizeDp)))
        iv.clipRounded(dpf(12f))
        iv.contentDescription = "Foto del problema"
        row.add(iv, dp(sizeDp), dp(sizeDp), r = 8)
    }
    return row
}

/** Recuadro "Visita propuesta · Jueves · 16:00 / Materiales". */
fun BaseActivity.visitInfo(): LinearLayout {
    val v = hbox(14, 12)
    v.gravity = Gravity.TOP
    v.background = rounded(Pal.surfaceAlt, dpf(14f))
    v.add(icon(R.drawable.ic_info, Pal.text2, 18), WRAP, WRAP, r = 10, t = 1)
    val col = v.add(vbox(), 0, WRAP, 1f)
    val state = if (AppState.visitConfirmed) "Visita confirmada" else "Visita propuesta"
    col.add(txt("$state · ${DemoData.VISIT_LABEL}", 13f, Pal.text, Fonts.medium), WRAP, WRAP)
    col.add(small(materialsLine()), WRAP, WRAP, t = 2)
    return v
}

fun materialsLine(): String =
    if (AppState.proposalJob.ifEmpty { "j1" } == "j1") "Materiales: María ya tiene los 3 contactos."
    else "Materiales: por acordar."

/** Encabezado de sección con texto a la derecha ("3 propuestas recibidas · Precios en MXN"). */
fun BaseActivity.sectionRow(left: String, right: String?, rightColor: Int = Pal.text2): LinearLayout {
    val r = hbox()
    r.add(txt(left, 13f, Pal.text, Fonts.medium), 0, WRAP, 1f)
    if (right != null) r.add(txt(right, 12f, rightColor), WRAP, WRAP)
    return r
}
