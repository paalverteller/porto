import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

// Signing: android/keystore.properties locally, PORTO_* environment variables in CI.
// With neither present the release APK is built unsigned and the build still succeeds.
val keystoreProps = Properties().apply {
    val file = rootProject.file("keystore.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}

fun signingValue(property: String, env: String): String? =
    keystoreProps.getProperty(property)?.takeIf { it.isNotBlank() }
        ?: System.getenv(env)?.takeIf { it.isNotBlank() }

android {
    namespace = "com.example.viewer"
    compileSdk {
        version = release(providers.gradleProperty("porto.compileSdk").get().toInt()) {
            minorApiLevel = providers.gradleProperty("porto.compileSdkMinor").get().toInt()
        }
    }
    defaultConfig {
        applicationId = providers.gradleProperty("porto.applicationId").get()
        minSdk = providers.gradleProperty("porto.minSdk").get().toInt()
        targetSdk = providers.gradleProperty("porto.targetSdk").get().toInt()
        // CI overrides both: -Pporto.versionCode=<run number> -Pporto.versionName=<tag>
        versionCode = providers.gradleProperty("porto.versionCode").get().toInt()
        versionName = providers.gradleProperty("porto.versionName").get()
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    val releaseKeystore = signingValue("storeFile", "PORTO_KEYSTORE_FILE")
    signingConfigs {
        if (releaseKeystore != null) {
            create("release") {
                storeFile = rootProject.file(releaseKeystore)
                storePassword = signingValue("storePassword", "PORTO_KEYSTORE_PASSWORD")
                keyAlias = signingValue("keyAlias", "PORTO_KEY_ALIAS")
                keyPassword = signingValue("keyPassword", "PORTO_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        // Debug installs next to release.
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            signingConfigs.findByName("release")?.let { signingConfig = it }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:io-api"))
    implementation(project(":core:data"))
    implementation(project(":core:designsystem"))
    implementation(project(":engine:api"))
    implementation(project(":engine:code"))
    implementation(project(":engine:pdf"))
    implementation(project(":engine:richtext"))

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.datastore)
    implementation(libs.androidx.profileinstaller)
    implementation(libs.androidx.window)
    implementation(libs.androidx.room.runtime)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.hilt.android)
    implementation(libs.coil.compose)
    implementation(libs.coil.core)
    ksp(libs.hilt.compiler)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
