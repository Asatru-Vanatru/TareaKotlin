# Gestión móvil y seguimiento de solicitudes de clientes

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
| Solicitudes | Listar, crear y editar solicitudes con código único y estado. El formulario valida los campos obligatorios. | Todos |
| Evidencia fotográfica | Adjuntar a una solicitud una foto tomada con la cámara. | Todos |
| Historial | Registro de cada creación y modificación de solicitudes, con fecha y estado anterior y nuevo. | Todos |
| Posts (API REST) | Listar, crear, editar y eliminar publicaciones desde una API externa. | Todos |
| Temas | Normal, Cerezo y Oscuro. La elección se guarda en el teléfono. | Todos |
| Panel técnico | Pantalla reservada. La asignación de solicitudes está pendiente. | Técnico y Administrador |
| Administrar roles | Cambiar usuarios entre Cliente y Técnico. | Administrador |

### Usuarios de demostración

Se crean al instalar la aplicación. En todos, la contraseña es igual al nombre de usuario.

| Usuario | Rol |
|---|---|
| Amanda, Maira, Benjamin | Administrador (su rol no se puede cambiar) |
| Tecnico | Técnico |
| Cliente, Tester | Cliente |

Son credenciales ficticias y se guardan en texto plano, solo para la demostración.

## Endpoints

### API externa

URL base: `https://jsonplaceholder.typicode.com/`

| Método | Ruta | Uso |
|---|---|---|
| GET | `/posts` | Obtener las publicaciones |
| POST | `/posts` | Crear una publicación |
| PUT | `/posts/{id}` | Actualizar una publicación |
| DELETE | `/posts/{id}` | Eliminar una publicación |

JSONPlaceholder es una API de pruebas: responde a las escrituras, pero no guarda los cambios.
La aplicación los refleja en memoria.

### Microservicios propios

El proyecto no tiene microservicios propios. Las solicitudes, el historial y los usuarios
se guardan en el dispositivo con Room (SQLite), en el archivo `solicitudes.db`.

## Tecnologías

- Kotlin 2.2.10 y Jetpack Compose con Material 3
- Arquitectura MVVM (View, ViewModel, Repository, DAO)
- Room 2.7.1 (KSP)
- Retrofit 2.11.0 con Gson
- Navigation Compose 2.8.5
- Pruebas con JUnit, Kotest, MockK y Compose UI Test

## Configuración y ejecución

### Requisitos

- Android Studio compatible con Android Gradle Plugin 9.4.1
- Android SDK 37
- JDK 25 para Gradle (Android Studio incluye uno)
- Teléfono o emulador con Android 7.0 (API 24) o superior
- Conexión a internet para la sección de Posts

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

Requiere que `JAVA_HOME` apunte a un JDK y que el SDK de Android esté configurado
(`ANDROID_HOME` o `local.properties`). En Windows se usa `gradlew.bat` en lugar de `./gradlew`.

```bash
./gradlew assembleDebug          # compila el APK
./gradlew testDebugUnitTest      # pruebas unitarias
./gradlew connectedDebugAndroidTest  # pruebas instrumentadas (requiere dispositivo)
./gradlew jacocoTestReport       # reporte de cobertura
```

El APK queda en `app/build/outputs/apk/debug/`.
