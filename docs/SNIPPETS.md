# EE5415 代码速查（Java + XML）

> 一页式“抄代码”索引。每段都是本仓库实际能编译的写法；完整上下文点文件链接。
> 用法：先判断题型 → 找对应小节 → 复制最小片段 → 改类名/字段/文案。
>
> 注意：本仓库用 `com.example.examreference` 包名；考试时改成你自己的包名（`com.example.myapplication`）。

---

## 0. 新建项目 / 加依赖

```kotlin
// app/build.gradle.kts
android {
    namespace = "com.example.myapplication"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.example.myapplication"
        minSdk = 24
        targetSdk = 36
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures { buildConfig = true }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.7.1")
    implementation("com.google.android.material:material:1.13.0")
    implementation("androidx.recyclerview:recyclerview:1.4.0")
    implementation("androidx.activity:activity:1.10.1")
    implementation("androidx.lifecycle:lifecycle-viewmodel:2.9.4")
    implementation("androidx.lifecycle:lifecycle-livedata:2.9.4")
    testImplementation("junit:junit:4.13.2")
}
```

机房的 Empty Views Activity（Java）已经带 appcompat/material/activity，通常只需要补 recyclerview + lifecycle。

---

## 1. 新建 Activity + Manifest 注册

```xml
<!-- AndroidManifest.xml：放在 <application> 里 -->
<activity
    android:name=".ui.ReportActivity"
    android:exported="false"
    android:label="@string/report_title"
    android:parentActivityName=".ui.MainActivity" />
```

```java
// 显式 Intent 打开
startActivity(new Intent(this, ReportActivity.class));
```

规则：有 `MAIN/LAUNCHER` 的 Activity 必须 `android:exported="true"`；只在应用内部打开的写 `false`。

---

## 2. Intent 传参 / 取参

```java
// 发送方：把 BmiInput 拆成 4 个 extra
Intent intent = new Intent(context, ReportActivity.class);
intent.putExtra("extra_height", input.getHeightCm()); // double
intent.putExtra("extra_weight", input.getWeightKg());
intent.putExtra("extra_age", input.getAge());          // int
intent.putExtra("extra_gender", input.getGender().name()); // String
startActivity(intent);
```

```java
// 接收方：onCreate 里
double height = getIntent().getDoubleExtra("extra_height", 0);
double weight = getIntent().getDoubleExtra("extra_weight", 0);
int age = getIntent().getIntExtra("extra_age", 0);
String gender = getIntent().getStringExtra("extra_gender");
```

完整：[ReportActivity.java](../app/src/main/java/com/example/examreference/ui/ReportActivity.java) 的 `newIntent()` / `readInput()`。

---

## 3. 两个页面传结果（ActivityResult）

```java
// 调用方：注册 launcher（onCreate 里，早于 STARTED）
private ActivityResultLauncher<Intent> secondLauncher;

@Override
protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_basics);
    secondLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String text = result.getData().getStringExtra("extra_result");
                    // 显示 text
                }
            });
}

// 打开
Intent intent = new Intent(this, SecondActivity.class);
intent.putExtra("extra_message", "hello");
secondLauncher.launch(intent);
```

```java
// SecondActivity：返回结果
Intent data = new Intent();
data.putExtra("extra_result", editText.getText().toString());
setResult(RESULT_OK, data);
finish();
```

完整：[BasicsActivity.java](../app/src/main/java/com/example/examreference/ui/BasicsActivity.java)、[SecondActivity.java](../app/src/main/java/com/example/examreference/ui/SecondActivity.java)。

---

## 4. 运行时权限（通知，API 33+）

```java
private ActivityResultLauncher<String> permissionLauncher;

// onCreate 里注册
permissionLauncher = registerForActivityResult(
        new ActivityResultContracts.RequestPermission(),
        granted -> {
            if (granted) { /* 发通知 */ }
        });

// 点击按钮
if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
    if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            == PackageManager.PERMISSION_GRANTED) {
        // 已有权限
    } else {
        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
    }
} else {
    // Android 13 以下不需要运行时权限
}
```

Manifest：

```xml
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
```

发通知（channel 是 API 26+ 必须）：

```java
if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
    NotificationChannel channel = new NotificationChannel(
            "my_channel", getString(R.string.app_name),
            NotificationManager.IMPORTANCE_DEFAULT);
    manager.createNotificationChannel(channel);
}
Notification notification = new NotificationCompat.Builder(this, "my_channel")
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle("Title")
        .setContentText("Text")
        .setAutoCancel(true)
        .build();
NotificationManagerCompat.from(this).notify(1, notification);
```

完整：[BasicsActivity.java](../app/src/main/java/com/example/examreference/ui/BasicsActivity.java)。

---

## 5. TextInputLayout 校验

```xml
<com.google.android.material.textfield.TextInputLayout
    android:id="@+id/heightInputLayout"
    style="@style/Widget.MaterialComponents.TextInputLayout.OutlinedBox"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:hint="@string/label_height">

    <com.google.android.material.textfield.TextInputEditText
        android:id="@+id/heightEditText"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:inputType="numberDecimal"
        android:maxLines="1" />
</com.google.android.material.textfield.TextInputLayout>
```

```java
double height = readDouble(heightEditText); // 自己写：空/NaN 返回 Double.NaN
if (!BmiCalculator.isValidHeight(height)) {
    heightInputLayout.setError(getString(R.string.error_height_range));
    return;
}
heightInputLayout.setError(null); // 输入变化时清掉错误
```

完整：[MainActivity.java](../app/src/main/java/com/example/examreference/ui/MainActivity.java)。

---

## 6. RecyclerView 最小模板

```java
// Activity
adapter = new HistoryAdapter(this::confirmDelete);
recyclerView.setLayoutManager(new LinearLayoutManager(this));
recyclerView.setAdapter(adapter);
adapter.setRecords(list);
```

```java
// Adapter 三件套
public class MyAdapter extends RecyclerView.Adapter<MyAdapter.VH> {
    private final List<Item> items = new ArrayList<>();
    public void setItems(List<Item> data) {
        items.clear();
        items.addAll(data);
        notifyDataSetChanged();
    }
    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history_record, parent, false);
        return new VH(v);
    }
    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Item item = items.get(position);
        holder.title.setText(item.getTitle());
    }
    @Override public int getItemCount() { return items.size(); }
    static class VH extends RecyclerView.ViewHolder {
        final TextView title;
        VH(View v) { super(v); title = v.findViewById(R.id.recordDate); }
    }
}
```

完整：[HistoryActivity.java](../app/src/main/java/com/example/examreference/ui/HistoryActivity.java)、[HistoryAdapter.java](../app/src/main/java/com/example/examreference/ui/HistoryAdapter.java)。

---

## 7. ViewModel + LiveData

```java
public class MyViewModel extends ViewModel {
    private final MutableLiveData<String> data = new MutableLiveData<>();
    public LiveData<String> getData() { return data; }

    public void load() {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            String result = doNetwork(); // 后台
            data.postValue(result);      // 切回主线程
        });
    }
}
```

```java
// Activity
MyViewModel vm = new ViewModelProvider(this).get(MyViewModel.class);
vm.getData().observe(this, value -> textView.setText(value));
vm.load();
```

完整：[ReportViewModel.java](../app/src/main/java/com/example/examreference/ui/ReportViewModel.java)。

---

## 8. SharedPreferences

```java
SharedPreferences prefs = context.getSharedPreferences("my_prefs", Context.MODE_PRIVATE);
prefs.edit()
        .putFloat("height", 170f)
        .putInt("age", 30)
        .putString("gender", "MALE")
        .apply(); // 异步写

float height = prefs.getFloat("height", 0f);
int age = prefs.getInt("age", 0);
String gender = prefs.getString("gender", null);
```

完整：[PrefsHelper.java](../app/src/main/java/com/example/examreference/data/PrefsHelper.java)。

---

## 9. SQLiteOpenHelper 建表/增删查

```java
public class MyDbHelper extends SQLiteOpenHelper {
    public MyDbHelper(Context c) { super(c, "my.db", null, 1); }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE records (" +
                "_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "record_date TEXT NOT NULL UNIQUE, " +
                "bmi REAL NOT NULL)");
    }
    @Override public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS records");
        onCreate(db);
    }
}
```

```java
// 插入（同一天覆盖）
ContentValues v = new ContentValues();
v.put("record_date", "2026-11-28");
v.put("bmi", 22.49);
long id = db.insertWithOnConflict("records", null, v, SQLiteDatabase.CONFLICT_REPLACE);

// 查询
Cursor cursor = db.query("records", null, null, null, null, null, "record_date ASC");
while (cursor.moveToNext()) {
    String date = cursor.getString(cursor.getColumnIndexOrThrow("record_date"));
    double bmi = cursor.getDouble(cursor.getColumnIndexOrThrow("bmi"));
}
cursor.close();

// 删除
db.delete("records", "_id = ?", new String[]{String.valueOf(id)});
```

完整：[HistoryDbHelper.java](../app/src/main/java/com/example/examreference/data/HistoryDbHelper.java)、[HistoryRepository.java](../app/src/main/java/com/example/examreference/data/HistoryRepository.java)。

---

## 10. 后台线程 + 主线程回调（Java 版 Repository）

```java
private final ExecutorService executor = Executors.newSingleThreadExecutor();
private final Handler mainHandler = new Handler(Looper.getMainLooper());

public void load(Callback<List<Item>> callback) {
    executor.execute(() -> {
        List<Item> result = queryFromDb(); // 后台
        mainHandler.post(() -> callback.onSuccess(result)); // 主线程
    });
}
```

完整：[HistoryRepository.java](../app/src/main/java/com/example/examreference/data/HistoryRepository.java)。

---

## 11. HttpURLConnection POST JSON + 解析

```java
URL url = new URL("https://api.deepseek.com/chat/completions");
HttpURLConnection conn = (HttpURLConnection) url.openConnection();
conn.setRequestMethod("POST");
conn.setConnectTimeout(15000);
conn.setReadTimeout(60000);
conn.setDoOutput(true);
conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
conn.setRequestProperty("Authorization", "Bearer " + apiKey);

JSONObject body = new JSONObject();
body.put("model", "deepseek-chat");
JSONArray messages = new JSONArray();
messages.put(new JSONObject().put("role", "user").put("content", "hello"));
body.put("messages", messages);

byte[] bytes = body.toString().getBytes(StandardCharsets.UTF_8);
conn.setFixedLengthStreamingMode(bytes.length);
try (OutputStream out = conn.getOutputStream()) { out.write(bytes); }

int status = conn.getResponseCode();
InputStream in = status >= 200 && status < 300
        ? conn.getInputStream() : conn.getErrorStream();
// 读 in → String → new JSONObject(...)
// choices[0].message.content
conn.disconnect();
```

Manifest：

```xml
<uses-permission android:name="android.permission.INTERNET" />
```

完整：[AiClient.java](../app/src/main/java/com/example/examreference/data/AiClient.java)。

---

## 12. 对话框 / Toast / Snackbar / 日期选择

```java
// AlertDialog（确认删除）
new AlertDialog.Builder(this)
        .setTitle("Delete?")
        .setMessage("This cannot be undone.")
        .setPositiveButton("OK", (dialog, which) -> deleteItem())
        .setNegativeButton("Cancel", null)
        .show();

// Toast
Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show();

// Snackbar（根布局最好是 CoordinatorLayout）
Snackbar.make(findViewById(android.R.id.content), "Hello", Snackbar.LENGTH_LONG).show();

// DatePickerDialog
Calendar c = Calendar.getInstance();
new DatePickerDialog(this, (view, year, month, day) -> {
    String date = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day);
}, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
```

完整：[BasicsActivity.java](../app/src/main/java/com/example/examreference/ui/BasicsActivity.java)、[HistoryActivity.java](../app/src/main/java/com/example/examreference/ui/HistoryActivity.java)。

---

## 13. 中英文切换 + string 资源

```xml
<!-- res/values/strings.xml（英文默认） -->
<string name="app_name">My App</string>
<string name="greeting">Hello, %1$s!</string>

<!-- res/values-zh-rCN/strings.xml（中文） -->
<string name="app_name">我的应用</string>
<string name="greeting">你好，%1$s！</string>
```

```java
// 切换（AppCompat 会自动重建 Activity）
AppCompatDelegate.setApplicationLocales(
        LocaleListCompat.forLanguageTags("zh-CN")); // 或 "en"
```

Manifest 里加服务（API 24~32 保存选择）：

```xml
<service
    android:name="androidx.appcompat.app.AppLocalesMetadataHolderService"
    android:enabled="false"
    android:exported="false">
    <meta-data android:name="autoStoreLocales" android:value="true" />
</service>
```

完整：[BaseActivity.java](../app/src/main/java/com/example/examreference/ui/BaseActivity.java)、[SettingsActivity.java](../app/src/main/java/com/example/examreference/ui/SettingsActivity.java)。

---

## 14. 深色模式（DayNight）

```xml
<!-- themes.xml -->
<style name="Theme.MyApp" parent="Theme.MaterialComponents.DayNight.DarkActionBar">
    <item name="colorPrimary">@color/brand_primary</item>
</style>
```

```java
// 立即切换（Activity 会重建）
AppCompatDelegate.setDefaultNightMode(
        isChecked ? AppCompatDelegate.MODE_NIGHT_YES
                  : AppCompatDelegate.MODE_NIGHT_NO);

// 启动时恢复（Application.onCreate）
AppCompatDelegate.setDefaultNightMode(savedMode);
```

深色专用颜色放 `res/values-night/colors.xml`，资源名相同。

完整：[ExamApp.java](../app/src/main/java/com/example/examreference/ExamApp.java)、[SettingsActivity.java](../app/src/main/java/com/example/examreference/ui/SettingsActivity.java)。

---

## 15. 自定义 View + Canvas 折线图

```java
public class MyChartView extends View {
    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private float[] xs = new float[0];
    private float[] ys = new float[0];

    public MyChartView(Context c, AttributeSet a) {
        super(c, a);
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeWidth(6f);
    }

    public void setData(float[] xs, float[] ys) {
        this.xs = xs; this.ys = ys; invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (xs.length < 2) return;
        path.reset();
        path.moveTo(xs[0], ys[0]);
        for (int i = 1; i < xs.length; i++) path.lineTo(xs[i], ys[i]);
        canvas.drawPath(path, linePaint);
    }
}
```

XML 里写全类名：

```xml
<com.example.myapplication.ui.view.MyChartView
    android:id="@+id/chart"
    android:layout_width="match_parent"
    android:layout_height="220dp" />
```

完整：[TrendChartView.java](../app/src/main/java/com/example/examreference/ui/view/TrendChartView.java)。

---

## 16. 常用 Material 控件 XML

```xml
<!-- 卡片 -->
<com.google.android.material.card.MaterialCardView
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    app:cardCornerRadius="16dp"
    app:cardElevation="2dp"
    app:cardBackgroundColor="?attr/colorSurface">
    <!-- 内容 -->
</com.google.android.material.card.MaterialCardView>

<!-- 主按钮 -->
<com.google.android.material.button.MaterialButton
    android:id="@+id/saveButton"
    android:layout_width="match_parent"
    android:layout_height="48dp"
    android:text="@string/save" />

<!-- 描边按钮 -->
<com.google.android.material.button.MaterialButton
    style="@style/Widget.MaterialComponents.Button.OutlinedButton"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:text="@string/cancel" />

<!-- 开关（MaterialComponents 主题请用 SwitchMaterial/SwitchCompat） -->
<com.google.android.material.switchmaterial.SwitchMaterial
    android:id="@+id/switch1"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:text="@string/enable"
    app:showText="false" />

<!-- 下拉框 -->
<Spinner
    android:id="@+id/spinner"
    android:layout_width="match_parent"
    android:layout_height="48dp" />
```

```java
ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
        this, R.array.items, android.R.layout.simple_spinner_item);
adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
spinner.setAdapter(adapter);
```

---

## 17. 构建时注入 Key（可选）

```kotlin
// app/build.gradle.kts
import java.io.FileInputStream
import java.util.Properties

val secrets = Properties().apply {
    val f = rootProject.file("secrets.properties")
    if (f.exists()) FileInputStream(f).use { load(it) }
}

android {
    defaultConfig {
        buildConfigField("String", "API_KEY",
            "\"${secrets.getProperty("API_KEY") ?: ""}\"")
    }
    buildFeatures { buildConfig = true }
}
```

```java
String key = BuildConfig.API_KEY;
```

`secrets.properties` 不要提交 Git。

---

## 18. 最短检查清单（交卷前）

- [ ] 每个 Activity 都在 Manifest 注册，launcher 的 `exported=true`
- [ ] 需要的权限都声明了（INTERNET / POST_NOTIFICATIONS）
- [ ] RecyclerView 设了 LayoutManager + Adapter
- [ ] 网络/数据库不在主线程
- [ ] 空输入/非法输入有提示，不崩溃
- [ ] 旋转屏幕不丢数据/不重复请求
- [ ] 文案在 `strings.xml`，中英文资源名一致
- [ ] `logcat` 没有 `FATAL EXCEPTION`
- [ ] APK 能安装、能启动、主流程能走通
