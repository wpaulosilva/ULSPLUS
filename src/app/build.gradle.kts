import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    id("com.google.gms.google-services")
    id("com.google.devtools.ksp")
    id("com.google.dagger.hilt.android")
    // ROADMAP M10.3: junta as licenças das bibliotecas em cada compilação (res/raw)
    id("com.google.android.gms.oss-licenses-plugin")
}

android {
    namespace = "upca.example.healthsolutions.ulsplus"
    testBuildType = providers.gradleProperty("ulsTestBuild").getOrElse("debug")
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "upca.example.healthsolutions.ulsplus"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("boolean", "FUNCOES_LOCAIS", "false")
        buildConfigField("boolean", "MEDIR_TEMPOS", "false")
        // ROADMAP M8.2: aviso ao cuidador. Fica desligado até haver WhatsApp Business (ligar só para testes locais)
        buildConfigField("boolean", "AVISOS_CUIDADOR",
            (providers.gradleProperty("ulsAvisosCuidador").getOrElse("false") == "true").toString())
    }

    buildTypes {
        debug {
            val localProperties = providers.fileContents(rootProject.layout.projectDirectory.file("local.properties"))
                .asText.map { text ->
                    Properties().apply { load(text.reader()) }.getProperty("ulsFuncoesLocais", "false")
                }
            val local = providers.gradleProperty("ulsFuncoesLocais").orElse(localProperties).getOrElse("false") == "true"
            buildConfigField("boolean", "FUNCOES_LOCAIS", local.toString())
            buildConfigField("boolean", "MEDIR_TEMPOS", "true")
        }
        create("demo") {
            initWith(getByName("debug"))
            applicationIdSuffix = ".demo"
            matchingFallbacks += "debug"
        }
        release {
            // ROADMAP M10.2: código reduzido e ofuscado, sem o que a app não usa
            optimization {
                enable = true
                keepRules {
                    files.add(file("regras-release.pro"))
                }
            }
        }
        // ROADMAP M10.1: compilada como a release, mas com os emuladores da demo. Só para medir tempos (docs/DESEMPENHO.md)
        create("medicao") {
            initWith(getByName("release"))
            applicationIdSuffix = ".demo"
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += "release"
            buildConfigField("boolean", "MEDIR_TEMPOS", "true")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    sourceSets {
        getByName("medicao") {
            manifest.srcFile("src/demo/AndroidManifest.xml")
            res.directories.add("src/demo/res")
        }
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.navigation.compose)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)

    // firebase
    implementation(platform("com.google.firebase:firebase-bom:35.1.0"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-firestore")
    implementation("com.google.firebase:firebase-functions")
    // M4.4: leitura em direto com CameraX e leitura por fotografia com o mesmo modelo ML Kit.
    implementation("androidx.camera:camera-camera2:1.5.3")
    implementation("androidx.camera:camera-view:1.5.3")
    implementation("androidx.camera:camera-mlkit-vision:1.5.3")
    implementation("com.google.mlkit:barcode-scanning:17.3.0")
    // M4.6: reconhecimento de texto no dispositivo, com o modelo incluído na app.
    implementation("com.google.mlkit:text-recognition:16.0.1")

    implementation("com.google.dagger:hilt-android:2.60.1")
    ksp("com.google.dagger:hilt-android-compiler:2.60.1")
    implementation("androidx.hilt:hilt-navigation-compose:1.3.0")

    // ROADMAP M8.2: fila do aviso ao cuidador (espera pela rede, mesmo com a app fechada)
    implementation("androidx.work:work-runtime-ktx:2.11.2")

    // ROADMAP M2.5: notícias da ULSBE (pedidos HTTP e imagens)
    implementation(platform("com.squareup.okhttp3:okhttp-bom:5.5.0"))
    implementation("com.squareup.okhttp3:okhttp")
    implementation("io.coil-kt.coil3:coil-compose:3.6.3")
    implementation("io.coil-kt.coil3:coil-network-okhttp:3.6.3")
}
