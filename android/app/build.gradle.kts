import java.util.Properties
import org.gradle.api.tasks.testing.Test
import org.gradle.testing.jacoco.tasks.JacocoReport
import org.gradle.testing.jacoco.tasks.JacocoCoverageVerification

plugins {
 id("com.android.application")
 kotlin("android")
 id("org.jetbrains.kotlin.plugin.compose")
 id("com.google.devtools.ksp")
 jacoco
}

val firma = Properties().apply {
 val archivo = rootProject.file("keystore.properties")

 if (archivo.exists()) {
  archivo.inputStream().use {
   load(it)
  }
 }
}

android {
 namespace = "com.example.appmcmovilcare_castillo_farias"
 compileSdk = 35

 defaultConfig {
  applicationId = "com.example.appmcmovilcare_castillo_farias"
  minSdk = 26
  targetSdk = 35
  versionCode = 7
  versionName = "5.0"

  testInstrumentationRunner =
   "androidx.test.runner.AndroidJUnitRunner"

  buildConfigField(
   "String",
   "CATALOGO_URL",
   "\"${providers.gradleProperty("CATALOGO_URL")
    .getOrElse("http://10.0.2.2:8081/")}\""
  )

  buildConfigField(
   "String",
   "ATENCIONES_URL",
   "\"${providers.gradleProperty("ATENCIONES_URL")
    .getOrElse("http://10.0.2.2:8082/")}\""
  )
 }

 signingConfigs {
  create("entrega") {
   if (firma.isNotEmpty()) {
    storeFile = rootProject.file(
     firma.getProperty("storeFile")
    )
    storePassword = firma.getProperty("storePassword")
    keyAlias = firma.getProperty("keyAlias")
    keyPassword = firma.getProperty("keyPassword")
    storeType = "JKS"
   }
  }
 }

 buildTypes {
  debug {
   applicationIdSuffix = ".debug"
  }

  release {
   isMinifyEnabled = false

   if (firma.isNotEmpty()) {
    signingConfig = signingConfigs.getByName("entrega")
   }
  }
 }

 compileOptions {
  sourceCompatibility = JavaVersion.VERSION_17
  targetCompatibility = JavaVersion.VERSION_17
 }

 kotlinOptions {
  jvmTarget = "17"
 }

 buildFeatures {
  compose = true
  buildConfig = true
 }

 packaging {
  resources.excludes += setOf(
   "META-INF/AL2.0",
   "META-INF/LGPL2.1",
   "META-INF/LICENSE*",
   "META-INF/NOTICE*"
  )
 }
}

val mockAgent by configurations.creating

dependencies {

 implementation(platform("androidx.compose:compose-bom:2025.05.01"))
 implementation("androidx.activity:activity-compose:1.10.1")
 implementation("androidx.compose.material3:material3")
 implementation("androidx.compose.ui:ui")
 implementation("androidx.compose.ui:ui-tooling-preview")
 implementation("androidx.compose.material:material-icons-extended")

 implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.1")
 implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.1")
 implementation("androidx.navigation:navigation-compose:2.9.0")

 implementation("androidx.room:room-runtime:2.7.2")
 implementation("androidx.room:room-ktx:2.7.2")
 ksp("androidx.room:room-compiler:2.7.2")

 implementation("com.squareup.retrofit2:retrofit:3.0.0")
 implementation("com.squareup.retrofit2:converter-gson:3.0.0")

 implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")

 implementation("io.coil-kt:coil-compose:2.7.0")

 mockAgent("net.bytebuddy:byte-buddy-agent:1.17.8")

 testImplementation("junit:junit:4.13.2")
 testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
 testRuntimeOnly("org.junit.vintage:junit-vintage-engine:5.11.4")
 testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.11.4")

 testImplementation("io.kotest:kotest-runner-junit5:5.9.1")
 testImplementation("io.kotest:kotest-assertions-core:5.9.1")
 testImplementation("io.mockk:mockk:1.14.7")
 testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.2")

 androidTestImplementation(
  platform("androidx.compose:compose-bom:2025.05.01")
 )

 androidTestImplementation("androidx.compose.ui:ui-test-junit4")
 androidTestImplementation("androidx.test:runner:1.6.2")
 androidTestImplementation("junit:junit:4.13.2")

 debugImplementation("androidx.compose.ui:ui-test-manifest")
 debugImplementation("androidx.compose.ui:ui-tooling")
}

ksp {
 arg("room.schemaLocation", "$projectDir/schemas")
}

jacoco {
 toolVersion = "0.8.13"
}

tasks.withType<Test>().configureEach {
 useJUnitPlatform()

 doFirst {
  jvmArgs("-javaagent:${mockAgent.singleFile}")
 }

 systemProperty(
  "kotest.framework.classpath.scanning.autoscan.disable",
  "true"
 )
}

val clasesLogica = fileTree(
 layout.buildDirectory.dir("tmp/kotlin-classes/debug")
) {
 include(
  "**/validation/**",
  "**/repository/**",
  "**/viewmodel/**",
  "**/data/model/FiltroAtencion*.class",
  "**/data/model/AccionAtencion*.class"
 )
}

val reporteCobertura = tasks.register<JacocoReport>("jacocoTestReport") {

 dependsOn("testDebugUnitTest")

 reports {
  xml.required.set(true)
  html.required.set(true)
 }

 sourceDirectories.setFrom(
  files("src/main/java")
 )

 classDirectories.setFrom(clasesLogica)

 executionData.setFrom(
  layout.buildDirectory.file(
   "jacoco/testDebugUnitTest.exec"
  )
 )
}

val verificarCobertura =
 tasks.register<JacocoCoverageVerification>(
  "jacocoTestCoverageVerification"
 ) {

  dependsOn(reporteCobertura)

  classDirectories.setFrom(clasesLogica)

  executionData.setFrom(
   layout.buildDirectory.file(
    "jacoco/testDebugUnitTest.exec"
   )
  )

  violationRules {
   rule {
    limit {
     counter = "LINE"
     value = "COVEREDRATIO"
     minimum = "0.80".toBigDecimal()
    }
   }
  }
 }

tasks.register("verificarFirma") {
 doLast {
  check(firma.isNotEmpty()) {
   "Configura keystore.properties antes de release"
  }
 }
}

tasks.configureEach {
 if (name == "preReleaseBuild") {
  dependsOn("verificarFirma", verificarCobertura)
 }
}