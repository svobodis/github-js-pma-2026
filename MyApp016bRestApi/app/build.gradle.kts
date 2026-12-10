plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.myapp016brestapi"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.myapp016brestapi"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    // Retrofit – knihovna pro volání REST API
    implementation("com.squareup.retrofit2:retrofit:3.0.0")
    // Gson Converter – automatický převod JSON na Kotlin data class
    implementation("com.squareup.retrofit2:converter-gson:3.0.0")
}