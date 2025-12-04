plugins {
    id("myapp.android.library.compose")
}

android {
    namespace = "com.example.myapplication.core.designsystem"
}

dependencies {
    api(libs.androidx.compose.material3)
    api(libs.androidx.compose.material.icons.extended)

    implementation(libs.androidx.core.ktx)
    implementation(libs.coil.compose)
}
