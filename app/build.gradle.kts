// ============================================================================
// app 模块构建脚本 —— EE5415 考试参考 App（Java + XML Views）
// ----------------------------------------------------------------------------
// 关键点（与机房 Android Studio 2025.2.1 对齐）：
//   * compileSdk = 36 / targetSdk = 36：AGP 8.13 支持到 API 36.1；
//   * minSdk = 24：机房要求，也是绝大多数真机的最低版本；
//   * Java 17：AGP 8.13 的推荐语言级别，机房 JDK 21 可以编译；
//   * buildConfig = true：AGP 8 默认关闭 BuildConfig，必须显式打开才能注入 API Key；
//   * 不使用 Kotlin / Compose / Room / Retrofit，减少依赖与版本冲突。
//
// 机房新建项目时选 Empty Views Activity（Java），生成的依赖里已经有
// appcompat / material / activity；本文件在此基础上补了 RecyclerView 和
// ViewModel/LiveData，都是考试常用的基础库。
// ============================================================================

import java.io.FileInputStream
import java.util.Properties

plugins {
    id("com.android.application")
}

// ----------------------------------------------------------------------------
// 读取根目录的可选 secrets.properties（真实文件不提交）。
// 不存在时使用空 Key / 默认地址，App 仍然可以正常启动，只是 AI 区域会提示未配置。
// ----------------------------------------------------------------------------
val secrets = Properties().apply {
    val file = rootProject.file("secrets.properties")
    if (file.exists()) {
        FileInputStream(file).use { load(it) }
    }
}

fun secret(name: String, fallback: String = ""): String {
    val value = secrets.getProperty(name) ?: System.getenv(name) ?: fallback
    return value.trim()
}

/** 把任意字符串转成可以安全放进 BuildConfig 的 Java 字符串字面量。 */
fun String.asBuildConfigLiteral(): String =
    "\"" + replace("\\", "\\\\").replace("\"", "\\\"") + "\""

android {
    namespace = "com.example.examreference"
    compileSdk = 36

    // 机房 SDK 可能已有 35.0.0（AGP 8.13 默认）或 36.0.0；
    // 这里显式用 36.0.0，和 compileSdk 36 对齐；缺失时 Gradle 会自动下载。
    buildToolsVersion = "36.0.0"

    defaultConfig {
        applicationId = "com.example.examreference"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        // ---------- AI 配置（来自 secrets.properties，可留空） ----------
        buildConfigField("String", "AI_API_KEY", secret("AI_API_KEY").asBuildConfigLiteral())
        buildConfigField(
            "String",
            "AI_BASE_URL",
            secret("AI_BASE_URL", "https://api.deepseek.com/chat/completions").asBuildConfigLiteral()
        )
        buildConfigField(
            "String",
            "AI_MODEL",
            secret("AI_MODEL", "deepseek-chat").asBuildConfigLiteral()
        )
    }

    buildFeatures {
        // AGP 8+ 默认不生成 BuildConfig，需要显式开启
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildTypes {
        release {
            // 参考工程不需要混淆；避免 R8 把反射/JSON 用到的东西删掉
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    lint {
        // 参考工程优先保证能构建；lint 警告不阻断打包
        checkReleaseBuilds = false
        abortOnError = false
    }
}

dependencies {
    // ---------- 基础 UI / 兼容库 ----------
    implementation("androidx.appcompat:appcompat:1.7.1")
    implementation("com.google.android.material:material:1.13.0")
    implementation("androidx.recyclerview:recyclerview:1.4.0")

    // Activity Result API（SecondActivity 返回结果、请求通知权限）
    implementation("androidx.activity:activity:1.10.1")

    // ViewModel + LiveData（报告页 AI 状态、历史列表）
    implementation("androidx.lifecycle:lifecycle-viewmodel:2.9.4")
    implementation("androidx.lifecycle:lifecycle-livedata:2.9.4")

    // ---------- 纯 JVM 单元测试（只测 BMI 计算，不需要模拟器） ----------
    testImplementation("junit:junit:4.13.2")
}
