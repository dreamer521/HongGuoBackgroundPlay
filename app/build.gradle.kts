plugins {
    id("com.android.application")
}

android {
    namespace = "io.github.hongguo.backgroundplay"
    compileSdk = 36

    defaultConfig {
        applicationId = "io.github.hongguo.backgroundplay"
        minSdk = 26
        targetSdk = 28
        versionCode = 31
        versionName = "1.1.12-multihost"
    }

    buildFeatures {
        // BuildConfig.java is part of the recovered source (also preserves BUILD_ID = "local").
        buildConfig = false
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
}

dependencies {
    // Provided by the Xposed framework at runtime; do not package into the APK.
    compileOnly("io.github.libxposed:api:102.0.0")
    // Bundled into the module APK (XposedProvider, XposedService, RemotePreferences ...).
    implementation("io.github.libxposed:service:102.0.0")
    // NativeTimerDiagnostics references kotlin.text.Typography; the original APK bundles stdlib 2.2.
    implementation("org.jetbrains.kotlin:kotlin-stdlib:2.2.0")
}
