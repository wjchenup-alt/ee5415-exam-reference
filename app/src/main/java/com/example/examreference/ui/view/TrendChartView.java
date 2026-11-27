package com.example.examreference.ui.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;

import androidx.core.content.ContextCompat;

import com.example.examreference.R;
import com.example.examreference.domain.BmiRecord;
import com.example.examreference.ui.BmiUiMapper;
import com.example.examreference.util.DateUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * 自定义 View：用 Canvas 画 BMI 折线图（不依赖任何图表库）。
 *
 * <p>自定义 View 的三步（考试常考）：
 * <ol>
 *   <li>写构造方法（至少 Context / Context+AttributeSet 两个，供 XML 使用）；</li>
 *   <li>在 onMeasure / onDraw 里画内容；本 View 高度由 XML 固定，不用重写 onMeasure；</li>
 *   <li>提供 setRecords() 这样的公开方法，让 Activity 把数据传进来。</li>
 * </ol>
 *
 * <p>坐标换算：
 * <pre>
 *   x = left + (right - left) * i / (n - 1)
 *   y = bottom - (bmi - min) / (max - min) * (bottom - top)
 * </pre>
 * 注意 canvas 的 y 轴向下：BMI 越大，y 越小（越靠上）。
 *
 * <p>考试改题：
 * <ul>
 *   <li>改成柱状图：把 linePath 换成 drawRect，每个点画一根柱子；</li>
 *   <li>改成双折线：再加一个 Paint 和一组 Path，数据源加一个 List；</li>
 *   <li>颜色跟随深色模式：已经通过 values-night/colors.xml 自动切换。</li>
 * </ul>
 */
public class TrendChartView extends View {

    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pointPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint emptyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Path linePath = new Path();
    private final Path fillPath = new Path();
    private final List<BmiRecord> records = new ArrayList<>();

    public TrendChartView(Context context) {
        this(context, null);
    }

    public TrendChartView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public TrendChartView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initPaints();
    }

    private void initPaints() {
        gridPaint.setStyle(Paint.Style.STROKE);
        gridPaint.setStrokeWidth(dp(1));
        gridPaint.setColor(ContextCompat.getColor(getContext(), R.color.chart_grid));

        textPaint.setTextSize(sp(10));
        textPaint.setColor(ContextCompat.getColor(getContext(), R.color.chart_text));

        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeWidth(dp(2.5f));
        linePaint.setStrokeCap(Paint.Cap.ROUND);
        linePaint.setStrokeJoin(Paint.Join.ROUND);
        linePaint.setColor(ContextCompat.getColor(getContext(), R.color.chart_line));

        fillPaint.setStyle(Paint.Style.FILL);
        fillPaint.setColor(ContextCompat.getColor(getContext(), R.color.chart_fill));

        pointPaint.setStyle(Paint.Style.FILL);

        emptyPaint.setTextSize(sp(13));
        emptyPaint.setTextAlign(Paint.Align.CENTER);
        emptyPaint.setColor(ContextCompat.getColor(getContext(), R.color.chart_text));
    }

    /**
     * 更新数据。会复制一份并按日期升序排序，
     * 这样调用方传什么顺序都不会画错。
     */
    public void setRecords(List<BmiRecord> newRecords) {
        records.clear();
        if (newRecords != null) {
            records.addAll(newRecords);
        }
        Collections.sort(records, (a, b) -> a.getDateKey().compareTo(b.getDateKey()));
        invalidate(); // 请求重绘 → 系统会回调 onDraw
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (records.isEmpty()) {
            // 空状态：居中画一行“暂无记录”
            float centerY = getHeight() / 2f - (emptyPaint.ascent() + emptyPaint.descent()) / 2f;
            canvas.drawText(getContext().getString(R.string.chart_empty),
                    getWidth() / 2f, centerY, emptyPaint);
            return;
        }

        // 图表区域：左边留出 Y 轴文字，底部留出日期文字
        float left = dp(44);
        float top = dp(18);
        float right = getWidth() - dp(16);
        float bottom = getHeight() - dp(30);
        if (right <= left || bottom <= top) {
            return; // 控件太小，避免除零/坐标翻转
        }

        // 1. 计算 Y 轴范围（上下留 20% 余量，避免点贴边）
        double min = Double.MAX_VALUE;
        double max = -Double.MAX_VALUE;
        for (BmiRecord record : records) {
            min = Math.min(min, record.getBmi());
            max = Math.max(max, record.getBmi());
        }
        double padding = Math.max(0.5, (max - min) * 0.2);
        min -= padding;
        max += padding;
        if (max - min < 0.1) {
            max += 0.5;
            min -= 0.5;
        }

        // 2. 画水平网格 + Y 轴刻度
        int gridCount = 4;
        textPaint.setTextAlign(Paint.Align.RIGHT);
        for (int i = 0; i <= gridCount; i++) {
            float y = bottom - (bottom - top) * i / gridCount;
            canvas.drawLine(left, y, right, y, gridPaint);
            double value = min + (max - min) * i / gridCount;
            canvas.drawText(String.format(Locale.US, "%.1f", value),
                    left - dp(6), y + dp(4), textPaint);
        }

        // 3. 计算每个点的坐标
        int count = records.size();
        float[] xs = new float[count];
        float[] ys = new float[count];
        linePath.reset();
        for (int i = 0; i < count; i++) {
            float x = count == 1
                    ? (left + right) / 2f
                    : left + (right - left) * i / (count - 1);
            double value = records.get(i).getBmi();
            float y = bottom - (float) ((value - min) / (max - min)) * (bottom - top);
            xs[i] = x;
            ys[i] = y;
            if (i == 0) {
                linePath.moveTo(x, y);
            } else {
                linePath.lineTo(x, y);
            }
        }

        // 4. 曲线下方的半透明填充（只有两个点以上才画）
        if (count >= 2) {
            fillPath.set(linePath);
            fillPath.lineTo(xs[count - 1], bottom);
            fillPath.lineTo(xs[0], bottom);
            fillPath.close();
            canvas.drawPath(fillPath, fillPaint);
        }

        // 5. 画折线和每个数据点（点按 BMI 分类着色）
        canvas.drawPath(linePath, linePaint);
        for (int i = 0; i < count; i++) {
            pointPaint.setColor(ContextCompat.getColor(
                    getContext(), BmiUiMapper.colorRes(records.get(i).getCategory())));
            canvas.drawCircle(xs[i], ys[i], dp(4), pointPaint);
        }

        // 6. 画 X 轴日期：第一个、中间、最后一个（去重）
        textPaint.setTextAlign(Paint.Align.CENTER);
        int middle = count / 2;
        int lastDrawn = -1;
        int[] candidates = {0, middle, count - 1};
        for (int index : candidates) {
            if (index == lastDrawn || index < 0) {
                continue;
            }
            lastDrawn = index;
            String label = DateUtils.displayMonthDay(records.get(index).getDateKey());
            canvas.drawText(label, xs[index], bottom + dp(18), textPaint);
        }
    }

    private float dp(float value) {
        return TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics());
    }

    private float sp(float value) {
        return TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP, value, getResources().getDisplayMetrics());
    }
}
