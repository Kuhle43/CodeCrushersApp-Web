plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    // 🌟 ADDED: Plugin required for the 'kapt' dependency (Glide compiler) 🌟
    kotlin("kapt")
    alias(libs.plugins.google.gms.google.services)
}

android {
    namespace = "com.example.vendavalleyengineering"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.vendavalleyengineering"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {

// ANDROIDX & CORE LIBRARIES
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    // ⬇️ UPDATED: Ensuring the Material library (for DatePicker) is explicitly included with a modern version ⬇️
    implementation("com.google.android.material:material:1.12.0")
    // implementation(libs.material) // Removed or commented out, as the explicit version is used above

    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)

// FIREBASE
    implementation(platform("com.google.firebase:firebase-bom:32.7.0"))
    implementation("com.google.firebase:firebase-auth-ktx")
    implementation("com.google.firebase:firebase-firestore-ktx")
    implementation("com.firebaseui:firebase-ui-firestore:8.0.2")

// TESTING
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

// 🌟 GLIDE (FOR IMAGE LOADING) 🌟
    implementation("com.github.bumptech.glide:glide:4.14.2")
    kapt("com.github.bumptech.glide:compiler:4.14.2")
}