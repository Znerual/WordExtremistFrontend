plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)

}

// Backend addresses; override in gradle.properties, ~/.gradle/gradle.properties or with -P.
// 10.0.2.2 is the development machine as seen from the Android emulator.
val debugBaseUrl = providers.gradleProperty("wordextremist.debugBaseUrl")
    .getOrElse("http://10.0.2.2:8000/").trimEnd('/') + "/"
val releaseBaseUrl = providers.gradleProperty("wordextremist.releaseBaseUrl")
    .getOrElse("").trimEnd('/') + "/"

android {
    namespace = "com.laurenz.wordextremist"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.wordextremist"
        minSdk = 24
        targetSdk = 35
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
            buildConfigField("String", "BASE_URL", "\"$releaseBaseUrl\"")
        }
        debug {
            buildConfigField("String", "BASE_URL", "\"$debugBaseUrl\"")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
        isCoreLibraryDesugaringEnabled = true
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    testOptions {
        // Lets code that writes to android.util.Log run in JVM tests.
        unitTests.isReturnDefaultValues = true
    }
    buildFeatures {
        compose = true
        viewBinding = true
        buildConfig = true
    }
}

// A release without a backend address would be useless, so refuse to build one.
tasks.matching { it.name == "preReleaseBuild" }.configureEach {
    val url = releaseBaseUrl
    doFirst {
        require(url.startsWith("https://")) {
            "Set wordextremist.releaseBaseUrl to the https:// address of the backend."
        }
    }
}

dependencies {

    // Coroutines
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.android)

    // Retrofit for REST APIs
    implementation(libs.retrofit.core)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp.loggingInterceptor)

    // OkHttp for WebSocket client (explicitly if not pulled by Retrofit version you want)
    implementation(libs.okhttp.core) // Often pulled in by Retrofit, but good to be explicit if version matters

    // UI
    implementation(libs.circleimageview)
    implementation(libs.glide)
    // Google Sign-In


    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.google.material)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.animation)
    implementation(libs.gms.play.services.games.v2)
    implementation(libs.androidx.activity)


    testImplementation(libs.junit)
    // The JVM tests parse server messages; android.jar only has stubs for org.json.
    testImplementation(libs.json)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.5")
}