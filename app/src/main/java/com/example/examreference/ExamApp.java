package com.example.examreference;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;

import com.example.examreference.data.PrefsHelper;

/**
 * 自定义 Application：进程启动时恢复深色模式设置。
 *
 * <p>知识点：
 * <ul>
 *   <li>Application 是整个 App 最先创建的对象，适合做全局初始化；</li>
 *   <li>必须在任何 Activity 创建之前调用 AppCompatDelegate.setDefaultNightMode，
 *       否则界面会先按旧模式渲染再闪一下；</li>
 *   <li>Manifest 里通过 android:name=".ExamApp" 指定本类。</li>
 * </ul>
 *
 * <p>为什么不在每个 Activity 的 onCreate 里设置？
 * 那样每个页面都要重复代码，而且切换时容易闪屏；放 Application 最省事。
 */
public class ExamApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        PrefsHelper prefs = new PrefsHelper(this);
        if (prefs.hasNightMode()) {
            int mode = prefs.getNightMode();
            // 只接受 AppCompat 认识的三种模式，避免脏数据导致异常
            if (mode == AppCompatDelegate.MODE_NIGHT_NO
                    || mode == AppCompatDelegate.MODE_NIGHT_YES
                    || mode == AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM) {
                AppCompatDelegate.setDefaultNightMode(mode);
            }
        }
    }
}
