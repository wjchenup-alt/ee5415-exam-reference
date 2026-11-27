package com.example.examreference.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import com.example.examreference.R;
import com.google.android.material.textfield.TextInputEditText;

/**
 * 第二个 Activity：演示“带参数跳转 + 返回结果”。
 *
 * <p>完整流程：
 * <pre>
 *   BasicsActivity
 *     Intent intent = new Intent(this, SecondActivity.class);
 *     intent.putExtra(SecondActivity.EXTRA_MESSAGE, "hello");
 *     launcher.launch(intent);
 *          ↓
 *   SecondActivity 读取 getIntent().getStringExtra(EXTRA_MESSAGE)
 *   用户编辑文字，点“确定”：
 *     Intent data = new Intent();
 *     data.putExtra(EXTRA_RESULT, text);
 *     setResult(RESULT_OK, data);
 *     finish();
 *          ↓
 *   BasicsActivity 的 ActivityResult 回调拿到 data
 * </pre>
 *
 * <p>知识点：
 * <ul>
 *   <li>显式 Intent 必须指定目标类；</li>
 *   <li>putExtra/getStringExtra 传简单数据；复杂对象要实现 Parcelable/Serializable；</li>
 *   <li>setResult 只是把结果放进“返回值”，真正返回要 finish()；</li>
 *   <li>调用方用 RESULT_OK / RESULT_CANCELED 区分成功/取消。</li>
 * </ul>
 */
public class SecondActivity extends BaseActivity {

    public static final String EXTRA_MESSAGE = "extra_message";
    public static final String EXTRA_RESULT = "extra_result";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_second);
        setupActionBar(R.string.second_title, true);

        TextView receivedText = findViewById(R.id.secondReceivedText);
        TextInputEditText editText = findViewById(R.id.secondEditText);

        String message = getIntent().getStringExtra(EXTRA_MESSAGE);
        if (message == null) {
            message = "";
        }
        receivedText.setText(getString(R.string.second_received_format, message));
        editText.setText(message);

        findViewById(R.id.secondOkButton).setOnClickListener(v -> {
            Intent data = new Intent();
            CharSequence text = editText.getText();
            data.putExtra(EXTRA_RESULT, text == null ? "" : text.toString());
            setResult(RESULT_OK, data);
            finish();
        });

        findViewById(R.id.secondCancelButton).setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });
    }
}
