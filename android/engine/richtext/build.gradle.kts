plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    namespace = "com.example.viewer.engine.richtext"
    compileSdk {
        version = release(providers.gradleProperty("porto.compileSdk").get().toInt()) {
            minorApiLevel = providers.gradleProperty("porto.compileSdkMinor").get().toInt()
        }
    }
    defaultConfig {
        minSdk = providers.gradleProperty("porto.minSdk").get().toInt()
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    buildFeatures { compose = true }
}

dependencies {
    implementation(project(":engine:api"))
    implementation(project(":core:model"))
    implementation(project(":core:io-api"))
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.immutable)
    implementation(libs.coil.core)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
}
