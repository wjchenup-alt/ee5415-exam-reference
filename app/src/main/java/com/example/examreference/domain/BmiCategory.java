package com.example.examreference.domain;

/**
 * BMI 分类。
 *
 * <p>只放业务分类，不引用 R.string / R.color：
 * 这样 domain 层是纯 Java，可以在普通 JVM 单元测试里直接跑，
 * 不需要 Android 模拟器。文案/颜色由 {@code ui.BmiUiMapper} 负责映射。
 *
 * <p>考试改题：如果题目改成“成人 WHO 标准”（<25 正常、25~29.9 超重、≥30 肥胖），
 * 只需要改 {@link BmiCalculator#category(double)} 的阈值，
 * 枚举本身不用动。
 */
public enum BmiCategory {
    /** 偏瘦：BMI < 18.5 */
    UNDERWEIGHT,
    /** 正常：18.5 ≤ BMI < 23.0（WHO 西太平洋区标准） */
    NORMAL,
    /** 超重：23.0 ≤ BMI < 25.0 */
    OVERWEIGHT,
    /** 肥胖：BMI ≥ 25.0 */
    OBESE
}
