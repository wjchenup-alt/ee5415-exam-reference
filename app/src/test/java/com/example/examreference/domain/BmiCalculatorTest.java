package com.example.examreference.domain;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * BMI 计算的纯 JVM 单元测试（不需要模拟器）。
 *
 * <p>运行方式：
 * <pre>
 *   Windows:  .\gradlew.bat testDebugUnitTest
 *   macOS/Linux: ./gradlew testDebugUnitTest
 * </pre>
 *
 * <p>知识点：把公式/阈值放在纯 Java 类里，就能这样快速验证；
 * 如果逻辑写在 Activity 里，就只能跑 instrumentation test，慢很多。
 */
public class BmiCalculatorTest {

    @Test
    public void normalWeightCalculation() {
        // 170 cm, 65 kg → 22.49
        double bmi = BmiCalculator.calculate(170, 65);
        assertEquals(22.49, bmi, 0.01);
        assertEquals(BmiCategory.NORMAL, BmiCalculator.category(bmi));
    }

    @Test
    public void underweightBoundary() {
        assertEquals(BmiCategory.UNDERWEIGHT, BmiCalculator.category(18.49));
        assertEquals(BmiCategory.NORMAL, BmiCalculator.category(18.5));
    }

    @Test
    public void overweightBoundary() {
        assertEquals(BmiCategory.NORMAL, BmiCalculator.category(22.99));
        assertEquals(BmiCategory.OVERWEIGHT, BmiCalculator.category(23.0));
        assertEquals(BmiCategory.OVERWEIGHT, BmiCalculator.category(24.99));
        assertEquals(BmiCategory.OBESE, BmiCalculator.category(25.0));
    }

    @Test
    public void zeroHeightIsSafe() {
        assertEquals(0, BmiCalculator.calculate(0, 65), 0.0001);
    }

    @Test
    public void validationRanges() {
        assertTrue(BmiCalculator.isValidHeight(170));
        assertFalse(BmiCalculator.isValidHeight(49));
        assertTrue(BmiCalculator.isValidWeight(65));
        assertFalse(BmiCalculator.isValidWeight(301));
        assertTrue(BmiCalculator.isValidAge(30));
        assertFalse(BmiCalculator.isValidAge(0));
    }
}
