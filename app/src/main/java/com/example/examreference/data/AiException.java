package com.example.examreference.data;

/**
 * 带错误分类的受检异常，供 UI 层 switch (e.getError()) 映射文案。
 *
 * <p>知识点：Java 的受检异常（extends Exception）会强制调用方处理，
 * 适合“可恢复、需要提示用户”的错误；运行时异常适合程序 bug。
 */
public final class AiException extends Exception {

    private final AiError error;

    public AiException(AiError error, String message) {
        super(message);
        this.error = error;
    }

    public AiException(AiError error, String message, Throwable cause) {
        super(message, cause);
        this.error = error;
    }

    public AiError getError() {
        return error;
    }
}
