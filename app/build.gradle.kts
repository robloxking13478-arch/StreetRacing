plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    namespace = "com.bulat.streetracing"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.bulat.streetracing"
        minSdk = 26
        targetSdk = 35
        versionCode = 2
        versionName = "0.1.1"

        buildConfigField("String", "SUPABASE_URL", "\"https://rssqmpuxpmwmlgvpqbjh.supabase.co\"")
        buildConfigField("String", "SUPABASE_PUBLISHABLE_KEY", "\"sb_publishable_l8l9lyHsGrgFvb_vVKrm9A_XYubcAZ3\"")
    }

    buildFeatures {
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation(platform("io.github.jan-tennert.supabase:bom:3.0.1"))
    implementation("io.github.jan-tennert.supabase:auth-kt")
    implementation("io.github.jan-tennert.supabase:postgrest-kt")
    implementation("io.ktor:ktor-client-android:3.0.0")
}
