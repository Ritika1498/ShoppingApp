import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.sqldelight)
}

kotlin {
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
        iosTarget.compilations.getByName("main").cinterops.create("CommonCrypto") {
            defFile(project.file("src/nativeInterop/cinterop/CommonCrypto.def"))
        }
    }
    android {
       namespace = "com.codeturtle.shoppingapp.shared"
       compileSdk = libs.versions.android.compileSdk.get().toInt()
       minSdk = libs.versions.android.minSdk.get().toInt()
       compilerOptions {
           jvmTarget = JvmTarget.JVM_11
       }
       androidResources {
           enable = true
       }
       withHostTest {
           isIncludeAndroidResources = true
       }
       withDeviceTestBuilder {
           sourceSetTreeName = "test"
       }.configure {
           instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
       }
    }
    sourceSets {
        androidMain.dependencies {
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.compose.uiTooling)
            implementation(libs.androidx.datastore.preferences)

            implementation(libs.ktor.client.okhttp)

            implementation(libs.sqldelight.android.driver)

            implementation(libs.koin.android)

            implementation("androidx.work:work-runtime-ktx:2.10.1")
            implementation(libs.ktor.client.okhttp)
            implementation(libs.ktor.client.auth)
            implementation(libs.kotlinx.coroutines.android)


        }
        commonMain.dependencies {
            implementation(libs.androidx.datastore.preferences.core)
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)

            implementation(libs.bundles.ktor)
            implementation(libs.bundles.coroutines)

            implementation(libs.androidx.navigation.compose)

            implementation(libs.sqldelight.runtime)
            implementation(libs.sqldelight.coroutines.extensions)

            implementation(project.dependencies.platform(libs.koin.bom))

            // Core dependency injection
            implementation(libs.koin.core)

            // Compose Multiplatform
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
        }

        iosMain.dependencies {
            implementation(libs.sqldelight.native.driver)

            implementation(libs.koin.test)
        }

        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

sqldelight {
    databases {
        create("ShoppingDatabase") {
            packageName.set("com.codeturtle.shoppingapp.db")
        }
    }
}

dependencies {
    androidRuntimeClasspath(libs.compose.uiTooling)
}