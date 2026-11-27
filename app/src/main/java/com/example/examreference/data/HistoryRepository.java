package com.example.examreference.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Handler;
import android.os.Looper;

import com.example.examreference.domain.BmiCalculator;
import com.example.examreference.domain.BmiCategory;
import com.example.examreference.domain.BmiRecord;
import com.example.examreference.domain.Gender;
import com.example.examreference.util.DateUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * BMI 历史记录的 SQLite 访问层。
 *
 * <p>为什么要有 Repository？
 * <ul>
 *   <li>Activity/ViewModel 只关心“插入成功/查到列表”，不关心 SQL；</li>
 *   <li>数据库读写放到单线程 Executor，避免在主线程做 IO 导致卡顿/ANR；</li>
 *   <li>结果通过 Handler 切回主线程再回调，UI 层可以直接更新控件。</li>
 * </ul>
 *
 * <p>线程模型（考试常问）：
 * <pre>
 *   主线程：调用 insert()/getAll()
 *      ↓ executor.execute(...)
 *   后台单线程：SQLite 读写
 *      ↓ mainHandler.post(...)
 *   主线程：Callback.onSuccess(...) / onError(...)
 * </pre>
 *
 * <p>本类是应用级单例：整个 App 共用一个数据库连接和线程，
 * 不要在每个 Activity 里 new 一个。
 */
public final class HistoryRepository {

    /** 成功回调（在主线程执行）。 */
    public interface Callback<T> {
        void onSuccess(T result);
    }

    /** 失败回调（在主线程执行）。 */
    public interface ErrorCallback {
        void onError(Exception e);
    }

    private static volatile HistoryRepository instance;

    private final HistoryDbHelper dbHelper;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private HistoryRepository(Context context) {
        this.dbHelper = new HistoryDbHelper(context);
    }

    public static HistoryRepository getInstance(Context context) {
        if (instance == null) {
            synchronized (HistoryRepository.class) {
                if (instance == null) {
                    instance = new HistoryRepository(context.getApplicationContext());
                }
            }
        }
        return instance;
    }

    /**
     * 插入/覆盖一条记录。
     * record_date 有 UNIQUE 约束 + CONFLICT_REPLACE：同一天再次保存时会覆盖旧行。
     */
    public void insert(BmiRecord record, Callback<Long> callback, ErrorCallback errorCallback) {
        executor.execute(() -> {
            try {
                ContentValues values = toValues(record);
                SQLiteDatabase db = dbHelper.getWritableDatabase();
                long id = db.insertWithOnConflict(
                        HistoryDbHelper.TABLE,
                        null,
                        values,
                        SQLiteDatabase.CONFLICT_REPLACE
                );
                postSuccess(callback, id);
            } catch (Exception e) {
                postError(errorCallback, e);
            }
        });
    }

    /** 查询全部记录，按日期升序（图表从左到右）。 */
    public void getAll(Callback<List<BmiRecord>> callback, ErrorCallback errorCallback) {
        executor.execute(() -> {
            List<BmiRecord> records = new ArrayList<>();
            try {
                SQLiteDatabase db = dbHelper.getReadableDatabase();
                try (Cursor cursor = db.query(
                        HistoryDbHelper.TABLE,
                        null,
                        null,
                        null,
                        null,
                        null,
                        HistoryDbHelper.COL_DATE + " ASC")) {
                    while (cursor.moveToNext()) {
                        BmiRecord record = readRecord(cursor);
                        if (record != null) {
                            records.add(record);
                        }
                    }
                }
                postSuccess(callback, records);
            } catch (Exception e) {
                postError(errorCallback, e);
            }
        });
    }

    /** 按 id 删除一条。 */
    public void delete(long id, Callback<Integer> callback, ErrorCallback errorCallback) {
        executor.execute(() -> {
            try {
                SQLiteDatabase db = dbHelper.getWritableDatabase();
                int rows = db.delete(
                        HistoryDbHelper.TABLE,
                        HistoryDbHelper.COL_ID + " = ?",
                        new String[]{String.valueOf(id)}
                );
                postSuccess(callback, rows);
            } catch (Exception e) {
                postError(errorCallback, e);
            }
        });
    }

    /** 清空全部。 */
    public void clearAll(Callback<Integer> callback, ErrorCallback errorCallback) {
        executor.execute(() -> {
            try {
                SQLiteDatabase db = dbHelper.getWritableDatabase();
                int rows = db.delete(HistoryDbHelper.TABLE, null, null);
                postSuccess(callback, rows);
            } catch (Exception e) {
                postError(errorCallback, e);
            }
        });
    }

    /**
     * 插入 6 条示例数据（最近 28 天），方便没有手动输入时也能看到图表。
     * 用 CONFLICT_IGNORE：同一天已有真实记录时不覆盖。
     *
     * @return 实际插入的行数
     */
    public void insertSamples(Callback<Integer> callback, ErrorCallback errorCallback) {
        executor.execute(() -> {
            int inserted = 0;
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            db.beginTransaction();
            try {
                int[] daysAgo = {28, 23, 18, 13, 8, 3};
                double[] weights = {74.0, 72.0, 69.0, 68.0, 66.0, 65.0};
                for (int i = 0; i < daysAgo.length; i++) {
                    String dateKey = DateUtils.keyForDaysAgo(daysAgo[i]);
                    double bmi = BmiCalculator.calculate(170, weights[i]);
                    BmiRecord record = new BmiRecord(
                            0,
                            dateKey,
                            bmi,
                            170,
                            weights[i],
                            30,
                            Gender.MALE,
                            BmiCalculator.category(bmi),
                            System.currentTimeMillis()
                    );
                    long id = db.insertWithOnConflict(
                            HistoryDbHelper.TABLE,
                            null,
                            toValues(record),
                            SQLiteDatabase.CONFLICT_IGNORE
                    );
                    if (id != -1) {
                        inserted++;
                    }
                }
                db.setTransactionSuccessful();
                postSuccess(callback, inserted);
            } catch (Exception e) {
                postError(errorCallback, e);
            } finally {
                db.endTransaction();
            }
        });
    }

    // ========================================================================
    // 下面是把对象 ↔ 数据库行互相转换的私有方法
    // ========================================================================

    private static ContentValues toValues(BmiRecord record) {
        ContentValues values = new ContentValues();
        values.put(HistoryDbHelper.COL_DATE, record.getDateKey());
        values.put(HistoryDbHelper.COL_BMI, record.getBmi());
        values.put(HistoryDbHelper.COL_HEIGHT, record.getHeightCm());
        values.put(HistoryDbHelper.COL_WEIGHT, record.getWeightKg());
        values.put(HistoryDbHelper.COL_AGE, record.getAge());
        values.put(HistoryDbHelper.COL_GENDER, record.getGender().name());
        values.put(HistoryDbHelper.COL_CATEGORY, record.getCategory().name());
        values.put(HistoryDbHelper.COL_UPDATED_AT, record.getUpdatedAt());
        return values;
    }

    private static BmiRecord readRecord(Cursor cursor) {
        try {
            long id = cursor.getLong(cursor.getColumnIndexOrThrow(HistoryDbHelper.COL_ID));
            String dateKey = cursor.getString(cursor.getColumnIndexOrThrow(HistoryDbHelper.COL_DATE));
            double bmi = cursor.getDouble(cursor.getColumnIndexOrThrow(HistoryDbHelper.COL_BMI));
            double height = cursor.getDouble(cursor.getColumnIndexOrThrow(HistoryDbHelper.COL_HEIGHT));
            double weight = cursor.getDouble(cursor.getColumnIndexOrThrow(HistoryDbHelper.COL_WEIGHT));
            int age = cursor.getInt(cursor.getColumnIndexOrThrow(HistoryDbHelper.COL_AGE));
            Gender gender = Gender.fromStorage(
                    cursor.getString(cursor.getColumnIndexOrThrow(HistoryDbHelper.COL_GENDER)));
            String categoryName = cursor.getString(
                    cursor.getColumnIndexOrThrow(HistoryDbHelper.COL_CATEGORY));
            long updatedAt = cursor.getLong(
                    cursor.getColumnIndexOrThrow(HistoryDbHelper.COL_UPDATED_AT));

            if (dateKey == null || dateKey.isEmpty() || height <= 0 || weight <= 0) {
                return null; // 跳过脏数据
            }
            BmiCategory category;
            try {
                category = BmiCategory.valueOf(categoryName);
            } catch (Exception e) {
                category = BmiCalculator.category(bmi); // 旧数据兜底
            }
            return new BmiRecord(id, dateKey, bmi, height, weight, age, gender, category, updatedAt);
        } catch (Exception e) {
            return null; // 单行解析失败不影响整个列表
        }
    }

    private <T> void postSuccess(Callback<T> callback, T result) {
        if (callback != null) {
            mainHandler.post(() -> callback.onSuccess(result));
        }
    }

    private void postError(ErrorCallback callback, Exception e) {
        if (callback != null) {
            mainHandler.post(() -> callback.onError(e));
        }
    }
}
