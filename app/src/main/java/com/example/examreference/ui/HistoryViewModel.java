package com.example.examreference.ui;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.examreference.R;
import com.example.examreference.data.HistoryRepository;
import com.example.examreference.domain.BmiRecord;
import com.example.examreference.util.Event;

import java.util.List;

/**
 * 历史页的 ViewModel：把 Repository 的异步结果转成 LiveData。
 *
 * <p>知识点：
 * <ul>
 *   <li>AndroidViewModel 持有 Application，可以拿 Context 创建 Repository；</li>
 *   <li>Activity 只 observe，不直接碰 SQLite；</li>
 *   <li>Toast 这类“一次性事件”用 {@link Event} 包装，旋转后不会重复弹；</li>
 *   <li>删除/清空/示例数据完成后统一 reload()，保证列表和图表同步。</li>
 * </ul>
 *
 * <p>考试改题：如果要按 7 天/30 天过滤，在这里的 load() 里对 list 做筛选，
 * 或者给 Repository 的 getAll 增加 WHERE 条件即可。
 */
public class HistoryViewModel extends AndroidViewModel {

    private final HistoryRepository repository;

    private final MutableLiveData<List<BmiRecord>> records = new MutableLiveData<>();
    private final MutableLiveData<Event<Integer>> message = new MutableLiveData<>();
    private final MutableLiveData<Event<String>> error = new MutableLiveData<>();

    public HistoryViewModel(@NonNull Application application) {
        super(application);
        repository = HistoryRepository.getInstance(application);
    }

    public LiveData<List<BmiRecord>> getRecords() {
        return records;
    }

    public LiveData<Event<Integer>> getMessage() {
        return message;
    }

    public LiveData<Event<String>> getError() {
        return error;
    }

    /** 查询全部记录（回调在 Repository 里已切回主线程）。 */
    public void load() {
        repository.getAll(
                records::setValue,
                e -> error.setValue(new Event<>(safeMessage(e)))
        );
    }

    public void delete(long id) {
        repository.delete(id,
                rows -> {
                    message.setValue(new Event<>(R.string.history_deleted));
                    load();
                },
                e -> error.setValue(new Event<>(safeMessage(e))));
    }

    public void clearAll() {
        repository.clearAll(
                rows -> {
                    message.setValue(new Event<>(R.string.history_cleared));
                    load();
                },
                e -> error.setValue(new Event<>(safeMessage(e))));
    }

    public void insertSamples() {
        repository.insertSamples(
                inserted -> {
                    message.setValue(new Event<>(R.string.history_sample_added));
                    load();
                },
                e -> error.setValue(new Event<>(safeMessage(e))));
    }

    private static String safeMessage(Exception e) {
        String message = e.getMessage();
        return message == null || message.isEmpty() ? e.getClass().getSimpleName() : message;
    }
}
