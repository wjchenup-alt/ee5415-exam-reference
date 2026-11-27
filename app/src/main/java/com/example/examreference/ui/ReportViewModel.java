package com.example.examreference.ui;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.examreference.BuildConfig;
import com.example.examreference.data.AiClient;
import com.example.examreference.data.AiError;
import com.example.examreference.data.AiException;
import com.example.examreference.domain.BmiCalculator;
import com.example.examreference.domain.BmiCategory;
import com.example.examreference.domain.BmiInput;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 报告页的 ViewModel：负责调用 AI，并把“加载中/成功/失败”暴露成 LiveData。
 *
 * <p>为什么用 ViewModel？
 * <ul>
 *   <li>旋转屏幕时 Activity 会重建，但 ViewModel 存活，
 *       AI 请求不会因为旋转被取消/重复发起；</li>
 *   <li>Activity 只负责渲染，网络/线程逻辑都在这里；</li>
 *   <li>LiveData 自动感知生命周期，Activity 销毁后不会回调 UI。</li>
 * </ul>
 *
 * <p>线程模型：
 * <pre>
 *   load()（主线程）→ ExecutorService（后台 HTTP）
 *        → state.postValue(...)（切回主线程）→ Activity 的 observe 更新 UI
 * </pre>
 *
 * <p>考试改题：如果题目要求“调用另一个 JSON API”，只需要改
 * {@link AiClient}，本类的状态机完全不用动。
 */
public class ReportViewModel extends ViewModel {

    public enum AiStatus {
        IDLE,
        LOADING,
        SUCCESS,
        ERROR
    }

    /** 不可变的 UI 状态：一个对象描述当前 AI 区域应该显示什么。 */
    public static final class AiState {
        private final AiStatus status;
        private final String advice;
        private final AiError error;
        private final String errorMessage;

        private AiState(AiStatus status, String advice, AiError error, String errorMessage) {
            this.status = status;
            this.advice = advice;
            this.error = error;
            this.errorMessage = errorMessage;
        }

        public static AiState idle() {
            return new AiState(AiStatus.IDLE, null, null, null);
        }

        public static AiState loading() {
            return new AiState(AiStatus.LOADING, null, null, null);
        }

        public static AiState success(String advice) {
            return new AiState(AiStatus.SUCCESS, advice, null, null);
        }

        public static AiState error(AiError error, String message) {
            return new AiState(AiStatus.ERROR, null, error, message);
        }

        public AiStatus getStatus() {
            return status;
        }

        public String getAdvice() {
            return advice;
        }

        public AiError getError() {
            return error;
        }

        public String getErrorMessage() {
            return errorMessage;
        }
    }

    private final MutableLiveData<AiState> state = new MutableLiveData<>(AiState.idle());
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    /** 防止用户连点“重试”发起多个请求；跨线程读写，用 volatile。 */
    private volatile boolean loading;

    public LiveData<AiState> getState() {
        return state;
    }

    /**
     * 请求 AI 建议。
     *
     * @param input   输入数据
     * @param chinese true = 中文提示词/中文回复
     * @param force   true = 用户点了“重试”，即使已有结果也重新请求
     */
    public void load(BmiInput input, boolean chinese, boolean force) {
        if (loading) {
            return;
        }
        AiState current = state.getValue();
        if (!force && current != null && current.getStatus() != AiStatus.IDLE) {
            // 已经有 LOADING/SUCCESS/ERROR 状态（通常是旋转后重建），不要重复请求
            return;
        }

        loading = true;
        state.setValue(AiState.loading());

        final double bmi = BmiCalculator.calculate(input.getHeightCm(), input.getWeightKg());
        final BmiCategory category = BmiCalculator.category(bmi);

        executor.execute(() -> {
            try {
                AiClient client = new AiClient(
                        BuildConfig.AI_API_KEY,
                        BuildConfig.AI_BASE_URL,
                        BuildConfig.AI_MODEL
                );
                String advice = client.fetchAdvice(input, bmi, category, chinese);
                state.postValue(AiState.success(advice));
            } catch (AiException e) {
                state.postValue(AiState.error(e.getError(), e.getMessage()));
            } catch (Exception e) {
                // 兜底：任何未预料到的异常都转成 UNKNOWN，不让 App 崩
                state.postValue(AiState.error(AiError.UNKNOWN, e.getMessage()));
            } finally {
                loading = false;
            }
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        // ViewModel 销毁（Activity 真正 finish）时停止线程，避免泄漏
        executor.shutdownNow();
    }
}
