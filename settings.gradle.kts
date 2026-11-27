// ============================================================================
// settings.gradle.kts —— Gradle 的项目入口
// ----------------------------------------------------------------------------
// 机房 Android Studio 2025.2.1（Otter）新建 Empty Views Activity 时生成的
// 也是 Kotlin DSL 构建脚本，所以本参考工程沿用同样的结构：
//   1. pluginManagement：声明 AGP 从哪里下载；
//   2. dependencyResolutionManagement：声明 AndroidX / Material 依赖仓库；
//   3. include(":app")：本工程只有一个 app 模块。
//
// 注意：这里的 AGP 版本固定 8.13.0，必须与根 build.gradle.kts 一致。
// 机房的 Studio 2025.2.1 最高只支持 AGP 8.13，不要升级到 9.x。
// ============================================================================

pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    // 依赖只允许从下面声明的仓库解析，避免子模块偷偷加仓库导致版本混乱
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "EE5415ExamReference"
include(":app")
