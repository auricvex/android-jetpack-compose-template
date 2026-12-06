import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile
import java.util.Properties

// Release signing is optional and driven by key.properties at the repo root.
// When the file exists, the release build is signed with that keystore;
// otherwise it builds unsigned. key.properties is gitignored — never commit
// a keystore or its passwords. See README.md "Release signing".
val keystoreProperties = Properties()
val keystorePropertiesFile = rootProject.file("key.properties")
if (keystorePropertiesFile.exists()) {
    keystorePropertiesFile.inputStream().use { keystoreProperties.load(it) }
}

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}
android {
    compileSdk = 37
    compileSdkMinor = 2
    defaultConfig {
        applicationId = "com.auricvex.template"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    tasks.withType<KotlinCompile>().configureEach {
        compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
    }
    buildFeatures { compose = true }
    if (keystorePropertiesFile.exists()) {
        val storeFilePath = requireNotNull(keystoreProperties.getProperty("storeFile")) {
            "key.properties: missing 'storeFile'"
        }
        val storePasswordValue = requireNotNull(keystoreProperties.getProperty("storePassword")) {
            "key.properties: missing 'storePassword'"
        }
        val keyAliasValue = requireNotNull(keystoreProperties.getProperty("keyAlias")) {
            "key.properties: missing 'keyAlias'"
        }
        val keyPasswordValue = requireNotNull(keystoreProperties.getProperty("keyPassword")) {
            "key.properties: missing 'keyPassword'"
        }
        signingConfigs {
            create("release") {
                storeFile = rootProject.file(storeFilePath)
                storePassword = storePasswordValue
                keyAlias = keyAliasValue
                keyPassword = keyPasswordValue
            }
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfigs.findByName("release")?.let { signingConfig = it }
        }
    }
    lint {
        warningsAsErrors = true
        abortOnError = true
        checkDependencies = true
        disable += setOf("NewerVersionAvailable", "GradleDependency", "AndroidGradlePluginVersion")
    }
}
dependencies {
    val bom = platform("androidx.compose:compose-bom:2026.12.00")
    implementation(bom)
    androidTestImplementation(bom)
}
