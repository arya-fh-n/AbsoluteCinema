import java.util.Properties

plugins {
    alias(libs.plugins.android.library)
}

val localProperties = Properties()
val localPropsFile = rootProject.file("local.properties")

if (localPropsFile.exists()) {
    localPropsFile.inputStream().use {
        localProperties.load(it)
    }
}

val apiKey = localProperties.getProperty("API_KEY", "") ?: ""
val baseUrl = localProperties.getProperty("BASE_URL", "") ?: ""

if (apiKey.isBlank()) {
    logger.warn("API key is missing from local.properties file.")
}

if (baseUrl.isBlank()) {
    logger.warn("Base URL is missing from local.properties file.")
}

android {
    namespace = "com.arfdevs.absolutecinema.data"
    compileSdk = 37

    defaultConfig {
        minSdk = 29
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"


        buildConfigField(
            "String",
            "API_KEY",
            "\"$apiKey\""
        )

        buildConfigField(
            "String",
            "BASE_URL",
            "\"$baseUrl\""
        )
    }

    buildFeatures {
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(project(":domain"))

    // Retrofit & Gson
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.gson)

    // OkHttp & Chucker
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging.interceptor)
    debugImplementation(libs.chucker)
    releaseImplementation(libs.chucker.no.op)

    // Koin
    implementation(libs.koin.android)
    implementation(libs.koin.core)

    // Paging & Coroutines
    implementation(libs.paging.runtime)
    implementation(libs.coroutines.android)

    // Timber
    implementation(libs.timber)

    testImplementation(libs.junit)
}
