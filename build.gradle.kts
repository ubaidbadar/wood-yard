buildscript {
    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        // AGP 9.5 defaults to an older built-in KGP; pin the supported KGP to avoid its Gradle 9 deprecations.
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.5.0")
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
}
