package com.example.examreference.domain;

/**
 * 一次 BMI 计算所需的输入（不可变值对象）。
 *
 * <p>知识点：把“一组相关的数据”封装成一个对象，比在 Activity 里传
 * 4 个分散的 double/int/String 更清晰，也更方便在 Intent/ViewModel 之间传递。
 *
 * <p>本类故意保持不可变（所有字段 final、只有 getter），
 * 这样在多线程/旋转屏幕时不会出现“一半新值一半旧值”的问题。
 */
public final class BmiInput {

    private final double heightCm;
    private final double weightKg;
    private final int age;
    private final Gender gender;

    public BmiInput(double heightCm, double weightKg, int age, Gender gender) {
        this.heightCm = heightCm;
        this.weightKg = weightKg;
        this.age = age;
        this.gender = gender == null ? Gender.MALE : gender;
    }

    public double getHeightCm() {
        return heightCm;
    }

    public double getWeightKg() {
        return weightKg;
    }

    public int getAge() {
        return age;
    }

    public Gender getGender() {
        return gender;
    }
}
