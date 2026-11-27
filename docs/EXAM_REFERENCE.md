# EE5415 考试在线参考资料（浏览器速查）

> 用途：开卷上机考试时，用浏览器快速查官方文档 / 示例 / 报错。
> 配套：本仓库源码 + [SNIPPETS.md](SNIPPETS.md) 一页式代码速查。
>
> **考试规则提醒**：课程允许课件、Canvas 旧作业、Google 搜索、GitHub 浏览器查看；**禁止 AI 工具/AI 生成答案、禁止 clone/下载整个项目、禁止 USB/手机/远程控制**。本文件只是“去哪里查”的索引，不是考试答案。

---

## 1. 先记住机房环境（版本不匹配会浪费大量时间）

| 项目 | 值 |
|---|---|
| Android Studio | **2025.2.1 (Otter)**，路径 `C:\Program Files\Android\Android Studio\bin\studio64.exe` |
| 新建模板 | **Empty Views Activity**（Java；不要选 Empty Activity/Compose） |
| AGP | **8.13** 是上限；本参考工程用 8.13.0 |
| Gradle | **8.13**（不要用 9.x） |
| JDK | 17 语言级别；Studio 自带 JBR 21；**Gradle JDK 不能选 24/25** |
| compileSdk / targetSdk | 36（缺了就 SDK Manager 装 Android 16 / API 36） |
| minSdk | **24** |
| 模拟器 | Pixel 2，**API 33（Android 13）** |

**最重要的一条**：如果打开旧作业（AGP 9.4.1 / Gradle 9.6 / compileSdk 37），Studio 2025.2.1 会提示不兼容；考试请以本工程（AGP 8.13）为准。

---

## 2. 官方文档索引（按考点）

> Android 官方文档页右上角通常有 **Kotlin / Java** 切换，记得切到 **Java** 再抄代码。
> 搜索时加 `java` 或 `site:developer.android.com` 能过滤掉 Compose 内容。

| 考点 | 官方文档 | 用来查什么 | 本仓库对应 |
|---|---|---|---|
| Activity 基础/生命周期 | https://developer.android.com/guide/components/activities/intro-activities | `onCreate`、`setContentView`、生命周期、`saveInstanceState` | `MainActivity` |
| Intent（显式/隐式/extra） | https://developer.android.com/guide/components/intents-filters | `new Intent(this, X.class)`、`putExtra/getStringExtra`、`ACTION_VIEW/SEND` | `MainActivity`、`ReportActivity`、`BasicsActivity` |
| ActivityResult | https://developer.android.com/training/basics/intents/result | `registerForActivityResult`、`StartActivityForResult`、`RequestPermission` | `BasicsActivity`、`SecondActivity` |
| XML 布局 | https://developer.android.com/develop/ui/views/layout/declaring-layout | LinearLayout/ScrollView/宽高/weight/gravity | 所有 `res/layout` |
| RecyclerView | https://developer.android.com/develop/ui/views/layout/recyclerview | Adapter、ViewHolder、LayoutManager、item 布局 | `HistoryActivity`、`HistoryAdapter` |
| ViewModel | https://developer.android.com/topic/libraries/architecture/viewmodel | `ViewModelProvider`、`onCleared`、旋转存活 | `ReportViewModel`、`HistoryViewModel` |
| LiveData | https://developer.android.com/topic/libraries/architecture/livedata | `MutableLiveData`、`observe`、`postValue` | `ReportViewModel`、`HistoryViewModel` |
| SharedPreferences | https://developer.android.com/training/data-storage/shared-preferences | `getSharedPreferences`、`edit().putX().apply()` | `PrefsHelper` |
| SQLite | https://developer.android.com/training/data-storage/sqlite | `SQLiteOpenHelper`、`onCreate/onUpgrade`、`insert/query/delete` | `HistoryDbHelper`、`HistoryRepository` |
| 网络请求 | https://developer.android.com/training/basics/network-ops/connecting | `HttpURLConnection`、后台线程、INTERNET 权限 | `AiClient` |
| JSON | https://developer.android.com/reference/org/json/JSONObject | `JSONObject/JSONArray`、`optString`、`put` | `AiClient` |
| 运行时权限 | https://developer.android.com/training/permissions/requesting | `checkSelfPermission`、`RequestPermission` | `BasicsActivity` |
| 国际化/语言 | https://developer.android.com/guide/topics/resources/localization | `values-zh-rCN`、`Locale`、per-app language | `values-zh-rCN`、`BaseActivity` |
| 字符串资源 | https://developer.android.com/guide/topics/resources/string-resource | 占位符 `%1$s`、转义、string-array | 所有 `strings.xml` |
| DayNight/深色主题 | https://developer.android.com/develop/ui/views/theming/darktheme | `-night` 资源、`setDefaultNightMode` | `themes.xml`、`values-night`、`SettingsActivity` |
| 菜单 | https://developer.android.com/develop/ui/views/components/menus | OptionsMenu、`onCreateOptionsMenu`、溢出菜单 | `menu_base.xml`、`BaseActivity` |
| 对话框 | https://developer.android.com/develop/ui/views/components/dialogs | `AlertDialog.Builder`、`DatePickerDialog` | `HistoryActivity`、`BasicsActivity` |
| 自定义 View / Canvas | https://developer.android.com/develop/ui/views/layout/custom-views/custom-drawing | `onDraw`、`Paint`、`Path`、坐标 | `TrendChartView` |
| Canvas API | https://developer.android.com/reference/android/graphics/Canvas | `drawLine/drawCircle/drawText/drawPath` | `TrendChartView` |
| 应用架构 | https://developer.android.com/topic/architecture | MVVM/Repository/UI 层职责 | 本工程整体 |
| AGP 版本/兼容 | https://developer.android.com/build/releases/gradle-plugin | AGP↔Gradle↔Studio 对应表 | `build.gradle.kts` |
| Studio 版本 | https://developer.android.com/studio/releases | 2025.2.1 支持范围 | — |
| 快捷键 | https://developer.android.com/studio/intro/keyboard-shortcuts | 格式化、查找类、自动导入 | — |

**常用 API 参考直链**（比文档页更快）：
- `TextInputLayout`：https://developer.android.com/reference/com/google/android/material/textfield/TextInputLayout
- `MaterialButton`：https://developer.android.com/reference/com/google/android/material/button/MaterialButton
- `RecyclerView.Adapter`：https://developer.android.com/reference/androidx/recyclerview/widget/RecyclerView.Adapter
- `SQLiteOpenHelper`：https://developer.android.com/reference/android/database/sqlite/SQLiteOpenHelper
- `AppCompatDelegate`：https://developer.android.com/reference/androidx/appcompat/app/AppCompatDelegate
- `Canvas`：https://developer.android.com/reference/android/graphics/Canvas

---

## 3. GitHub 示例（考试只允许浏览器查看，不能 clone/下载）

这些仓库用浏览器打开，按目录找 Java/XML 示例；不要 `git clone`：

| 仓库 | 用途 |
|---|---|
| https://github.com/android/architecture-samples | ViewModel/Repository/架构分层（注意分支可能是 Kotlin） |
| https://github.com/android/views-widgets-samples | 各种 View/控件示例 |
| https://github.com/material-components/material-components-android | Material 控件源码/样式（查 `TextInputLayout`、`MaterialButton`、`SwitchMaterial`） |
| https://github.com/android/user-interface-samples | UI/主题/深色模式示例 |
| https://github.com/android/databinding-samples | 如需 ViewBinding/DataBinding 参考 |

**在仓库内搜索**：GitHub 页面按 `/` 或点搜索框，输入 `SQLiteOpenHelper`、`RecyclerView.Adapter` 等；也可以在自己的仓库里搜 `repo:你的用户名/ee5415-exam-reference 关键词`。

---

## 4. Google 搜索模板（直接复制到搜索框）

```text
site:developer.android.com recyclerview adapter java
site:developer.android.com sqliteopenhelper insert query
site:developer.android.com sharedpreferences example java
site:developer.android.com activityresult registerForActivityResult java
site:developer.android.com runtime permission request java
site:developer.android.com appcompat per-app language setApplicationLocales
site:developer.android.com custom view ondraw canvas line chart
android httpurlconnection post json example java
android materialbutton outlined style
android textinputlayout seterror example java
android daynight setDefaultNightMode example
android values-zh-rCN strings example
android alertdialog builder example java
android datepickerdialog example java
android recyclerview item click delete button example
```

> 搜到 Stack Overflow 时优先看 **高票 + 近 3 年 + Java** 的答案；Kotlin 代码可以对照着改，但不要直接粘贴 `apply/also/?.` 等 Kotlin 语法。

---

## 5. 常见错误与解决（考场高频）

| 现象/报错 | 原因 | 解决 |
|---|---|---|
| `SDK location not found` | 没有 `local.properties` / SDK 路径不对 | 用 Studio 打开会自动生成；或 `sdk.dir=...` |
| `Failed to find target with hash string 'android-36'` | 没装 API 36 | SDK Manager 装 **Android 16 (API 36)**；或让 Gradle 自动下载 |
| `Android Gradle plugin requires Gradle 8.13` | Gradle 版本不对 | `gradle-wrapper.properties` 用 `gradle-8.13-bin.zip`；别用 9.6 |
| `Unsupported class file major version` / Gradle 启动失败 | Gradle JDK 用了 24/25 | Settings → Build Tools → Gradle → **Gradle JDK = 21**（或 17） |
| `You need to use a Theme.AppCompat theme` | Activity 主题不是 AppCompat/MaterialComponents | `themes.xml` 父类用 `Theme.MaterialComponents.DayNight.*`；Activity 继承 `AppCompatActivity` |
| `... not exported from uid ...` | Android 12+ 组件必须声明 `android:exported` | 有 launcher 的 Activity 写 `true`，内部页面写 `false` |
| `NetworkOnMainThreadException` | 主线程发网络请求 | 放 `ExecutorService`/`Thread`，结果 `Handler`/`LiveData` 回主线程 |
| `CLEARTEXT communication ... not permitted` | 用了 http | 改用 **https**；或配置 `networkSecurityConfig`（考试优先 https） |
| `MaterialSwitch` 崩溃/轨道不显示 | Material3 控件用在 MaterialComponents 主题下 | 改用 `SwitchMaterial`/`SwitchCompat`，或换 Material3 主题；本工程已用 `SwitchMaterial` + `app:showText="false"` |
| RecyclerView 一片空白 | 没设 LayoutManager/Adapter，或 item 高度为 0 | `setLayoutManager(new LinearLayoutManager(this))` + `setAdapter(...)`；item 根布局 `wrap_content` |
| `java.time` 在 API 24/25 崩溃 | `LocalDate` 等是 API 26+ | 用 `SimpleDateFormat`/`Calendar`（见 `DateUtils`） |
| `BuildConfig` 找不到 | AGP 8 默认不生成 | `buildFeatures { buildConfig = true }` |
| 中文/引号导致 AAPT 报错 | XML 里 `'`/`&`/`%` 没转义 | `\'`、`&amp;`；格式化占位符写 `%1$s` |
| 改了字符串但界面没变 | 资源缓存/语言不对 | Clean Project + Rebuild；检查 `values-zh-rCN` 资源名是否一致 |
| 旋转后数据丢了/重复请求 | Activity 重建 | 用 `ViewModel` 保存状态；`onSaveInstanceState`；见 `ReportViewModel` |
| 模拟器很卡/ANR | 首次启动/资源不足 | 等 1–2 分钟；关闭其他程序；必要时 Device Manager 冷启动 |

---

## 6. 3 小时时间分配建议（可按自己习惯调整）

| 时间 | 任务 |
|---|---|
| 0:00–0:10 | 打开 Studio、启动 API 33 模拟器、New Project（Empty Views Activity → Java → API 24） |
| 0:10–0:20 | 读题 2 遍，列出**必做功能**和**加分功能**，决定页面数/数据存哪 |
| 0:20–0:40 | 搭骨架：Manifest、Activity、布局、字符串、主题；先 Run 一次空壳 |
| 0:40–1:40 | 核心功能：表单/计算/校验/页面跳转（先把主流程跑通） |
| 1:40–2:20 | 存储/网络/列表/图表（按题目要求选做） |
| 2:20–2:45 | 测试：空输入、非法输入、旋转、返回、语言/深色（如要求）、崩溃日志 |
| 2:45–3:00 | 生成 APK、截图、按命名要求打包提交；最后检查一次 `logcat` 无 `FATAL EXCEPTION` |

**做题顺序原则**：先让 App 能跑 → 再让主流程正确 → 最后加存储/网络/美化。不要一上来写最复杂的模块。

---

## 7. 考场操作清单

1. 启动：`C:\Program Files\Android\Android Studio\bin\studio64.exe`。
2. New Project → **Empty Views Activity** → Name 自定义 → Language **Java** → Minimum SDK **API 24** → Finish。
3. 等 Gradle Sync；出现 “Unsupported Android Studio version/Gradle upgrade” 提示时**不要升级 AGP**（保持 8.13）。
4. Device Manager → 选 **Pixel 2 / API 33** → 启动模拟器；第一次启动较慢，耐心等。
5. Run ▶；如果报 SDK 36 缺失，Tools → SDK Manager 安装 **Android 16 (API 36)**。
6. 写代码时常用：
   - `Ctrl + Alt + L` 格式化；
   - `Alt + Enter` 自动导入/修复；
   - `Shift + F6` 重命名；
   - `Ctrl + B` 跳定义；
   - `Log.d("TAG", "...")` + Logcat 看崩溃。
7. 提交前：Build → Generate Signed Bundle/APK 或直接用 `app/build/outputs/apk/debug/app-debug.apk`；按老师要求命名 zip。

---

## 8. 与本仓库源码的对应

| 想抄什么 | 打开 |
|---|---|
| 表单 + 校验 + 实时预览 | `ui/MainActivity.java` + `res/layout/activity_main.xml` |
| Intent 传参/取参 | `ui/ReportActivity.java` 的 `newIntent()` / `readInput()` |
| 页面返回结果 | `ui/BasicsActivity.java` 的 `registerLaunchers()` + `ui/SecondActivity.java` |
| ViewModel + LiveData | `ui/ReportViewModel.java` + `ui/HistoryViewModel.java` |
| SharedPreferences | `data/PrefsHelper.java` |
| SQLite 建表/增删查 | `data/HistoryDbHelper.java` + `data/HistoryRepository.java` |
| RecyclerView | `ui/HistoryActivity.java` + `ui/HistoryAdapter.java` + `res/layout/item_history_record.xml` |
| HTTP + JSON | `data/AiClient.java` |
| 自定义折线图 | `ui/view/TrendChartView.java` |
| 对话框/Toast/Snackbar/权限 | `ui/BasicsActivity.java` |
| 中英文/深色模式 | `ui/BaseActivity.java` + `ui/SettingsActivity.java` + `res/values-zh-rCN` + `res/values-night` |

---

## 9. 最后

- 这些链接都是公开文档/示例；考试时按课程规定**只用浏览器查看**，不要 clone/下载整个项目。
- 遇到不会的 API，先搜 **官方文档 + Java 示例**，再搜 Stack Overflow；不要使用 AI 生成的答案（课程明确禁止）。
- 把本仓库当“字典”：按第 8 节找到文件，再按 [SNIPPETS.md](SNIPPETS.md) 抄最小片段，改字段/公式/文案即可。
