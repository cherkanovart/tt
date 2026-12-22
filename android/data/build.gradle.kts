plugins {
    id("com.android.library")
    kotlin("android")
    kotlin("plugin.serialization") version "2.0.21"
}

android {
    namespace = "com.example.table.data"
    compileSdk = libs.versions.sdk.get().toInt()

    defaultConfig { minSdk = libs.versions.minimum.get().toInt() }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin { jvmToolchain(17) }

dependencies {
    api(project(":domain"))
    implementation(libs.coroutines.core)
    implementation(libs.okhttp.client)
    implementation(libs.retrofit.core)
    implementation(libs.retrofit.converter.serialization)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(kotlin("test-junit"))
    testImplementation(libs.okhttp.mockwebserver)
}
