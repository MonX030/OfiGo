package com.ofigo.app.ui.worker

import android.text.InputType
import android.view.Gravity
import com.ofigo.app.data.AppState
import com.ofigo.app.data.ChatMessage
import com.ofigo.app.data.DemoData
import com.ofigo.app.data.Security
import com.ofigo.app.ui.BaseActivity
import com.ofigo.app.ui.kit.*
import com.ofigo.app.ui.shared.jobCard

/** Pantalla 27 · "Enviar propuesta". */
class SendProposalActivity : BaseActivity() {

    override fun build() {
        val job = DemoData.job(intent.getStringExtra("job"))
        val first = job.clientName.substringBefore(" ")
        lateinit var amount: Field
        lateinit var avail: SelectField
        lateinit var duration: Field
        lateinit var message: Field
        val sameJob = AppState.proposalJob == job.id

        screen("Enviar propuesta", "Trabajador", tab = Tab.HOME, bottom = {
            add(primaryButton("Enviar propuesta", arrow = true) {
                hideKeyboard()
                val ok = listOf(
                    amount.setError(Security.amount(amount.text.trim())),
                    duration.setError(Security.text(duration.text, 3, 30, "el tiempo estimado")),
                    message.setError(Security.text(message.text, 20, 500, "un mensaje para $first"))
                )
                val firstBad = listOf(amount, duration, message).zip(ok).firstOrNull { !it.second }?.first
                if (firstBad != null) { reveal(firstBad.root); return@primaryButton }
                AppState.proposalJob = job.id
                AppState.proposalAmount = amount.text.trim().toInt().toString()
                AppState.proposalAvailability = avail.value
                AppState.proposalDuration = duration.text.trim()
                AppState.proposalMessage = message.text.trim()
                AppState.proposalSent = true
                AppState.proposalAccepted = false
                AppState.addressRequested = false
                AppState.visitConfirmed = false
                AppState.chat = if (job.id == "j1") DemoData.initialChat
                else listOf(ChatMessage(true, "¡Hola! Gracias por tu propuesta. ¿Qué día te funciona?", "9:38"))
                goStack(WorkerJobsActivity::class.java, ProposalSentActivity::class.java)
            }, MATCH, WRAP)
            add(small("$first revisará tu propuesta antes de aceptar.").apply { gravity = Gravity.CENTER }, MATCH, WRAP, t = 8)
        }) {
            add(jobCard(job, "Estimado del cliente"), MATCH, WRAP, t = 12, b = 16)
            amount = Field(this@SendProposalActivity, "Monto de tu propuesta", hint = "0",
                initial = if (sameJob) AppState.proposalAmount else job.minPrice.toString(),
                inputType = InputType.TYPE_CLASS_NUMBER, maxLength = 6, prefix = "$", suffix = "MXN",
                helper = "Materiales por acordar con el cliente.")
            add(amount.root, MATCH, WRAP, b = 14)
            avail = SelectField(this@SendProposalActivity, "Tu disponibilidad", DemoData.availabilityOptions,
                AppState.proposalAvailability, bold = true)
            add(avail.root, MATCH, WRAP)
            add(small("Horario a convenir con ${job.clientName}"), WRAP, WRAP, t = 5, b = 14)
            duration = Field(this@SendProposalActivity, "Tiempo estimado de ejecución", hint = "Ej. 2 horas",
                initial = AppState.proposalDuration, maxLength = 30)
            add(duration.root, MATCH, WRAP, b = 14)
            message = Field(this@SendProposalActivity, "Mensaje para $first", hint = "Cuéntale cómo puedes ayudarle.",
                initial = if (sameJob || job.id == "j1") AppState.proposalMessage else "Hola, $first. ",
                multiline = true, maxLength = 500, helper = "Cuéntale cómo puedes ayudarle.", counter = true)
            add(message.root, MATCH, WRAP, b = 8)
        }
    }
}
