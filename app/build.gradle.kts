plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    namespace = "com.jomenglish.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.jomenglish.app"
        minSdk = 24          // Android 7.0+, covers older low-end phones
        targetSdk = 35
        versionCode = 22
        versionName = "0.15.0"
        // Phones only. The speech library is about 6 MB for each kind of processor.
        ndk { abiFilters += listOf("arm64-v8a", "armeabi-v7a") }
        // Where the app looks for lesson updates (see README, "Updating lessons").
        buildConfigField("String", "CONTENT_URL",
            "\"https://raw.githubusercontent.com/khainfo/jom-english/main/app/src/main/resources/jom/content.json\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // Signed with the debug key so the pilot APK installs directly.
            // Replace with a real upload key before publishing on Google Play.
            signingConfig = signingConfigs.getByName("debug")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true; buildConfig = true }
    // Compressed libraries make the download about half the size.
    packaging { jniLibs.useLegacyPackaging = true }
    lint { checkReleaseBuilds = false }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")

    // Runs the speech model that rates pronunciation (assets/speech).
    implementation("com.microsoft.onnxruntime:onnxruntime-android:1.20.0")

    // The same library for the computer, so tests can run the real model.
    testImplementation("com.microsoft.onnxruntime:onnxruntime:1.20.0")
    testImplementation("junit:junit:4.13.2")
}
