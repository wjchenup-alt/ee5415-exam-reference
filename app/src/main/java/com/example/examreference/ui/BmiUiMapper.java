package com.example.examreference.ui;

import com.example.examreference.R;
import com.example.examreference.domain.BmiCategory;
import com.example.examreference.domain.Gender;

/**
 * 把 domain 层的枚举映射成 UI 资源（string / color）。
 *
 * <p>为什么要多这一层？
 * domain 层（BmiCategory/BmiCalculator）保持纯 Java，不 import R，
 * 这样才能在 JVM 单元测试里直接跑；所有“文案/颜色”这种 Android 资源
 * 集中放在这个 mapper 里。考试时改分类名称或颜色只需要动一处。
 */
public final class BmiUiMapper {

    private BmiUiMapper() {
        // 工具类
    }

    /** 分类 → 文案资源。 */
    public static int labelRes(BmiCategory category) {
        switch (category) {
            case UNDERWEIGHT:
                return R.string.category_underweight;
            case NORMAL:
                return R.string.category_normal;
            case OVERWEIGHT:
                return R.string.category_overweight;
            case OBESE:
            default:
                return R.string.category_obese;
        }
    }

    /** 分类 → 颜色资源（圆点、BMI 数字、分类文字都用它）。 */
    public static int colorRes(BmiCategory category) {
        switch (category) {
            case UNDERWEIGHT:
                return R.color.category_underweight;
            case NORMAL:
                return R.color.category_normal;
            case OVERWEIGHT:
                return R.color.category_overweight;
            case OBESE:
            default:
                return R.color.category_obese;
        }
    }

    /** 性别 → 文案资源。 */
    public static int genderLabelRes(Gender gender) {
        return gender == Gender.MALE ? R.string.gender_male : R.string.gender_female;
    }
}
