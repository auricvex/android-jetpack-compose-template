plugins {
    id("auricvex.jvm.library")
    alias(libs.plugins.ktlint)
    alias(libs.plugins.kotlin.serialization)
}
dependencies {
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)
}

ktlint {
    filter {
        exclude("**/generated/**")
    }
}
