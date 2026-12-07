plugins {
    id("com.android.application")
}

android {
    namespace = "com.example.trgovinazurami"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.trgovinazurami"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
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
}

dependencies {
    // AppCompat in Core (lekcija Notifications)
    implementation("androidx.appcompat:appcompat:1.7.1")
    implementation("androidx.core:core:1.17.0")
    // RecyclerView (lekcija RecyclerView in Adapter)
    implementation("androidx.recyclerview:recyclerview:1.4.0")
}
