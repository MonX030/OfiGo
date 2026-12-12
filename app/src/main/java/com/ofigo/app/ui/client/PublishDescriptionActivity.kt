package com.ofigo.app.ui.client

import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import com.ofigo.app.R
import com.ofigo.app.data.AppState
import com.ofigo.app.data.DemoData
import com.ofigo.app.data.PhotoStore
import com.ofigo.app.data.Security
import com.ofigo.app.ui.BaseActivity
import com.ofigo.app.ui.kit.*

/** Pantalla 13 · Publicar trabajo, paso 2 de 4 ("Cuéntanos qué sucede"). */
class PublishDescriptionActivity : BaseActivity() {

    private val pickPhoto = 41
    private var photos = mutableListOf<String>()
    private var draft: String? = null
    private lateinit var desc: Field
    private lateinit var photoRow: LinearLayout
    private lateinit var counter: android.widget.TextView

    override fun build() {
        if (draft == null) {
            draft = AppState.reqDescription
            photos = AppState.reqPhotos.toMutableList()
        } else if (::desc.isInitialized) draft = desc.text
        val cat = DemoData.category(AppState.reqCategory) ?: DemoData.categories[1]

        screen("Descripción", "Publicar trabajo", below = stepper(2, "Descripción"), bottom = {
            add(primaryButton("Continuar", arrow = true) {
                hideKeyboard()
                if (!desc.setError(Security.text(desc.text, 15, 500, "qué sucede"))) {
                    reveal(desc.root); return@primaryButton
                }
                AppState.reqDescription = desc.text.trim()
                AppState.reqPhotos = photos
                go(PublishLocationActivity::class.java)
            }, MATCH, WRAP)
            add(small("Tu trabajo aún no se publicará").apply { gravity = Gravity.CENTER }, MATCH, WRAP, t = 8)
        }) {
            add(h2("Cuéntanos qué sucede").apply { textSize = 22f }, WRAP, WRAP, t = 8)
            add(body("Comparte los detalles para que puedan darte una mejor propuesta."), MATCH, WRAP, t = 6, b = 14)
            add(pill(cat.name, Pal.tealSoft, Pal.text, cat.icon), WRAP, WRAP, b = 18)
            desc = Field(this@PublishDescriptionActivity, "Descripción del problema", hint = "Describe qué falla y dónde ocurre",
                initial = draft ?: "", multiline = true, maxLength = 500, helper = "Incluye qué falla y dónde ocurre.", counter = true)
            add(desc.root, MATCH, WRAP, b = 18)

            val head = add(hbox(), MATCH, WRAP, b = 10)
            head.add(txt("Fotos del problema", 13f, Pal.text, Fonts.medium), 0, WRAP, 1f)
            counter = head.add(small(""), WRAP, WRAP)
            photoRow = add(hbox(), MATCH, WRAP)
            add(small("JPG o PNG · Máximo 10 MB por foto"), WRAP, WRAP, t = 8, b = 8)
            renderPhotos()
        }
    }

    private fun renderPhotos() {
        photoRow.removeAllViews()
        counter.text = "Opcional · ${photos.size} de ${PhotoStore.MAX_PHOTOS}"
        photos.forEach { token ->
            val f = FrameLayout(this)
            val iv = ImageView(this)
            iv.scaleType = ImageView.ScaleType.CENTER_CROP
            iv.setImageBitmap(PhotoStore.thumbnail(this, token, dp(100)))
            iv.clipRounded(dpf(12f))
            iv.contentDescription = "Foto adjunta"
            f.addView(iv, FrameLayout.LayoutParams(dp(100), dp(100)))
            val x = FrameLayout(this)
            x.background = oval(Pal.surface)
            x.elevation = dpf(2f)
            x.contentDescription = "Quitar foto"
            x.addView(icon(R.drawable.ic_close, Pal.text, 16), FrameLayout.LayoutParams(dp(16), dp(16), Gravity.CENTER))
            x.setOnClickListener {
                photos.remove(token)
                PhotoStore.delete(token)
                AppState.reqPhotos = photos
                renderPhotos()
            }
            f.addView(x, FrameLayout.LayoutParams(dp(28), dp(28), Gravity.END or Gravity.TOP).apply { setMargins(0, dp(4), dp(4), 0) })
            photoRow.add(f, dp(100), dp(100), r = 10)
        }
        if (photos.size < PhotoStore.MAX_PHOTOS) {
            val add = vbox()
            add.gravity = Gravity.CENTER
            add.background = GradientDrawable().apply {
                cornerRadius = dpf(12f)
                setColor(Pal.surface)
                setStroke(dp(1), Pal.border, dpf(6f), dpf(4f))
            }
            add.isClickable = true
            add.contentDescription = "Adjuntar foto"
            add.add(icon(R.drawable.ic_camera, Pal.text2, 24), WRAP, WRAP, b = 6)
            add.add(txt("Adjuntar foto", 13f, Pal.text2), WRAP, WRAP)
            add.setOnClickListener { openPicker() }
            photoRow.add(add, 0, dp(100), 1f)
        }
    }

    /** Abre el selector de imágenes del sistema (no requiere permisos de almacenamiento). */
    private fun openPicker() {
        val i = Intent(Intent.ACTION_GET_CONTENT)
        i.type = "image/*"
        i.addCategory(Intent.CATEGORY_OPENABLE)
        i.putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("image/jpeg", "image/png"))
        try {
            @Suppress("DEPRECATION")
            startActivityForResult(Intent.createChooser(i, "Elige una foto"), pickPhoto)
        } catch (e: Exception) {
            toast("No hay una app de galería disponible en este dispositivo.")
        }
    }

    @Deprecated("API de resultados de Activity (sin AndroidX)")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        @Suppress("DEPRECATION")
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != pickPhoto || resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        when (val r = PhotoStore.import(this, uri)) {
            is PhotoStore.Result.Ok -> {
                photos.add(r.token)
                AppState.reqPhotos = photos
                draft = desc.text
                renderPhotos()
            }
            is PhotoStore.Result.Error -> toast(r.message)
        }
    }
}
