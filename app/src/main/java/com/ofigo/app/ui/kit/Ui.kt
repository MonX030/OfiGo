package com.ofigo.app.ui.kit

import android.app.AlertDialog
import android.content.Context
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.text.Editable
import android.text.InputFilter
import android.text.InputType
import android.text.TextUtils
import android.text.TextWatcher
import android.text.method.PasswordTransformationMethod
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.ofigo.app.R
import kotlin.math.roundToInt

/*
 * Kit de componentes visuales de OfiGo.
 * Las pantallas se construyen con estas funciones para que todas compartan
 * los mismos tamaños, colores y comportamientos del diseño de Figma.
 */

const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
const val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT

fun Context.dp(v: Int): Int = (v * resources.displayMetrics.density).roundToInt()
fun Context.dpf(v: Float): Float = v * resources.displayMetrics.density

fun rounded(color: Int, radius: Float, strokeColor: Int = 0, strokeWidth: Int = 0): GradientDrawable =
    GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = radius
        setColor(color)
        if (strokeWidth > 0) setStroke(strokeWidth, strokeColor)
    }

fun oval(color: Int): GradientDrawable = GradientDrawable().apply {
    shape = GradientDrawable.OVAL
    setColor(color)
}

/** Agrega una vista a un LinearLayout con tamaño, peso y márgenes en dp. */
fun <T : View> LinearLayout.add(
    v: T, w: Int = MATCH, h: Int = WRAP, weight: Float = 0f,
    l: Int = 0, t: Int = 0, r: Int = 0, b: Int = 0
): T {
    // Si la vista ya trae un tamaño fijo (iconos, recuadros) y se pide WRAP, se respeta ese tamaño.
    val pre = v.layoutParams
    val fw = if (w == WRAP && pre != null && pre.width > 0) pre.width else w
    val fh = if (h == WRAP && pre != null && pre.height > 0) pre.height else h
    val lp = LinearLayout.LayoutParams(fw, fh, weight)
    lp.setMargins(context.dp(l), context.dp(t), context.dp(r), context.dp(b))
    addView(v, lp)
    return v
}

fun Context.vbox(padH: Int = 0, padV: Int = 0): LinearLayout = LinearLayout(this).apply {
    orientation = LinearLayout.VERTICAL
    setPadding(dp(padH), dp(padV), dp(padH), dp(padV))
}

fun Context.hbox(padH: Int = 0, padV: Int = 0): LinearLayout = LinearLayout(this).apply {
    orientation = LinearLayout.HORIZONTAL
    gravity = Gravity.CENTER_VERTICAL
    setPadding(dp(padH), dp(padV), dp(padH), dp(padV))
}

fun Context.space(): View = View(this)

fun Context.txt(
    text: CharSequence, size: Float = 14f, color: Int = Pal.text,
    font: android.graphics.Typeface = Fonts.regular, lineExtra: Float = 3f
): TextView = TextView(this).apply {
    this.text = text
    setTextSize(TypedValue.COMPLEX_UNIT_SP, size)
    setTextColor(color)
    typeface = font
    setLineSpacing(dpf(lineExtra), 1f)
    includeFontPadding = true
}

fun Context.overline(text: String, color: Int = Pal.primary) =
    txt(text.uppercase(), 11f, color, Fonts.bold).apply { letterSpacing = 0.04f }

fun Context.h1(text: String) = txt(text, 24f, Pal.text, Fonts.bold, 2f)
fun Context.h2(text: String) = txt(text, 20f, Pal.text, Fonts.bold, 2f)
fun Context.h3(text: String) = txt(text, 16f, Pal.text, Fonts.semibold)
fun Context.body(text: String, color: Int = Pal.text2) = txt(text, 14f, color)
fun Context.small(text: String, color: Int = Pal.text2) = txt(text, 12f, color)

fun Context.icon(res: Int, color: Int = Pal.text2, sizeDp: Int = 20): ImageView = ImageView(this).apply {
    setImageResource(res)
    setColorFilter(color)
    layoutParams = LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp))
}

fun Context.tinted(res: Int, color: Int, sizeDp: Int): Drawable {
    val d = resources.getDrawable(res, theme).mutate()
    d.setTint(color)
    d.setBounds(0, 0, dp(sizeDp), dp(sizeDp))
    return d
}

/** Tarjeta blanca con esquinas redondeadas y sombra suave. */
fun Context.card(padDp: Int = 20, radiusDp: Float = 20f): LinearLayout = vbox(padDp, padDp).apply {
    background = rounded(Pal.surface, dpf(radiusDp))
    elevation = dpf(if (Pal.dark) 0f else 1.5f)
}

/** Caja gris claro para avisos y notas. */
fun Context.infoBox(text: String, iconRes: Int = R.drawable.ic_info): LinearLayout = hbox(14, 12).apply {
    background = rounded(Pal.surfaceAlt, dpf(14f))
    gravity = Gravity.TOP
    add(icon(iconRes, Pal.text2, 18), WRAP, WRAP, r = 10, t = 1)
    add(body(text, Pal.text2).apply { textSize = 13f }, 0, WRAP, 1f)
}

/** Recuadro redondeado de color con un icono, usado para los oficios. */
fun Context.iconTile(res: Int, sizeDp: Int = 40, bg: Int = Pal.tealSoft, fg: Int = Pal.teal): FrameLayout =
    FrameLayout(this).apply {
        background = rounded(bg, dpf(sizeDp * 0.28f))
        val iv = icon(res, fg, (sizeDp * 0.55f).toInt())
        addView(iv, FrameLayout.LayoutParams(dp((sizeDp * 0.55f).toInt()), dp((sizeDp * 0.55f).toInt()), Gravity.CENTER))
        layoutParams = LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp))
    }

/** Foto circular o círculo con iniciales. */
fun Context.avatar(photo: Int?, initials: String, sizeDp: Int): View {
    return if (photo != null) {
        ImageView(this).apply {
            setImageResource(photo)
            scaleType = ImageView.ScaleType.CENTER_CROP
            clipCircle()
            contentDescription = "Foto de $initials"
        }
    } else {
        txt(initials, sizeDp * 0.3f, Pal.text2, Fonts.semibold).apply {
            gravity = Gravity.CENTER
            background = oval(Pal.surfaceAlt)
            contentDescription = "Iniciales $initials"
        }
    }
}

// ------------------------------------------------------------------ Botones

private fun Context.baseButton(text: String, arrow: Boolean): TextView = txt(text, 15f, Pal.onPrimary, Fonts.semibold).apply {
    gravity = Gravity.CENTER
    minHeight = dp(48)
    setPadding(dp(20), dp(10), dp(20), dp(10))
    isClickable = true
    isFocusable = true
    if (arrow) {
        compoundDrawablePadding = dp(8)
    }
}

/** Botón principal azul (relleno). */
fun Context.primaryButton(text: String, arrow: Boolean = false, onClick: () -> Unit): TextView =
    baseButton(text, arrow).apply {
        background = rounded(Pal.primary, dpf(24f))
        setTextColor(Pal.onPrimary)
        if (arrow) setCompoundDrawables(null, null, tinted(R.drawable.ic_arrow_fwd, Pal.onPrimary, 20), null)
        setOnClickListener { onClick() }
    }

/** Botón secundario con borde azul. */
fun Context.outlineButton(text: String, arrow: Boolean = false, onClick: () -> Unit): TextView =
    baseButton(text, arrow).apply {
        background = rounded(Pal.surface, dpf(24f), Pal.primary, dp(1) + 1)
        setTextColor(Pal.primary)
        if (arrow) setCompoundDrawables(null, null, tinted(R.drawable.ic_arrow_fwd, Pal.primary, 18), null)
        setOnClickListener { onClick() }
    }

/** Botón con borde rojo para acciones como "Cerrar sesión". */
fun Context.dangerButton(text: String, onClick: () -> Unit): TextView =
    baseButton(text, false).apply {
        background = rounded(Pal.surface, dpf(24f), Pal.error, dp(1) + 1)
        setTextColor(Pal.error)
        setOnClickListener { onClick() }
    }

/** Activa o desactiva visualmente un botón principal. */
fun TextView.setPrimaryEnabled(enabled: Boolean) {
    isEnabled = enabled
    background = rounded(if (enabled) Pal.primary else Pal.divider, context.dpf(24f))
    setTextColor(if (enabled) Pal.onPrimary else Pal.muted)
}

/** Texto azul que funciona como enlace. */
fun Context.link(text: String, size: Float = 13f, onClick: () -> Unit): TextView =
    txt(text, size, Pal.primary, Fonts.semibold).apply {
        setPadding(dp(4), dp(8), dp(4), dp(8))
        isClickable = true
        setOnClickListener { onClick() }
    }

/** Texto gris con un enlace al final: "¿Ya tienes cuenta? Iniciar sesión". */
fun Context.textWithLink(prefix: String, linkText: String, onClick: () -> Unit): LinearLayout =
    hbox().apply {
        gravity = Gravity.CENTER
        add(txt(prefix, 13f, Pal.text2), WRAP, WRAP)
        add(link(linkText, 13f, onClick).apply { typeface = Fonts.medium; setPadding(dp(4), dp(10), 0, dp(10)) }, WRAP, WRAP)
    }

// ------------------------------------------------------------------ Etiquetas

/** Etiqueta tipo píldora ("Pendiente de revisión", "Aceptada · Por coordinar"...). */
fun Context.pill(text: String, bg: Int, fg: Int, iconRes: Int? = null): LinearLayout = hbox(12, 5).apply {
    background = rounded(bg, dpf(14f))
    if (iconRes != null) add(icon(iconRes, fg, 15), WRAP, WRAP, r = 6)
    add(txt(text, 12f, fg, Fonts.semibold), WRAP, WRAP)
}

/** Chip seleccionable (filtros y "¿Qué destacarías?"). */
class Chip(context: Context, text: String, selected: Boolean = false) : TextView(context) {
    var selectedChip = selected
        set(v) { field = v; refresh() }
    init {
        this.text = text
        textSize = 13f
        typeface = Fonts.medium
        gravity = Gravity.CENTER
        setPadding(context.dp(14), context.dp(8), context.dp(14), context.dp(8))
        isClickable = true
        refresh()
    }
    private fun refresh() {
        background = rounded(
            if (selectedChip) Pal.primarySoft else Pal.surface, context.dpf(18f),
            if (selectedChip) Pal.primary else Pal.border, context.dp(1)
        )
        setTextColor(if (selectedChip) Pal.primary else Pal.text2)
    }
}

/** Círculo azul con palomita (pantallas de éxito). */
fun Context.successBadge(sizeDp: Int = 56, filled: Boolean = true): FrameLayout = FrameLayout(this).apply {
    background = if (filled) oval(Pal.primary) else null
    val c = if (filled) Pal.onPrimary else Pal.text2
    addView(icon(R.drawable.ic_check, c, sizeDp / 2), FrameLayout.LayoutParams(dp(sizeDp / 2), dp(sizeDp / 2), Gravity.CENTER))
}

fun Context.divider(): View = View(this).apply { setBackgroundColor(Pal.divider) }

/** Renglón con dato a la izquierda y valor a la derecha. */
fun Context.kv(label: String, value: String, valueColor: Int = Pal.text, bold: Boolean = false): LinearLayout =
    hbox(0, 5).apply {
        add(txt(label, 13f, Pal.text2), 0, WRAP, 1f)
        add(txt(value, if (bold) 18f else 13f, valueColor, if (bold) Fonts.bold else Fonts.medium), WRAP, WRAP)
    }

fun Context.bullet(text: String): LinearLayout = hbox(0, 4).apply {
    gravity = Gravity.TOP
    add(txt("•", 14f, Pal.text2), WRAP, WRAP, r = 8)
    add(body(text), 0, WRAP, 1f)
}

/** Línea con icono de ubicación: "Col. Centro, Xicotepec · 1.2 km". */
fun Context.placeLine(text: String): LinearLayout = hbox(0, 2).apply {
    add(icon(R.drawable.ic_pin, Pal.text2, 15), WRAP, WRAP, r = 6)
    add(txt(text, 12f, Pal.text2), WRAP, WRAP)
}

/** Encabezado de un trabajo con su icono de oficio (tarjetas de trabajo y propuesta). */
fun Context.jobHeader(iconRes: Int, trade: String, title: String, place: String): LinearLayout = vbox().apply {
    val row = add(hbox(), MATCH, WRAP)
    row.gravity = Gravity.TOP
    row.add(iconTile(iconRes, 36), WRAP, WRAP, r = 12)
    val col = row.add(vbox(), 0, WRAP, 1f)
    col.add(txt(trade, 17f, Pal.text, Fonts.bold), WRAP, WRAP)
    col.add(txt(title, 12f, Pal.text2), WRAP, WRAP, t = 2)
    add(placeLine(place), WRAP, WRAP, t = 8)
}

// ------------------------------------------------------------------ Formularios

/**
 * Campo de texto del diseño: etiqueta, caja con borde y error debajo.
 * Opcionalmente lleva icono al inicio y acción al final ("Mostrar", "MXN", limpiar).
 */
class Field(
    val context: Context,
    label: String?,
    iconRes: Int? = null,
    hint: String = "",
    initial: String = "",
    inputType: Int = InputType.TYPE_CLASS_TEXT,
    password: Boolean = false,
    multiline: Boolean = false,
    maxLength: Int = 120,
    prefix: String? = null,
    suffix: String? = null,
    helper: String? = null,
    counter: Boolean = false
) {
    val root: LinearLayout = context.vbox()
    val box: LinearLayout = context.hbox(14, 0)
    val edit: EditText = EditText(context)
    private val helperView: TextView?
    private val errorView: TextView = context.txt("", 12f, Pal.error, Fonts.medium)
    private val counterView: TextView? = if (counter) context.txt("", 12f, Pal.muted) else null
    private var visible = false
    private val defaultHelper = helper

    val text: String get() = edit.text.toString()

    init {
        if (label != null) {
            root.add(context.txt(label, 13f, Pal.text, Fonts.medium), WRAP, WRAP, b = 6)
        }
        if (multiline) box.gravity = Gravity.TOP
        if (iconRes != null) box.add(context.icon(iconRes, Pal.text2, 18), WRAP, WRAP, r = 10, t = if (multiline) 14 else 0)
        if (prefix != null) box.add(context.txt(prefix, 18f, Pal.text, Fonts.semibold), WRAP, WRAP, r = 10)
        edit.background = null
        edit.setText(initial)
        edit.hint = hint
        edit.setHintTextColor(Pal.muted)
        edit.setTextColor(Pal.text)
        edit.textSize = if (prefix != null) 17f else 14f
        edit.typeface = if (prefix != null) Fonts.medium else Fonts.regular
        edit.filters = arrayOf(InputFilter.LengthFilter(maxLength))
        edit.setPadding(0, context.dp(12), 0, context.dp(12))
        if (multiline) {
            edit.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE or
                    InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            edit.minLines = 3
            edit.gravity = Gravity.TOP or Gravity.START
            edit.setLineSpacing(context.dpf(3f), 1f)
        } else {
            edit.inputType = inputType
            edit.isSingleLine = true
            edit.imeOptions = EditorInfo.IME_ACTION_NEXT
        }
        if (password) {
            edit.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            edit.transformationMethod = PasswordTransformationMethod.getInstance()
            edit.typeface = Fonts.regular
        }
        box.add(edit, 0, WRAP, 1f)
        if (password) {
            val toggle = context.link("Mostrar", 13f) {}
            toggle.setOnClickListener {
                visible = !visible
                edit.transformationMethod = if (visible) null else PasswordTransformationMethod.getInstance()
                edit.setSelection(edit.text.length)
                toggle.text = if (visible) "Ocultar" else "Mostrar"
            }
            box.add(toggle, WRAP, WRAP)
        }
        if (suffix != null) box.add(context.txt(suffix, 13f, Pal.text, Fonts.bold), WRAP, WRAP, l = 8)
        box.minimumHeight = context.dp(if (multiline) 96 else 48)
        root.add(box, MATCH, WRAP)
        root.add(errorView, MATCH, WRAP, t = 4)
        errorView.visibility = View.GONE
        helperView = if (helper != null || counter) {
            val row = root.add(context.hbox(), MATCH, WRAP, t = 5)
            val h = row.add(context.txt(helper ?: "", 12f, Pal.text2), 0, WRAP, 1f)
            if (counterView != null) row.add(counterView, WRAP, WRAP, l = 8)
            h
        } else null
        edit.setOnFocusChangeListener { _, _ -> paint(false) }
        edit.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (errorView.visibility == View.VISIBLE) clearError()
                updateCounter(maxLength)
            }
        })
        updateCounter(maxLength)
        paint(false)
    }

    private fun updateCounter(max: Int) {
        counterView?.text = "${edit.text.length} / $max"
    }

    private fun paint(error: Boolean) {
        val stroke = when {
            error -> Pal.error
            edit.hasFocus() -> Pal.primary
            else -> Pal.border
        }
        box.background = rounded(Pal.surface, context.dpf(14f), stroke, context.dp(if (error || edit.hasFocus()) 2 else 1))
    }

    /** Muestra el mensaje de error; devuelve false para encadenar validaciones. */
    fun setError(msg: String?): Boolean {
        if (msg == null) { clearError(); return true }
        errorView.text = msg
        errorView.visibility = View.VISIBLE
        paint(true)
        return false
    }

    fun clearError() {
        errorView.visibility = View.GONE
        paint(false)
    }

    fun setEnabled(enabled: Boolean) {
        edit.isEnabled = enabled
        box.alpha = if (enabled) 1f else 0.5f
    }

    /** Agrega una acción al final de la caja (por ejemplo, el botón para limpiar). */
    fun addTrailing(v: View) {
        box.add(v, WRAP, WRAP, l = 8)
    }

    fun helper(text: String?) {
        helperView?.text = text ?: defaultHelper ?: ""
    }

    /** Avisa cada vez que cambia el texto del campo (lo usa el medidor de contraseña). */
    fun onChange(cb: (String) -> Unit) {
        edit.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) = cb(s?.toString() ?: "")
        })
    }
}

/**
 * Medidor de seguridad de contraseña: 4 barras que se llenan según el nivel,
 * el nombre del nivel (Débil, Regular, Buena, Fuerte) y un consejo para mejorarla.
 * Se conecta a un [Field] de contraseña y se actualiza mientras el usuario escribe.
 */
class PasswordStrengthMeter(val context: Context, field: Field) {
    val root: LinearLayout = context.vbox()
    private val bars = List(4) { View(context) }
    private val label: TextView = context.txt("", 12f, Pal.text, Fonts.semibold)
    private val tip: TextView = context.txt("", 12f, Pal.text2)

    init {
        val row = root.add(context.hbox(), MATCH, WRAP)
        row.gravity = Gravity.CENTER_VERTICAL
        bars.forEachIndexed { i, bar ->
            row.add(bar, 0, context.dp(6), 1f, r = if (i < bars.size - 1) 6 else 0)
        }
        row.add(label, context.dp(56), WRAP, l = 10)
        label.gravity = Gravity.END
        root.add(tip, MATCH, WRAP, t = 4)
        update(field.text)
        field.onChange { update(it) }
    }

    private fun colorFor(level: Int) = when (level) {
        1 -> Pal.error
        2 -> Pal.warning
        3 -> Pal.primary
        else -> Pal.success
    }

    fun update(password: String) {
        val s = com.ofigo.app.data.Security.strength(password)
        // Con el campo vacío el medidor se oculta para no distraer.
        root.visibility = if (s.level == 0) View.GONE else View.VISIBLE
        val on = colorFor(s.level)
        bars.forEachIndexed { i, bar ->
            bar.background = rounded(if (i < s.level) on else Pal.divider, context.dpf(3f))
        }
        label.text = s.label
        label.setTextColor(on)
        tip.text = s.tip ?: "¡Excelente! Tu contraseña es muy segura."
        root.contentDescription = "Seguridad de la contraseña: ${s.label}. ${s.tip ?: ""}"
    }
}

/** Selector que abre una lista de opciones (sustituye a un menú desplegable). */
class SelectField(
    val context: Context,
    label: String?,
    private val options: List<String>,
    initial: String,
    iconRes: Int? = null,
    filled: Boolean = false,
    bold: Boolean = false,
    val onSelect: (String) -> Unit = {}
) {
    val root: LinearLayout = context.vbox()
    private val valueView: TextView
    var value: String = initial
        private set

    init {
        if (label != null) root.add(context.txt(label, 13f, Pal.text, Fonts.medium), WRAP, WRAP, b = 6)
        val box = root.add(context.hbox(14, 0), MATCH, WRAP)
        box.minimumHeight = context.dp(if (filled) 40 else 48)
        box.background = if (filled) rounded(Pal.tealSoft, context.dpf(20f))
        else rounded(Pal.surface, context.dpf(14f), Pal.border, context.dp(1))
        if (iconRes != null) box.add(context.icon(iconRes, Pal.text2, 18), WRAP, WRAP, r = 10)
        valueView = box.add(context.txt(initial, 14f, Pal.text, if (bold) Fonts.semibold else Fonts.regular), 0, WRAP, 1f)
        valueView.ellipsize = TextUtils.TruncateAt.END
        valueView.maxLines = 1
        box.add(context.icon(R.drawable.ic_chevron_down, Pal.text2, 20), WRAP, WRAP)
        box.isClickable = true
        box.contentDescription = "${label ?: "Opción"}: $initial. Toca para cambiar."
        box.setOnClickListener { open() }
    }

    private fun open() {
        val idx = options.indexOf(value)
        AlertDialog.Builder(context, dialogTheme())
            .setSingleChoiceItems(options.toTypedArray(), idx) { d, which ->
                set(options[which]); d.dismiss(); onSelect(value)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    fun set(v: String) {
        value = v
        valueView.text = v
    }
}

/** Casilla de verificación con texto (estilo del diseño). */
class CheckRow(
    val context: Context,
    title: String,
    subtitle: String? = null,
    checked: Boolean = false,
    boxed: Boolean = false,
    val onChange: (Boolean) -> Unit = {}
) {
    val root: LinearLayout = context.hbox(if (boxed) 14 else 0, if (boxed) 12 else 6)
    private val box = FrameLayout(context)
    private val mark = context.icon(R.drawable.ic_check, Pal.onPrimary, 16)
    private val boxed = boxed
    var checked = checked
        private set

    init {
        root.add(box, WRAP, WRAP, r = 12)
        box.layoutParams = LinearLayout.LayoutParams(context.dp(22), context.dp(22)).apply { rightMargin = context.dp(12) }
        box.addView(mark, FrameLayout.LayoutParams(context.dp(16), context.dp(16), Gravity.CENTER))
        val col = root.add(context.vbox(), 0, WRAP, 1f)
        col.add(context.txt(title, if (subtitle != null) 14f else 13f, Pal.text, if (subtitle != null) Fonts.semibold else Fonts.regular), WRAP, WRAP)
        if (subtitle != null) col.add(context.small(subtitle), WRAP, WRAP, t = 2)
        root.isClickable = true
        root.setOnClickListener { set(!this.checked); onChange(this.checked) }
        refresh()
    }

    fun set(v: Boolean) {
        checked = v
        refresh()
    }

    fun setEnabled(enabled: Boolean) {
        root.isEnabled = enabled
        root.alpha = if (enabled) 1f else 0.5f
    }

    private fun refresh() {
        box.background = if (checked) rounded(Pal.primary, context.dpf(5f))
        else rounded(Pal.surface, context.dpf(5f), Pal.border, context.dp(2))
        mark.visibility = if (checked) View.VISIBLE else View.INVISIBLE
        root.contentDescription = if (checked) "Activado" else "Desactivado"
        if (boxed) root.background = rounded(
            if (checked) Pal.primarySoft else Pal.surface, context.dpf(14f),
            if (checked) Pal.primary else Pal.divider, context.dp(1)
        )
    }
}

// ------------------------------------------------------------------ Mensajes

fun dialogTheme(): Int =
    if (Pal.dark) android.R.style.Theme_DeviceDefault_Dialog_Alert
    else android.R.style.Theme_DeviceDefault_Light_Dialog_Alert

fun Context.toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

fun Context.confirm(title: String, message: String, ok: String, onOk: () -> Unit) {
    AlertDialog.Builder(this, dialogTheme())
        .setTitle(title)
        .setMessage(message)
        .setPositiveButton(ok) { _, _ -> onOk() }
        .setNegativeButton("Cancelar", null)
        .show()
}
