plugins {
    id("myapp.android.library")
    id("myapp.android.hilt")
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.example.myapplication.core.database"

    defaultConfig {
        ksp {
            arg("room.schemaLocation", "$projectDir/schemas")
            arg("room.incremental", "true")
            arg("room.generateKotlin", "true")
        }
    }
}

dependencies {
    implementation(project(":core:common"))

    // Room
    implementation(libs.bundles.room)
    ksp(libs.room.compiler)

    // Coroutines
    implementation(libs.bundles.coroutines)

    testImplementation(libs.bundles.testing)
}
