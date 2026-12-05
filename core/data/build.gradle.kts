plugins {
    id("auricvex.android.library")
    id("auricvex.hilt")
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}
android { namespace = "com.auricvex.template.core.data" }
dependencies {
    implementation(project(":core:model"))
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.retrofit)
    implementation(libs.retrofit.serialization)
    implementation(libs.okhttp.logging)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.ui)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.mockk)
    ksp(libs.androidx.room.compiler)
    ksp(libs.hilt.compiler)
}
