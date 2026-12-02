plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.metrorutas.app"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.metrorutas.app"
        minSdk = 24
        targetSdk = 34          // 35+ obliga a gestionar edge-to-edge; se deja en 34 para simplificar
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
}
