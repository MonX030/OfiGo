package com.ofigo.app.data

import com.ofigo.app.R

/**
 * Datos de ejemplo del prototipo. La app no se conecta a ningún servidor:
 * todo lo que se muestra sale de aquí o de lo que el usuario captura (AppState).
 */
object DemoData {

    const val DEMO_NAME = "María López"
    const val DEMO_EMAIL = "maria.lopez@ejemplo.com"
    const val DEMO_PHONE = "+52 55 1234 5678"
    /** Contraseña de la cuenta de ejemplo. Solo existe para probar el recorrido. */
    const val DEMO_PASSWORD = "Ofigo2026"

    /** Códigos de ejemplo que la app muestra en pantalla (no se envían correos ni SMS). */
    const val ACCOUNT_CODE = "264819"
    const val RECOVERY_CODE = "915204"

    val categories = listOf(
        Category("plomeria", "Plomería", "Plomero", R.drawable.ic_drop),
        Category("electricidad", "Electricidad", "Electricista", R.drawable.ic_plug),
        Category("carpinteria", "Carpintería", "Carpintero", R.drawable.ic_hammer),
        Category("jardineria", "Jardinería", "Jardinero", R.drawable.ic_sprout)
    )

    fun category(key: String?): Category? = categories.firstOrNull { it.key == key }

    val technicians = listOf(
        Technician(
            id = "javier", name = "Javier Hernández", initials = "JH", trade = "Electricista",
            rating = 4.9, reviews = 38, distanceKm = 1.5, invoice = true, verified = true,
            photo = R.drawable.avatar_javier,
            bio = "{oficio} con 9 años de experiencia. Trabajo limpio, seguro y puntual.",
            coverage = "Xicotepec · La Ceiba · Hasta 15 km", categoryKey = "electricidad"
        ),
        Technician(
            id = "ana", name = "Ana Torres", initials = "AT", trade = "Electricista",
            rating = 4.8, reviews = 26, distanceKm = 2.1, invoice = false, verified = true,
            photo = R.drawable.avatar_ana,
            bio = "{oficio} con 6 años de experiencia en trabajos residenciales.",
            coverage = "Xicotepec · Huauchinango · Hasta 20 km", categoryKey = "electricidad"
        ),
        Technician(
            id = "luis", name = "Luis Ramírez", initials = "LR", trade = "Electricista",
            rating = 4.6, reviews = 15, distanceKm = 3.4, invoice = true, verified = false,
            photo = null,
            bio = "{oficio} independiente. Instalaciones y mantenimiento.",
            coverage = "La Ceiba · Xicotepec · Hasta 15 km", categoryKey = "electricidad"
        )
    )

    fun tech(id: String?): Technician = technicians.firstOrNull { it.id == id } ?: technicians[0]

    /**
     * Oficio con el que se muestra a un profesional: coincide con la categoría de la solicitud
     * del cliente, para que las propuestas siempre correspondan a lo que se pidió.
     */
    fun tradeFor(t: Technician): String = category(AppState.reqCategory)?.trade ?: t.trade

    fun bioFor(t: Technician): String = t.bio.replace("{oficio}", tradeFor(t))

    /** Las 3 propuestas que recibe la solicitud publicada. */
    val proposals = listOf(
        Proposal("javier", 750, "Disponible esta semana · por la tarde", "Instalación de 3 contactos · Solo mano de obra"),
        Proposal("ana", 850, "Disponible mañana por la mañana", "Instalación de 3 contactos · Solo mano de obra"),
        Proposal("luis", 900, "Disponible el fin de semana", "Instalación de 3 contactos · Incluye revisión")
    )

    fun proposal(techId: String?): Proposal = proposals.firstOrNull { it.techId == techId } ?: proposals[0]

    val reviews = listOf(
        Review("Laura M.", "Instalación de luminarias", 5.0, "Muy puntual y dejó todo limpio."),
        Review("Carlos R.", "Cambio de tablero", 4.8, "Explicó todo antes de empezar.")
    )

    /**
     * Trabajos de ejemplo en la zona de Xicotepec de Juárez (Sierra Norte de Puebla).
     * La distancia es aproximada, en línea recta desde el centro de Xicotepec.
     */
    val jobs = listOf(
        Job("j1", "Electricista", "Instalar 3 contactos eléctricos",
            "Instalar 3 contactos eléctricos. Los materiales se acordarán con el profesional.",
            "Col. Centro, Xicotepec", 1.2, "$750 MXN", 750, "María López", "ML", "hace 25 min",
            R.drawable.ic_plug, "electricista"),
        Job("j2", "Plomero", "Reparar fuga en lavabo",
            "Hay una fuga debajo del lavabo del baño. Se necesita revisar la conexión.",
            "Col. La Rivera, Xicotepec", 2.4, "$450–$700", 450, "Rosa Méndez", "RM", "hace 1 h",
            R.drawable.ic_drop, "plomero"),
        Job("j3", "Carpintero", "Ajustar puerta de clóset",
            "La puerta corrediza del clóset se atora. Ajustar rieles y bisagras.",
            "Col. Tierra Negra, Xicotepec", 3.6, "$600 MXN", 600, "Jorge Díaz", "JD", "hace 3 h",
            R.drawable.ic_hammer, "carpintero"),
        Job("j4", "Electricista", "Revisar instalación de bomba de agua",
            "La bomba del tinaco se apaga sola. Revisar cableado y pastilla.",
            "Col. Nuevo Necaxa, Juan Galindo", 8.6, "$500–$800", 500, "Luis Aparicio", "LA", "hace 4 h",
            R.drawable.ic_plug, "electricista"),
        Job("j5", "Jardinero", "Poda de árboles y limpieza de patio",
            "Podar dos árboles de naranjo y limpiar el patio trasero.",
            "Centro, Villa Ávila Camacho (La Ceiba)", 14.9, "$900 MXN", 900, "Carmen Olvera", "CO", "hace 5 h",
            R.drawable.ic_sprout, "jardinero"),
        Job("j6", "Plomero", "Cambiar llave de paso",
            "Cambiar la llave de paso de la entrada principal, gotea constantemente.",
            "Col. Centro, Huauchinango", 14.7, "$350 MXN", 350, "Pedro Licona", "PL", "ayer",
            R.drawable.ic_drop, "plomero")
    )

    fun job(id: String?): Job = jobs.firstOrNull { it.id == id } ?: jobs[0]

    val tradeFilters = listOf(
        "todos" to "Todos los oficios",
        "electricista" to "Electricista",
        "plomero" to "Plomero",
        "carpintero" to "Carpintero",
        "jardinero" to "Jardinero"
    )

    val distanceFilters = listOf(2 to "A menos de 2 km", 5 to "A menos de 5 km", 10 to "A menos de 10 km", 20 to "A menos de 20 km")

    /**
     * Localidades de la zona de servicio (Sierra Norte de Puebla), con colonias y códigos postales
     * del catálogo de SEPOMEX. La primera es la localidad predeterminada.
     */
    val cities = listOf(
        "Xicotepec de Juárez",
        "Villa Ávila Camacho (La Ceiba)",
        "Huauchinango",
        "Nuevo Necaxa (Juan Galindo)",
        "Zihuateutla",
        "Jalpan"
    )

    val colonias = mapOf(
        "Xicotepec de Juárez" to listOf(
            Colonia("Col. Centro", "Xicotepec", "73080"),
            Colonia("Col. Azaleas", "Xicotepec", "73080"),
            Colonia("Col. Dos Caminos", "Xicotepec", "73080"),
            Colonia("Col. El Mirador", "Xicotepec", "73080"),
            Colonia("Col. El Tabacal", "Xicotepec", "73080"),
            Colonia("Col. Ganadera", "Xicotepec", "73080"),
            Colonia("Col. La Chivería", "Xicotepec", "73080"),
            Colonia("Col. La Rivera", "Xicotepec", "73080"),
            Colonia("Col. Lomas Verdes", "Xicotepec", "73080"),
            Colonia("Col. Monte Grande de Zaragoza", "Xicotepec", "73080"),
            Colonia("Col. Morelos", "Xicotepec", "73080"),
            Colonia("Col. Ojo de Agua Primera Sección", "Xicotepec", "73080"),
            Colonia("Col. Ojo de Agua Segunda Sección", "Xicotepec", "73080"),
            Colonia("Col. Santa Cruz Chica", "Xicotepec", "73080"),
            Colonia("Col. Tierra Negra", "Xicotepec", "73080"),
            Colonia("Col. Unidad Deportiva (Ocotzotal)", "Xicotepec", "73080"),
            Colonia("Col. Villa de las Flores", "Xicotepec", "73080"),
            Colonia("San Agustín Atlihuácan", "Xicotepec", "73088"),
            Colonia("Atequexquitla", "Xicotepec", "73089")
        ),
        "Villa Ávila Camacho (La Ceiba)" to listOf(
            Colonia("Centro", "Xicotepec · La Ceiba", "73090"),
            Colonia("Col. La Herradura", "Xicotepec · La Ceiba", "73090"),
            Colonia("Col. Cerro del Tepeyac", "Xicotepec · La Ceiba", "73090"),
            Colonia("Gilberto Camacho", "Xicotepec", "73091")
        ),
        "Huauchinango" to listOf(
            Colonia("Col. Centro", "Huauchinango", "73170"),
            Colonia("Col. Santa Dora", "Huauchinango", "73172"),
            Colonia("Col. La Petrolera", "Huauchinango", "73172"),
            Colonia("Col. 5 de Octubre", "Huauchinango", "73173"),
            Colonia("Col. Piedras Pintadas", "Huauchinango", "73174"),
            Colonia("Col. Nuevo Milenio", "Huauchinango", "73174"),
            Colonia("Col. La Paz", "Huauchinango", "73175"),
            Colonia("Col. 14 de Octubre", "Huauchinango", "73175"),
            Colonia("Col. Libertad", "Huauchinango", "73176"),
            Colonia("Col. El Potro", "Huauchinango", "73176"),
            Colonia("Fracc. Las Flores", "Huauchinango", "73177"),
            Colonia("Col. La Villa", "Huauchinango", "73177"),
            Colonia("Col. FOVISSSTE", "Huauchinango", "73177"),
            Colonia("Col. Zacamila", "Huauchinango", "73178"),
            Colonia("Cuautlita", "Huauchinango", "73160")
        ),
        "Nuevo Necaxa (Juan Galindo)" to listOf(
            Colonia("Nuevo Necaxa", "Juan Galindo", "73200"),
            Colonia("Col. Reforma", "Juan Galindo", "73205"),
            Colonia("Col. Juárez", "Juan Galindo", "73205"),
            Colonia("Col. Agua Azul", "Juan Galindo", "73205"),
            Colonia("Col. Los Alpes", "Juan Galindo", "73206")
        ),
        "Zihuateutla" to listOf(
            Colonia("Zihuateutla", "Zihuateutla", "73242"),
            Colonia("La Unión", "Zihuateutla", "73241"),
            Colonia("Tecpatlán", "Zihuateutla", "73246")
        ),
        "Jalpan" to listOf(
            Colonia("Jalpan", "Jalpan", "73050"),
            Colonia("Col. La Gloria", "Jalpan", "73054")
        )
    )

    /** Nombre corto de la localidad para mostrar junto a la colonia. */
    fun shortCity(city: String): String = when (city) {
        "Xicotepec de Juárez" -> "Xicotepec"
        "Villa Ávila Camacho (La Ceiba)" -> "La Ceiba"
        "Nuevo Necaxa (Juan Galindo)" -> "Nuevo Necaxa"
        else -> city
    }

    val availabilityOptions = listOf("Hoy", "Mañana", "Esta semana", "Próxima semana")
    val tradeOptions = listOf("Electricista", "Plomero", "Carpintero", "Jardinero")
    val coloniaOptions = listOf("Solo Xicotepec", "Xicotepec y La Ceiba", "Xicotepec, La Ceiba y Huauchinango", "Toda la zona (incluye Necaxa, Zihuateutla y Jalpan)")
    val radiusOptions = listOf("Hasta 5 km", "Hasta 10 km", "Hasta 15 km", "Hasta 20 km")
    val ratingTags = listOf("Puntualidad", "Calidad del trabajo", "Buen trato", "Cobro justo")

    /** Conversación inicial del chat (pantalla de chat del diseño). */
    val initialChat = listOf(
        ChatMessage(true, "¡Hola! Gracias por tu propuesta. Esta semana puedo por la tarde. ¿Qué día te funciona?", "9:38"),
        ChatMessage(false, "¡Hola, María! ¿Te parece el jueves a las 4? ¿Ya tienes los 3 contactos o los llevo yo?", "9:41"),
        ChatMessage(true, "¡Sí! El jueves a las 16:00 me queda perfecto. Ya tengo los 3 contactos. ¡Nos vemos!", "9:42")
    )

    const val VISIT_LABEL = "Jueves · 16:00"
    const val INVOICE_FOLIO = "OFG-000128"
    const val INVOICE_DATE = "26 nov 2026"
}
