plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidLibrary)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.googleKsp)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11)
        }
    }
    jvm("desktop")
    
    sourceSets {
        val commonMain by getting {
            dependencies {
                api(libs.androidx.room.runtime)
                implementation(libs.androidx.room.paging)
                implementation(libs.androidx.sqlite.bundled)
                implementation(libs.androidx.paging.common)
                implementation(libs.androidx.lifecycle.viewmodel)
                implementation(libs.kotlinxSerializationJson)
                implementation(libs.ktor.client.core)
                implementation(libs.ktor.client.content.negotiation)
                implementation(libs.ktor.serialization.kotlinx.json)
                implementation(libs.ktor.client.logging)
                implementation(libs.ktor.client.auth)
                api(libs.koinCore)
                api(libs.koinCompose)
                api(libs.koinComposeViewModel)
                
                implementation(compose.runtime)
                implementation(compose.foundation)
                implementation(compose.material)
                implementation(compose.materialIconsExtended)
                implementation(compose.ui)
                implementation(compose.components.resources)
                implementation(compose.components.uiToolingPreview)
                
                api(libs.voyager.navigator)
                api(libs.voyager.koin)
                api(libs.voyager.transitions)

                implementation(libs.coilCompose)
                implementation(libs.coilNetworkKtor)
            }
        }
        val androidMain by getting {
            dependencies {
                implementation(libs.ktor.client.okhttp)
                api(libs.koinAndroid)
                implementation("androidx.media3:media3-exoplayer:1.5.1")
                implementation("androidx.media3:media3-session:1.5.1")
                implementation(libs.wireguard.tunnel)
            }
        }
        val desktopMain by getting {
            dependencies {
                implementation(libs.ktor.client.java)
                implementation(libs.jlayer)
            }
        }
    }
}

android {
    namespace = "com.example.sonus.shared"
    compileSdk = 37
    defaultConfig {
        minSdk = 24
    }
}

dependencies {
    add("kspAndroid", libs.androidx.room.compiler)
    add("kspDesktop", libs.androidx.room.compiler)
}
