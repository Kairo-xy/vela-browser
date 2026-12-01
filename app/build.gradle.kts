plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// First environment variable that is set AND non-blank (empty CI secrets count as unset).
fun firstEnv(vararg names: String): String? =
    names.firstNotNullOfOrNull { n -> System.getenv(n)?.takeIf { it.isNotBlank() } }

android {
    namespace = "com.vela.browser"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.vela.browser"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        val keystorePath = firstEnv("RELEASE_KEYSTORE_PATH", "VELA_KEYSTORE_PATH")
            ?: (findProperty("RELEASE_KEYSTORE_PATH") as String?)
        val storePasswordValue = firstEnv(
            "RELEASE_STORE_PASSWORD",
            "RELEASE_KEYSTORE_PASSWORD",
            "VELA_KEYSTORE_PASSWORD",
            "RELEASE_KEY_PASSWORD"
        ) ?: (findProperty("RELEASE_STORE_PASSWORD") as String?)
        val keyAliasValue = firstEnv("RELEASE_KEY_ALIAS", "VELA_KEY_ALIAS")
            ?: (findProperty("RELEASE_KEY_ALIAS") as String?)
        val keyPasswordValue = firstEnv("RELEASE_KEY_PASSWORD", "VELA_KEY_PASSWORD")
            ?: storePasswordValue

        if (!keystorePath.isNullOrBlank() && !storePasswordValue.isNullOrBlank() &&
            !keyAliasValue.isNullOrBlank() && !keyPasswordValue.isNullOrBlank()
        ) {
            create("release") {
                storeFile = file(keystorePath)
                storePassword = storePasswordValue
                keyAlias = keyAliasValue
                keyPassword = keyPasswordValue
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.findByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            applicationIdSuffix = ".debug"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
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
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.webkit:webkit:1.12.1")

    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    testImplementation("junit:junit:4.13.2")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
