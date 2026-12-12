package com.ofigo.app.ui.worker

import android.view.Gravity
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import com.ofigo.app.R
import com.ofigo.app.data.AppState
import com.ofigo.app.data.DemoData
import com.ofigo.app.data.Security
import com.ofigo.app.ui.BaseActivity
import com.ofigo.app.ui.client.ProfessionalProfileActivity
import com.ofigo.app.ui.kit.*

/**
 * Pantalla 33 · "Mi perfil profesional".
 * El perfil de trabajador de ejemplo es el de Javier Hernández (como en el diseño).
 */
class WorkerProfileActivity : BaseActivity() {

    override fun build() {
        val t = DemoData.technicians[0]
        lateinit var bio: Field
        lateinit var primary: SelectField
        lateinit var secondary: SelectField
        lateinit var colonias: SelectField
        lateinit var radius: SelectField
        lateinit var invoice: CheckRow
        lateinit var tradeError: android.widget.TextView

        screen("Mi perfil profesional", "Trabajador", back = false, tab = Tab.PROFILE, bottom = {
            add(primaryButton("Guardar perfil") {
                hideKeyboard()
                val okBio = bio.setError(Security.text(bio.text, 20, 300, "tu biografía"))
                val same = secondary.value != "Ninguno" && primary.value == secondary.value
                tradeError.visibility = if (same) android.view.View.VISIBLE else android.view.View.GONE
                if (!okBio) { reveal(bio.root); return@primaryButton }
                if (same) { reveal(tradeError); return@primaryButton }
                AppState.profileBio = bio.text.trim()
                AppState.profilePrimary = primary.value
                AppState.profileSecondary = secondary.value
                AppState.profileColonias = colonias.value
                AppState.profileRadius = radius.value
                AppState.profileInvoice = invoice.checked
                toast("Perfil guardado.")
            }, MATCH, WRAP)
        }) {
            add(outlineButton("Ver perfil") {
                go(ProfessionalProfileActivity::class.java) { putExtra("tech", t.id); putExtra("preview", true) }
            }, MATCH, WRAP, t = 12, b = 14)

            val a = add(card(), MATCH, WRAP, b = 12)
            val row = a.add(hbox(), MATCH, WRAP, b = 14)
            val pic = FrameLayout(this@WorkerProfileActivity)
            val photo = ImageView(this@WorkerProfileActivity)
            photo.setImageResource(R.drawable.avatar_javier)
            photo.scaleType = ImageView.ScaleType.CENTER_CROP
            photo.clipCircle()
            photo.contentDescription = "Foto de perfil"
            pic.addView(photo, FrameLayout.LayoutParams(dp(64), dp(64)))
            val cam = FrameLayout(this@WorkerProfileActivity)
            cam.background = oval(Pal.primary)
            cam.contentDescription = "Cambiar foto"
            cam.addView(icon(R.drawable.ic_camera, Pal.onPrimary, 13), FrameLayout.LayoutParams(dp(13), dp(13), Gravity.CENTER))
            cam.setOnClickListener { toast("Cambiar la foto de perfil no está disponible en este prototipo.") }
            pic.addView(cam, FrameLayout.LayoutParams(dp(24), dp(24), Gravity.END or Gravity.BOTTOM))
            row.add(pic, dp(68), dp(68), r = 14)
            val col = row.add(vbox(), 0, WRAP, 1f)
            col.add(txt(t.name, 18f, Pal.text, Fonts.bold), WRAP, WRAP)
            col.add(small("★ ${t.rating} (${t.reviews} reseñas)"), WRAP, WRAP, t = 2)
            col.add(small("Perfil de trabajador"), WRAP, WRAP, t = 2)

            val bh = a.add(hbox(), MATCH, WRAP, b = 6)
            bh.add(txt("Biografía", 13f, Pal.text, Fonts.medium), 0, WRAP, 1f)
            val edit = bh.add(icon(R.drawable.ic_edit, Pal.text2, 18), WRAP, WRAP)
            edit.contentDescription = "Editar biografía"
            bio = Field(this@WorkerProfileActivity, null, hint = "Cuenta tu experiencia", initial = AppState.profileBio,
                multiline = true, maxLength = 300, counter = true)
            edit.setOnClickListener { bio.edit.requestFocus(); bio.edit.setSelection(bio.edit.text.length) }
            a.add(bio.root, MATCH, WRAP)

            val b = add(card(), MATCH, WRAP, b = 12)
            b.add(txt("Mis oficios y cobertura", 18f, Pal.text, Fonts.medium), WRAP, WRAP, b = 10)
            fun pair(l1: String, f1: SelectField, l2: String, f2: SelectField): LinearLayout {
                val r = hbox()
                r.gravity = Gravity.TOP
                val c1 = r.add(vbox(), 0, WRAP, 1f, r = 6)
                c1.add(small(l1), WRAP, WRAP, b = 6); c1.add(f1.root, MATCH, WRAP)
                val c2 = r.add(vbox(), 0, WRAP, 1f, l = 6)
                c2.add(small(l2), WRAP, WRAP, b = 6); c2.add(f2.root, MATCH, WRAP)
                return r
            }
            primary = SelectField(this@WorkerProfileActivity, null, DemoData.tradeOptions, AppState.profilePrimary, filled = true)
            secondary = SelectField(this@WorkerProfileActivity, null, DemoData.tradeOptions + "Ninguno", AppState.profileSecondary, filled = true)
            b.add(pair("Principal", primary, "Secundario", secondary), MATCH, WRAP)
            tradeError = b.add(txt("El oficio secundario debe ser distinto al principal.", 12f, Pal.error, Fonts.medium), MATCH, WRAP, t = 4)
            tradeError.visibility = android.view.View.GONE
            lateinit var coverage: android.widget.TextView
            val updateCoverage = { coverage.text = "Cobertura: ${colonias.value} · ${radius.value.lowercase()}" }
            colonias = SelectField(this@WorkerProfileActivity, null, DemoData.coloniaOptions, AppState.profileColonias) { updateCoverage() }
            radius = SelectField(this@WorkerProfileActivity, null, DemoData.radiusOptions, AppState.profileRadius) { updateCoverage() }
            b.add(pair("Zona", colonias, "Radio", radius), MATCH, WRAP, t = 10)
            coverage = b.add(small(""), MATCH, WRAP, t = 8)
            updateCoverage()

            invoice = CheckRow(this@WorkerProfileActivity, "Facturación disponible (CFDI)",
                "Atrae clientes comerciales e institucionales", AppState.profileInvoice, boxed = true)
            add(invoice.root, MATCH, WRAP, b = 12)

            val p = add(card(), MATCH, WRAP, b = 8)
            p.add(h3("Mi portafolio de trabajos"), WRAP, WRAP, b = 10)
            val photos = p.add(hbox(), MATCH, WRAP)
            listOf(R.drawable.work_tablero to "Tablero eléctrico", R.drawable.work_led to "Iluminación LED").forEachIndexed { i, (img, label) ->
                val v = vbox()
                val iv = ImageView(this@WorkerProfileActivity)
                iv.setImageResource(img)
                iv.scaleType = ImageView.ScaleType.CENTER_CROP
                iv.clipRounded(dpf(12f))
                iv.contentDescription = label
                v.add(iv, MATCH, dp(90))
                v.add(small(label), WRAP, WRAP, t = 6)
                photos.add(v, 0, WRAP, 1f, l = if (i == 1) 6 else 0, r = if (i == 0) 6 else 0)
            }
        }
    }
}
