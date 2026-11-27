package com.example.examreference.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import com.example.examreference.R;
import com.example.examreference.data.HistoryRepository;
import com.example.examreference.data.PrefsHelper;
import com.example.examreference.domain.BmiCalculator;
import com.example.examreference.domain.BmiCategory;
import com.example.examreference.domain.BmiInput;
import com.example.examreference.domain.BmiRecord;
import com.example.examreference.domain.Gender;
import com.example.examreference.util.DateUtils;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Locale;

/**
 * 主页：BMI 表单 + 实时预览 + SharedPreferences 回填 + SQLite 保存。
 *
 * <p>本页覆盖的基础知识点：
 * <ul>
 *   <li>XML 布局 + findViewById；</li>
 *   <li>TextInputLayout 的 setError 校验；</li>
 *   <li>TextWatcher 做实时预览；</li>
 *   <li>RadioGroup 取选中项；</li>
 *   <li>SharedPreferences 回填上次输入；</li>
 *   <li>SQLite 插入（通过 HistoryRepository，后台线程）；</li>
 *   <li>显式 Intent + extras 跳转 ReportActivity；</li>
 *   <li>onSaveInstanceState/onRestoreInstanceState 处理旋转。</li>
 * </ul>
 *
 * <p>考试改题（最常考）：
 * <ul>
 *   <li>把 BMI 换成 BMR/汇率/成绩：改 {@link BmiCalculator#calculate} 和
 *       strings.xml 的 label/文案，本页的流程不用动；</li>
 *   <li>加一个输入项：activity_main.xml 复制一个 TextInputLayout，
 *       这里加字段、校验、塞进 BmiInput（或新建一个数据类）；</li>
 *   <li>不需要保存历史：注释掉 repository.insert(...) 即可。</li>
 * </ul>
 */
public class MainActivity extends BaseActivity {

    private TextInputLayout heightInputLayout;
    private TextInputLayout weightInputLayout;
    private TextInputLayout ageInputLayout;
    private TextInputEditText heightEditText;
    private TextInputEditText weightEditText;
    private TextInputEditText ageEditText;
    private RadioGroup genderRadioGroup;
    private TextView genderErrorText;
    private TextView previewValue;
    private TextView previewCategory;

    private PrefsHelper prefs;
    private HistoryRepository historyRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setupActionBar(R.string.app_name, false);

        bindViews();
        prefs = new PrefsHelper(this);
        historyRepository = HistoryRepository.getInstance(this);

        // 只有“第一次创建”才回填 SharedPreferences；
        // 旋转屏幕时 savedInstanceState != null，EditText 会由系统自动恢复，
        // 如果再回填会覆盖用户刚改到一半的内容。
        if (savedInstanceState == null) {
            BmiInput savedInput = prefs.loadInput();
            if (savedInput != null) {
                fillInput(savedInput);
            }
        }

        setupListeners();
        updatePreview();
    }

    private void bindViews() {
        heightInputLayout = findViewById(R.id.heightInputLayout);
        weightInputLayout = findViewById(R.id.weightInputLayout);
        ageInputLayout = findViewById(R.id.ageInputLayout);
        heightEditText = findViewById(R.id.heightEditText);
        weightEditText = findViewById(R.id.weightEditText);
        ageEditText = findViewById(R.id.ageEditText);
        genderRadioGroup = findViewById(R.id.genderRadioGroup);
        genderErrorText = findViewById(R.id.genderErrorText);
        previewValue = findViewById(R.id.previewValue);
        previewCategory = findViewById(R.id.previewCategory);
    }

    /** 把 SharedPreferences 里的上次输入填回控件。 */
    private void fillInput(BmiInput input) {
        heightEditText.setText(formatInputNumber(input.getHeightCm()));
        weightEditText.setText(formatInputNumber(input.getWeightKg()));
        ageEditText.setText(String.valueOf(input.getAge()));
        genderRadioGroup.check(input.getGender() == Gender.MALE
                ? R.id.maleRadio
                : R.id.femaleRadio);
    }

    private void setupListeners() {
        // 身高/体重变化时实时更新预览，同时清掉上一次的错误提示
        heightEditText.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                heightInputLayout.setError(null);
                updatePreview();
            }
        });
        weightEditText.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                weightInputLayout.setError(null);
                updatePreview();
            }
        });
        ageEditText.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                ageInputLayout.setError(null);
            }
        });
        genderRadioGroup.setOnCheckedChangeListener((group, checkedId) ->
                genderErrorText.setVisibility(View.GONE));

        findViewById(R.id.reportButton).setOnClickListener(v -> submit());
        findViewById(R.id.historyButton).setOnClickListener(v ->
                startActivity(new Intent(this, HistoryActivity.class)));
        findViewById(R.id.basicsButton).setOnClickListener(v ->
                startActivity(new Intent(this, BasicsActivity.class)));
    }

    /** 实时预览：只要求身高/体重合法，年龄/性别等到提交时再校验。 */
    private void updatePreview() {
        double height = readDouble(heightEditText);
        double weight = readDouble(weightEditText);

        if (!BmiCalculator.isValidHeight(height) || !BmiCalculator.isValidWeight(weight)) {
            previewValue.setText(R.string.preview_placeholder);
            previewValue.setTextColor(ContextCompat.getColor(this, R.color.text_muted));
            previewCategory.setText("");
            return;
        }

        double bmi = BmiCalculator.calculate(height, weight);
        BmiCategory category = BmiCalculator.category(bmi);
        int color = ContextCompat.getColor(this, BmiUiMapper.colorRes(category));

        previewValue.setText(getString(R.string.preview_bmi_format, bmi));
        previewValue.setTextColor(color);
        previewCategory.setText(BmiUiMapper.labelRes(category));
        previewCategory.setTextColor(color);
    }

    /** 提交：校验全部字段 → 存 SharedPreferences → 存 SQLite → 打开报告页。 */
    private void submit() {
        heightInputLayout.setError(null);
        weightInputLayout.setError(null);
        ageInputLayout.setError(null);
        genderErrorText.setVisibility(View.GONE);

        double height = readDouble(heightEditText);
        double weight = readDouble(weightEditText);
        int age = readInt(ageEditText);
        boolean valid = true;

        if (!BmiCalculator.isValidHeight(height)) {
            heightInputLayout.setError(getString(R.string.error_height_range));
            valid = false;
        }
        if (!BmiCalculator.isValidWeight(weight)) {
            weightInputLayout.setError(getString(R.string.error_weight_range));
            valid = false;
        }
        if (!BmiCalculator.isValidAge(age)) {
            ageInputLayout.setError(getString(R.string.error_age_range));
            valid = false;
        }
        Gender gender = selectedGender();
        if (gender == null) {
            genderErrorText.setText(R.string.error_gender_required);
            genderErrorText.setVisibility(View.VISIBLE);
            valid = false;
        }
        if (!valid) {
            return;
        }

        BmiInput input = new BmiInput(height, weight, age, gender);
        prefs.saveInput(input); // 下次打开自动回填

        double bmi = BmiCalculator.calculate(height, weight);
        BmiCategory category = BmiCalculator.category(bmi);
        BmiRecord record = new BmiRecord(
                0, // id 由 SQLite 自增
                DateUtils.todayKey(),
                bmi,
                height,
                weight,
                age,
                gender,
                category,
                System.currentTimeMillis()
        );

        // 后台写入 SQLite；同一天会覆盖（UNIQUE + CONFLICT_REPLACE）
        historyRepository.insert(record,
                id -> Toast.makeText(this, R.string.toast_saved, Toast.LENGTH_SHORT).show(),
                e -> Toast.makeText(this,
                        getString(R.string.toast_save_failed, e.getMessage()),
                        Toast.LENGTH_LONG).show());

        // 报告页只需要“输入”，BMI/分类在那里重新计算，避免两个页面算法不一致
        startActivity(ReportActivity.newIntent(this, input));
    }

    private Gender selectedGender() {
        int checkedId = genderRadioGroup.getCheckedRadioButtonId();
        if (checkedId == R.id.maleRadio) {
            return Gender.MALE;
        }
        if (checkedId == R.id.femaleRadio) {
            return Gender.FEMALE;
        }
        return null;
    }

    // ========================================================================
    // 旋转屏幕：EditText 由系统恢复；预览 TextView 不会自动恢复，
    // 所以在 super.onRestoreInstanceState 之后重新算一次。
    // ========================================================================
    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        updatePreview();
    }

    // ========================================================================
    // 菜单：主页额外提供“历史/基础演示”，其余交给 BaseActivity
    // ========================================================================
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_history) {
            startActivity(new Intent(this, HistoryActivity.class));
            return true;
        }
        if (item.getItemId() == R.id.action_basics) {
            startActivity(new Intent(this, BasicsActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ========================================================================
    // 解析工具
    // ========================================================================

    /** 读取 double；空/非法/NaN 返回 NaN，交给校验处理。 */
    private static double readDouble(TextInputEditText editText) {
        String text = editText.getText() == null ? "" : editText.getText().toString().trim();
        if (text.isEmpty()) {
            return Double.NaN;
        }
        // 某些输入法/地区用逗号作小数点，这里兼容一下
        text = text.replace(',', '.');
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            return Double.NaN;
        }
    }

    /** 读取 int；失败返回 Integer.MIN_VALUE（一定不在合法范围内）。 */
    private static int readInt(TextInputEditText editText) {
        String text = editText.getText() == null ? "" : editText.getText().toString().trim();
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return Integer.MIN_VALUE;
        }
    }

    /** 170.0 → "170"；170.5 → "170.5"，回填时更好看。 */
    private static String formatInputNumber(double value) {
        if (value == Math.floor(value)) {
            return String.format(Locale.US, "%.0f", value);
        }
        return String.format(Locale.US, "%.1f", value);
    }

    /** 只关心 afterTextChanged 的简写 TextWatcher。 */
    private abstract static class SimpleTextWatcher implements TextWatcher {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            // 不需要
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
            // 不需要
        }
    }
}
