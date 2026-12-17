import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.lelesmart"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.lelesmart"
        minSdk = 23
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        // Membaca konfigurasi API dari local.properties
        val localProps = Properties()
        val localPropsFile = rootProject.file("local.properties")

        if (localPropsFile.exists()) {
            localPropsFile.inputStream().use {
                localProps.load(it)
            }
        }

        val aiKey = localProps.getProperty("AI_API_KEY", "")
        val aiBaseUrl = localProps.getProperty(
            "AI_BASE_URL",
            "https://api.anthropic.com/v1/messages"
        )

        buildConfigField("String", "AI_API_KEY", "\"$aiKey\"")
        buildConfigField("String", "AI_BASE_URL", "\"$aiBaseUrl\"")
    }

    buildFeatures {
        viewBinding = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.activity:activity-ktx:1.10.1")
    implementation("androidx.fragment:fragment-ktx:1.8.5")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
}
