plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.detekt)
}

detekt {
    config.setFrom(files("config/detekt.yml"))
    buildUponDefaultConfig = true
    allRules = false
    parallel = true
    source.setFrom(
        files(
            "core/model/src",
            "core/io-api/src",
            "core/data/src",
            "core/designsystem/src",
            "engine/api/src",
            "engine/code/src",
            "engine/pdf/src",
            "engine/richtext/src",
            "app/src",
        ),
    )
}

tasks.withType<io.gitlab.arturbosch.detekt.Detekt>().configureEach {
    reports {
        xml.required.set(false)
        html.required.set(true)
        txt.required.set(false)
        sarif.required.set(false)
    }
}
