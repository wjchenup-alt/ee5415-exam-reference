package com.example.examreference.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

import com.example.examreference.BuildConfig;
import com.example.examreference.R;

/**
 * 所有 Activity 的基类：统一 ActionBar + 溢出菜单（语言/设置/关于）。
 *
 * <p>知识点：
 * <ul>
 *   <li>继承可以消除重复代码：每个页面都需要“设置/关于/语言”，
 *       写在 BaseActivity 里，子类只关注自己的业务；</li>
 *   <li>AppCompatDelegate.setApplicationLocales 是“按应用设置语言”的官方推荐方式：
 *       API 33+ 交给系统 per-app language，API 24~32 由 AppCompat 自己保存；
 *       调用后 Activity 会自动重建，所以不需要手动 recreate()；</li>
 *   <li>android.R.id.home 是 ActionBar 左上角返回箭头；统一在基类处理。</li>
 * </ul>
 *
 * <p>考试改题：如果不想用 ActionBar，可以把主题改成 NoActionBar，
 * 在每个布局里加 MaterialToolbar，然后 setSupportActionBar(toolbar)。
 * 本工程为了代码最少，直接用主题自带的 DarkActionBar。
 */
public abstract class BaseActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    /** 设置标题和返回箭头。子类在 setContentView 之后调用。 */
    protected void setupActionBar(int titleRes, boolean showUpButton) {
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle(titleRes);
            actionBar.setDisplayHomeAsUpEnabled(showUpButton);
        }
    }

    /** 所有页面都有语言/设置/关于三个菜单项。 */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_base, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        // ActionBar 左上角返回箭头
        if (id == android.R.id.home) {
            finish();
            return true;
        }
        // 语言子菜单
        if (id == R.id.action_language_en) {
            setAppLanguage("en");
            return true;
        }
        if (id == R.id.action_language_zh) {
            setAppLanguage("zh-CN");
            return true;
        }
        // 设置 / 关于
        if (id == R.id.action_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        }
        if (id == R.id.action_about) {
            showAboutDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * 切换应用语言。
     * 注意：调用后当前 Activity 会自动重建，布局/文案会从对应 values-xx 重新加载。
     */
    protected void setAppLanguage(String languageTag) {
        AppCompatDelegate.setApplicationLocales(
                LocaleListCompat.forLanguageTags(languageTag));
    }

    /** 关于对话框：所有页面共用。 */
    protected void showAboutDialog() {
        String message = getString(R.string.settings_about_message)
                + "\n\n"
                + getString(R.string.settings_version_format, BuildConfig.VERSION_NAME);
        new AlertDialog.Builder(this)
                .setTitle(R.string.settings_about_title)
                .setMessage(message)
                .setPositiveButton(R.string.dialog_ok, null)
                .show();
    }
}
