plugins {
    id("myapp.android.library")
    id("myapp.android.hilt")
}

android {
    namespace = "com.example.myapplication.core.domain"
}

dependencies {
    implementation(project(":core:common"))

    // Coroutines
    implementation(libs.bundles.coroutines)

    testImplementation(libs.bundles.testing)
}
