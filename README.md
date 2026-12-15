# MCmovil Care - EFT

Aplicación móvil de gestión de equipos, solicitudes de servicio técnico,
diagnósticos, cotizaciones, reparaciones y mantenciones.

## Información académica

- Institución: Duoc UC
- Asignatura: Desarrollo de Aplicaciones Móviles - DSY1105
- Evaluación: Examen Final Transversal
- Integrantes: Camila Castillo y Alejandrina Farias
- Versión: 5.0
- Diseño visual: Clinical Pro

## Tecnologías

- Kotlin y Jetpack Compose
- Material Design 3
- Arquitectura MVVM
- Room
- Retrofit y OkHttp
- Corrutinas y StateFlow
- Spring Boot y Java 21
- Maven y Gradle
- H2 Database
- JUnit, MockK, Kotest y JaCoCo

## Arquitectura

    Aplicación Android
        |
        |-- Room: almacenamiento local
        |
        |-- Retrofit / OkHttp
              |
              |-- Catalogo: puerto 8081
              |      Base de datos H2
              |
              |-- Atenciones: puerto 8082
              |      Base de datos H2
              |
              |-- Nager.Date: API externa de feriados

La aplicación separa la interfaz, la lógica de presentación,
las validaciones y el acceso a datos.

## Estructura

    android/
        app/
            src/main/
                data/
                navigation/
                repository/
                ui/
                validation/
                viewmodel/
            src/test/
            src/androidTest/
    services/
        catalogo/
        atenciones/
    entrega/
    pom.xml
    README.md

## Roles de usuario

| Rol | Responsabilidades |
| --- | --- |
| Cliente | Gestionar equipos propios, solicitar atención, aprobar o rechazar cotizaciones y consultar historial. |
| Recepcionista | Registrar equipos y solicitudes para clientes y gestionar la recepción. |
| Técnico | Diagnosticar, cotizar, reparar, adjuntar evidencias y finalizar atenciones. |
| Administrador | Gestionar equipos y supervisar atenciones respetando las restricciones de trazabilidad. |

## Funcionalidades

- Inicio y cierre de sesión.
- Registro de clientes.
- Recuperación de contraseña mediante código.
- Modificación de perfil.
- Cuatro roles con privilegios diferenciados.
- CRUD de equipos y atenciones según permisos.
- Aislamiento de información por propietario.
- Diagnóstico técnico y cotizaciones.
- Aprobación y rechazo de presupuestos.
- Actualización de cotizaciones rechazadas.
- Formularios diferenciados por rol y etapa.
- Búsqueda, filtros y ordenamiento de atenciones.
- Indicadores de inicio con navegación.
- Evidencias fotográficas mediante cámara y galería.
- Historial y trazabilidad de las reparaciones.
- Agenda y consulta de feriados de Chile.
- Persistencia local y remota.
- Validaciones, manejo de errores y animaciones.

## Flujo de negocio

    Recibida
        |
    Diagnóstico técnico
        |
    Cotizada
        |
        |-- Rechazada: permite generar nueva cotización
        |
        |-- Aprobada
                |
            En reparación
                |
            Finalizada

No se permite iniciar una reparación sin autorización.
Las atenciones con intervención técnica no pueden eliminarse,
para conservar la trazabilidad.

## Programación orientada a objetos

La clase abstracta RolUsuario permite representar privilegios
mediante las subclases Administrador, Recepcionista, Técnico
y Cliente.

Se aplican abstracción, herencia, encapsulamiento,
polimorfismo, sobreescritura y sobrecarga de métodos.

## Microservicios

| Servicio | Puerto | Responsabilidad |
| --- | --- | --- |
| Catalogo | 8081 | Usuarios, autenticación, perfiles y equipos |
| Atenciones | 8082 | Solicitudes, cotizaciones, reparaciones y evidencias |

Cada servicio utiliza su propia base de datos H2 persistente.

## Endpoints propios

### Catalogo

| Método | Endpoint |
| --- | --- |
| GET | /api/salud |
| POST | /api/sesion |
| GET | /api/sesion |
| DELETE | /api/sesion |
| POST | /api/usuarios/registro |
| GET | /api/usuarios/perfil |
| PUT | /api/usuarios/perfil |
| POST | /api/usuarios/codigo-recuperacion |
| POST | /api/usuarios/recuperar |
| GET | /api/equipos |
| GET | /api/equipos/{id} |
| POST | /api/equipos |
| PUT | /api/equipos/{id} |
| DELETE | /api/equipos/{id} |

### Atenciones

| Método | Endpoint |
| --- | --- |
| GET | /api/salud |
| GET | /api/atenciones |
| GET | /api/atenciones/{id} |
| POST | /api/atenciones |
| PUT | /api/atenciones/{id} |
| DELETE | /api/atenciones/{id} |
| PATCH | /api/atenciones/{id}/autorizacion |
| POST | /api/evidencias |
| GET | /api/evidencias/{nombre} |

## API externa

Nager.Date permite consultar los feriados oficiales de Chile
mediante Retrofit e integrarlos en la agenda.

    GET https://date.nager.at/api/v3/PublicHolidays/{year}/CL

## Recursos nativos

- Cámara: ActivityResultContracts.TakePicture.
- Galería: ActivityResultContracts.GetContent.

Se utiliza FileProvider y gestión de permisos de cámara.

## Persistencia y seguridad

Room proporciona almacenamiento local en Android.

Los microservicios utilizan bases de datos H2 independientes
con persistencia en archivos.

Las contraseñas se almacenan mediante hash.
La autenticación utiliza tokens Bearer y los permisos
se verifican en los microservicios.

La recuperación utiliza códigos académicos de un solo uso.
No se publican credenciales privadas ni bases de datos.

## Ejecución local

Requisitos:

- Android Studio y Android SDK 35.
- Emulador Android.
- Java 21.
- Maven.

### Microservicio Catalogo

En una terminal PowerShell, desde la raíz del repositorio:

    cd services/catalogo

Para crear las cuatro cuentas iniciales en una instalación nueva,
configurar contraseñas de demostración de al menos ocho caracteres:

    $env:MCCARE_CLAVE_ADMIN = Read-Host "Clave admin"
    $env:MCCARE_CLAVE_RECEPCIONISTA = Read-Host "Clave recepcionista"
    $env:MCCARE_CLAVE_TECNICO = Read-Host "Clave tecnico"
    $env:MCCARE_CLAVE_CLIENTE = Read-Host "Clave cliente"

    mvn spring-boot:run

Usuarios iniciales: admin, recepcionista, tecnico y cliente.

### Microservicio Atenciones

En una segunda terminal, desde la raíz del repositorio:

    cd services/atenciones
    mvn spring-boot:run

### Aplicación Android

Abrir la carpeta android con Android Studio.
Iniciar el emulador y presionar Run.

Las direcciones predeterminadas son:

- http://10.0.2.2:8081/
- http://10.0.2.2:8082/

No se requiere adb reverse con esta configuración del emulador.

Para utilizar un dispositivo físico deben configurarse
las direcciones de los servicios accesibles desde ese dispositivo.

## Pruebas automatizadas

Desde la carpeta android:

    .\gradlew.bat :app:testDebugUnitTest
    .\gradlew.bat :app:jacocoTestReport
    .\gradlew.bat :app:jacocoTestCoverageVerification

Desde la raíz del repositorio:

    mvn test

Último recuento registrado: 204 pruebas automatizadas,
incluyendo 57 pruebas de integración de backend.

Cobertura registrada de la lógica Android: 84,58 %.
Mínimo exigido: 80 %.

Las últimas compilaciones y verificaciones automatizadas
finalizaron correctamente.

## APK firmado

Archivo disponible en:

[Descargar APK firmado](entrega/MCmovilCare-EFT-v5.0.apk)

Para generar nuevamente el ejecutable:

    cd android
    .\gradlew.bat :app:assembleRelease

Configuración de firma:

- android/app/build.gradle.kts
- android/keystore.properties.example
- firma-demo/mccare-eft-final.jks

El JKS privado y keystore.properties se mantienen fuera
del repositorio público y deben conservarse de forma segura.

El APK está configurado para conectarse a los microservicios
locales mediante el emulador.

## Control de versiones

El historial de cambios y avances está disponible en
la sección Commits del repositorio GitHub.

## Alcance

Proyecto académico desarrollado para Duoc UC.
Una futura versión comercial deberá incorporar infraestructura
productiva, HTTPS y recuperación segura mediante correo electrónico.
