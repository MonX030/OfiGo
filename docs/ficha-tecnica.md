# Ficha técnica — OfiGo: Plataforma Móvil de Servicios Técnicos Locales

**6.ª Demostración de Proyectos Integradores 2026 · Categoría 2: Prototipo Tecnológico**

Universidad Tecnológica de Xicotepec de Juárez · TSU en Desarrollo de Software Multiplataforma · 4.º cuatrimestre, grupo C

**Equipo:** Rubén Morales Reyes (250854) · Felix Alain Tesillos Torres (251009) · Cristhian Azael Alvarado Escamilla (250677) · Jimena García Ramírez (250007)

> Versión en PDF: [ficha-tecnica-prototipo.pdf](ficha-tecnica-prototipo.pdf)

## 1. Problemática identificada

En entornos urbanos y semiurbanos locales, los trabajadores independientes de oficios técnicos (plomeros, electricistas, carpinteros, jardineros) dependen de recomendaciones informales o grupos de redes sociales, lo que les genera ingresos inestables y falta de certeza sobre sus contratantes. Al mismo tiempo, familias, comercios e instituciones locales tienen dificultades para encontrar personal calificado y confiable, y sufren cobros arbitrarios, falta de garantías y ausencia de comprobantes fiscales para deducir sus gastos de mantenimiento.

## 2. Solución propuesta y funcionamiento

OfiGo es una aplicación móvil multiplataforma que conecta de forma directa, segura y transparente a clientes con trabajadores técnicos verificados cercanos a su ubicación. Opera mediante tres flujos principales:

- **Publicación guiada y búsqueda geográfica:** el cliente publica su necesidad con un asistente de 4 pasos (categoría, descripción con foto opcional, colonia y presupuesto referencial). El trabajador explora las solicitudes activas filtradas por oficio y distancia en kilómetros.
- **Cotización y contratación segura:** los prestadores envían propuestas con costo estimado y tiempo de ejecución. La ubicación exacta y el teléfono del cliente permanecen ocultos por privacidad hasta que acepta formalmente una propuesta.
- **Reputación bidireccional:** al finalizar el servicio, ambas partes se evalúan con calificaciones de 1 a 5 estrellas, reseñas e insignias de desempeño (puntualidad, calidad y cobro justo).

## 3. Diferenciador clave y viabilidad económica

**Facturación B2B e institucional.** Comercios, escuelas y oficinas locales no cuentan con departamentos internos de mantenimiento y necesitan comprobar fiscalmente sus gastos. OfiGo incluye un filtro y una insignia de **«Facturación disponible»**, que los conecta con trabajadores formalizados o gestiona la emisión del comprobante fiscal (CFDI) mediante la intermediación de la plataforma. Esto da lugar a un modelo de negocio sostenible basado en una comisión sobre los servicios facturados.

## 4. Viabilidad tecnológica y contexto de implementación

La arquitectura de OfiGo está pensada para dispositivos Android de gama media-baja y zonas con conectividad móvil intermitente:

- Tipografía nativa del sistema (Roboto) y vistas de listado ligeras.
- Mapas estáticos de bajo consumo de datos.
- Persistencia local que resguarda las solicitudes cuando se pierde la señal y las sincroniza automáticamente al restablecer la conexión.

## 5. Prototipo y video demostrativo

El prototipo interactivo de alta fidelidad (flujo del cliente, flujo del trabajador, sistema de diseño y modo oscuro) está validado en Figma. La aplicación Android de este repositorio implementa ese diseño en Kotlin.

- **Video demostrativo:** https://youtu.be/IM1q6RLkYZw (YouTube, modalidad oculta, máx. 3 min)
