plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.namaproyek" // Sesuaikan dengan package name proyek Anda
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.namaproyek" // Sesuaikan dengan package name proyek Anda
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}
