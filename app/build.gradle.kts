plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

val buildNumber = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 1

android {
    namespace = "br.com.mosanielbr.spikeacademy"
    compileSdk = 37
    compileSdkMinor = 1

    defaultConfig {
        applicationId = "br.com.mosanielbr.spikeacademy"
        minSdk = 26
        targetSdk = 37
        versionCode = buildNumber
        versionName = "0.1.$buildNumber"
    }

    // CI supplies a persistent signing key. Local builds keep the normal debug key.
    val stableKeystore = file("spike-academy-upload.jks")
    if (stableKeystore.exists()) {
        signingConfigs {
            create("stable") {
                storeFile = stableKeystore
                storePassword = System.getenv("SPIKE_RELEASE_STORE_PASSWORD") ?: ""
                keyAlias = System.getenv("SPIKE_RELEASE_KEY_ALIAS") ?: "spikeacademy"
                keyPassword = System.getenv("SPIKE_RELEASE_KEY_PASSWORD") ?: ""
            }
        }
        buildTypes {
            getByName("debug") {
                signingConfig = signingConfigs.getByName("stable")
            }
        }
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2026.12.00"))
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.webkit:webkit:1.14.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")

    debugImplementation("androidx.compose.ui:ui-tooling")
}
