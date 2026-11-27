package com.example.examreference.data;

import com.example.examreference.domain.BmiCategory;
import com.example.examreference.domain.BmiInput;
import com.example.examreference.domain.Gender;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * 调用 OpenAI 兼容的 Chat Completions 接口（DeepSeek / Moonshot / 通义等）。
 *
 * <p>为什么不用 Retrofit/OkHttp？
 * 机房离线缓存、依赖越多越容易 sync 失败；JDK 自带的 HttpURLConnection
 * 足够完成一个 JSON POST，考试时复制/修改也最直接。
 *
 * <p>协议（以 DeepSeek 为例）：
 * <pre>
 *   POST https://api.deepseek.com/chat/completions
 *   Authorization: Bearer &lt;API Key&gt;
 *   Content-Type: application/json
 *
 *   {"model":"deepseek-chat",
 *    "messages":[{"role":"system","content":"..."},
 *                {"role":"user","content":"..."}],
 *    "temperature":0.7,"max_tokens":800,"stream":false}
 * </pre>
 *
 * <p>线程要求：fetchAdvice() 是阻塞方法，必须在后台线程调用
 * （本工程由 ReportViewModel 的 ExecutorService 调用）。
 *
 * <p>安全：API Key 从 BuildConfig 传入，不写在源码里，也不打印到 Logcat。
 */
public final class AiClient {

    private static final int CONNECT_TIMEOUT_MS = 15_000;
    private static final int READ_TIMEOUT_MS = 60_000;

    private final String apiKey;
    private final String baseUrl;
    private final String model;

    public AiClient(String apiKey, String baseUrl, String model) {
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        this.baseUrl = baseUrl == null ? "" : baseUrl.trim();
        this.model = model == null ? "" : model.trim();
    }

    /** 是否配置了 Key 和地址；没配置时 UI 直接显示提示，不发请求。 */
    public boolean isConfigured() {
        return !apiKey.isEmpty() && !baseUrl.isEmpty();
    }

    /**
     * 同步请求健康建议。
     *
     * @param input   身高/体重/年龄/性别
     * @param bmi     已计算好的 BMI（避免重复算）
     * @param category BMI 分类
     * @param chinese true = 要求中文回复；false = 英文
     * @return 模型返回的正文（非空）
     * @throws AiException 网络/鉴权/限流/服务端/解析错误
     */
    public String fetchAdvice(BmiInput input,
                              double bmi,
                              BmiCategory category,
                              boolean chinese) throws AiException {
        if (!isConfigured()) {
            throw new AiException(AiError.NOT_CONFIGURED, "AI key or base URL is empty");
        }

        HttpURLConnection connection = null;
        try {
            // 1. 构造 OpenAI 兼容的请求 JSON
            JSONObject body = buildRequestBody(input, bmi, category, chinese);
            byte[] bytes = body.toString().getBytes(StandardCharsets.UTF_8);

            // 2. 打开连接、设置请求头和超时
            URL url = new URL(baseUrl);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Authorization", "Bearer " + apiKey);
            connection.setRequestProperty("User-Agent", "EE5415-ExamReference/1.0 (Android)");
            connection.setFixedLengthStreamingMode(bytes.length);

            // 3. 写请求体
            try (OutputStream out = connection.getOutputStream()) {
                out.write(bytes);
            }

            // 4. 根据 HTTP 状态码分类错误
            int status = connection.getResponseCode();
            if (status == 401 || status == 403) {
                throw new AiException(AiError.AUTH, "HTTP " + status);
            }
            if (status == 429) {
                throw new AiException(AiError.RATE_LIMIT, "HTTP " + status);
            }
            if (status >= 500) {
                throw new AiException(AiError.SERVER, "HTTP " + status);
            }
            if (status < 200 || status >= 300) {
                String errorBody = readBody(connection.getErrorStream());
                throw new AiException(AiError.UNKNOWN,
                        "HTTP " + status + (errorBody.isEmpty() ? "" : ": " + truncate(errorBody)));
            }

            // 5. 读取成功响应并解析 choices[0].message.content
            String response = readBody(connection.getInputStream());
            String advice = parseAdvice(response);
            if (advice == null || advice.trim().isEmpty()) {
                throw new AiException(AiError.EMPTY, "Empty content");
            }
            return advice.trim();
        } catch (SocketTimeoutException e) {
            throw new AiException(AiError.NETWORK, "Request timed out", e);
        } catch (IOException e) {
            throw new AiException(AiError.NETWORK, e.getMessage(), e);
        } catch (JSONException e) {
            throw new AiException(AiError.INVALID_RESPONSE, e.getMessage(), e);
        } finally {
            // 一定要 disconnect，释放连接/线程资源
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    /** 拼出 OpenAI 兼容的 messages 数组。 */
    private JSONObject buildRequestBody(BmiInput input,
                                        double bmi,
                                        BmiCategory category,
                                        boolean chinese) throws JSONException {
        JSONObject root = new JSONObject();
        root.put("model", model);
        root.put("temperature", 0.7);
        root.put("max_tokens", 800);
        root.put("stream", false);

        JSONArray messages = new JSONArray();
        messages.put(new JSONObject()
                .put("role", "system")
                .put("content", systemPrompt(chinese)));
        messages.put(new JSONObject()
                .put("role", "user")
                .put("content", userPrompt(input, bmi, category, chinese)));
        root.put("messages", messages);
        return root;
    }

    /**
     * 系统提示词：限定角色、条数、字数、语言，以及“不做医学诊断”的安全边界。
     * 考试改题：如果题目要求“给饮食计划/运动计划”，改这里即可。
     */
    private static String systemPrompt(boolean chinese) {
        if (chinese) {
            return "你是一位谨慎、友善的健康生活顾问。请根据用户的 BMI 信息，"
                    + "用简体中文给出 3-5 条具体、可执行的饮食、运动或作息建议，"
                    + "总字数 150-250 字。不要做医学诊断，不要推荐药物、补剂或极端节食；"
                    + "如果 BMI 属于肥胖范围，请建议咨询医生。只输出建议正文，不要使用 Markdown 标题。";
        }
        return "You are a careful and friendly health coach. Based on the user's BMI, "
                + "give 3-5 concrete, actionable suggestions about diet, exercise, or sleep "
                + "in 120-200 words. Do not diagnose, do not recommend medication, supplements, "
                + "or extreme diets; if the BMI is in the obese range, suggest seeing a doctor. "
                + "Output only the advice text, without Markdown headings.";
    }

    /** 用户提示词：把 BMI、年龄、性别、身高、体重都告诉模型。 */
    private static String userPrompt(BmiInput input,
                                     double bmi,
                                     BmiCategory category,
                                     boolean chinese) {
        String gender = genderLabel(input.getGender(), chinese);
        String categoryLabel = categoryLabel(category, chinese);
        if (chinese) {
            return String.format(Locale.US,
                    "BMI：%.2f（%s）；年龄：%d 岁；性别：%s；身高：%.0f cm；体重：%.1f kg。"
                            + "请用简体中文给出建议。",
                    bmi, categoryLabel, input.getAge(), gender,
                    input.getHeightCm(), input.getWeightKg());
        }
        return String.format(Locale.US,
                "BMI: %.2f (%s); age: %d; gender: %s; height: %.0f cm; weight: %.1f kg. "
                        + "Please reply in English.",
                bmi, categoryLabel, input.getAge(), gender,
                input.getHeightCm(), input.getWeightKg());
    }

    /** 解析 choices[0].message.content，兼容 choices[0].text。 */
    private static String parseAdvice(String response) throws JSONException {
        JSONObject root = new JSONObject(response);
        JSONArray choices = root.optJSONArray("choices");
        if (choices == null || choices.length() == 0) {
            return null;
        }
        JSONObject first = choices.optJSONObject(0);
        if (first == null) {
            return null;
        }
        JSONObject message = first.optJSONObject("message");
        if (message != null) {
            String content = message.optString("content", "");
            if (!content.isEmpty()) {
                return content;
            }
        }
        return first.optString("text", null);
    }

    private static String readBody(InputStream inputStream) throws IOException {
        if (inputStream == null) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line).append('\n');
            }
        }
        return builder.toString();
    }

    private static String truncate(String text) {
        // 错误响应可能很长，限制长度，避免 UI 显示一大段 HTML/JSON
        return text.length() <= 200 ? text : text.substring(0, 200);
    }

    private static String genderLabel(Gender gender, boolean chinese) {
        if (chinese) {
            return gender == Gender.MALE ? "男" : "女";
        }
        return gender == Gender.MALE ? "male" : "female";
    }

    private static String categoryLabel(BmiCategory category, boolean chinese) {
        if (chinese) {
            switch (category) {
                case UNDERWEIGHT:
                    return "偏瘦";
                case NORMAL:
                    return "正常";
                case OVERWEIGHT:
                    return "超重";
                case OBESE:
                default:
                    return "肥胖";
            }
        }
        switch (category) {
            case UNDERWEIGHT:
                return "underweight";
            case NORMAL:
                return "normal";
            case OVERWEIGHT:
                return "overweight";
            case OBESE:
            default:
                return "obese";
        }
    }
}
