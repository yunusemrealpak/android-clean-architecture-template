plugins {
    id("myapp.android.library")
    id("myapp.android.hilt")
}

android {
    namespace = "com.example.myapplication.core.common"
}

dependencies {
    implementation(libs.bundles.coroutines)
    implementation(libs.timber)

    // ViewModel (for BaseViewModel)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)

    testImplementation(libs.bundles.testing)
}
