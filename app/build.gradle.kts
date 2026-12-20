 plugins {
    alias(libs.plugins.android.application)
    id("com.google.devtools.ksp") version "2.3.12"
}

android {
    buildFeatures {
        viewBinding = true
    }

    namespace = "com.example.lightcare"

    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.lightcare"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner =
            "androidx.test.runner.AndroidJUnitRunner"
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

    // Glide
    implementation("com.github.bumptech.glide:glide:4.16.0")

    // GridLayout
    implementation("androidx.gridlayout:gridlayout:1.0.0")

    // ViewPager2
    implementation("androidx.viewpager2:viewpager2:1.1.0")

    // Dots Indicator
    implementation("com.tbuonomo:dotsindicator:5.1.0")

    // RecyclerView
    implementation("androidx.recyclerview:recyclerview:1.3.2")

    // Room Database
    implementation("androidx.room:room-runtime:2.7.2")
    implementation("androidx.room:room-ktx:2.7.2")
    ksp("androidx.room:room-compiler:2.7.2")
}
