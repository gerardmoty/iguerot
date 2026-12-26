plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.iguerot.hakodech"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.iguerothakodech"
        minSdk = 24
        targetSdk = 36
        versionCode = 26
        versionName = "2.24"
    }

    // Clé de signature PERMANENTE : chaque nouvel APK remplace le précédent sans désinstaller.
    // Ne jamais supprimer ni remplacer le fichier iguerot-release.jks.
    signingConfigs {
        create("iguerot") {
            storeFile = file("iguerot-release.jks")
            storePassword = "iguerot2026"
            keyAlias = "iguerot"
            keyPassword = "iguerot2026"
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("iguerot")
        }
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("iguerot")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    // Vérification quotidienne des nouvelles lettres
    implementation("androidx.work:work-runtime-ktx:2.10.0")
    // Lecture des pages HTML de koulam.app
    implementation("org.jsoup:jsoup:1.18.3")
    implementation("com.google.mlkit:translate:17.0.3")
    debugImplementation("androidx.compose.ui:ui-tooling")
    testImplementation("junit:junit:4.13.2")
}
