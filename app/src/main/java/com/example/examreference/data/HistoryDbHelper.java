package com.example.examreference.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * SQLite 建库/建表（SQLiteOpenHelper）。
 *
 * <p>知识点：
 * <ul>
 *   <li>SQLiteOpenHelper 负责“数据库不存在时创建、版本升级时迁移”；</li>
 *   <li>数据库名和版本号一旦发布就不要随便改；改表结构时版本号 +1，
 *       并在 onUpgrade 里写迁移 SQL；</li>
 *   <li>本工程是参考 App，onUpgrade 直接删表重建（会丢数据）；
 *       真实项目应写 ALTER TABLE 迁移。</li>
 * </ul>
 *
 * <p>表设计要点：
 * <ul>
 *   <li>record_date 加 UNIQUE：一天只能有一条，配合
 *       insertWithOnConflict(CONFLICT_REPLACE) 实现“当天覆盖为最新”；</li>
 *   <li>gender 存 "MALE"/"FEMALE" 这种稳定的枚举名，不存“男/女”，
 *       否则切换语言后旧数据无法解析；</li>
 *   <li>category 也存枚举名，展示时再映射成当前语言的文案。</li>
 * </ul>
 */
public final class HistoryDbHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "exam_reference.db";
    public static final int DB_VERSION = 1;
    public static final String TABLE = "bmi_records";

    public static final String COL_ID = "_id";
    public static final String COL_DATE = "record_date";
    public static final String COL_BMI = "bmi";
    public static final String COL_HEIGHT = "height_cm";
    public static final String COL_WEIGHT = "weight_kg";
    public static final String COL_AGE = "age";
    public static final String COL_GENDER = "gender";
    public static final String COL_CATEGORY = "category";
    public static final String COL_UPDATED_AT = "updated_at";

    private static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_DATE + " TEXT NOT NULL UNIQUE, " +
                    COL_BMI + " REAL NOT NULL, " +
                    COL_HEIGHT + " REAL NOT NULL, " +
                    COL_WEIGHT + " REAL NOT NULL, " +
                    COL_AGE + " INTEGER NOT NULL, " +
                    COL_GENDER + " TEXT NOT NULL, " +
                    COL_CATEGORY + " TEXT NOT NULL, " +
                    COL_UPDATED_AT + " INTEGER NOT NULL" +
                    ")";

    public HistoryDbHelper(Context context) {
        // 用 ApplicationContext，避免 Activity 泄漏
        super(context.getApplicationContext(), DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // 参考工程：升级直接重建表。真实项目请写 ALTER TABLE 并保留用户数据。
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    @Override
    public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }
}
