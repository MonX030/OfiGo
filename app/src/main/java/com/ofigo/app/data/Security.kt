package com.ofigo.app.data

import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Reglas de validación y protección de contraseñas.
 * Las contraseñas nunca se guardan en texto plano: se guarda una sal aleatoria
 * y el resultado de SHA-256(sal + contraseña).
 */
object Security {

    private val EMAIL = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val NAME = Regex("^[A-Za-zÁÉÍÓÚÜÑáéíóúüñ' ]{3,60}$")

    fun newSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.toHex()
    }

    fun hash(password: String, salt: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        md.update(salt.toByteArray(Charsets.UTF_8))
        return md.digest(password.toByteArray(Charsets.UTF_8)).toHex()
    }

    /** Compara en tiempo constante para no filtrar información por tiempos de respuesta. */
    fun matches(password: String, salt: String, expectedHash: String): Boolean =
        MessageDigest.isEqual(hash(password, salt).toByteArray(), expectedHash.toByteArray())

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

    // ---------- Validaciones (devuelven el mensaje de error o null si es válido) ----------

    fun email(value: String): String? = when {
        value.isBlank() -> "Escribe tu correo electrónico."
        !EMAIL.matches(value.trim()) -> "Escribe un correo válido, por ejemplo nombre@correo.com."
        else -> null
    }

    fun emailOrUser(value: String): String? = when {
        value.isBlank() -> "Escribe tu correo o usuario."
        value.contains("@") -> email(value)
        value.trim().length < 3 -> "El usuario debe tener al menos 3 caracteres."
        else -> null
    }

    fun name(value: String): String? = when {
        value.isBlank() -> "Escribe tu nombre completo."
        !NAME.matches(value.trim()) -> "Usa solo letras y espacios (mínimo 3 caracteres)."
        value.trim().split(" ").filter { it.isNotBlank() }.size < 2 -> "Escribe nombre y apellido."
        else -> null
    }

    /** Acepta 10 dígitos con o sin prefijo +52, espacios o guiones. */
    fun phone(value: String): String? {
        val digits = value.filter { it.isDigit() }
        val local = if (value.trim().startsWith("+52") && digits.length == 12) digits.drop(2) else digits
        return when {
            value.isBlank() -> "Escribe tu número de teléfono."
            local.length != 10 -> "El teléfono debe tener 10 dígitos."
            else -> null
        }
    }

    fun password(value: String): String? = when {
        value.isEmpty() -> "Escribe una contraseña."
        value.length < 8 -> "Usa al menos 8 caracteres."
        value.none { it.isLetter() } || value.none { it.isDigit() } -> "Incluye letras y números."
        value.length > 64 -> "Usa máximo 64 caracteres."
        else -> null
    }

    // ---------- Medidor de seguridad de la contraseña ----------

    /** Resultado del medidor: nivel de 0 (vacía) a 4 (fuerte), nombre del nivel y consejo para mejorarla. */
    data class Strength(val level: Int, val label: String, val tip: String?)

    /**
     * Califica la contraseña mientras se escribe. Suma un punto por cada criterio:
     * 8+ caracteres, 12+ caracteres, mayúsculas y minúsculas, números y símbolos.
     * Si aún no cumple las reglas mínimas de [password], se queda en "Débil".
     */
    fun strength(value: String): Strength {
        if (value.isEmpty()) return Strength(0, "", null)
        val hasLower = value.any { it.isLowerCase() }
        val hasUpper = value.any { it.isUpperCase() }
        val hasDigit = value.any { it.isDigit() }
        val hasSymbol = value.any { !it.isLetterOrDigit() }

        var points = 0
        if (value.length >= 8) points++
        if (value.length >= 12) points++
        if (hasLower && hasUpper) points++
        if (hasDigit) points++
        if (hasSymbol) points++

        val level = when {
            password(value) != null -> 1
            points <= 2 -> 2
            points == 3 -> 3
            else -> 4
        }
        val label = when (level) {
            1 -> "Débil"
            2 -> "Regular"
            3 -> "Buena"
            else -> "Fuerte"
        }
        // Consejo: el primer criterio que falta, en orden de importancia.
        val tip = when {
            value.length < 8 -> "Usa al menos 8 caracteres."
            !value.any { it.isLetter() } -> "Agrega letras."
            !hasDigit -> "Agrega al menos un número."
            !(hasLower && hasUpper) -> "Combina mayúsculas y minúsculas."
            !hasSymbol -> "Agrega un símbolo, por ejemplo ! # o $."
            value.length < 12 -> "Usa 12 caracteres o más para hacerla aún más segura."
            else -> null
        }
        return Strength(level, label, tip)
    }

    fun code(value: String): String? = when {
        value.length < 6 -> "Escribe los 6 dígitos del código."
        else -> null
    }

    /** Monto en pesos entre 100 y 100,000. */
    fun amount(value: String): String? {
        val n = value.toIntOrNull()
        return when {
            value.isBlank() -> "Escribe un monto."
            n == null -> "Escribe solo números."
            n < 100 -> "El monto mínimo es de $100 MXN."
            n > 100_000 -> "El monto máximo es de $100,000 MXN."
            else -> null
        }
    }

    fun text(value: String, min: Int, max: Int, what: String): String? = when {
        value.isBlank() -> "Escribe $what."
        value.trim().length < min -> "Escribe al menos $min caracteres."
        value.length > max -> "Usa máximo $max caracteres."
        else -> null
    }
}
