<p align="center">
  <img src="app/src/main/res/drawable-nodpi/logo_ofigo.png" alt="Logotipo de OfiGo" width="180">
</p>

<h1 align="center">OfiGo</h1>

<p align="center">
  <strong>Servicios técnicos locales, más cerca de ti.</strong><br>
  Plataforma móvil que conecta clientes con trabajadores técnicos verificados de su localidad.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 7.0 o superior">
  <img src="https://img.shields.io/badge/Kotlin-1.9.24-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin 1.9.24">
  <img src="https://img.shields.io/badge/Versión-1.2-2563EB" alt="Versión 1.2">
  <img src="https://img.shields.io/badge/UTXJ-Proyecto%20Integrador%202026-2563EB" alt="Proyecto Integrador UTXJ 2026">
</p>

<p align="center">
  🎬 <a href="https://youtu.be/IM1q6RLkYZw"><strong>Video demostrativo</strong></a> ·
  📄 <a href="docs/ficha-tecnica.md">Ficha técnica</a> ·
  📋 <a href="docs/requisitos.md">Requisitos</a>
</p>

---

## Qué es OfiGo

Encontrar un plomero, electricista o carpintero confiable suele depender de recomendaciones informales o grupos de redes sociales: el cliente no sabe cuánto le van a cobrar ni quién llegará a su casa, y el trabajador independiente no tiene un canal estable para conseguir clientes.

**OfiGo** resuelve ambos lados en una sola app Android. El cliente publica lo que necesita con un asistente guiado, compara cotizaciones de técnicos cercanos y confirma la visita sin publicar su dirección exacta. El trabajador explora solicitudes por oficio y distancia, envía su propuesta y coordina el servicio. Como diferenciador, OfiGo contempla la **facturación para comercios e instituciones** que necesitan comprobar fiscalmente sus gastos de mantenimiento (insignia «Facturación disponible» y comprobante CFDI representado en el prototipo).

Es el proyecto integrador del equipo **Tici** (4.º C, TSU en Desarrollo de Software Multiplataforma, UTXJ), presentado en la **6.ª Demostración de Proyectos Integradores 2026**, Categoría 2: Prototipo Tecnológico. La app está enfocada en su región: **Xicotepec de Juárez y la Sierra Norte de Puebla** (Villa Ávila Camacho, Huauchinango, Nuevo Necaxa, Zihuateutla y Jalpan), con colonias y códigos postales reales de la zona.

## Cómo funciona

### Para el cliente
1. **Publica en 4 pasos** — categoría, descripción (con foto opcional), colonia y presupuesto referencial, con revisión final antes de publicar.
2. **Compara propuestas** — cada técnico envía costo estimado, disponibilidad y tiempo de ejecución; su perfil muestra experiencia, calificación y si puede facturar.
3. **Confirma la visita** — la dirección exacta y el teléfono solo se comparten cuando acepta formalmente una propuesta.
4. **Califica el servicio** — reputación bidireccional de 1 a 5 estrellas con insignias de puntualidad, calidad y cobro justo.

### Para el trabajador
1. **Explora trabajos cercanos** — solicitudes activas filtradas por oficio y distancia en kilómetros.
2. **Envía su cotización** — monto, disponibilidad y mensaje para el cliente.
3. **Coordina por chat** — acuerda día, hora y materiales dentro de la app.
4. **Construye reputación** — perfil profesional con reseñas, portafolio y documentos.

## Capturas

| Inicio del cliente | Publicar en 4 pasos | Comparar propuestas | Visita confirmada | Trabajos cercanos |
|:---:|:---:|:---:|:---:|:---:|
| <img src="docs/img/inicio-cliente.jpg" alt="Pantalla de inicio del cliente" width="170"> | <img src="docs/img/publicar-categoria.jpg" alt="Publicar trabajo, paso 1: categoría" width="170"> | <img src="docs/img/comparar-propuestas.jpg" alt="Lista de postulantes con precios y calificaciones" width="170"> | <img src="docs/img/visita-confirmada.jpg" alt="Visita confirmada con detalles acordados" width="170"> | <img src="docs/img/trabajos-cerca.jpg" alt="Vista del trabajador: trabajos cerca de ti" width="170"> |

<p align="center">
  <a href="https://youtu.be/IM1q6RLkYZw">
    <img src="https://img.youtube.com/vi/IM1q6RLkYZw/hqdefault.jpg" alt="Video demostrativo de OfiGo en YouTube" width="360">
  </a>
  <a href="https://youtu.be/QveZl7zBxqI">
    <img src="https://img.youtube.com/vi/QveZl7zBxqI/hqdefault.jpg" alt="Video de OfiGo en YouTube" width="360">
  </a>
  <br>
  <em>Videos del prototipo (clic para ver en YouTube)</em>
</p>

## Características

- **37 pantallas implementadas** en Kotlin, a partir del prototipo de alta fidelidad de 41 pantallas diseñado en Figma (flujo del cliente, flujo del trabajador, sistema de diseño y modo oscuro).
- **Privacidad progresiva**: públicamente solo se muestra la colonia; la dirección exacta se comparte tras aceptar una propuesta.
- **Funciona sin internet**: los datos se guardan en el teléfono (persistencia local), pensado para zonas con conectividad intermitente y equipos Android de gama media-baja.
- **Sin dependencias externas**: solo el SDK de Android y la biblioteca estándar de Kotlin.
- **Acceso completo**: registro con verificación, recuperación de contraseña, selección de rol cliente/trabajador y **medidor de seguridad de contraseña** en tiempo real (novedad de la v1.2).
- **Estados cuidados**: carga, lista vacía, sin conexión, notificaciones y apariencia clara/oscura/automática.
- **Facturación representada**: vistas de comprobante con PDF y XML de ejemplo para el flujo B2B.
- **Contraseñas protegidas**: se guardan con hash SHA-256 y sal aleatoria (`java.security`), nunca en texto plano.

## Arquitectura y tecnología

| Tecnología | Uso en OfiGo |
|---|---|
| **Kotlin 1.9.24** | Todo el código fuente: 49 archivos, unas 4,600 líneas |
| **Android SDK (API 34) · Views nativas** | Interfaz con vistas de Android, sin bibliotecas externas ni AndroidX |
| **Kit visual propio** | Componentes creados con funciones de Kotlin: mismos tamaños, radios y colores en todas las pantallas, y modo claro/oscuro redibujando la paleta |
| **Una Activity por pantalla** | Navegación natural con el botón Atrás y correspondencia directa con el diseño |
| **SharedPreferences** | Estado local de la app (cuenta, solicitud, propuesta, chat, preferencias); funciona sin servidor |
| **java.security (SHA-256 + SecureRandom)** | Cifrado de contraseñas con sal aleatoria |
| **Material Symbols Rounded** | 40 iconos convertidos a vectores de Android (Apache 2.0) |
| **Tipografía Inter** | Fuente de la interfaz (SIL Open Font License) |
| **Gradle 8.9 + AGP 8.7.3** | Compilación en Android Studio; compatible con Android 7.0 (API 24) en adelante |

Los datos de la zona (localidades, colonias, códigos postales, trabajos y técnicos de ejemplo) viven en un solo archivo, `DemoData`, para adaptarlos a otra región sin tocar el resto del código. El detalle completo está en el [manual de la aplicación](docs/manual-de-la-aplicacion.pdf).

## Cómo ejecutarla

Requisitos: **Android Studio** con JDK 17 y un emulador o teléfono con **Android 7.0 (API 24) o superior**.

1. Clona o descarga este repositorio.
2. En Android Studio elige **File ▸ Open** y selecciona la carpeta raíz del proyecto (la que contiene `settings.gradle.kts`).
3. Espera el **Gradle Sync** (la primera vez descarga Gradle 8.9, Android Gradle Plugin 8.7.3 y Kotlin 1.9.24).
4. Elige un emulador o dispositivo y presiona **Run** ▶.

Para generar el APK de depuración desde terminal:

```bash
./gradlew assembleDebug
# APK resultante: app/build/outputs/apk/debug/app-debug.apk
```

### Datos de prueba

La app incluye datos de ejemplo para recorrerla sin registrar una cuenta nueva:

| Dato | Valor |
|---|---|
| Correo / usuario | `maria.lopez@ejemplo.com` / `maria.lopez` |
| Contraseña | `Ofigo2026` |
| Código de verificación de registro | `264819` |
| Código de recuperación | `915204` |

## Estructura del proyecto

```
OfiGo/
├── app/
│   └── src/main/
│       ├── java/com/ofigo/app/
│       │   ├── data/          # Estado local, datos de ejemplo, validaciones y seguridad
│       │   └── ui/
│       │       ├── kit/       # Sistema de diseño: colores, tipografía y componentes
│       │       ├── auth/      # Registro, inicio de sesión y recuperación de acceso
│       │       ├── client/    # Flujo del cliente: publicar, comparar, confirmar, calificar
│       │       ├── worker/    # Flujo del trabajador: explorar, cotizar, coordinar
│       │       └── shared/    # Chat, notificaciones, facturación y ajustes
│       ├── res/               # Recursos: iconos, imágenes y valores
│       └── assets/fonts/      # Tipografía Inter
├── docs/                      # Documentación del proyecto (ver abajo)
├── tools/build_local.sh       # Compilación alternativa sin Gradle
├── CHANGELOG.md               # Historial de versiones
└── LICENSES.md                # Licencias de recursos de terceros
```

Cada pantalla es una `Activity` de Kotlin; la interfaz se construye con vistas nativas y un kit visual propio, sin frameworks de UI externos.

## Documentación

| Documento | Contenido |
|---|---|
| [Ficha técnica](docs/ficha-tecnica.md) · [PDF](docs/ficha-tecnica-prototipo.pdf) | Problemática, solución, diferenciador y viabilidad del prototipo |
| [Manual de la aplicación](docs/manual-de-la-aplicacion.pdf) | Funcionalidades, construcción y estructura del proyecto de Android Studio (56 págs.) |
| [Reporte de diseño y prototipado](docs/reporte-diseno-y-prototipado.pdf) | Proceso de diseño, wireframes, navegación, mockups, interacción y accesibilidad (19 págs.) |
| [Diseño del prototipo](docs/diseno-prototipo-figma.pdf) | Las 41 pantallas del prototipo de alta fidelidad exportadas de Figma |
| [Requisitos](docs/requisitos.md) | Requisitos funcionales y no funcionales con criterios de aceptación |
| [Recorrido usable](docs/recorrido-usable-maria-lopez.pdf) | Tarea de gestión digital con las pantallas reales y criterios verificables |
| [CHANGELOG](CHANGELOG.md) | Historial de entregas y versiones |

## Equipo Tici

<table>
  <tr>
    <td align="center"><a href="https://github.com/MonX030"><img width="80" src="https://github.com/MonX030.png?size=100" alt="Rubén Morales Reyes"><br><strong>Rubén Morales Reyes</strong></a><br>250854 · Líder de equipo</td>
    <td align="center"><a href="https://github.com/Alainn-te"><img width="80" src="https://github.com/Alainn-te.png?size=100" alt="Felix Alain Tesillos Torres"><br><strong>Felix Alain Tesillos Torres</strong></a><br>251009</td>
    <td align="center"><a href="https://github.com/azaeleska"><img width="80" src="https://github.com/azaeleska.png?size=100" alt="Cristhian Azael Alvarado Escamilla"><br><strong>Cristhian Azael Alvarado Escamilla</strong></a><br>250677</td>
    <td align="center"><a href="https://github.com/250007"><img width="80" src="https://github.com/250007.png?size=100" alt="Jimena García Ramírez"><br><strong>Jimena García Ramírez</strong></a><br>250007</td>
  </tr>
</table>

**Universidad Tecnológica de Xicotepec de Juárez** · TSU en Desarrollo de Software Multiplataforma · 4.º cuatrimestre, grupo C
Tutor: M.T.I. Marco Antonio Ramírez Hernández · Análisis y Diseño de Software: M.A.I.E. Héctor Valderrábano González

## Alcance

OfiGo es un **prototipo académico funcional**: la app corre de forma completa en el dispositivo con datos de ejemplo guardados localmente. La autenticación remota, la sincronización entre dispositivos, la mensajería en tiempo real y la emisión fiscal real de CFDI son objetivos de implementación futura, representados en el diseño pero no operativos en esta entrega. Los nombres, precios y reseñas visibles en la app son datos ilustrativos del prototipo.

## Licencias

Los recursos de terceros (tipografía Inter e iconos Material Symbols) se usan bajo sus licencias abiertas; el detalle está en [LICENSES.md](LICENSES.md). El código y el diseño de OfiGo son trabajo académico del equipo Tici, UTXJ 2026.
