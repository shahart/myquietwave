
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.google.gms.google.services)
    // id("dev.detekt")
    id("com.google.firebase.crashlytics")

}

//fun Project.android(configure: Action<BaseAppModuleExtension>): Unit' is deprecated. Replaced by com.android.build.api.dsl.ApplicationExtension
android {
    namespace = "com.shahartal.myquietchannel"
    compileSdk = 37

    buildFeatures {
        buildConfig = true
        viewBinding = true
    }

    defaultConfig {
        applicationId = "com.shahartal.myquietchannel"
        minSdk = 26
        targetSdk = 37

        versionCode = 86
        versionName = "2.15"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        ndk {
            debugSymbolLevel = "FULL"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("debug")
            ndk {
                debugSymbolLevel = "FULL"
            }
//            firebaseCrashlytics {
//                nativeSymbolUploadEnabled = true
//            }
        }
        debug {
            ndk {
                debugSymbolLevel = "FULL"
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    buildFeatures {
        compose = true
    }

    sourceSets["test"].resources.srcDir("sampledata")
}

kotlin {
    jvmToolchain(21)
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.app.update.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.play.services.measurement.api)
    implementation(libs.play.services.location)
    testImplementation(libs.junit)
    testImplementation(libs.mockwebserver)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

    implementation(libs.retrofit)
    implementation(libs.converter.gson)
    implementation(libs.converter.scalars)

//    androidTestImplementation("com.android.support.test:rules:1.0.2")
    androidTestImplementation(libs.androidx.rules)

//    implementation("com.google.android.gms:play-services-location:21.3.0")

//    implementation("com.google.firebase:firebase-analytics:34.0.0")

    implementation(libs.firebase.analytics)

    // Import the BoM for the Firebase platform
    implementation(platform(libs.firebase.bom))

//    implementation(libs.androidx.leanback)
    // implementation("com.google.android.play:review:2.0.2")
    // implementation("com.google.android.play:review-ktx:2.0.2")

    // Add the dependencies for the Crashlytics and Analytics libraries
    // When using the BoM, you don't specify versions in Firebase library dependencies
    implementation(libs.firebase.crashlytics)

    implementation(libs.kotlinx.datetime)

    constraints{
        implementation("androidx.fragment:fragment:1.8.9"){
            because("Gms library depends on outdated androidx fragment")
        }
    }

    androidTestImplementation(platform(libs.androidx.compose.bom))
}
