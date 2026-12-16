import java.io.FileInputStream
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

val localProps = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.isFile) {
        FileInputStream(file).use(::load)
    }
}

fun signingValue(key: String): String? =
    System.getenv(key)?.takeIf { it.isNotBlank() }
        ?: localProps.getProperty(key)?.takeIf { it.isNotBlank() }

fun intProp(name: String, default: Int): Int =
    (findProperty(name) as? String)?.trim()?.toIntOrNull() ?: default

val appMajor = intProp("sleeper.versionMajor", 1)
val appMinor = intProp("sleeper.versionMinor", 0)
val appPatch = intProp("sleeper.versionPatch", 0)
val mobileBuild = intProp("sleeper.mobileVersionBuild", 1)

// Multi-AAB Play Console scheme: prefix 1 for mobile, 2 for Wear OS.
// Example for 1.0.0 build 1 -> 101000001 (well below Play's 2,100,000,000 cap).
val computedVersionCode =
    1 * 100_000_000 + appMajor * 1_000_000 + appMinor * 10_000 + appPatch * 100 + mobileBuild

android {
    namespace = "com.lassehartmann.sleeperagent"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.lassehartmann.sleeperagent"
        minSdk = 26
        targetSdk = 36
        versionCode = computedVersionCode
        versionName = "$appMajor.$appMinor.$appPatch"
    }

    signingConfigs {
        create("release") {
            val keystorePath = signingValue("SLEEPER_KEYSTORE_PATH")
            if (keystorePath != null) {
                storeFile = rootProject.file(keystorePath)
                storePassword = signingValue("SLEEPER_KEYSTORE_PASSWORD")
                keyAlias = signingValue("SLEEPER_KEY_ALIAS")
                keyPassword = signingValue("SLEEPER_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            val releaseSigning = signingConfigs.getByName("release")
            if (releaseSigning.storeFile != null) {
                signingConfig = releaseSigning
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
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
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.play.services.wearable)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.coroutines.play.services)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)

    debugImplementation(libs.androidx.compose.ui.tooling)

    testImplementation(libs.junit)
}
