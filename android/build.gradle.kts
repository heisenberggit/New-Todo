import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Base64

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.jetbrains.compose)
    alias(libs.plugins.kotlin.compose.compiler)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}

kotlin {
    applyDefaultHierarchyTemplate()
    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }
    sourceSets {
        androidMain.dependencies {
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(compose.runtime)
            implementation(libs.androidx.core.ktx)
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.appcompat)
            implementation(libs.androidx.lifecycle.runtime.compose)
            implementation(libs.androidx.splashscreen)
            implementation(libs.ktor.client.okhttp)
            implementation(projects.shared)
        }
    }
}

android {
    namespace = "org.newtodo"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    buildFeatures {
        compose = true
    }

    signingConfigs {
        // 正式发行用。由 CI 通过 secrets 注入 keystore；本地无此环境变量时自动回落到 debug 签名
        create("release") {
            val b64 = System.getenv("NEWTODO_KEYSTORE_BASE64")
            if (!b64.isNullOrBlank()) {
                val ksFile = project.layout.buildDirectory.file("signing/release.jks").get().asFile
                ksFile.parentFile.mkdirs()
                ksFile.writeBytes(Base64.getDecoder().decode(b64))
                storeFile = ksFile
                storePassword = System.getenv("NEWTODO_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("NEWTODO_KEY_ALIAS")
                keyPassword = System.getenv("NEWTODO_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        getByName("release") {
            val hasKey = !System.getenv("NEWTODO_KEYSTORE_BASE64").isNullOrBlank()
            signingConfig = if (hasKey) signingConfigs.getByName("release") else signingConfigs.getByName("debug")
        }
    }

    defaultConfig {
        applicationId = "org.newtodo"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        // 版本号可由 CI 注入，本地构建时使用默认值
        versionCode = (System.getenv("NEWTODO_VERSION_CODE") ?: "1").toInt()
        versionName = System.getenv("NEWTODO_VERSION_NAME") ?: "1.0.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    dependencies {
        coreLibraryDesugaring(libs.desugar.jdk.libs)
    }
}