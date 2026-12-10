plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.arfdevs.absolutecinema.domain"
    compileSdk = 37

    defaultConfig {
        minSdk = 29
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    api(project(":data"))

    implementation(libs.coroutines.core)
    implementation(libs.koin.core)
    testImplementation(libs.junit)
    implementation(libs.paging.runtime)
    implementation(libs.timber)
}
