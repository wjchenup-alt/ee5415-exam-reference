package com.example.examreference.ui;

import android.content.res.Configuration;
import android.os.Bundle;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.os.LocaleListCompat;

import com.example.examreference.BuildConfig;
import com.example.examreference.R;
import com.example.examreference.data.HistoryRepository;
import com.example.examreference.data.PrefsHelper;

import java.util.Locale;

/**
 * 设置页：中英文切换、深色模式、清空历史、关于。
 *
 * <p>本页覆盖：
 * <ul>
 *   <li>AppCompat 的 per-app language：
 *       AppCompatDelegate.setApplicationLocales(LocaleListCompat...)，
 *       切换后 Activity 自动重建，文案从 values-zh-rCN 重新加载；</li>
 *   <li>DayNight 深色模式：
 *       AppCompatDelegate.setDefaultNightMode(MODE_NIGHT_YES/NO)，
 *       再配合 Application 在启动时恢复；</li>
 *   <li>SharedPreferences 保存设置；</li>
 *   <li>AlertDialog 确认清空 SQLite 数据；</li>
 *   <li>BuildConfig.VERSION_NAME 显示版本号。</li>
 * </ul>
 *
 * <p>考试改题：
 * <ul>
 *   <li>加一个“字号大小”设置：在 PrefsHelper 加 key，
 *       这里加 SeekBar，Activity 里根据值 setTextSize；</li>
 *   <li>加“关于”页面：把 showAboutDialog() 换成 startActivity(AboutActivity)。</li>
 * </ul>
 */
public class SettingsActivity extends BaseActivity {

    private RadioGroup languageGroup;
    private RadioButton languageEnglishRadio;
    private RadioButton languageChineseRadio;
    private SwitchCompat darkModeSwitch;

    private PrefsHelper prefs;
    private HistoryRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        setupActionBar(R.string.settings_title, true);

        prefs = new PrefsHelper(this);
        repository = HistoryRepository.getInstance(this);

        languageGroup = findViewById(R.id.languageGroup);
        languageEnglishRadio = findViewById(R.id.languageEnglishRadio);
        languageChineseRadio = findViewById(R.id.languageChineseRadio);
        darkModeSwitch = findViewById(R.id.darkModeSwitch);

        TextView versionText = findViewById(R.id.versionText);
        versionText.setText(getString(R.string.settings_version_format, BuildConfig.VERSION_NAME));

        // 先同步当前状态，再挂监听器，避免初始化时误触发切换
        syncLanguageRadio();
        syncDarkModeSwitch();
        setupListeners();
    }

    /** 根据当前 App 语言勾选 English / 中文。 */
    private void syncLanguageRadio() {
        LocaleListCompat locales = AppCompatDelegate.getApplicationLocales();
        Locale locale = locales.isEmpty() ? null : locales.get(0);
        String language = locale == null
                ? Locale.getDefault().getLanguage()
                : locale.getLanguage();
        boolean chinese = language != null && language.startsWith("zh");
        languageChineseRadio.setChecked(chinese);
        languageEnglishRadio.setChecked(!chinese);
    }

    /** 根据当前夜间模式同步开关。 */
    private void syncDarkModeSwitch() {
        int nightMode = getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;
        darkModeSwitch.setChecked(nightMode == Configuration.UI_MODE_NIGHT_YES);
    }

    private void setupListeners() {
        languageGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.languageChineseRadio) {
                setAppLanguage("zh-CN");
            } else if (checkedId == R.id.languageEnglishRadio) {
                setAppLanguage("en");
            }
        });

        darkModeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            int mode = isChecked
                    ? AppCompatDelegate.MODE_NIGHT_YES
                    : AppCompatDelegate.MODE_NIGHT_NO;
            prefs.setNightMode(mode);
            // 立即生效；Activity 会自动重建，下次启动由 ExamApp 恢复
            AppCompatDelegate.setDefaultNightMode(mode);
        });

        findViewById(R.id.clearHistoryButton).setOnClickListener(v -> confirmClearHistory());
        findViewById(R.id.aboutButton).setOnClickListener(v -> showAboutDialog());
    }

    private void confirmClearHistory() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.settings_clear_title)
                .setMessage(R.string.settings_clear_message)
                .setPositiveButton(R.string.dialog_ok, (dialog, which) ->
                        repository.clearAll(
                                rows -> Toast.makeText(this,
                                        R.string.settings_cleared, Toast.LENGTH_SHORT).show(),
                                e -> Toast.makeText(this,
                                        safeMessage(e), Toast.LENGTH_LONG).show()))
                .setNegativeButton(R.string.dialog_cancel, null)
                .show();
    }

    private static String safeMessage(Exception e) {
        String message = e.getMessage();
        return message == null || message.isEmpty() ? e.getClass().getSimpleName() : message;
    }
}
