plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)


}

android {
    namespace = "com.example.musicstream"

    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.musicstream"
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

    buildFeatures {
        compose = true
    }
}

dependencies {


    // -----------------------------------------
// Room Database - Playlist Persistence
// -----------------------------------------

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // -----------------------------------------
    // Jetpack Compose
    // -----------------------------------------

    implementation(platform(libs.androidx.compose.bom))

    implementation(libs.androidx.activity.compose)

    implementation(libs.androidx.compose.material3)

    implementation(libs.androidx.compose.ui)

    implementation(libs.androidx.compose.ui.graphics)

    implementation(libs.androidx.compose.ui.tooling.preview)

    implementation(libs.androidx.core.ktx)

    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(
        "com.github.teamnewpipe:newpipeextractor:0.26.5"
    )

    coreLibraryDesugaring(
        "com.android.tools:desugar_jdk_libs_nio:2.0.4"
    )

    implementation(
        "androidx.lifecycle:lifecycle-viewmodel-compose:2.9.2"
    )

    // Material Icons
    implementation(
        "androidx.compose.material:material-icons-extended"
    )

    // -----------------------------------------
// DataStore - Home Cache
// -----------------------------------------

    implementation(
        "androidx.datastore:datastore-preferences:1.1.7"
    )


    // -----------------------------------------
    // Testing
    // -----------------------------------------

    testImplementation(libs.junit)

    androidTestImplementation(
        platform(libs.androidx.compose.bom)
    )

    androidTestImplementation(
        libs.androidx.compose.ui.test.junit4
    )

    androidTestImplementation(
        libs.androidx.espresso.core
    )

    androidTestImplementation(
        libs.androidx.junit
    )

    debugImplementation(
        libs.androidx.compose.ui.test.manifest
    )

    debugImplementation(
        libs.androidx.compose.ui.tooling
    )


    // -----------------------------------------
    // Music Playback - Media3
    // -----------------------------------------



    implementation(
        "androidx.media3:media3-exoplayer:1.9.3"
    )

    implementation(
        "androidx.media3:media3-session:1.9.3"
    )

    implementation(
        "androidx.media3:media3-ui:1.9.3"
    )


    // -----------------------------------------
    // Networking - Retrofit
    // -----------------------------------------

    implementation(
        "com.squareup.retrofit2:retrofit:3.0.0"
    )

    implementation(
        "com.squareup.retrofit2:converter-gson:3.0.0"
    )

    implementation(
        "com.squareup.okhttp3:logging-interceptor:5.1.0"
    )


    // -----------------------------------------
    // Image Loading - Coil 3
    // -----------------------------------------

    // Image loading
    implementation("io.coil-kt.coil3:coil-compose:3.3.0")
    implementation("io.coil-kt.coil3:coil-network-okhttp:3.3.0")
}