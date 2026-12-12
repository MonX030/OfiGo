package com.ofigo.app.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

/**
 * Estado de la app guardado en el teléfono con SharedPreferences (archivo privado "ofigo_state").
 * No hay base de datos ni servidor: este objeto es la única fuente de datos persistentes.
 */
object AppState {

    const val ROLE_CLIENT = "client"
    const val ROLE_WORKER = "worker"

    const val THEME_LIGHT = 0
    const val THEME_DARK = 1
    const val THEME_AUTO = 2

    /** Token que representa la foto de ejemplo incluida en la app. */
    const val SAMPLE_PHOTO = "sample:outlet"

    private lateinit var prefs: SharedPreferences

    /** Sesión activa en memoria (si "Recordarme" está apagado no se guarda en disco). */
    var sessionActive = false

    fun init(context: Context) {
        prefs = context.getSharedPreferences("ofigo_state", Context.MODE_PRIVATE)
        if (!prefs.contains("acc_email")) {
            createAccount(DemoData.DEMO_NAME, DemoData.DEMO_EMAIL, DemoData.DEMO_PHONE, DemoData.DEMO_PASSWORD)
            resetDemoContent()
        }
        migrate()
        if (remember && prefs.getBoolean("session", false)) sessionActive = true
    }

    /**
     * Versión 2 de los datos: la zona de servicio pasó a Xicotepec y alrededores.
     * Si la app ya estaba instalada con datos de la versión 1.0, se recargan los datos de ejemplo
     * (la cuenta, el rol y las preferencias se conservan).
     */
    private fun migrate() {
        if (prefs.getInt("data_version", 1) < 2) {
            if (DemoData.colonias[prefs.getString("req_city", "")] == null) resetDemoContent()
            if (prefs.getString("pf_colonias", "")?.contains("Narvarte") == true) {
                prefs.edit().remove("pf_colonias").remove("pf_radius").apply()
            }
            prefs.edit().putInt("data_version", 2).apply()
        }
    }

    private fun str(key: String, def: String = "") = prefs.getString(key, def) ?: def
    private fun putStr(key: String, v: String?) = prefs.edit().putString(key, v).apply()
    private fun bool(key: String, def: Boolean = false) = prefs.getBoolean(key, def)
    private fun putBool(key: String, v: Boolean) = prefs.edit().putBoolean(key, v).apply()
    private fun int(key: String, def: Int) = prefs.getInt(key, def)
    private fun putInt(key: String, v: Int) = prefs.edit().putInt(key, v).apply()
    private fun long(key: String) = prefs.getLong(key, 0L)
    private fun putLong(key: String, v: Long) = prefs.edit().putLong(key, v).apply()

    // ------------------------------------------------------------ Cuenta
    val accountName get() = str("acc_name")
    val accountEmail get() = str("acc_email")
    val accountPhone get() = str("acc_phone")

    fun createAccount(name: String, email: String, phone: String, password: String) {
        val salt = Security.newSalt()
        prefs.edit()
            .putString("acc_name", name.trim())
            .putString("acc_email", email.trim().lowercase())
            .putString("acc_phone", phone.trim())
            .putString("acc_salt", salt)
            .putString("acc_hash", Security.hash(password, salt))
            .putBoolean("acc_verified", true)
            .apply()
    }

    /** Usuario = parte antes de la @ del correo registrado. */
    fun checkCredentials(user: String, password: String): Boolean {
        val u = user.trim().lowercase()
        val email = accountEmail
        val okUser = u == email || u == email.substringBefore("@")
        return okUser && Security.matches(password, str("acc_salt"), str("acc_hash"))
    }

    fun hasAccount(email: String) = email.trim().lowercase() == accountEmail

    fun changePassword(password: String) {
        val salt = Security.newSalt()
        prefs.edit().putString("acc_salt", salt).putString("acc_hash", Security.hash(password, salt)).apply()
    }

    // Bloqueo temporal tras varios intentos fallidos
    var failedLogins: Int
        get() = int("failed_logins", 0)
        set(v) = putInt("failed_logins", v)
    var loginLockedUntil: Long
        get() = long("login_locked_until")
        set(v) = putLong("login_locked_until", v)

    // Datos pendientes de verificación
    var pendingName: String
        get() = str("pending_name"); set(v) = putStr("pending_name", v)
    var pendingEmail: String
        get() = str("pending_email"); set(v) = putStr("pending_email", v)
    var pendingPhone: String
        get() = str("pending_phone"); set(v) = putStr("pending_phone", v)
    var pendingHashSalt: String
        get() = str("pending_salt"); set(v) = putStr("pending_salt", v)
    var pendingHash: String
        get() = str("pending_hash"); set(v) = putStr("pending_hash", v)
    var recoveryEmail: String
        get() = str("recovery_email"); set(v) = putStr("recovery_email", v)

    /** Guarda el registro hasta que se confirma con el código (la contraseña ya va cifrada). */
    fun savePendingRegistration(name: String, email: String, phone: String, password: String) {
        val salt = Security.newSalt()
        pendingName = name.trim(); pendingEmail = email.trim().lowercase(); pendingPhone = phone.trim()
        pendingHashSalt = salt; pendingHash = Security.hash(password, salt)
    }

    fun confirmPendingRegistration() {
        prefs.edit()
            .putString("acc_name", pendingName)
            .putString("acc_email", pendingEmail)
            .putString("acc_phone", pendingPhone)
            .putString("acc_salt", pendingHashSalt)
            .putString("acc_hash", pendingHash)
            .putBoolean("acc_verified", true)
            .remove("pending_salt").remove("pending_hash")
            .apply()
        role = ""
    }

    // ------------------------------------------------------------ Sesión y preferencias
    var remember: Boolean
        get() = bool("remember", true)
        set(v) = putBool("remember", v)

    fun login(rememberMe: Boolean) {
        sessionActive = true
        remember = rememberMe
        putBool("session", rememberMe)
        failedLogins = 0
    }

    fun logout() {
        sessionActive = false
        putBool("session", false)
    }

    var role: String
        get() = str("role")
        set(v) = putStr("role", v)

    var themeMode: Int
        get() = int("theme", THEME_LIGHT)
        set(v) = putInt("theme", v)

    // ------------------------------------------------------------ Solicitud del cliente
    var reqCategory: String
        get() = str("req_cat"); set(v) = putStr("req_cat", v)
    var reqDescription: String
        get() = str("req_desc"); set(v) = putStr("req_desc", v)
    var reqCity: String
        get() = str("req_city", DemoData.cities[0]); set(v) = putStr("req_city", v)
    var reqColonia: String
        get() = str("req_col"); set(v) = putStr("req_col", v)
    var reqBudget: String
        get() = str("req_budget"); set(v) = putStr("req_budget", v)
    var reqBudgetUnknown: Boolean
        get() = bool("req_budget_unknown"); set(v) = putBool("req_budget_unknown", v)
    var reqInvoice: Boolean
        get() = bool("req_invoice", true); set(v) = putBool("req_invoice", v)
    var reqPublished: Boolean
        get() = bool("req_published"); set(v) = putBool("req_published", v)

    var reqPhotos: List<String>
        get() = str("req_photos").split("|").filter { it.isNotBlank() }
        set(v) = putStr("req_photos", v.joinToString("|"))

    val reqTitle: String
        get() {
            val d = reqDescription.trim()
            if (d.isEmpty()) return "Solicitud sin descripción"
            val first = d.split(".")[0].trim().removePrefix("Necesito ").replaceFirstChar { it.uppercase() }
            return if (first.length > 48) first.take(45) + "…" else first
        }

    /** Colonia y localidad de la solicitud: "Col. Centro, Xicotepec". */
    val reqPlace: String
        get() = if (reqColonia.isBlank()) DemoData.shortCity(reqCity) else "$reqColonia, ${DemoData.shortCity(reqCity)}"

    val reqBudgetLabel: String
        get() = if (reqBudgetUnknown || reqBudget.isBlank()) "Sin definir" else "$${reqBudget} MXN"

    // ------------------------------------------------------------ Servicio contratado (cliente)
    var acceptedTech: String
        get() = str("accepted_tech"); set(v) = putStr("accepted_tech", v)
    var visitConfirmed: Boolean
        get() = bool("visit_confirmed"); set(v) = putBool("visit_confirmed", v)
    var jobFinished: Boolean
        get() = bool("job_finished"); set(v) = putBool("job_finished", v)
    var ratingStars: Int
        get() = int("rating_stars", 0); set(v) = putInt("rating_stars", v)
    var ratingTags: String
        get() = str("rating_tags"); set(v) = putStr("rating_tags", v)
    var ratingReview: String
        get() = str("rating_review"); set(v) = putStr("rating_review", v)

    // ------------------------------------------------------------ Trabajador
    var proposalJob: String
        get() = str("prop_job"); set(v) = putStr("prop_job", v)
    var proposalSent: Boolean
        get() = bool("prop_sent"); set(v) = putBool("prop_sent", v)
    var proposalAmount: String
        get() = str("prop_amount", "750"); set(v) = putStr("prop_amount", v)
    var proposalAvailability: String
        get() = str("prop_avail", "Esta semana"); set(v) = putStr("prop_avail", v)
    var proposalDuration: String
        get() = str("prop_duration", "2 horas"); set(v) = putStr("prop_duration", v)
    var proposalMessage: String
        get() = str("prop_msg"); set(v) = putStr("prop_msg", v)
    var proposalAccepted: Boolean
        get() = bool("prop_accepted"); set(v) = putBool("prop_accepted", v)
    var addressRequested: Boolean
        get() = bool("addr_requested"); set(v) = putBool("addr_requested", v)

    var profileBio: String
        get() = str("pf_bio", "Electricista con 9 años de experiencia. Trabajo limpio, seguro y puntual."); set(v) = putStr("pf_bio", v)
    var profilePrimary: String
        get() = str("pf_primary", "Electricista"); set(v) = putStr("pf_primary", v)
    var profileSecondary: String
        get() = str("pf_secondary", "Plomero"); set(v) = putStr("pf_secondary", v)
    var profileColonias: String
        get() = str("pf_colonias", "Xicotepec y La Ceiba"); set(v) = putStr("pf_colonias", v)
    var profileRadius: String
        get() = str("pf_radius", "Hasta 15 km"); set(v) = putStr("pf_radius", v)
    var profileInvoice: Boolean
        get() = bool("pf_invoice", true); set(v) = putBool("pf_invoice", v)

    // ------------------------------------------------------------ Chat
    var chat: List<ChatMessage>
        get() {
            val raw = str("chat")
            if (raw.isBlank()) return DemoData.initialChat
            return try {
                val arr = JSONArray(raw)
                (0 until arr.length()).map {
                    val o = arr.getJSONObject(it)
                    ChatMessage(o.getBoolean("c"), o.getString("t"), o.getString("h"))
                }
            } catch (e: Exception) {
                DemoData.initialChat
            }
        }
        set(list) {
            val arr = JSONArray()
            list.forEach { arr.put(JSONObject().put("c", it.fromClient).put("t", it.text).put("h", it.time)) }
            putStr("chat", arr.toString())
        }

    fun addMessage(m: ChatMessage) {
        chat = chat + m
    }

    /** Restablece la solicitud, la contratación y el chat a los valores de ejemplo del diseño. */
    fun resetDemoContent() {
        prefs.edit()
            .putString("req_cat", "electricidad")
            .putString("req_desc", "Necesito instalar 3 contactos eléctricos. Los materiales se acordarán con el profesional.")
            .putString("req_city", DemoData.cities[0])
            .putString("req_col", "Col. Centro")
            .putString("req_budget", "750")
            .putBoolean("req_budget_unknown", false)
            .putBoolean("req_invoice", true)
            .putBoolean("req_published", false)
            .putString("req_photos", SAMPLE_PHOTO)
            .putString("accepted_tech", "")
            .putBoolean("visit_confirmed", false)
            .putBoolean("job_finished", false)
            .putInt("rating_stars", 0)
            .putString("rating_tags", "")
            .putString("rating_review", "")
            .putBoolean("prop_sent", false)
            .putBoolean("prop_accepted", false)
            .putBoolean("addr_requested", false)
            .putString("prop_msg", "Hola, María. Puedo instalar los 3 contactos y revisar que funcionen correctamente. Podemos acordar el horario y los materiales.")
            .remove("chat")
            .apply()
    }
}
