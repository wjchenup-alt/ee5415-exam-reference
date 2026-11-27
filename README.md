# EE5415 上机考试参考 App（Java + XML）

一份**考前可运行、考试时可在浏览器查看**的 Android 参考工程。用课程作业里的 BMI 场景，把 Java + XML 的基础知识点集中到 5 个页面里：表单校验、SharedPreferences、SQLite、RecyclerView、Canvas 折线图、ViewModel/LiveData、Intent/ActivityResult、运行时权限、中英文切换、深色模式。

> 适用环境：**Android Studio 2025.2.1（Otter）+ Empty Views Activity（Java）+ minSdk 24 + Pixel 2 / API 33 模拟器**。
> 详细代码速查见 [docs/SNIPPETS.md](docs/SNIPPETS.md)，考试可用的在线资料见 [docs/EXAM_REFERENCE.md](docs/EXAM_REFERENCE.md)。

![主页](docs/screenshots/01_main.png)

---

## 0. 先看这个：为什么不能直接用旧作业的工程？

你之前的 BMI 作业是 **AGP 9.4.1 + Gradle 9.6.0 + compileSdk 37**（本机 Android Studio 2026.2 生成的）。机房考试电脑是 **Android Studio 2025.2.1**，它最高只支持 **AGP 8.13**，因此旧工程在机房会提示版本不兼容，**打不开/构建不了**。

本工程专门按机房环境配置：

| 项目 | 本工程（机房可用） | 旧作业（机房不可用） |
|---|---|---|
| Android Studio | 2025.2.1 (Otter) | 2026.2 |
| AGP | **8.13.0** | 9.4.1 |
| Gradle | **8.13** | 9.6.0 |
| compileSdk / targetSdk | **36** | 37 |
| minSdk | **24** | 24 |
| 语言 | Java 17 | Java 17 |
| UI | XML Views + Material Components | XML Views + Material Components |

考试时如果新建项目，选 **Empty Views Activity**（不是 Empty Activity / Compose），语言选 **Java**，Minimum SDK 选 **API 24**；然后把本工程的思路/代码对照进去。

---

## 1. 版本与依赖

| 项目 | 版本 | 说明 |
|---|---|---|
| Android Studio | 2025.2.1 (Otter) | 机房版本；AGP 上限 8.13 |
| AGP | 8.13.0 | 与 Studio 2025.2.1 匹配 |
| Gradle wrapper | 8.13 | AGP 8.13 要求；不要用 9.x |
| compileSdk / targetSdk | 36 | Studio Otter 模板默认；AGP 8.13 支持到 36.1 |
| minSdk | 24 | 机房要求；注意不能用 java.time（API 26+） |
| Build Tools | 36.0.0 | 缺失时 Gradle 会自动下载 |
| Java 语言级别 | 17 | 机房 JDK 21 可以编译 |
| appcompat | 1.7.1 | AppCompatActivity + per-app locales |
| material | 1.13.0 | Material Components XML 控件 |
| recyclerview | 1.4.0 | 历史列表 |
| activity | 1.10.1 | ActivityResult API |
| lifecycle-viewmodel / livedata | 2.9.4 | ViewModel + LiveData |
| junit | 4.13.2 | 纯 JVM 单测 |

**没有** Kotlin、Compose、Room、Retrofit、Hilt、DataBinding/ViewBinding —— 依赖越少，机房 Sync 越不容易出问题。

---

## 2. 快速开始

### 方式 A：直接打开本工程（推荐）

1. Android Studio → **Open** → 选择本文件夹 `EE5415ExamReference`。
2. 等待 Gradle Sync。如果提示 **“Android Gradle Plugin upgrade”**，点 **Don't upgrade / 拒绝**，保持 AGP 8.13。
3. 如果提示缺少 **Android 16 (API 36)** 或 **Build-Tools 36.0.0**：
   - `Tools → SDK Manager → Android 16 (API 36)` 勾选安装；
   - 或直接让 Gradle 自动下载（机房有网络）。
4. 右上角设备选择 **Pixel 2 API 33**（没有就 Device Manager 新建），点 **Run ▶**。
5. 首次运行可能需要 1–2 分钟（Gradle 下载依赖 + 模拟器启动）。

命令行构建：

```bat
REM Windows（机房）
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest

REM macOS / Linux
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

APK 输出：`app/build/outputs/apk/debug/app-debug.apk`。

### 方式 B：机房现场新建项目 + 对照本工程

1. `New Project → Empty Views Activity`（**不要选 Empty Activity/Compose**）。
2. Name 随意；Language 选 **Java**；Minimum SDK 选 **API 24**；Build configuration language 选 **Kotlin DSL**。
3. 把本工程的 `app/build.gradle.kts` 里的依赖补到新工程（appcompat/material/recyclerview/activity/lifecycle）。
4. 按需复制：
   - 页面布局 → `app/src/main/res/layout/`；
   - Activity → `app/src/main/java/com/example/examreference/ui/`；
   - 数据/领域类 → `data/`、`domain/`；
   - 中英文文案 → `res/values/strings.xml`、`res/values-zh-rCN/strings.xml`；
   - 主题 → `res/values/themes.xml`、`colors.xml`；
   - Manifest 里的 Activity 注册和权限。
5. 注意：机房的 Empty Views Activity 模板可能默认用 **Material3 主题 + ConstraintLayout**；本工程用 **MaterialComponents + LinearLayout**。两种都能跑，**选一种主题即可**，不要把两套主题的父类混用。

---

## 3. 功能与知识点对照

| 页面 / 文件 | 功能 | 覆盖的基础知识点 |
|---|---|---|
| [MainActivity.java](app/src/main/java/com/example/examreference/ui/MainActivity.java) | 身高/体重/年龄/性别、实时预览、保存 | XML 表单、`TextInputLayout.setError`、`TextWatcher`、`RadioGroup`、SharedPreferences、SQLite、显式 Intent、旋转恢复 |
| [ReportActivity.java](app/src/main/java/com/example/examreference/ui/ReportActivity.java) | BMI 报告 + AI 建议 + 分享/复制 | Intent extras、ViewModel + LiveData、加载/成功/错误状态、ClipboardManager、ACTION_SEND |
| [ReportViewModel.java](app/src/main/java/com/example/examreference/ui/ReportViewModel.java) | AI 请求状态机 | ViewModel 跨旋转存活、后台线程、`postValue` |
| [AiClient.java](app/src/main/java/com/example/examreference/data/AiClient.java) | 调 OpenAI 兼容接口 | HttpURLConnection、JSONObject/JSONArray、超时、错误分类 |
| [HistoryActivity.java](app/src/main/java/com/example/examreference/ui/HistoryActivity.java) | 历史列表 + 折线图 + 删除/清空 | RecyclerView、SQLite、AlertDialog、自定义 View |
| [HistoryAdapter.java](app/src/main/java/com/example/examreference/ui/HistoryAdapter.java) | 列表适配器 | `onCreateViewHolder` / `onBindViewHolder` / `getItemCount` |
| [TrendChartView.java](app/src/main/java/com/example/examreference/ui/view/TrendChartView.java) | Canvas 折线图 | 自定义 View、`onDraw`、坐标换算、Paint/Path |
| [BasicsActivity.java](app/src/main/java/com/example/examreference/ui/BasicsActivity.java) | 控件/对话框/Intent/权限演示 | CheckBox/Switch/Spinner/SeekBar/RatingBar、AlertDialog、DatePicker、Toast/Snackbar、ACTION_VIEW/SEND、运行时权限、通知 |
| [SecondActivity.java](app/src/main/java/com/example/examreference/ui/SecondActivity.java) | 返回结果 | `setResult` + `finish` + ActivityResult |
| [SettingsActivity.java](app/src/main/java/com/example/examreference/ui/SettingsActivity.java) | 语言/深色/清空/关于 | `AppCompatDelegate.setApplicationLocales`、`setDefaultNightMode`、AlertDialog |
| [BaseActivity.java](app/src/main/java/com/example/examreference/ui/BaseActivity.java) | 公共菜单 | 继承、OptionsMenu、ActionBar 返回箭头 |
| [PrefsHelper.java](app/src/main/java/com/example/examreference/data/PrefsHelper.java) | 记住上次输入 | SharedPreferences `apply()`、读取校验 |
| [HistoryDbHelper.java](app/src/main/java/com/example/examreference/data/HistoryDbHelper.java) | 建库建表 | SQLiteOpenHelper、UNIQUE、onUpgrade |
| [HistoryRepository.java](app/src/main/java/com/example/examreference/data/HistoryRepository.java) | 增删查 | 单线程 Executor、主线程 Handler、ContentValues、Cursor |
| [BmiCalculator.java](app/src/main/java/com/example/examreference/domain/BmiCalculator.java) | BMI 公式/分类 | 纯 Java 业务逻辑、单元测试 |
| [BmiCalculatorTest.java](app/src/test/java/com/example/examreference/domain/BmiCalculatorTest.java) | 单测 | JUnit4、边界值 |
| `res/values` / `values-zh-rCN` | 中英文 | string resources、values-night |
| `res/layout/*.xml` | 页面布局 | ScrollView/LinearLayout/MaterialCardView/TextInputLayout |
| `AndroidManifest.xml` | 组件注册 | Activity、exported、INTERNET、POST_NOTIFICATIONS、per-app locale service |

---

## 4. 文件地图（按考试题型找代码）

```
app/src/main/java/com/example/examreference/
├── ExamApp.java                  Application：启动时恢复深色模式
├── domain/                       纯 Java 业务：BMI 公式、分类、数据模型
├── data/                         SharedPreferences / SQLite / HTTP
└── ui/
    ├── BaseActivity.java         公共菜单（语言/设置/关于）
    ├── MainActivity.java         表单 + 校验 + 回填 + 保存
    ├── ReportActivity.java       报告 + AI 三种状态 + 分享/复制
    ├── HistoryActivity.java      列表 + 折线图 + 删除/清空
    ├── BasicsActivity.java       控件/对话框/Intent/权限演示
    ├── SecondActivity.java       返回结果
    ├── SettingsActivity.java     语言/深色/清空/关于
    ├── HistoryAdapter.java       RecyclerView.Adapter
    ├── BmiUiMapper.java          分类 → 文案/颜色
    └── view/TrendChartView.java  自定义 Canvas 折线图
```

**快速定位**：
- 找“输入框怎么校验” → `MainActivity.submit()` + `activity_main.xml`；
- 找“Intent 怎么传参数” → `ReportActivity.newIntent()` / `readInput()`；
- 找“两个页面怎么返回结果” → `BasicsActivity.openSecondActivity()` + `SecondActivity`；
- 找“SharedPreferences 怎么写” → `PrefsHelper`；
- 找“SQLite 怎么建表/增删查” → `HistoryDbHelper` + `HistoryRepository`；
- 找“RecyclerView 怎么写” → `HistoryActivity` + `HistoryAdapter` + `item_history_record.xml`；
- 找“网络请求/JSON 怎么解析” → `AiClient`；
- 找“ViewModel/LiveData 怎么用” → `ReportViewModel` + `ReportActivity`；
- 找“折线图怎么画” → `TrendChartView`；
- 找“中英文怎么切” → `BaseActivity.setAppLanguage()` + `values-zh-rCN`；
- 找“深色模式怎么切” → `SettingsActivity` + `ExamApp` + `values-night`；
- 找“权限怎么申请” → `BasicsActivity.requestNotificationPermission()`。

---

## 5. 考试改题速查（最重要）

> 考试题变了不要慌：先判断它属于“换公式 / 加字段 / 换 API / 换列表 / 加页面 / 换语言”哪一类，只改对应文件。

### 5.1 把 BMI 换成 BMR、汇率、成绩、税费……

1. 改 [BmiCalculator.java](app/src/main/java/com/example/examreference/domain/BmiCalculator.java) 的 `calculate()` 公式；
2. 改 `category()` 的阈值/分类；如果分类名称变了，改 `BmiCategory` 和 `strings.xml` 的 `category_*`；
3. 改 `strings.xml` 的 `label_height` / `label_weight` / `main_title` 等文案；
4. 布局、校验、保存、报告、历史、图表都不用动（它们只依赖 `BmiCalculator` 的结果）。

### 5.2 加一个输入字段（例如“腰围”）

1. `activity_main.xml`：复制一个 `TextInputLayout` + `TextInputEditText`，改 id/hint/inputType；
2. `MainActivity`：加字段、`findViewById`、读取、校验（范围写在 `BmiCalculator` 或 Activity）；
3. `BmiInput`：加字段 + 构造参数；
4. 如果要存历史：`HistoryDbHelper` 建表 SQL 加列、`HistoryRepository.toValues/readRecord` 加列、`BmiRecord` 加字段；
5. 如果要传给报告页：`ReportActivity.newIntent()` / `readInput()` 加 extra。

### 5.3 换 API / 换模型

1. 改 `secrets.properties` 的 `AI_BASE_URL` / `AI_MODEL` / `AI_API_KEY`（或改 `app/build.gradle.kts` 的默认值）；
2. 如果请求/响应结构不同，改 [AiClient.java](app/src/main/java/com/example/examreference/data/AiClient.java) 的 `buildRequestBody()` / `parseAdvice()`；
3. UI 状态机（`ReportViewModel`）和报告页不用动；
4. 没有 Key 时 App 仍能启动，只是在 AI 卡片显示“未配置”。

### 5.4 改历史列表项

1. 改 `res/layout/item_history_record.xml`（加/删 TextView）；
2. `HistoryAdapter.ViewHolder` 加 `findViewById`；
3. `onBindViewHolder` 里 `setText`。

### 5.5 加一个新页面

1. 新建 `XxxActivity.java` + `activity_xxx.xml`；
2. Manifest 注册（内部页面 `android:exported="false"`）；
3. 用 `startActivity(new Intent(this, XxxActivity.class))` 打开；
4. 需要返回结果就用 `registerForActivityResult` + `setResult`（抄 `BasicsActivity` + `SecondActivity`）。

### 5.6 改中英文 / 加语言

1. `res/values/strings.xml` 是英文默认；
2. `res/values-zh-rCN/strings.xml` 是中文；
3. 新语言：新建 `values-ja/strings.xml` 等；
4. 代码里切换：`AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("zh-CN"))`（见 `BaseActivity` / `SettingsActivity`）。

### 5.7 改主题色 / 深色模式

- 颜色：`res/values/colors.xml`；深色覆盖：`res/values-night/colors.xml`；
- 主题父类：`res/values/themes.xml` 的 `Theme.ExamReference`；
- 代码切换：`AppCompatDelegate.setDefaultNightMode(...)`（见 `SettingsActivity`）。

### 5.8 只要本地功能、不要 AI

- 删掉 `activity_report.xml` 里的 AI 卡片；
- `ReportActivity` 里删掉 `ReportViewModel` / `ai*` 相关代码；
- 其余（报告、历史、图表）不受影响。

---

## 6. 配置 AI（可选）

1. 复制 `secrets.properties.example` 为 `secrets.properties`（同一目录）；
2. 填入 Key：

```properties
AI_API_KEY=sk-你的Key
AI_BASE_URL=https://api.deepseek.com/chat/completions
AI_MODEL=deepseek-chat
```

3. 重新 **Rebuild**（Key 是构建时注入 `BuildConfig` 的，改完必须重新构建）；
4. 不配置也能运行：报告页会显示“AI 未配置”，其余功能正常。

> `secrets.properties` 已在 `.gitignore` 里，不会被提交到 GitHub。**不要**把 Key 写进 Java 源码或 README。

---

## 7. 构建与验证

本工程已实际验证（本机 Pixel_4 API 33 模拟器）：

- `.\gradlew.bat clean assembleDebug testDebugUnitTest` → **BUILD SUCCESSFUL**；
- JUnit：`BmiCalculatorTest` 5 个测试全部通过；
- **主流程实测**：主页输入 170/65/30/男 → 保存 → 报告页 22.49 / Normal → 历史页出现 `2026-11-27` 的 22.49 记录（SharedPreferences + SQLite 写入成功）；
- 报告页显示 BMI、分类、输入摘要、AI 未配置错误、分享/复制；
- 历史页：空状态 → “Add sample data” 生成 6 条 → RecyclerView 倒序 + Canvas 折线图（分类着色）+ 删除/清空对话框；
- 设置页：中文/English 切换、深色模式、清空历史、关于；
- 基础演示页：EditText/Button、CheckBox、Switch、Spinner、SeekBar、RatingBar、AlertDialog、DatePicker、Toast、Snackbar、ACTION_VIEW、ACTION_SEND、SecondActivity 返回结果、POST_NOTIFICATIONS + 通知；
- 旋转屏幕：Main 的输入/预览恢复；Report 的 AI 请求不重复；History 重新加载列表。

---

## 8. 截图

| 主页 | 报告 |
|---|---|
| ![](docs/screenshots/01_main.png) | ![](docs/screenshots/02_report.png) |

| 历史（空） | 历史（示例数据 + 折线图） |
|---|---|
| ![](docs/screenshots/03_history_empty.png) | ![](docs/screenshots/04_history_data.png) |

| 设置（浅色） | 设置（深色） |
|---|---|
| ![](docs/screenshots/05_settings.png) | ![](docs/screenshots/06_settings_dark.png) |

| 设置（中文） | 基础演示 |
|---|---|
| ![](docs/screenshots/07_settings_zh.png) | ![](docs/screenshots/08_basics.png) |

---

## 9. 使用须知

- 本仓库是**考前复习/练习**用的参考工程，不是考试答案；题目变化时请按第 5 节自己改。
- 考试时请遵守课程规定：允许浏览器查看 GitHub（不能 clone/下载整个项目）、允许 Google 搜索官方文档；**AI 工具和 AI 生成内容的使用以课程规定为准**。
- 仓库中不包含姓名、学号、API Key、旧作业或任何个人数据。

---

## 10. 相关文档

- [docs/EXAM_REFERENCE.md](docs/EXAM_REFERENCE.md)：考试时可查的官方文档、GitHub 示例、搜索关键词、常见错误。
- [docs/SNIPPETS.md](docs/SNIPPETS.md)：一页式代码速查（按考点索引，直接抄）。
