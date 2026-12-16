# TareaKotlin — Gestión móvil y seguimiento de solicitudes de clientes

Aplicación Android para registrar y dar seguimiento a solicitudes de clientes.
Proyecto de la asignatura DSY1105 — Desarrollo de Aplicaciones Móviles.

## Integrantes

- Benjamín Henríquez Maturana
- Maira Quintanilla
- Amanda Valenzuela

## Funcionalidades

| Funcionalidad | Descripción | Disponible para |
|---|---|---|
| Inicio y cierre de sesión | Ingreso con usuario y contraseña validados contra la base local. | Todos |
| Solicitudes | Listar, crear y editar solicitudes con código único, estado, cliente, técnico y dirección. | Todos (cada rol ve lo suyo, ver más abajo) |
| Evidencia fotográfica | Adjuntar a una solicitud una foto tomada con la cámara. | Todos |
| Historial | Registro de cada creación, modificación, asignación y cambio de estado, con fecha, estado anterior, estado nuevo y quién hizo el cambio de estado. | Todos |
| Clima y hora | Clima del lugar donde está el usuario, obtenido con la **ubicación del teléfono**. La hora usa la zona horaria de ese lugar. | Todos |
| Posts (API REST) | Listar, crear, editar y eliminar publicaciones desde una API externa. | Administrador |
| Temas | Normal, Cerezo y Oscuro. La elección se guarda en el teléfono. | Todos |
| Supervisar interacciones | Todas las solicitudes con su historial, **asignación de técnico** con sugerencia por menor carga y **cambio de estado**. | Soporte y Administrador |
| Panel técnico | Las solicitudes que Soporte o el Administrador le asignaron al usuario, que desde ahí las marca **En proceso** o **Resuelta**. | Técnico y Administrador |
| Administrar roles | Cambiar usuarios entre Cliente, Técnico y Soporte. | Administrador |

### Formularios y validaciones

- Los formularios de ingreso, de solicitudes y de Posts marcan cada campo con error con un **ícono**, el color de error y un **mensaje** bajo el campo.
- Las reglas de validación están en los ViewModels (por ejemplo `SolicitudViewModel.validar()`), no en los componentes visuales.
- La dirección y el servicio relacionado son obligatorios en soporte técnico, instalación y reclamo.

### Recursos nativos

1. **Cámara:** evidencia fotográfica de las solicitudes.
2. **Ubicación (GPS o red):** se pide el permiso al abrir Clima y hora. Si no se concede, o no hay señal, se muestra Puente Alto y la pantalla avisa.

### Animaciones

Deslizamiento entre pantallas, botón Guardar que se encoge al presionarlo y funde hacia un indicador de carga, e indicadores de carga en Posts y en el clima.

### Asignación de técnicos

Soporte y el Administrador asignan (o reasignan) un técnico desde **Supervisar interacciones**.
La app sugiere al técnico con menos solicitudes abiertas (con empate, el primero por nombre) y quien asigna confirma o elige otro.
Al asignar, una solicitud "Recibida" pasa a "Asignada" y el movimiento queda en el historial.
Solo se puede asignar a usuarios con rol Técnico, y el permiso se comprueba con los datos guardados.

### Estados de una solicitud

**Recibida → Asignada → En proceso → Resuelta.** Desde Asignada se puede pasar directo a Resuelta, y una Resuelta se puede reabrir (vuelve a En proceso).

- **Recibida → Asignada:** al asignar un técnico (Soporte o Administrador).
- **En proceso y Resuelta:** los marca el técnico a cargo desde su **Panel técnico**, o Soporte y el Administrador desde **Supervisar interacciones**. Una solicitud sin técnico no cambia de estado.
- **Reabrir:** una solicitud Resuelta puede volver a En proceso.
- Cada cambio queda en el historial con el nombre de quien lo hizo ("Cambio de estado por Tecnico").
- Editar una solicitud desde el formulario no cambia su estado.
- La carga de un técnico (para sugerir a quién asignar) cuenta sus solicitudes que no están Resueltas.

### Roles y qué solicitudes ve cada uno

| Rol | Solicitudes que ve |
|---|---|
| Cliente | Las que pidió |
| Técnico | Las que tiene asignadas y las que él mismo creó (las asignadas, también en su Panel técnico) |
| Soporte | Todas |
| Administrador | Todas |

### Usuarios de demostración

Se crean al instalar la aplicación. En todos, la contraseña es igual al nombre de usuario.

| Usuario | Rol |
|---|---|
| Amanda, Maira, Benjamin | Administrador (su rol no se puede cambiar) |
| Tecnico | Técnico |
| Soporte | Soporte |
| Cliente, Tester | Cliente |

Son credenciales ficticias y se guardan en texto plano, solo para la demostración.
Si la app ya estaba instalada antes de que existiera Soporte, ese usuario puede seguir como Cliente: se corrige en **Administrar roles**.

## Endpoints usados

### API externa (consumida con Retrofit)

**JSONPlaceholder** — `https://jsonplaceholder.typicode.com/`

| Método | Ruta | Uso |
|---|---|---|
| GET | `/posts` | Obtener las publicaciones |
| POST | `/posts` | Crear una publicación |
| PUT | `/posts/{id}` | Actualizar una publicación |
| DELETE | `/posts/{id}` | Eliminar una publicación |

Es una API de pruebas: responde a las escrituras, pero no guarda los cambios. La aplicación los refleja en memoria.

**Open-Meteo** — `https://api.open-meteo.com/`

| Método | Ruta | Uso |
|---|---|---|
| GET | `/v1/forecast` | Clima actual (temperatura, humedad, viento y estado del cielo) |

Parámetros: `latitude` y `longitude` (de la ubicación del teléfono), `current` y `timezone=auto`. No requiere clave.

### Microservicios propios

Esta entrega **no incluye microservicios propios**. Las solicitudes, el historial y los usuarios se guardan en el dispositivo con Room (SQLite), en el archivo `solicitudes.db`.

## Tecnologías

- Kotlin 2.2.10 y Jetpack Compose con Material 3
- Arquitectura MVVM (View, ViewModel, Repository, DAO)
- Room 2.7.1 (KSP), base versión 4 con migraciones
- Retrofit 2.11.0 con Gson
- Navigation Compose 2.8.5
- Pruebas con JUnit, Kotest, MockK y Compose UI Test

## Estructura del código fuente

```
app/src/main/java/com/example/myapplication/
├── data/
│   ├── local/        Room: entidades, DAOs y base de datos
│   ├── remote/       Retrofit: JSONPlaceholder y Open-Meteo
│   ├── device/       Ubicación del teléfono
│   ├── model/        Modelos de la API
│   └── repository/   Repositorios y reglas de visibilidad
├── repository/       Repositorio de Posts
├── viewmodel/        ViewModel de Posts
└── ui/               Pantallas y ViewModels por módulo, tema y navegación
```

## Configuración y ejecución

### Requisitos

- Android Studio compatible con Android Gradle Plugin 9.4.1
- Android SDK 37
- JDK 25 para Gradle (Android Studio incluye uno)
- Teléfono o emulador con Android 7.0 (API 24) o superior
- Conexión a internet para Posts y Clima

### Pasos

1. Clonar el repositorio:

   ```bash
   git clone https://github.com/Asatru-Vanatru/TareaKotlin.git
   ```

2. En Android Studio, abrir la carpeta del proyecto y esperar la sincronización de Gradle.
3. Seleccionar un teléfono (con depuración USB activada) o un emulador.
4. Pulsar **Run**.

No se necesitan claves de API ni variables de entorno.

### Desde la terminal

Requiere que `JAVA_HOME` apunte a un JDK y que el SDK de Android esté configurado (`ANDROID_HOME` o `local.properties`). En Windows se usa `gradlew.bat` en lugar de `./gradlew`.

```bash
./gradlew assembleDebug              # APK de depuración
./gradlew assembleRelease            # APK firmado (usa keystore.properties)
./gradlew testDebugUnitTest          # pruebas unitarias
./gradlew connectedDebugAndroidTest  # pruebas instrumentadas (requiere dispositivo)
./gradlew jacocoTestReport           # reporte de cobertura
```

## APK firmado y llave de firma

| Elemento | Ubicación |
|---|---|
| **APK firmado** | [`apk/TareaKotlin-1.0.apk`](apk/TareaKotlin-1.0.apk) |
| **Llave (.jks)** | [`keystore/tareakotlin-release.jks`](keystore/tareakotlin-release.jks) |
| **Configuración de firma** | [`keystore.properties`](keystore.properties), leída por `app/build.gradle.kts` |

- Alias de la llave: `tareakotlin`. Las contraseñas están en `keystore.properties`.
- Huella SHA-256 del certificado: `d8ed847ec22f98edce7f6dc715db39f34e645f72cc652ed3c4dbca2bd208dada`
- Para volver a generar el APK firmado: `./gradlew assembleRelease`. El resultado queda en `app/build/outputs/apk/release/`.
- El APK release se compila **sin R8** (sin minificar ni ofuscar), por eso pesa unos 15 MB. Con la optimización parcial de R8 que traía la plantilla, el APK se cerraba al abrir (`IllegalAccessError`).
- Verificar la firma: `apksigner verify --print-certs apk/TareaKotlin-1.0.apk`.

La llave se incluye en el repositorio por requisito de la entrega y se creó solo para este proyecto.

## Código fuente

- **App móvil:** carpeta `app/`.
- **Microservicios:** no hay en esta entrega.

## Evidencia de trabajo colaborativo

Commits por persona, a la fecha de esta entrega (`git shortlog -sn --all`):

| Integrante | Commits |
|---|---|
| Benjamín Henríquez (`Asatru-Vanatru`) | 36 |
| Amanda Valenzuela (`CukierPlue`) | 8 |
| Maira Quintanilla (`mairaquintanilla`) | 5 |

El historial completo está en la pestaña **Commits** del repositorio y en las ramas `amanda-desarrollo`, `maira-desarrollo` y las ramas `fix/` y `feat/`, integradas con pull requests.

Planificación en Trello: https://trello.com/c/06SswuIN/25-completar-evidencia-de-planificaci%C3%B3n-y-entrega
