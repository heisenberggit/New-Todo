# NewTodo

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
