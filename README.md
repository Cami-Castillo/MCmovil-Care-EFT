# MCmovil Care - EFT

Aplicacion movil para la gestion de equipos, solicitudes
de servicio tecnico y mantenciones.

## Integrantes

- Camila Castillo
- Alejandrina Farias

## Tecnologias

- Kotlin
- Jetpack Compose
- Arquitectura MVVM
- Room
- Retrofit
- OkHttp
- Spring Boot
- Java 21
- Maven
- H2
- Gradle
- JUnit, Kotest y MockK
- JaCoCo

## Estructura del proyecto

    android/
      app/
        src/
          main/
          test/
          androidTest/
    services/
      catalogo/
      atenciones/
    README.md
    pom.xml

## Arquitectura Android

- data/local: persistencia local mediante Room.
- data/model: modelos de datos.
- data/remote: APIs y configuracion HTTP.
- navigation: navegacion y acceso a la aplicacion.
- repository: acceso a datos locales y remotos.
- ui: pantallas, componentes y temas.
- validation: validaciones de negocio.
- viewmodel: estado y operaciones de las pantallas.

## Funcionalidades existentes

- Inicio y cierre de sesion.
- Acceso segun rol.
- Gestion de equipos.
- Gestion de atenciones.
- Autorizacion de cotizaciones.
- Adjuntar evidencias fotograficas.
- Perfil de contacto local.
- Preferencias de visualizacion.
- Agenda de mantenciones.
- Consulta de feriados mediante Nager.Date.
- Consulta de datos almacenados localmente.

## Microservicios

| Servicio | Puerto | Responsabilidad |
|---|---|---|
| Catalogo | 8081 | Equipos y autenticacion |
| Atenciones | 8082 | Solicitudes y evidencias |

## Principales endpoints

### Catalogo

- GET /api/salud
- POST /api/sesion
- GET /api/equipos
- POST /api/equipos
- GET /api/equipos/{id}
- PUT /api/equipos/{id}
- DELETE /api/equipos/{id}

### Atenciones

- GET /api/salud
- GET /api/atenciones
- POST /api/atenciones
- GET /api/atenciones/{id}
- PUT /api/atenciones/{id}
- DELETE /api/atenciones/{id}
- PATCH /api/atenciones/{id}/autorizacion
- POST /api/evidencias
- GET /api/evidencias/{nombre}

## Ejecucion local

Requisitos:

- Android Studio y Android SDK.
- Emulador Android.
- Java 21 para los microservicios.
- Maven.

Iniciar cada microservicio en una terminal diferente.

Catalogo:

    cd services/catalogo
    mvn spring-boot:run

Atenciones:

    cd services/atenciones
    mvn spring-boot:run

Conectar el emulador:

    adb reverse tcp:8081 tcp:8081
    adb reverse tcp:8082 tcp:8082

Abrir la carpeta android desde Android Studio
y ejecutar el modulo app.

## Pruebas

Desde la carpeta android:

    .\gradlew.bat :app:assembleDebug
    .\gradlew.bat :app:testDebugUnitTest
    .\gradlew.bat :app:compileDebugAndroidTestKotlin

Para generar el informe de cobertura:

    .\gradlew.bat :app:jacocoTestReport

## Estado actual

Base del EFT reestructurada a partir de EVA4.

- Modulo Android unificado.
- Organizacion mediante MVVM.
- Separacion de ViewModel por funcionalidad.
- Persistencia Room organizada.
- Microservicios independientes.
- Compilacion y pruebas unitarias exitosas.
- Pruebas instrumentadas compiladas.
- Inicio de sesion y consulta de equipos comprobados
  de manera basica en el emulador.

Pendiente:

- Comprobacion funcional completa.
- Incorporacion de requisitos pendientes del EFT.
- Gestion de equipos propios por cliente.
- Verificacion de aislamiento de datos por usuario.
- Cobertura minima exigida del 80%.
- Generacion del APK firmado para la entrega final.

Proyecto academico - Duoc UC.