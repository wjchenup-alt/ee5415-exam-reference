package com.example.examreference.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.examreference.R;
import com.example.examreference.domain.BmiRecord;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 历史列表的 RecyclerView.Adapter。
 *
 * <p>RecyclerView 的三个必写方法（考试常考）：
 * <ol>
 *   <li>onCreateViewHolder：把 item XML 变成 ViewHolder（只调用一次/复用）；</li>
 *   <li>onBindViewHolder：把第 position 条数据填到 ViewHolder 上（滚动时复用）；</li>
 *   <li>getItemCount：一共多少条。</li>
 * </ol>
 *
 * <p>简化说明：本工程数据量很小，用 notifyDataSetChanged() 足够。
 * 真实项目建议用 DiffUtil / ListAdapter，避免整表刷新。
 *
 * <p>考试改题：改 item_history_record.xml 加字段后，
 * 在 ViewHolder 里 findViewById，再在 onBindViewHolder 里 setText 即可。
 */
public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {

    /** 删除按钮回调：把“哪一条”交给 Activity 弹确认框。 */
    public interface OnDeleteListener {
        void onDelete(BmiRecord record);
    }

    private final List<BmiRecord> items = new ArrayList<>();
    private final OnDeleteListener deleteListener;

    public HistoryAdapter(OnDeleteListener deleteListener) {
        this.deleteListener = deleteListener;
    }

    /** 用新列表替换旧数据；传进来的顺序就是显示顺序。 */
    public void setRecords(List<BmiRecord> records) {
        items.clear();
        if (records != null) {
            items.addAll(records);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history_record, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BmiRecord record = items.get(position);
        Context context = holder.itemView.getContext();
        int color = ContextCompat.getColor(context, BmiUiMapper.colorRes(record.getCategory()));

        holder.recordDate.setText(record.getDateKey());
        holder.recordDetail.setText(context.getString(
                R.string.record_detail_format,
                record.getWeightKg(),
                record.getHeightCm()));
        holder.recordCategory.setText(BmiUiMapper.labelRes(record.getCategory()));
        holder.recordCategory.setTextColor(color);
        holder.recordDot.setTextColor(color);
        holder.recordBmi.setText(String.format(Locale.US, "%.2f", record.getBmi()));

        holder.deleteButton.setOnClickListener(v -> {
            if (deleteListener != null) {
                deleteListener.onDelete(record);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static final class ViewHolder extends RecyclerView.ViewHolder {
        final TextView recordDot;
        final TextView recordDate;
        final TextView recordDetail;
        final TextView recordCategory;
        final TextView recordBmi;
        final ImageButton deleteButton;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            recordDot = itemView.findViewById(R.id.recordDot);
            recordDate = itemView.findViewById(R.id.recordDate);
            recordDetail = itemView.findViewById(R.id.recordDetail);
            recordCategory = itemView.findViewById(R.id.recordCategory);
            recordBmi = itemView.findViewById(R.id.recordBmi);
            deleteButton = itemView.findViewById(R.id.deleteButton);
        }
    }
}
