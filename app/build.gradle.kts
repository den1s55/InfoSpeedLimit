plugins {
    id("com.android.application")
    kotlin("android")
}

android {
    namespace = "com.example.infospeedlimit"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.infospeedlimit"
        minSdk = 21
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        // Разрешение для сервиса в шторке
        manifestPlaceholders["foregroundServiceType"] = "location"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.0")
    implementation("androidx.preference:preference-ktx:1.2.1")
    implementation("com.google.android.gms:play-services-location:21.0.1")
}


