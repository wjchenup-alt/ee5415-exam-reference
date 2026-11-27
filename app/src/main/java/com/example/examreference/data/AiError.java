package com.example.examreference.data;

/**
 * AI 调用的错误分类。
 *
 * <p>为什么要分类？
 * 不同错误给用户的提示完全不同：
 * 没配 Key 要提示怎么配置，断网要提示检查网络，401 要提示检查 Key，
 * 429 要提示限流。如果只抛一个 Exception，UI 只能显示“出错了”，
 * 考试时老师通常会看错误处理是否完整。
 *
 * <p>对应文案见 strings.xml 的 ai_error_* / ai_not_configured。
 */
public enum AiError {
    /** 没有配置 API Key（secrets.properties 缺失或为空） */
    NOT_CONFIGURED,
    /** 网络异常、DNS 失败、超时 */
    NETWORK,
    /** 401/403：Key 错误或无权限 */
    AUTH,
    /** 429：请求太多/额度用完 */
    RATE_LIMIT,
    /** 5xx：服务端错误 */
    SERVER,
    /** 响应里没有正文 */
    EMPTY,
    /** JSON 格式不符合 OpenAI 兼容协议 */
    INVALID_RESPONSE,
    /** 其它（例如 400 参数错误） */
    UNKNOWN
}
