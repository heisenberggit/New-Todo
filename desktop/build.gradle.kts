import org.gradle.api.tasks.JavaExec
import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.jetbrains.compose)
    alias(libs.plugins.kotlin.compose.compiler)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    applyDefaultHierarchyTemplate()

    jvm("desktop") {
        compilerOptions {
            jvmTarget.set(JvmTarget.fromTarget(libs.versions.jdk.get()))
        }
    }

    sourceSets {
        val desktopMain by getting
        desktopMain.dependencies {
            implementation(compose.desktop.currentOs)
            implementation(compose.components.resources)
            implementation(libs.kotlinx.coroutines.swing)
            implementation(projects.shared)
        }
    }
}

compose.desktop {
    application {
        mainClass = "MainKt"
        nativeDistributions {
            targetFormats(TargetFormat.Msi)
            packageName = "NewTodo"
            // 版本号可由 CI 注入（要求 x.y.z 格式），本地构建时使用默认值
            packageVersion = System.getenv("NEWTODO_VERSION_NAME") ?: "1.0.0"
            windows {
                iconFile.set(project.file("src/desktopMain/resources/icon.ico"))
            }
            // JDK 25 下 Skiko 需要显式允许 native access，否则 jpackage 启动会崩
            jvmArgs.add("--enable-native-access=ALL-UNNAMED")
            // jpackage 裁剪 runtime 需要显式打包这些 JDK 模块，否则 exe 启动即闪退
            modules(
                "java.compiler",
                "java.management",
                "java.naming",
                "java.security.jgss",
                "jdk.accessibility",
                "java.sql",
                "jdk.httpserver",
                "jdk.localedata",
                "jdk.net",
                "jdk.security.auth",
                "jdk.unsupported",
                "jdk.zipfs",
            )
        }
    }
}

// 无头端到端同步测试（不弹窗，直接跑同步逻辑并核对远端）
tasks.register<JavaExec>("syncTest") {
    group = "verification"
    description = "Headless end-to-end sync test against the data capsule"
    mainClass.set("SyncTestKt")
    val comp = kotlin.targets.getByName("desktop").compilations.getByName("main")
    dependsOn(comp.compileTaskProvider)
    classpath = files(comp.output.allOutputs, comp.runtimeDependencyFiles)
}