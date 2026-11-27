package com.example.examreference.domain;

/**
 * 一条 BMI 历史记录（对应 SQLite 表 bmi_records 的一行）。
 *
 * <p>知识点：
 * <ul>
 *   <li>数据库表的一行 → 一个 Java 对象（POJO），Repository 负责转换；</li>
 *   <li>id 是数据库自增主键，新增时先为 0，查询出来后才有值；</li>
 *   <li>dateKey 用 "yyyy-MM-dd" 字符串，天然可按字典序排序，
 *       也方便和 UNIQUE 约束配合实现“一天一条”。</li>
 * </ul>
 *
 * <p>考试改题：如果历史记录还要存“备注/心情”，在这里加字段，
 * 同步改 HistoryDbHelper 的建表 SQL、HistoryRepository 的读写列即可。
 */
public final class BmiRecord {

    private final long id;
    private final String dateKey;
    private final double bmi;
    private final double heightCm;
    private final double weightKg;
    private final int age;
    private final Gender gender;
    private final BmiCategory category;
    private final long updatedAt;

    public BmiRecord(long id,
                     String dateKey,
                     double bmi,
                     double heightCm,
                     double weightKg,
                     int age,
                     Gender gender,
                     BmiCategory category,
                     long updatedAt) {
        this.id = id;
        this.dateKey = dateKey;
        this.bmi = bmi;
        this.heightCm = heightCm;
        this.weightKg = weightKg;
        this.age = age;
        this.gender = gender;
        this.category = category;
        this.updatedAt = updatedAt;
    }

    public long getId() {
        return id;
    }

    public String getDateKey() {
        return dateKey;
    }

    public double getBmi() {
        return bmi;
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

    public BmiCategory getCategory() {
        return category;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }
}
