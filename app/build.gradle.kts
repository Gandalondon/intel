plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.gandalondon.intel"
    compileSdk = 36

    defaultConfig {
        applicationId = "ganda.intel" // 28 Nov: Play id, permanent once uploaded (namespace stays com.gandalondon.intel)
        minSdk = 29
        targetSdk = 36 // Play requires 36 for new apps from 31 Aug 2026
        versionCode = (System.getenv("GITHUB_RUN_NUMBER") ?: "1").toInt()
        buildConfigField("String", "WEEK_URL", "\"https://raw.githubusercontent.com/Gandalondon/intel/main/weeks/current.json\"")
        versionName = "1.0.1" // set by hand: 1.0 at launch, 1.0.1 for fixes, 1.1 for features; the build is the run number
    }

    // Signing key comes from CI secrets (never committed), as in Hugin. The same key on
    // every build means Obtainium updates install over the top.
    val ks = System.getenv("SIGNING_KEYSTORE_PATH")
    signingConfigs {
        create("personal") {
            if (ks != null) {
                storeFile = file(ks)
                storePassword = System.getenv("SIGNING_PASSWORD")
                keyAlias = "intel"
                keyPassword = System.getenv("SIGNING_PASSWORD")
            }
        }
    }

    buildTypes {
        // listing-art branch only: the debug build reads test weeks from the capture workflow's local server
        debug { buildConfigField("String", "WEEK_URL", "\"http://10.0.2.2:8000/week.json\"") }
        release {
            // Shrink (28 Nov): strips unused library code, about 6.5 MB down to 1 to 2 MB. No visual change.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            signingConfig = if (ks != null) signingConfigs.getByName("personal")
            else signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true; buildConfig = true }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.core:core-splashscreen:1.0.1")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    implementation("androidx.work:work-runtime-ktx:2.10.0")
}
