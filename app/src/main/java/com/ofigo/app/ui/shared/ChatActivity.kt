package com.ofigo.app.ui.shared

import android.view.Gravity
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import com.ofigo.app.R
import com.ofigo.app.data.AppState
import com.ofigo.app.data.ChatMessage
import com.ofigo.app.data.DemoData
import com.ofigo.app.ui.BaseActivity
import com.ofigo.app.ui.client.VisitConfirmedActivity
import com.ofigo.app.ui.kit.*
import com.ofigo.app.ui.worker.ConfirmAddressActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Pantalla 31 · Chat para coordinar la visita.
 * Lo usan los dos roles: el trabajador habla con el cliente y el cliente con el profesional elegido.
 * Los mensajes se guardan en el teléfono; no se envían por internet.
 */
class ChatActivity : BaseActivity() {

    companion object {
        const val EXTRA_MODE = "mode"
        const val MODE_CLIENT = "client"
        const val MODE_WORKER = "worker"
    }

    private val isClient get() = intent.getStringExtra(EXTRA_MODE) == MODE_CLIENT
    private lateinit var messages: LinearLayout
    private lateinit var statusLabel: TextView

    override fun onRefresh() = build()

    override fun build() {
        val job = DemoData.job(AppState.proposalJob.ifEmpty { "j1" })
        val tech = DemoData.tech(AppState.acceptedTech)
        val otherName = if (isClient) tech.name else job.clientName

        // Encabezado con la otra persona
        val header = hbox(16, 12)
        val back = FrameLayout(this)
        back.background = oval(Pal.surface)
        back.contentDescription = "Regresar"
        back.setOnClickListener { onBackPressed() }
        back.addView(icon(R.drawable.ic_back, Pal.text, 22), FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER))
        header.add(back, dp(40), dp(40), r = 12)
        header.add(avatar(if (isClient) tech.photo else null, if (isClient) tech.initials else job.clientInitials, 40), dp(40), dp(40), r = 12)
        val hc = header.add(vbox(), 0, WRAP, 1f)
        hc.add(txt(otherName, 18f, Pal.text, Fonts.bold), WRAP, WRAP)
        statusLabel = hc.add(small(status()), WRAP, WRAP, t = 2)

        screen(header = header, bottom = {
            if (!isClient) {
                val addr = add(hbox(), MATCH, WRAP, b = 6)
                addr.add(icon(R.drawable.ic_pin, Pal.text2, 16), WRAP, WRAP, r = 6)
                addr.add(small(if (AppState.addressRequested) "Dirección solicitada por mensaje" else "Dirección exacta por confirmar"), 0, WRAP, 1f)
                addr.add(link("Solicitar dirección exacta", 12f) { go(ConfirmAddressActivity::class.java) }, WRAP, WRAP)
            }
            val confirmBtn = add(primaryButton(if (AppState.visitConfirmed) "Ver visita confirmada" else "Confirmar visita acordada") {
                confirmVisit()
            }, MATCH, WRAP, b = 10)
            if (AppState.visitConfirmed && !isClient) confirmBtn.setPrimaryEnabled(false)
            if (AppState.visitConfirmed && !isClient) confirmBtn.text = "Visita confirmada · ${DemoData.VISIT_LABEL}"

            val inputRow = add(hbox(), MATCH, WRAP)
            val input = EditText(this@ChatActivity)
            input.hint = "Escribe un mensaje…"
            input.setHintTextColor(Pal.muted)
            input.setTextColor(Pal.text)
            input.textSize = 14f
            input.typeface = Fonts.regular
            input.maxLines = 4
            input.filters = arrayOf(android.text.InputFilter.LengthFilter(500))
            input.imeOptions = EditorInfo.IME_ACTION_SEND
            input.setPadding(dp(16), dp(12), dp(16), dp(12))
            input.background = rounded(Pal.surface, dpf(22f), Pal.border, dp(1))
            inputRow.add(input, 0, WRAP, 1f, r = 10)
            val send = FrameLayout(this@ChatActivity)
            send.background = oval(Pal.primary)
            send.contentDescription = "Enviar mensaje"
            send.addView(icon(R.drawable.ic_send, Pal.onPrimary, 20), FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER))
            send.setOnClickListener { sendMessage(input) }
            input.setOnEditorActionListener { _, id, _ -> if (id == EditorInfo.IME_ACTION_SEND) { sendMessage(input); true } else false }
            inputRow.add(send, dp(46), dp(46))
        }) {
            val amountTitle = if (isClient) "Propuesta aceptada" else "Tu propuesta aceptada"
            val amount = if (isClient) "$${agreedAmount()} MXN" else "$${AppState.proposalAmount} MXN"
            if (isClient) add(requestCard {
                add(small(amountTitle).apply { textSize = 11f }, WRAP, WRAP, t = 8)
                add(txt(amount, 20f, Pal.primary, Fonts.bold), WRAP, WRAP, t = 2)
            }, MATCH, WRAP, t = 4, b = 10)
            else add(jobCard(job, amountTitle, amount), MATCH, WRAP, t = 4, b = 10)
            add(visitInfo(), MATCH, WRAP, b = 12)
            add(small("Hoy").apply { gravity = Gravity.CENTER }, MATCH, WRAP, b = 10)
            messages = add(vbox(), MATCH, WRAP, b = 8)
            renderMessages()
        }
        scroll.post { scroll.fullScroll(android.view.View.FOCUS_DOWN) }
    }

    private fun status(): String = when {
        AppState.visitConfirmed -> "Aceptada · Visita confirmada"
        else -> "Aceptada · Visita propuesta"
    }

    private fun renderMessages() {
        messages.removeAllViews()
        AppState.chat.forEach { m ->
            val mine = m.fromClient == isClient
            val row = hbox()
            row.gravity = if (mine) Gravity.END else Gravity.START
            val bubble = vbox(14, 10)
            bubble.background = if (mine) rounded(Pal.primary, dpf(16f)) else rounded(Pal.bubbleIn, dpf(16f))
            bubble.elevation = if (mine) 0f else dpf(1f)
            val maxW = (resources.displayMetrics.widthPixels * 0.68).toInt()
            bubble.add(txt(m.text, 14f, if (mine) Pal.onPrimary else Pal.text).apply { maxWidth = maxW }, WRAP, WRAP)
            bubble.add(txt(m.time + if (mine) "  ✓" else "", 11f, if (mine) Pal.onPrimary else Pal.muted).apply { gravity = Gravity.END },
                WRAP, WRAP, t = 4).also { (it.layoutParams as LinearLayout.LayoutParams).gravity = Gravity.END }
            row.add(bubble, WRAP, WRAP)
            messages.add(row, MATCH, WRAP, b = 10)
        }
    }

    private fun sendMessage(input: EditText) {
        val text = input.text.toString().trim()
        if (text.isEmpty()) {
            toast("Escribe un mensaje antes de enviar.")
            return
        }
        val time = SimpleDateFormat("H:mm", Locale.getDefault()).format(Date())
        AppState.addMessage(ChatMessage(isClient, text, time))
        input.setText("")
        renderMessages()
        scroll.post { scroll.fullScroll(android.view.View.FOCUS_DOWN) }
    }

    private fun confirmVisit() {
        if (AppState.visitConfirmed) {
            if (isClient) go(VisitConfirmedActivity::class.java)
            return
        }
        confirm("Confirmar visita", "¿Confirmas la visita para el ${DemoData.VISIT_LABEL}?", "Confirmar") {
            AppState.visitConfirmed = true
            if (isClient) go(VisitConfirmedActivity::class.java)
            else {
                toast("Visita confirmada para el ${DemoData.VISIT_LABEL}.")
                build()
            }
        }
    }
}
