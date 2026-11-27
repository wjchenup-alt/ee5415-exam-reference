package com.example.examreference.domain;

/**
 * BMI 计算与分类（纯 Java，无 Android 依赖）。
 *
 * <p>公式：BMI = 体重(kg) / 身高(m)²。
 * 例：170 cm、65 kg → 1.70 × 1.70 = 2.89 → 65 / 2.89 ≈ 22.49。
 *
 * <p>分类阈值采用课程作业里的 WHO 西太平洋区标准：
 * <pre>
 *   BMI &lt; 18.5          偏瘦
 *   18.5 ≤ BMI &lt; 23.0   正常
 *   23.0 ≤ BMI &lt; 25.0   超重
 *   BMI ≥ 25.0          肥胖
 * </pre>
 * 如果考试要求国际标准，把 23.0/25.0 改成 25.0/30.0 即可（见 category 方法）。
 *
 * <p>知识点：把计算逻辑从 Activity 里拆出来，既方便单元测试，
 * 也方便题目变化时只改一个文件。
 */
public final class BmiCalculator {

    // 输入范围：与 MainActivity 的校验保持一致
    public static final double MIN_HEIGHT_CM = 50;
    public static final double MAX_HEIGHT_CM = 250;
    public static final double MIN_WEIGHT_KG = 10;
    public static final double MAX_WEIGHT_KG = 300;
    public static final int MIN_AGE = 1;
    public static final int MAX_AGE = 120;

    private BmiCalculator() {
        // 工具类不需要实例化
    }

    /**
     * 计算 BMI。
     *
     * @param heightCm 身高（厘米）
     * @param weightKg 体重（千克）
     * @return BMI；如果身高 ≤ 0，返回 0 避免除零/无限大
     */
    public static double calculate(double heightCm, double weightKg) {
        if (heightCm <= 0) {
            return 0;
        }
        double heightM = heightCm / 100.0;
        return weightKg / (heightM * heightM);
    }

    /**
     * 根据 BMI 返回分类。
     *
     * <p>考试改题：只改这里的阈值即可，例如：
     * <pre>
     *   if (bmi &lt; 18.5) return UNDERWEIGHT;
     *   if (bmi &lt; 25.0) return NORMAL;     // 国际标准
     *   if (bmi &lt; 30.0) return OVERWEIGHT;
     *   return OBESE;
     * </pre>
     */
    public static BmiCategory category(double bmi) {
        if (bmi < 18.5) {
            return BmiCategory.UNDERWEIGHT;
        }
        if (bmi < 23.0) {
            return BmiCategory.NORMAL;
        }
        if (bmi < 25.0) {
            return BmiCategory.OVERWEIGHT;
        }
        return BmiCategory.OBESE;
    }

    public static boolean isValidHeight(double heightCm) {
        return heightCm >= MIN_HEIGHT_CM && heightCm <= MAX_HEIGHT_CM;
    }

    public static boolean isValidWeight(double weightKg) {
        return weightKg >= MIN_WEIGHT_KG && weightKg <= MAX_WEIGHT_KG;
    }

    public static boolean isValidAge(int age) {
        return age >= MIN_AGE && age <= MAX_AGE;
    }
}
