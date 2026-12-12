# Especificación de requisitos — OfiGo

## Alcance
Prototipo académico de servicios técnicos locales. Los requisitos describen el diseño; su implementación y validación deben comprobarse por separado.

## Requisitos funcionales

| ID | Requisito | Evidencia del diseño |
|---|---|---|
| RF-01 | Registrar, autenticar y recuperar acceso | P01–P10 |
| RF-02 | Elegir o cambiar rol cliente/trabajador | P06, P38 |
| RF-03 | Publicar una necesidad en cuatro pasos y revisión | P12–P17 |
| RF-04 | Comparar propuestas, consultar perfil y seleccionar técnico | P18–P21 |
| RF-05 | Coordinar y confirmar visita | P22, P30–P32 |
| RF-06 | Explorar trabajos por oficio y distancia; enviar propuesta | P25–P29 |
| RF-07 | Consultar perfil profesional y documentos de ejemplo | P20, P33–P36 |
| RF-08 | Calificar, consultar avisos y estados de conexión | P23–P24, P37–P41 |

## Requisitos no funcionales

| ID | Requisito |
|---|---|
| RNF-01 | Comprensibilidad: etiquetas familiares, ayudas y jerarquía de acciones. |
| RNF-02 | Privacidad: mostrar inicialmente solo colonia y controlar intercambio de dirección exacta. |
| RNF-03 | Accesibilidad: contraste, etiquetas, controles cómodos y asistencia. |
| RNF-04 | Resiliencia: comunicar carga, ausencia de resultados y desconexión; conservar datos cuando se implemente. |
| RNF-05 | Consistencia: patrones comunes de navegación, botones y estados. |

## Criterios de aceptación propuestos

- C1: cuatro de cinco participantes publican, eligen propuesta e identifican costo y horario sin ayuda.
- C2: mediana de hasta 180 segundos y máximo siete pantallas por recorrido exitoso.
- C3: cinco de cinco recuperan una descripción faltante en hasta 30 segundos sin perder datos.

## Navegación

Acceso → selección de rol → inicio de cliente o trabajador.

Cliente: categoría → descripción → colonia → presupuesto → revisión → propuestas → confirmación.

Trabajador: explorar solicitudes → detalle → cotizar → seguimiento → coordinación.

## Validación

La prueba de usabilidad está pendiente de aplicación según el documento de recorrido usable. Los datos del prototipo son ilustrativos. La autenticación remota, facturación fiscal, sincronización y compatibilidad asistiva no están acreditadas como operativas.

## Fuentes

- OfiGo, Reporte de diseño y prototipado, pp. 6, 10–19.
- OfiGo, Recorrido usable: contratar un servicio de plomería, pp. 2–5.
- Ficha técnica de prototipo tecnológico, UTXJ 2026.
