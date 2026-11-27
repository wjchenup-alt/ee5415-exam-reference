package com.example.examreference.domain;

/**
 * 性别枚举。
 *
 * <p>知识点：为什么用 enum 而不是 int/boolean？
 * <ul>
 *   <li>可读性高：{@code Gender.MALE} 比 {@code 0} 清楚；</li>
 *   <li>存数据库时用 {@link #name()}（"MALE"/"FEMALE"），
 *       不存本地化后的“男/女”，否则切换语言后旧数据就对不上；</li>
 *   <li>解析时用 {@link #fromStorage(String)}，遇到脏数据回退到 MALE，
 *       避免 SQLite 里旧数据导致崩溃。</li>
 * </ul>
 *
 * <p>考试改题：如果题目要“其他/不愿透露”，在这里加一个枚举值，
 * 再在 activity_main.xml 的 RadioGroup 里加一个 MaterialRadioButton 即可。
 */
public enum Gender {

    MALE,
    FEMALE;

    /**
     * 从数据库/SharedPreferences 里存的字符串还原枚举。
     * 注意：valueOf 对 null/非法字符串会抛异常，这里必须捕获。
     */
    public static Gender fromStorage(String value) {
        if (value == null) {
            return MALE;
        }
        try {
            return valueOf(value);
        } catch (IllegalArgumentException e) {
            // 数据库里可能有旧版本或手工改坏的数据，回退到默认值而不是崩溃
            return MALE;
        }
    }
}
