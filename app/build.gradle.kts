import java.util.Base64

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

fun resolveEnv(envKey: String, gradlePropName: String? = null): String? =
    System.getenv(envKey)
        ?: gradlePropName?.let { providers.gradleProperty(it).orNull }
        ?: providers.gradleProperty(envKey).orNull

/** Wraps a value as a Java string literal for BuildConfig; empty when the value is not set. */
fun String?.asBuildConfigString(): String =
    "\"" + (this ?: "").replace("\\", "\\\\").replace("\"", "\\\"") + "\""

android {
    namespace = "pk.woodyard"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "pk.woodyard"
        minSdk = 24
        targetSdk = 37
        val defaultVersionCode = rootProject.file("build-woodyard.txt")
            .takeIf { it.isFile }
            ?.readText()
            ?.trim()
            ?.toIntOrNull()
            ?.coerceAtLeast(1)
            ?: 1

        versionCode = providers.gradleProperty("wood.yard.versionCode")
            .map { it.toInt() }
            .orElse(
                providers.provider {
                    resolveEnv("VERSION_CODE")?.toIntOrNull() ?: defaultVersionCode
                },
            )
            .get()
        versionName = "0.1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Firebase is configured at build time so no project identifiers are committed.
        // Provide FIREBASE_API_KEY, FIREBASE_APP_ID and FIREBASE_PROJECT_ID as environment variables or
        // Gradle properties; see docs/firebase-setup.md. Without them the app shows a setup screen.
        buildConfigField("String", "FIREBASE_API_KEY", resolveEnv("FIREBASE_API_KEY").asBuildConfigString())
        buildConfigField("String", "FIREBASE_APP_ID", resolveEnv("FIREBASE_APP_ID").asBuildConfigString())
        buildConfigField("String", "FIREBASE_PROJECT_ID", resolveEnv("FIREBASE_PROJECT_ID").asBuildConfigString())
    }

    signingConfigs {
        create("ciRelease") {
            val keystoreBase64 = resolveEnv("ANDROID_KEYSTORE_BASE64")
            val explicitStoreFile = resolveEnv("ANDROID_KEYSTORE_FILE", "wood.yard.signing.storeFile")

            if (!keystoreBase64.isNullOrBlank()) {
                val decodedKeystore = layout.buildDirectory.file("keystore/release.jks").get().asFile
                if (!decodedKeystore.exists() || decodedKeystore.length() == 0L) {
                    decodedKeystore.parentFile.mkdirs()
                    decodedKeystore.writeBytes(Base64.getDecoder().decode(keystoreBase64.trim()))
                }
                storeFile = decodedKeystore
            } else if (!explicitStoreFile.isNullOrBlank()) {
                storeFile = file(explicitStoreFile)
            } else {
                val candidates = listOf(
                    rootProject.file("../wood-yard-upload.jks"),
                    rootProject.file("wood-yard-upload.jks"),
                    project.file("wood-yard-upload.jks"),
                )
                candidates.firstOrNull { it.isFile }?.let { storeFile = it }
            }

            storePassword = resolveEnv("ANDROID_KEYSTORE_PASSWORD", "wood.yard.signing.storePassword")
            keyAlias = resolveEnv("ANDROID_KEY_ALIAS", "wood.yard.signing.keyAlias")
            keyPassword = resolveEnv("ANDROID_KEY_PASSWORD", "wood.yard.signing.keyPassword")
        }
    }

    buildTypes {
        release {
            val ciRelease = signingConfigs.getByName("ciRelease")
            if (ciRelease.storeFile?.isFile == true && !ciRelease.storePassword.isNullOrBlank()) {
                signingConfig = ciRelease
            }
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }

    lint {
        // Kotlin 2.5.0 is fully supported through Gradle 9.8.1; newer Gradle versions are outside that range.
        // Re-enable this advisory when the Kotlin compatibility matrix advances.
        disable += "AndroidGradlePluginVersion"
    }
}

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.activity.compose)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons.extended)
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.viewmodel.savedstate)
    implementation(libs.navigation.compose)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.coroutines.play.services)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)

    debugImplementation(libs.compose.ui.tooling)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
