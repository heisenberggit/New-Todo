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

    // 只有热重载（hot.bat 传 -PhotReload）才把 toolchain 钉到 21：
    // Compose Hot Reload 的 javaLauncher 取自 toolchain，未指定时默认要求 JBR 25。
    // 普通构建不加 toolchain，用系统 JDK 25 编译（jvmTarget 仍为 21）。
    if (providers.gradleProperty("hotReload").isPresent) {
        jvmToolchain(21)
    }

    jvm("desktop") {
        compilerOptions {
            // Compose Hot Reload 依赖 JBR 21（JBR 目前只支持 Java 21），编译目标钉在 21
            jvmTarget.set(JvmTarget.JVM_21)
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
            // 版本号：默认取本文件的值；Release 工作流通过环境变量覆盖（见 README）
            packageVersion = System.getenv("NEWTODO_VERSION_NAME") ?: "1.1.0"
            windows {
                iconFile.set(project.file("src/desktopMain/resources/icon.ico"))
            }
            // JDK 25 下 Skiko 需要显式允许 native access，否则 jpackage 启动会崩
            jvmArgs.add("--enable-native-access=ALL-UNNAMED")
            // 标题栏着色要反射拿窗口句柄（sun.awt.windows.WWindowPeer#getHWND）
            jvmArgs.add("--add-opens=java.desktop/sun.awt.windows=ALL-UNNAMED")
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

// 无窗口手势探针：用 ImageComposeScene 灌鼠标事件，验证长按拖拽是否触发
tasks.register<JavaExec>("dragProbe") {
    group = "verification"
    description = "Headless pointer probe for the row long-press drag gesture"
    mainClass.set("DragProbeKt")
    val comp = kotlin.targets.getByName("desktop").compilations.getByName("main")
    dependsOn(comp.compileTaskProvider)
    classpath = files(comp.output.allOutputs, comp.runtimeDependencyFiles)
}