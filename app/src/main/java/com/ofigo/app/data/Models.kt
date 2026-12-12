package com.ofigo.app.data

/** Oficio que puede elegir el cliente al publicar una solicitud. */
data class Category(
    val key: String,
    val name: String,      // Nombre del servicio: "Electricidad"
    val trade: String,     // Nombre del profesional: "Electricista"
    val icon: Int
)

/** Profesional que aparece en recomendaciones, propuestas y perfil público. */
data class Technician(
    val id: String,
    val name: String,
    val initials: String,
    val trade: String,
    val rating: Double,
    val reviews: Int,
    val distanceKm: Double,
    val invoice: Boolean,
    val verified: Boolean,
    val photo: Int?,          // null = se muestran las iniciales
    val bio: String,
    val coverage: String,
    val categoryKey: String
)

/** Propuesta que un profesional envió a la solicitud del cliente. */
data class Proposal(
    val techId: String,
    val amount: Int,
    val availability: String,
    val scope: String
)

/** Trabajo publicado que ve el trabajador en "Trabajos cerca de ti". */
data class Job(
    val id: String,
    val trade: String,
    val title: String,
    val description: String,
    val colonia: String,
    val distanceKm: Double,
    val priceLabel: String,
    val minPrice: Int,
    val clientName: String,
    val clientInitials: String,
    val postedAgo: String,
    val icon: Int,
    val tradeKey: String
)

/** Colonia disponible en el buscador del paso 3. */
data class Colonia(val name: String, val municipality: String, val cp: String)

/** Mensaje del chat entre cliente y trabajador. */
data class ChatMessage(val fromClient: Boolean, val text: String, val time: String)

/** Reseña mostrada en el perfil público. */
data class Review(val author: String, val service: String, val stars: Double, val text: String)
