plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt)
    alias(libs.plugins.kotlin.kapt)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.snapshop.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.snapshop.app"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "API_BASE_URL", "\"https://snap-shop.cloudpulsetech.in:8023/api/\"")
        buildConfigField("String", "API_HOST", "\"snap-shop.cloudpulsetech.in\"")
        buildConfigField("String", "API_FALLBACK_IP", "\"\"")
        buildConfigField("String", "API_ACCESS_TOKEN_SECRET", "\"945]Y3x[aRJS}DxE\"")
        buildConfigField("boolean", "USE_MOCK_API", "true")
        buildConfigField("long", "NETWORK_TIMEOUT_SECONDS", "300L")
    }

    buildTypes {
        debug {
            isDebuggable = true
            buildConfigField("boolean", "USE_MOCK_API", "false")
            buildConfigField("String", "API_BASE_URL", "\"https://snap-shop.cloudpulsetech.in:8023/api/\"")
            buildConfigField("String", "API_HOST", "\"snap-shop.cloudpulsetech.in\"")
            buildConfigField("String", "API_FALLBACK_IP", "\"103.173.204.67\"")
            buildConfigField("String", "API_ACCESS_TOKEN_SECRET", "\"945]Y3x[aRJS}DxE\"")
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            buildConfigField("boolean", "USE_MOCK_API", "false")
            buildConfigField("String", "API_BASE_URL", "\"https://snap-shop.cloudpulsetech.in:8023/api/\"")
            buildConfigField("String", "API_ACCESS_TOKEN_SECRET", "\"945]Y3x[aRJS}DxE\"")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    kotlinOptions {
        jvmTarget = "11"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

kapt {
    correctErrorTypes = true
}

dependencies {
    // Core Android
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.activity.compose)

    // Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)

    // Navigation
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.serialization.json)

    // Coroutines
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.android)

    // DataStore
    implementation(libs.androidx.datastore.preferences)

    // Retrofit & OkHttp
    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)
    implementation(libs.gson)

    // Hilt
    implementation(libs.hilt.android)
    kapt(libs.hilt.compiler)
    implementation(libs.hilt.navigation.compose)

    // Wear OS companion sync
    implementation(project(":wear-shared"))
    implementation(libs.play.services.wearable)
    implementation(libs.play.services.location)
    implementation(libs.kotlinx.coroutines.play.services)

    // CameraX
    implementation(libs.camera.core)
    implementation(libs.camera.camera2)
    implementation(libs.camera.lifecycle)
    implementation(libs.camera.view)

    // Testing
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

        implementation("io.coil-kt:coil-compose:2.7.0")

}
