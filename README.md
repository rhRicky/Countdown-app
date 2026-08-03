# 倒数日 Countdown App

一款现代化的 Android 倒数日记录应用。

## 功能特点

- [x] 首页宫格展示所有倒数日（手机一行2个，平板一行5个）
- [x] 管理页新建/编辑/删除倒数日
- [x] JSON 导出/导入备份
- [x] 桌面小组件（自动深浅色切换）
- [x] Material Design 3 现代化界面
- [x] 自动跟随系统深浅色主题
- [x] 不与系统日历连通，完全独立

## 屏幕适配

- 手机（<600dp 宽度）：一行2个卡片
- 平板（≥600dp 宽度）：一行5个卡片
- 桌面小组件：自适应系统深色/浅色模式

## 快速构建 APK（3 种方式）

### 方式一：GitHub Actions（最简单，免费）

1. Fork 这个项目到 GitHub
2. 进入 Actions 标签页
3. 点击 "Build APK" → Run workflow
4. 等待约 5-10 分钟
5. 在 Artifacts 中下载 APK

### 方式二：Docker（推荐本地）

```bash
# 构建 Docker 镜像
docker build -t countdown-builder .

# 运行构建
docker run -v $(pwd)/app/build:/app/app/build countdown-builder

# APK 输出在 app/build/outputs/apk/debug/
```

### 方式三：本地 Gradle 构建（需要 x86_64 机器）

```bash
# 1. 克隆项目
cd /path/to/countdown

# 2. 设置 Android SDK 路径
# 编辑 local.properties，指定 SDK 目录：
# sdk.dir=/你的/Android/sdk

# 3. 构建 Debug APK
./gradlew assembleDebug

# 4. 输出路径
# app/build/outputs/apk/debug/app-debug.apk
```

### 版本信息

- **minSdk**: 24 (Android 7.0+)
- **targetSdk & compileSdk**: 34
- **Kotlin**: 1.9.22
- **AGP (Android Gradle Plugin)**: 8.5.0
- **Gradle**: 8.7

## 项目结构

```
countdown/
├── app/
│   ├── build.gradle.kts          # 应用构建配置
│   └── src/main/
│       ├── AndroidManifest.xml   # 应用清单
│       ├── java/com/example/countdown/
│       │   ├── CountdownApp.kt            # Application
│       │   ├── MainActivity.kt             # 入口Activity
│       │   ├── data/
│       │   │   ├── CountdownItem.kt        # 数据实体
│       │   │   └── CountdownStorage.kt     # JSON持久化
│       │   ├── ui/
│       │   │   ├── CountdownNavGraph.kt    # 导航
│       │   │   ├── CountdownViewModel.kt   # 状态管理
│       │   │   ├── home/           # 首页展示
│       │   │   ├── manage/       # 管理页（增删改）
│       │   │   └── theme/        # 深浅色主题
│       │   └── widget/
│       │       └── CountdownWidgetProvider.kt # 桌面小组件
│       └── res/
│           ├── layout/widget_countdown.xml    # 小组件布局
│           ├── values/strings.xml
│           ├── values/themes.xml
│           └── xml/countdown_widget_info.xml    # 小组件配置
├── .github/workflows/build.yml  # GitHub Actions 配置
├── Dockerfile                    # Docker 构建
├── build.gradle.kts              # 项目构建配置
├── settings.gradle.kts           # 模块设置
└── gradle.properties             # Gradle配置
```
