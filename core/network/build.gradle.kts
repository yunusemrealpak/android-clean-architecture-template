plugins {
    id("myapp.android.library")
    id("myapp.android.hilt")
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.example.myapplication.core.network"

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        buildConfigField("String", "BASE_URL", "\"https://api.example.com/\"")
    }

    buildTypes {
        debug {
            buildConfigField("String", "BASE_URL", "\"https://api.example.com/dev/\"")
        }
        release {
            buildConfigField("String", "BASE_URL", "\"https://api.example.com/\"")
        }
    }
}

dependencies {
    implementation(project(":core:common"))

    // Network
    implementation(libs.bundles.network)
    ksp(libs.moshi.codegen)

    // Coroutines
    implementation(libs.bundles.coroutines)

    // Timber
    implementation(libs.timber)

    testImplementation(libs.bundles.testing)
}
