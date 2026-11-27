package com.example.examreference.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.examreference.domain.BmiCalculator;
import com.example.examreference.domain.BmiInput;
import com.example.examreference.domain.Gender;

/**
 * SharedPreferences 封装：记住上次输入 + 深色模式开关。
 *
 * <p>知识点：
 * <ul>
 *   <li>SharedPreferences 适合存少量键值对（设置、上次输入），
 *       不适合存大量结构化数据（那用 SQLite）；</li>
 *   <li>写入用 apply()（异步落盘，不阻塞主线程）；
 *       如果要求“写完后立刻读”或跨进程，才用 commit()；</li>
 *   <li>读取时一定要校验：用户可能改过文件、旧版本数据格式也可能不同，
 *       所以 loadInput() 用 BmiCalculator 的范围重新验证，非法就返回 null。</li>
 * </ul>
 *
 * <p>考试改题：如果要记住“单位（公制/英制）”，在这里加一个 KEY_UNIT，
 * 再在 MainActivity 的保存/回填处读写即可。
 */
public final class PrefsHelper {

    private static final String PREFS_NAME = "exam_reference_prefs";

    private static final String KEY_HEIGHT = "last_height_cm";
    private static final String KEY_WEIGHT = "last_weight_kg";
    private static final String KEY_AGE = "last_age_years";
    private static final String KEY_GENDER = "last_gender";
    private static final String KEY_NIGHT_MODE = "night_mode";

    private final SharedPreferences prefs;

    public PrefsHelper(Context context) {
        // 用 ApplicationContext，避免持有 Activity 造成内存泄漏
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    /** 保存一组合法输入；下一次打开 App 时自动回填。 */
    public void saveInput(BmiInput input) {
        if (input == null) {
            return;
        }
        prefs.edit()
                .putFloat(KEY_HEIGHT, (float) input.getHeightCm())
                .putFloat(KEY_WEIGHT, (float) input.getWeightKg())
                .putInt(KEY_AGE, input.getAge())
                .putString(KEY_GENDER, input.getGender().name())
                .apply(); // apply 异步写，不阻塞 UI
    }

    /**
     * 读取上次输入。
     *
     * @return 没存过、或存的值不合法时返回 null；调用方据此决定是否回填
     */
    public BmiInput loadInput() {
        if (!prefs.contains(KEY_HEIGHT) || !prefs.contains(KEY_WEIGHT)
                || !prefs.contains(KEY_AGE) || !prefs.contains(KEY_GENDER)) {
            return null;
        }
        float height = prefs.getFloat(KEY_HEIGHT, 0f);
        float weight = prefs.getFloat(KEY_WEIGHT, 0f);
        int age = prefs.getInt(KEY_AGE, 0);
        Gender gender = Gender.fromStorage(prefs.getString(KEY_GENDER, null));

        // 旧数据可能越界，重新校验后再回填，避免一打开就显示错误结果
        if (!BmiCalculator.isValidHeight(height)
                || !BmiCalculator.isValidWeight(weight)
                || !BmiCalculator.isValidAge(age)) {
            return null;
        }
        return new BmiInput(height, weight, age, gender);
    }

    public void setNightMode(int mode) {
        prefs.edit().putInt(KEY_NIGHT_MODE, mode).apply();
    }

    /** 没设置过时返回 -1，让 Application 决定是否使用系统默认。 */
    public int getNightMode() {
        return prefs.getInt(KEY_NIGHT_MODE, -1);
    }

    public boolean hasNightMode() {
        return prefs.contains(KEY_NIGHT_MODE);
    }
}
