plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.example.imageloading"
    compileSdk = 36

    defaultConfig {
        minSdk = 24
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.coil.core)
    implementation(libs.coil.network.okhttp)
    implementation(libs.glide)
    implementation(libs.glide.okhttp3)
    implementation(libs.okhttp)
    implementation(libs.coroutines.android)
    implementation(libs.androidx.core.ktx)
}
