plugins {
    id("com.android.application")
    kotlin("android") version "1.9.0" apply false
}

android {
    namespace = "com.example.petpalsapp"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.petpalsapp"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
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
    buildFeatures {
        mlModelBinding = true
    }
}

dependencies {
    // AndroidX & Material
    implementation("androidx.appcompat:appcompat:1.7.1")
    implementation("com.google.android.material:material:1.13.0")
    implementation("androidx.activity:activity:1.11.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.1")

    // TensorFlow Lite
    implementation("org.tensorflow:tensorflow-lite:2.17.0")
    implementation("org.tensorflow:tensorflow-lite-support:0.5.0")
    implementation("org.tensorflow:tensorflow-lite-metadata:0.5.0")
    implementation("org.tensorflow:tensorflow-lite-gpu:2.17.0")

    // Media3 for video playback
    implementation("androidx.media3:media3-exoplayer:1.3.1")
    implementation("androidx.media3:media3-ui:1.3.1")

    // ImagePicker
    implementation("com.github.dhaval2404:imagepicker:2.1")

    // CircleImageView
    implementation("de.hdodenhof:circleimageview:3.1.0")

    // Lottie animations
    implementation("com.airbnb.android:lottie:6.4.0")
    implementation(libs.recyclerview)

    implementation("com.razorpay:checkout:1.6.33")
    implementation("com.github.gcacace:signature-pad:1.3.1")

    implementation("androidx.work:work-runtime:2.9.0")

}
