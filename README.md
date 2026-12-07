# NewTodo

[![CI](https://github.com/heisenberggit/New-Todo/actions/workflows/ci.yml/badge.svg)](https://github.com/heisenberggit/New-Todo/actions/workflows/ci.yml)
[![Release](https://github.com/heisenberggit/New-Todo/actions/workflows/release.yml/badge.svg)](https://github.com/heisenberggit/New-Todo/actions/workflows/release.yml)

一个用 Kotlin + Compose Multiplatform 编写的待办应用，桌面端（Windows 便携版）与安卓端共用同一套 UI 与数据层。

## 功能

- **清单管理**：新建、重命名、置顶、归档、复制、隐藏；每个清单可单独设定主题色、背景壁纸、图标与 Emoji
- **任务**：新建、编辑、完成、标记重点、设置到期日、添加备注、附图片
- **视图**：未完成 / 已完成分区展示，已完成项折叠为「胶囊」；支持按清单搜索任务
- **排序**：拖拽调整顺序，同分区内重排
- **导入导出**：CSV 批量导入（自动建清单）、按清单导出 CSV
- **同步**：WebDAV 单文件同步，冲突按修改时间取新（LWW）
- **桌面特性**：窗口尺寸记忆、系统风格的控件与弹层

## 技术栈

| 组件 | 版本 |
|---|---|
| Kotlin | 2.4.10 |
| Compose Multiplatform | 1.12.2 |
| Android Gradle Plugin | 9.4.1 |
| Room (KMP) | 3.0.3 |
| Ktor Client | 3.6.0 |
| kotlinx-coroutines | 1.11.0 |
| kotlinx-serialization | 1.11.0 |
| JDK | 25 |
| Android minSdk / targetSdk | 26 / 36 |

## 构建

### 环境准备

- **JDK 25**（编译与运行都依赖该版本）
- **Android SDK**（仅构建安卓端时需要；`compileSdk = 37`）
- 首次构建会自动下载 Gradle 与依赖

### 桌面端

```bash
# 直接运行
./gradlew :desktop:run

# 生成便携版（输出到 desktop/build/compose/binaries/main/app/）
./gradlew :desktop:createDistributable
```

### 安卓端

```bash
./gradlew :android:assembleDebug
# 产物：android/build/outputs/apk/debug/
```

## 自动化构建与发布

仓库内置两个 GitHub Actions 工作流，克隆后无需配置本地环境即可完成构建与发版。

| 工作流 | 触发条件 | 作用 |
|---|---|---|
| `CI` | 推送到 `main`、发起 PR、手动触发 | 验证桌面端与安卓端能否编译通过，不上传产物 |
| `Release` | 推送 `v*` 标签、手动触发 | 构建安装包并发布到 Releases |

### 发一个版本

```bash
git tag v1.0.0
git push origin v1.0.0
```

工作流会解析版本号（`v1.0.0` → `1.0.0`，`versionCode` = 10000），构建完成后在 Releases 页面生成：

- `NewTodo-1.0.0-windows-x64.zip` —— 解压即用，内置裁剪后的运行时，不需要单独装 JDK
- `NewTodo-1.0.0-android.apk` —— 可直接安装

如果不方便打标签，也可以在 Actions 页面手动运行 `Release` 工作流并填版本号。

### 本地覆盖版本号

两个构建脚本都支持通过环境变量指定版本，未设置时取脚本里的默认值（当前 `1.1.0` / `10100`）：

```bash
NEWTODO_VERSION_NAME=1.2.3 NEWTODO_VERSION_CODE=10203 ./gradlew :android:assembleRelease
```

### 安卓正式签名

默认使用 debug 签名，产出的 APK 可直接安装，但不适合上架应用商店。要改用正式签名，在仓库 **Settings → Secrets and variables → Actions** 中添加：

| Secret | 内容 |
|---|---|
| `ANDROID_KEYSTORE_BASE64` | keystore 文件的 Base64 编码 |
| `ANDROID_KEYSTORE_PASSWORD` | keystore 密码 |
| `ANDROID_KEY_ALIAS` | 密钥别名 |
| `ANDROID_KEY_PASSWORD` | 密钥密码 |

生成 Base64：

```bash
# Linux / macOS
base64 -w 0 release.jks > keystore.txt
```

```powershell
# Windows
[Convert]::ToBase64String([IO.File]::ReadAllBytes("release.jks")) | Set-Content keystore.txt
```

未配置以上 Secret 时工作流不会失败，会自动回落到 debug 签名。

> CI 环境下构建脚本会自动把腾讯云镜像换成官方源，本地构建仍使用原配置，不受影响。

## 项目结构

```
shared/                 三端共用代码
  commonMain/           业务逻辑、房间数据库、Compose UI
    composeResources/   内置资源（应用图标、壁纸与面板缩略图）
  jvmMain/              桌面端实现（文件选择、图片解码、系统字体）
  androidMain/          安卓端实现（SAF 文件选择、激活回调）
desktop/                桌面端入口与打包配置
android/                安卓端 Manifest 与启动图标
gradle/libs.versions.toml  依赖版本集中管理
wallpapers-src/         壁纸来源记录与效果总览
```

## 数据存放

应用运行数据**不在仓库内**，位于用户本机：

| 平台 | 路径 | 内容 |
|---|---|---|
| 桌面 | `~/.newtodo/newtodo.db` | SQLite 数据库（清单、任务） |
| 桌面 | `~/.newtodo/settings.json` | 应用设置，含 WebDAV 地址与凭据（**明文存储，仅保存在本机**） |
| 桌面 | `~/.newtodo/window.prefs` | 窗口尺寸 |
| 安卓 | 应用私有目录 | 同上 |

仓库不包含任何用户数据、示例清单、任务或同步凭据。应用首次启动会自动创建空数据库。

> 如果你要提交 issue 或截图，请注意 `settings.json` 里有明文密码，提交前务必确认没有带出去。

## 资源与许可

- **壁纸**：30 张，均来自 Unsplash（经 Picsum 分发），遵循 [Unsplash License](https://unsplash.com/license)，可免费商用与分发、无需署名。逐张来源见 [`wallpapers-src/CREDITS.md`](wallpapers-src/CREDITS.md)。
  效果总览：`wallpapers-src/overview.jpg`
- **应用图标**：项目自绘的圆角勾选图形，源文件 `todo-v7-transparent.png`，无第三方权利主张。
- **字体**：调用系统字体，未打包任何字体文件。

## 免责声明

本项目为非官方的个人独立项目，**与 Microsoft Corporation 及其任何产品无关联、未获其授权或认可**。

界面设计参考了现代待办类应用的通用交互范式，代码与自绘资源版权归本项目作者所有。

## 许可证

[MIT](LICENSE)
