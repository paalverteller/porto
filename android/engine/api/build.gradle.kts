plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.example.viewer.engine.api"
    compileSdk = providers.gradleProperty("porto.compileSdk").get().toInt()
    defaultConfig {
        minSdk = providers.gradleProperty("porto.minSdk").get().toInt()
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}

dependencies {
    api(project(":core:model"))
    api(project(":core:io-api"))
}
