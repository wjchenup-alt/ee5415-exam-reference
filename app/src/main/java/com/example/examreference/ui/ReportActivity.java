package com.example.examreference.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.examreference.R;
import com.example.examreference.data.AiError;
import com.example.examreference.domain.BmiCalculator;
import com.example.examreference.domain.BmiCategory;
import com.example.examreference.domain.BmiInput;
import com.example.examreference.domain.Gender;

import java.util.Locale;

/**
 * 报告页：显示 BMI 结果，并调用 AI 生成健康建议。
 *
 * <p>本页覆盖：
 * <ul>
 *   <li>接收 Intent extras（身高/体重/年龄/性别）；</li>
 *   <li>ViewModel + LiveData 驱动 loading / success / error 三种 UI 状态；</li>
 *   <li>后台线程发 HTTP 请求（由 ReportViewModel + AiClient 完成）；</li>
 *   <li>ClipboardManager 复制、ACTION_SEND 分享；</li>
 *   <li>旋转屏幕不重复请求（ViewModel 存活）。</li>
 * </ul>
 *
 * <p>考试改题：换 API 时通常只改 AiClient 的 URL/JSON 解析，
 * 本页的渲染逻辑不用动；如果题目不要求 AI，把 ai 卡片相关代码删掉即可。
 */
public class ReportActivity extends BaseActivity {

    private static final String EXTRA_HEIGHT = "extra_height";
    private static final String EXTRA_WEIGHT = "extra_weight";
    private static final String EXTRA_AGE = "extra_age";
    private static final String EXTRA_GENDER = "extra_gender";

    private TextView reportBmiValue;
    private TextView reportCategory;
    private TextView reportInputs;
    private View aiProgress;
    private TextView aiStatusText;
    private TextView aiAdviceText;
    private View aiRetryButton;

    private BmiInput input;
    private double bmi;
    private BmiCategory category;
    private String currentAdvice = "";
    private ReportViewModel viewModel;

    /** 供 MainActivity 使用：把输入打包进 Intent。 */
    public static Intent newIntent(Context context, BmiInput input) {
        Intent intent = new Intent(context, ReportActivity.class);
        intent.putExtra(EXTRA_HEIGHT, input.getHeightCm());
        intent.putExtra(EXTRA_WEIGHT, input.getWeightKg());
        intent.putExtra(EXTRA_AGE, input.getAge());
        intent.putExtra(EXTRA_GENDER, input.getGender().name());
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);
        setupActionBar(R.string.report_title, true);

        bindViews();
        input = readInput();
        if (input == null) {
            // 正常情况下不会发生；参数缺失/非法时直接返回，避免空指针
            Toast.makeText(this, R.string.error_invalid_number, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        bmi = BmiCalculator.calculate(input.getHeightCm(), input.getWeightKg());
        category = BmiCalculator.category(bmi);
        renderResult();
        setupButtons();

        viewModel = new ViewModelProvider(this).get(ReportViewModel.class);
        viewModel.getState().observe(this, this::renderAi);
        // 旋转后 ViewModel 里已有状态，load() 内部会判断是否真的需要发请求
        viewModel.load(input, isChinese(), false);
    }

    private void bindViews() {
        reportBmiValue = findViewById(R.id.reportBmiValue);
        reportCategory = findViewById(R.id.reportCategory);
        reportInputs = findViewById(R.id.reportInputs);
        aiProgress = findViewById(R.id.aiProgress);
        aiStatusText = findViewById(R.id.aiStatusText);
        aiAdviceText = findViewById(R.id.aiAdviceText);
        aiRetryButton = findViewById(R.id.aiRetryButton);
    }

    /** 从 Intent 取参数并做范围校验。 */
    private BmiInput readInput() {
        Intent intent = getIntent();
        if (intent == null) {
            return null;
        }
        double height = intent.getDoubleExtra(EXTRA_HEIGHT, 0);
        double weight = intent.getDoubleExtra(EXTRA_WEIGHT, 0);
        int age = intent.getIntExtra(EXTRA_AGE, 0);
        String genderName = intent.getStringExtra(EXTRA_GENDER);

        if (!BmiCalculator.isValidHeight(height)
                || !BmiCalculator.isValidWeight(weight)
                || !BmiCalculator.isValidAge(age)
                || genderName == null) {
            return null;
        }
        return new BmiInput(height, weight, age, Gender.fromStorage(genderName));
    }

    private void renderResult() {
        int color = ContextCompat.getColor(this, BmiUiMapper.colorRes(category));
        reportBmiValue.setText(String.format(Locale.US, "%.2f", bmi));
        reportBmiValue.setTextColor(color);
        reportCategory.setText(BmiUiMapper.labelRes(category));
        reportCategory.setTextColor(color);
        reportInputs.setText(getString(
                R.string.report_input_format,
                input.getHeightCm(),
                input.getWeightKg(),
                input.getAge(),
                getString(BmiUiMapper.genderLabelRes(input.getGender()))
        ));
    }

    private void setupButtons() {
        findViewById(R.id.shareButton).setOnClickListener(v -> shareResult());
        findViewById(R.id.copyButton).setOnClickListener(v -> copyResult());
        findViewById(R.id.historyButton).setOnClickListener(v ->
                startActivity(new Intent(this, HistoryActivity.class)));
        aiRetryButton.setOnClickListener(v ->
                viewModel.load(input, isChinese(), true));
    }

    /** LiveData 状态 → 控件可见性/文字。 */
    private void renderAi(ReportViewModel.AiState state) {
        if (state == null) {
            return;
        }
        ReportViewModel.AiStatus status = state.getStatus();

        boolean loading = status == ReportViewModel.AiStatus.LOADING;
        boolean success = status == ReportViewModel.AiStatus.SUCCESS;
        boolean error = status == ReportViewModel.AiStatus.ERROR;

        aiProgress.setVisibility(loading ? View.VISIBLE : View.GONE);
        aiAdviceText.setVisibility(success ? View.VISIBLE : View.GONE);
        aiStatusText.setVisibility(loading || error ? View.VISIBLE : View.GONE);

        if (loading) {
            aiStatusText.setText(R.string.ai_loading);
            aiStatusText.setTextColor(ContextCompat.getColor(this, R.color.text_muted));
        } else if (error) {
            aiStatusText.setText(errorText(state.getError(), state.getErrorMessage()));
            aiStatusText.setTextColor(ContextCompat.getColor(this, R.color.category_obese));
        }

        if (success) {
            currentAdvice = state.getAdvice() == null ? "" : state.getAdvice();
            aiAdviceText.setText(currentAdvice);
        } else {
            currentAdvice = "";
        }

        // 没配置 Key 时重试没有意义，隐藏按钮并显示配置提示
        boolean showRetry = error && state.getError() != AiError.NOT_CONFIGURED;
        aiRetryButton.setVisibility(showRetry ? View.VISIBLE : View.GONE);
    }

    /** 把 AiError 映射成用户能看懂的文案。 */
    private String errorText(AiError error, String message) {
        if (error == null) {
            return getString(R.string.ai_error_unknown, "unknown");
        }
        switch (error) {
            case NOT_CONFIGURED:
                return getString(R.string.ai_not_configured);
            case NETWORK:
                return getString(R.string.ai_error_network);
            case AUTH:
                return getString(R.string.ai_error_auth);
            case RATE_LIMIT:
                return getString(R.string.ai_error_rate_limit);
            case SERVER:
                return getString(R.string.ai_error_server);
            case EMPTY:
                return getString(R.string.ai_error_empty);
            case INVALID_RESPONSE:
            case UNKNOWN:
            default:
                return getString(R.string.ai_error_unknown,
                        message == null || message.isEmpty() ? error.name() : message);
        }
    }

    private void shareResult() {
        String categoryLabel = getString(BmiUiMapper.labelRes(category));
        String text = getString(R.string.share_text_format, bmi, categoryLabel, currentAdvice);
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_TEXT, text);
        startActivity(Intent.createChooser(send, getString(R.string.share_chooser)));
    }

    private void copyResult() {
        String categoryLabel = getString(BmiUiMapper.labelRes(category));
        String text = getString(R.string.share_text_format, bmi, categoryLabel, currentAdvice);
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            clipboard.setPrimaryClip(ClipData.newPlainText(getString(R.string.app_name), text));
            Toast.makeText(this, R.string.copy_done, Toast.LENGTH_SHORT).show();
        }
    }

    /** 当前 App 是否中文；用于决定 AI 提示词和返回语言。 */
    private boolean isChinese() {
        return getResources().getConfiguration().getLocales()
                .get(0).getLanguage().startsWith("zh");
    }
}
