plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation(libs.kotlinx.coroutines)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.immutable)
    implementation(libs.commonmark)
    implementation(libs.commonmark.tables)
    implementation(libs.jsoup)

    testImplementation(libs.junit)
}

tasks.withType<Test>().configureEach {
    useJUnit()
}
