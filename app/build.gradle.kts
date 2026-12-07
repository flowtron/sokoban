import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.dagger.hilt)
    alias(libs.plugins.devtools.ksp)
    alias(libs.plugins.androidx.room)
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_11)
    }
}

android {
    namespace = "de.flowtron.sokoban"
    compileSdk = 37

    // TODO: proper versioning .. for now we do it manually
    // manual versioning
    val versionBase = "1.0.0" // base version we are working on
    val buildCounter = 14 // build counter

    defaultConfig {
        applicationId = "de.flowtron.sokoban"
        minSdk = 34
        //noinspection OldTargetApi
        targetSdk = 36

        val versionGateway = "beta"
        versionCode = buildCounter
        versionName = "${versionBase}-${versionGateway}-${versionCode}" // e.g. "12.34.56-fun-987"

        buildConfigField("String", "VERSION_NAME", "\"$versionName\"")

        buildConfigField("int",  "BUILD_COUNT", buildCounter.toString())
        buildConfigField("int", "VERSION_CODE", versionCode.toString())

        buildConfigField("String",   "BUILD_TIME", "\"${System.currentTimeMillis()}\"")
        buildConfigField("String",   "BUILD_DATE", "\"${getDateStamp()}\"")
        buildConfigField("String",   "BUILD_TYPE", "\"DEVELOPMENT\"")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    room {
        schemaDirectory("$projectDir/schemas")
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            val versionName = "${versionBase}-${buildCounter}" // e.g "1.0.0-8"
            buildConfigField("String", "VERSION_NAME", "\"$versionName\"")
            buildConfigField("String", "BUILD_TYPE", "\"RELEASE\"")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)

    implementation(libs.hilt.android)
    implementation(libs.androidx.hilt)
    implementation(libs.androidx.compose.ui.unit)
    ksp(libs.hilt.compiler)

    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.room.ktx)

    implementation(libs.navigation.compose)
    implementation(libs.material.compose)
    implementation(libs.androidx.runtime.livedata)
    implementation(libs.androidx.lifecycle.livedata.ktx)

    implementation(libs.mpMarkdown)
    implementation(libs.mpMarkdownM3)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    //androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}


fun getDateStamp() : String {
    val now = LocalDateTime.now()
    val fmt = DateTimeFormatter.ofPattern("yyyyMMdd:HHmm")
    return now.format(fmt)
}