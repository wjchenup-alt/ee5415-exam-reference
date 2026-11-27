package com.example.examreference.util;

/**
 * 一次性事件包装器。
 *
 * <p>问题：LiveData 在旋转屏幕/Activity 重建后会把“最后一次值”再发给新观察者，
 * 如果这个值表示“弹一个 Toast/跳转页面”，就会重复执行。
 *
 * <p>解决：把事件包在 Event 里，消费一次后 handled = true，
 * 新的观察者再拿就是 null。
 *
 * <pre>
 *   // ViewModel
 *   MutableLiveData&lt;Event&lt;String&gt;&gt; message = ...;
 *   message.setValue(new Event&lt;&gt;("saved"));
 *
 *   // Activity
 *   viewModel.getMessage().observe(this, event -&gt; {
 *       String text = event.getContentIfNotHandled();
 *       if (text != null) Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
 *   });
 * </pre>
 *
 * <p>注意：这是“跨旋转”的去重；如果进程被杀死后重建，事件本来就不该重放。
 */
public final class Event<T> {

    private final T content;
    private boolean handled;

    public Event(T content) {
        this.content = content;
    }

    /** 第一次调用返回内容，之后返回 null。 */
    public synchronized T getContentIfNotHandled() {
        if (handled) {
            return null;
        }
        handled = true;
        return content;
    }

    /** 只看内容，不标记已处理（一般调试用）。 */
    public T peek() {
        return content;
    }
}
