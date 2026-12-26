plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "dev.androidbridge.demo"
    compileSdk = 35
    defaultConfig {
        applicationId = "dev.androidbridge.demo"
        minSdk = 34
        targetSdk = 35
        versionCode = 1
        versionName = "0.2.0"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    implementation(project(":bridge-core"))
    implementation(project(":bridge-shizuku"))
    implementation(project(":bridge-android"))
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
}
