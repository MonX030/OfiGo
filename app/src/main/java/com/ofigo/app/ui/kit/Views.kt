package com.ofigo.app.ui.kit

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Outline
import android.graphics.Paint
import android.text.Editable
import android.text.InputFilter
import android.text.InputType
import android.text.TextWatcher
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewOutlineProvider
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout

/** Círculos decorativos del fondo (esquina superior derecha e inferior izquierda), como en el diseño. */
class BlobBackground(context: Context) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val d = resources.displayMetrics.density
        canvas.drawColor(Pal.bg)
        paint.color = Pal.blob1; paint.alpha = 255
        canvas.drawCircle(w - 10 * d, 40 * d, 150 * d, paint)
        paint.color = Pal.blob2; paint.alpha = 150
        canvas.drawCircle(w + 30 * d, 150 * d, 110 * d, paint)
        paint.color = Pal.blob3; paint.alpha = 170
        canvas.drawCircle(w + 10 * d, 250 * d, 60 * d, paint)
        paint.color = Pal.blob3; paint.alpha = 140
        canvas.drawCircle(10 * d, h + 20 * d, 140 * d, paint)
        paint.color = Pal.blob2; paint.alpha = 90
        canvas.drawCircle(-40 * d, h - 150 * d, 90 * d, paint)
    }
}

/** Recorta cualquier vista en forma de círculo (fotos de perfil). */
fun View.clipCircle() {
    outlineProvider = object : ViewOutlineProvider() {
        override fun getOutline(view: View, outline: Outline) {
            outline.setOval(0, 0, view.width, view.height)
        }
    }
    clipToOutline = true
}

/** Recorta una vista con esquinas redondeadas. */
fun View.clipRounded(radiusPx: Float) {
    outlineProvider = object : ViewOutlineProvider() {
        override fun getOutline(view: View, outline: Outline) {
            outline.setRoundRect(0, 0, view.width, view.height, radiusPx)
        }
    }
    clipToOutline = true
}

/**
 * Campo de código de 6 dígitos: 6 cajas que avanzan solas al escribir
 * y regresan a la anterior al borrar.
 */
class CodeInputView(context: Context) : LinearLayout(context) {
    private val boxes = mutableListOf<EditText>()
    var onComplete: (() -> Unit)? = null
    var onChange: (() -> Unit)? = null

    init {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER_HORIZONTAL
        for (i in 0 until 6) {
            val e = EditText(context)
            e.inputType = InputType.TYPE_CLASS_NUMBER
            e.filters = arrayOf(InputFilter.LengthFilter(1))
            e.gravity = Gravity.CENTER
            e.textSize = 22f
            e.typeface = Fonts.semibold
            e.setTextColor(Pal.text)
            e.setPadding(0, 0, 0, 0)
            e.isCursorVisible = false
            e.contentDescription = "Dígito ${i + 1} de 6"
            e.setOnFocusChangeListener { _, _ -> refresh() }
            e.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                override fun afterTextChanged(s: Editable?) {
                    if (!s.isNullOrEmpty() && i < 5) boxes[i + 1].requestFocus()
                    refresh()
                    onChange?.invoke()
                    if (value.length == 6) onComplete?.invoke()
                }
            })
            e.setOnKeyListener { _, keyCode, event ->
                if (keyCode == KeyEvent.KEYCODE_DEL && event.action == KeyEvent.ACTION_DOWN &&
                    e.text.isEmpty() && i > 0
                ) {
                    boxes[i - 1].setText("")
                    boxes[i - 1].requestFocus()
                    true
                } else false
            }
            val lp = LayoutParams(0, context.dp(48), 1f)
            lp.setMargins(context.dp(3), 0, context.dp(3), 0)
            addView(e, lp)
            boxes.add(e)
        }
        refresh()
    }

    var error = false
        set(v) { field = v; refresh() }

    val value: String get() = boxes.joinToString("") { it.text.toString() }

    fun clear() {
        boxes.forEach { it.setText("") }
        boxes[0].requestFocus()
    }

    override fun setEnabled(enabled: Boolean) {
        super.setEnabled(enabled)
        boxes.forEach { it.isEnabled = enabled }
        alpha = if (enabled) 1f else 0.5f
    }

    private fun refresh() {
        boxes.forEach {
            val strong = it.hasFocus() || it.text.isNotEmpty()
            val color = when {
                error -> Pal.error
                strong -> Pal.primary
                else -> Pal.border
            }
            it.background = rounded(Pal.surface, context.dpf(10f), color, context.dp(if (strong || error) 2 else 1))
        }
    }
}

/** Fila de 5 estrellas que se pueden tocar para calificar. */
class StarRatingView(context: Context) : LinearLayout(context) {
    var rating = 0
        private set
    var onRate: ((Int) -> Unit)? = null
    private val stars = mutableListOf<ImageView>()

    init {
        orientation = HORIZONTAL
        for (i in 1..5) {
            val col = LinearLayout(context)
            col.orientation = VERTICAL
            col.gravity = Gravity.CENTER_HORIZONTAL
            val iv = ImageView(context)
            iv.contentDescription = "$i de 5 estrellas"
            col.addView(iv, LayoutParams(context.dp(40), context.dp(40)))
            col.addView(context.txt("$i", 12f, Pal.text2), LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT))
            col.setOnClickListener {
                rating = i
                refresh()
                ObjectAnimator.ofFloat(iv, "scaleX", 0.8f, 1f).setDuration(180).start()
                ObjectAnimator.ofFloat(iv, "scaleY", 0.8f, 1f).setDuration(180).start()
                onRate?.invoke(i)
            }
            addView(col, LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f))
            stars.add(iv)
        }
        refresh()
    }

    private fun refresh() {
        stars.forEachIndexed { idx, iv ->
            val on = idx < rating
            iv.setImageResource(if (on) com.ofigo.app.R.drawable.ic_star_fill else com.ofigo.app.R.drawable.ic_star)
            iv.setColorFilter(if (on) Pal.star else Pal.muted)
        }
    }
}

/** Animación suave de "cargando" para los bloques grises del estado de carga. */
fun View.pulse(): ValueAnimator {
    val a = ObjectAnimator.ofFloat(this, "alpha", 1f, 0.45f)
    a.duration = 700
    a.repeatMode = ValueAnimator.REVERSE
    a.repeatCount = ValueAnimator.INFINITE
    a.start()
    return a
}
