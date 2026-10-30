# MPAZ PRO 6.º

## Descripción del proyecto

MPAZ PRO 6.º es una aplicación móvil educativa desarrollada para la Escuela Escritora Marcela Paz, orientada a apoyar el proceso de enseñanza y aprendizaje de estudiantes de Sexto Básico.

La aplicación permite consultar contenidos educativos, realizar actividades de práctica y desarrollar evaluaciones relacionadas con los Objetivos de Aprendizaje (OA) del Currículum Nacional de Chile.

El proyecto fue desarrollado para la asignatura **Desarrollo de Aplicaciones Móviles (DSY1105)** de Duoc UC.

## Integrantes

- Integrante 1: [Matias Allende]


## Tecnologías utilizadas

- Android Studio
- Kotlin
- Jetpack Compose
- Material Design 3
- Navigation Compose
- SQLite
- SharedPreferences
- Git y GitHub

## Funcionalidades implementadas

### Perfil Estudiante

- Visualización de cuatro asignaturas.
- Consulta de unidades y Objetivos de Aprendizaje.
- Recursos educativos con imágenes.
- Actividades interactivas con corrección automática.
- Retroalimentación de respuestas correctas e incorrectas.
- Pruebas finales de tres preguntas por asignatura.
- Cálculo y visualización inmediata de resultados.
- Pantalla de consulta de resultados preparada para futuras actualizaciones.

### Perfil Docente

- Formulario para asignar contenidos educativos.
- Formulario para configurar intentos de evaluación.
- Validaciones de campos.
- Visualización de informes pedagógicos demostrativos.
- Descarga de informes mediante el selector nativo de archivos de Android.

### Perfil UTP

- Revisión de unidades y objetivos de aprendizaje.
- Selección de asignaturas para autorizar contenidos.
- Pantallas de autorización pedagógica.

### Seguridad y persistencia

- Registro de usuarios mediante SQLite.
- Inicio de sesión con validación de credenciales.
- Almacenamiento de contraseñas mediante hash PBKDF2.
- Roles diferenciados para Estudiante, Docente y UTP.
- Opción para recordar sesión.
- Cierre de sesión.

### Recursos nativos y animaciones

- Retroalimentación háptica al seleccionar respuestas.
- Compartir contenidos mediante Android Sharesheet.
- Selector nativo para guardar informes.
- Transiciones animadas entre pantallas.
- Animaciones en selección de alternativas y mensajes informativos.

## Cuentas de demostración

| Rol | Usuario | Contraseña |
|---|---|---|
| Estudiante | estudiante1 | Alumno2026! |
| Docente | profesor1 | Profe2026! |
| UTP | utp1 | Utp2026! |

Estas cuentas contienen información ficticia y se utilizan exclusivamente para demostrar las funcionalidades del proyecto.

## Instrucciones de ejecución

1. Clonar el repositorio desde GitHub.
2. Abrir el proyecto en Android Studio.
3. Esperar la sincronización de Gradle.
4. Seleccionar un emulador Android compatible.
5. Ejecutar la aplicación mediante el botón Run.
6. Iniciar sesión con una de las cuentas de demostración o registrar una nueva cuenta de Estudiante.

## Estructura del proyecto

- `db`: administración de SQLite y usuarios.
- `seguridad`: procesamiento y verificación de contraseñas.
- `validaciones`: lógica de validación de formularios.
- `pantallas`: interfaces de usuario organizadas por rol.
- `componentes`: elementos visuales reutilizables.
- `MainActivity.kt`: navegación principal de la aplicación.

## Limitaciones actuales

La aplicación corresponde a un MVP académico.

- Los resultados de actividades y pruebas se calculan en memoria y no se almacenan permanentemente.
- La configuración de intentos todavía no restringe las pruebas de manera persistente.
- Los informes pedagógicos utilizan datos ficticios.
- Algunas funciones administrativas muestran el mensaje «Para una futura actualización».

## Objetivo académico

Demostrar el desarrollo de una aplicación móvil mediante Kotlin y Jetpack Compose, integrando navegación, interfaces visuales, formularios validados, persistencia local, gestión de estados, animaciones y recursos nativos de Android.