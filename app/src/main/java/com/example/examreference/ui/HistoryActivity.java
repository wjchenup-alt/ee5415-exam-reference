package com.example.examreference.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.examreference.R;
import com.example.examreference.domain.BmiRecord;
import com.example.examreference.ui.view.TrendChartView;
import com.example.examreference.util.Event;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 历史页：RecyclerView 列表 + 自定义 Canvas 折线图 + 删除/清空。
 *
 * <p>本页覆盖：
 * <ul>
 *   <li>RecyclerView + Adapter + LinearLayoutManager 的完整用法；</li>
 *   <li>SQLite 查询结果通过 ViewModel/LiveData 自动刷新 UI；</li>
 *   <li>AlertDialog 做删除/清空二次确认；</li>
 *   <li>自定义 View setRecords() 更新图表；</li>
 *   <li>空状态切换（列表隐藏、提示显示）。</li>
 * </ul>
 *
 * <p>考试改题：
 * <ul>
 *   <li>只要列表不要图表：删掉 chart 卡片和 trendChart.setRecords(...)；</li>
 *   <li>要按 7/30 天过滤：在 ViewModel.load() 里筛选，或加 Range 参数；</li>
 *   <li>列表顺序反过来：Collections.reverse 那一行删掉即可。</li>
 * </ul>
 */
public class HistoryActivity extends BaseActivity {

    private RecyclerView historyRecyclerView;
    private TrendChartView trendChart;
    private TextView historyCountText;
    private TextView chartHint;
    private View emptyState;
    private HistoryAdapter adapter;
    private HistoryViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        setupActionBar(R.string.history_title, true);

        historyRecyclerView = findViewById(R.id.historyRecyclerView);
        trendChart = findViewById(R.id.trendChart);
        historyCountText = findViewById(R.id.historyCountText);
        chartHint = findViewById(R.id.chartHint);
        emptyState = findViewById(R.id.emptyState);

        // RecyclerView 三件套：LayoutManager + Adapter + setAdapter
        adapter = new HistoryAdapter(this::confirmDelete);
        historyRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        historyRecyclerView.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(HistoryViewModel.class);

        findViewById(R.id.sampleButton).setOnClickListener(v -> viewModel.insertSamples());
        findViewById(R.id.clearButton).setOnClickListener(v -> confirmClearAll());

        viewModel.getRecords().observe(this, this::render);
        viewModel.getMessage().observe(this, event -> {
            Integer messageRes = event.getContentIfNotHandled();
            if (messageRes != null) {
                Toast.makeText(this, messageRes, Toast.LENGTH_SHORT).show();
            }
        });
        viewModel.getError().observe(this, event -> {
            String message = event.getContentIfNotHandled();
            if (message != null) {
                Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            }
        });

        viewModel.load();
    }

    /** LiveData 每次变化：刷新数量、空状态、图表、列表。 */
    private void render(List<BmiRecord> records) {
        List<BmiRecord> safeList = records == null ? Collections.emptyList() : records;
        historyCountText.setText(getString(R.string.history_record_count, safeList.size()));

        boolean empty = safeList.isEmpty();
        emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
        historyRecyclerView.setVisibility(empty ? View.GONE : View.VISIBLE);
        chartHint.setVisibility(empty ? View.VISIBLE : View.GONE);

        // 图表按日期升序（从左到右）
        trendChart.setRecords(safeList);
        trendChart.setContentDescription(getString(R.string.chart_title)
                + ", " + getString(R.string.history_record_count, safeList.size()));

        // 列表按日期倒序：最新的在最上面
        List<BmiRecord> newestFirst = new ArrayList<>(safeList);
        Collections.reverse(newestFirst);
        adapter.setRecords(newestFirst);
    }

    /** 单条删除：先弹 AlertDialog，确认后再删。 */
    private void confirmDelete(BmiRecord record) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.history_delete_title)
                .setMessage(getString(R.string.history_delete_message, record.getDateKey()))
                .setPositiveButton(R.string.history_delete,
                        (dialog, which) -> viewModel.delete(record.getId()))
                .setNegativeButton(R.string.dialog_cancel, null)
                .show();
    }

    /** 清空全部：同样先确认。 */
    private void confirmClearAll() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.history_clear_title)
                .setMessage(R.string.history_clear_message)
                .setPositiveButton(R.string.dialog_ok,
                        (dialog, which) -> viewModel.clearAll())
                .setNegativeButton(R.string.dialog_cancel, null)
                .show();
    }
}
