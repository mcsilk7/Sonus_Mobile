// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidLibrary) apply false
    alias(libs.plugins.androidMultiplatformLibrary) apply false
    alias(libs.plugins.kotlinAndroid) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.googleKsp) apply false
    alias(libs.plugins.kotlinSerialization) apply false
}

tasks.register("run") {
    group = "application"
    description = "Runs the desktop application"
    dependsOn(":desktop:run")
}

subprojects {
    configurations.all {
        resolutionStrategy {
            force("org.jetbrains.skiko:skiko:0.8.25")
            force("org.jetbrains.skiko:skiko-awt-runtime-linux-x64:0.8.25")
            force("org.jetbrains.skiko:skiko-awt-runtime-macosx-x64:0.8.25")
            force("org.jetbrains.skiko:skiko-awt-runtime-macosx-arm64:0.8.25")
            force("org.jetbrains.skiko:skiko-awt-runtime-windows-x64:0.8.25")
            
            // Also force compose versions if needed, but Skiko is usually the main issue with UnsatisfiedLinkError
            eachDependency {
                if (requested.group.startsWith("org.jetbrains.compose")) {
                    useVersion("1.7.3")
                }
            }
        }
    }
}

