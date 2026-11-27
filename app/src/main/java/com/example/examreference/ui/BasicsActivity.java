package com.example.examreference.ui;

import android.Manifest;
import android.app.DatePickerDialog;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.example.examreference.R;
import com.google.android.material.snackbar.Snackbar;

import java.util.Calendar;
import java.util.Locale;

/**
 * 基础演示页：把“常用控件 + 对话框 + Intent + 权限”集中在一页。
 *
 * <p>本页覆盖：
 * <ul>
 *   <li>EditText/Button/CheckBox/Switch/Spinner/SeekBar/RatingBar/ProgressBar；</li>
 *   <li>AlertDialog、DatePickerDialog、Toast、Snackbar；</li>
 *   <li>隐式 Intent：ACTION_VIEW 打开网页、ACTION_SEND 分享；</li>
 *   <li>显式 Intent + ActivityResult：启动 SecondActivity 并接收返回结果；</li>
 *   <li>Android 13 运行时权限 POST_NOTIFICATIONS + 发通知。</li>
 * </ul>
 *
 * <p>考试改题：
 * <ul>
 *   <li>题目要“选日期/选时间”：抄 DatePickerDialog 这一段，换成 TimePickerDialog；</li>
 *   <li>题目要“分享/打开链接”：抄 ACTION_SEND / ACTION_VIEW；</li>
 *   <li>题目要“两个页面传数据”：抄 SecondActivity + secondLauncher 这一套。</li>
 * </ul>
 */
public class BasicsActivity extends BaseActivity {

    private static final String CHANNEL_ID = "exam_reference_channel";

    /**
     * 两个 launcher 在 onCreate 里注册（必须早于 Activity 进入 STARTED，
     * 否则会报 “LifecycleOwner is attempting to register while current state is RESUMED”）。
     *
     * 这里演示两种最常用的 Contract：
     *   StartActivityForResult：启动 Activity 并拿返回结果；
     *   RequestPermission：申请运行时权限。
     */
    private ActivityResultLauncher<Intent> secondLauncher;
    private ActivityResultLauncher<String> permissionLauncher;

    private EditText basicsEditText;
    private TextView basicsOutputText;
    private CompoundButton basicsCheckBox;
    private CompoundButton basicsSwitch;
    private TextView basicsWidgetStatus;
    private Spinner basicsSpinner;
    private SeekBar basicsSeekBar;
    private TextView basicsSeekText;
    private RatingBar basicsRatingBar;
    private TextView basicsRatingText;
    private TextView secondResultText;
    private TextView permissionStatusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_basics);
        setupActionBar(R.string.basics_title, true);

        bindViews();
        registerLaunchers();
        setupWidgets();
        setupButtons();
    }

    /** ActivityResult 必须在 STARTED 之前注册；onCreate 是安全的位置。 */
    private void registerLaunchers() {
        secondLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        String text = result.getData()
                                .getStringExtra(SecondActivity.EXTRA_RESULT);
                        secondResultText.setText(getString(
                                R.string.basics_result_format, text == null ? "" : text));
                    } else {
                        secondResultText.setText(R.string.basics_result_placeholder);
                    }
                });

        permissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                granted -> {
                    permissionStatusText.setText(granted
                            ? R.string.basics_permission_granted
                            : R.string.basics_permission_denied);
                    if (granted) {
                        showNotification();
                    }
                });
    }

    private void bindViews() {
        basicsEditText = findViewById(R.id.basicsEditText);
        basicsOutputText = findViewById(R.id.basicsOutputText);
        basicsCheckBox = findViewById(R.id.basicsCheckBox);
        basicsSwitch = findViewById(R.id.basicsSwitch);
        basicsWidgetStatus = findViewById(R.id.basicsWidgetStatus);
        basicsSpinner = findViewById(R.id.basicsSpinner);
        basicsSeekBar = findViewById(R.id.basicsSeekBar);
        basicsSeekText = findViewById(R.id.basicsSeekText);
        basicsRatingBar = findViewById(R.id.basicsRatingBar);
        basicsRatingText = findViewById(R.id.basicsRatingText);
        secondResultText = findViewById(R.id.secondResultText);
        permissionStatusText = findViewById(R.id.permissionStatusText);
    }

    private void setupWidgets() {
        basicsEditText.setText(R.string.basics_input_default);
        basicsOutputText.setText(R.string.basics_input_default);
        basicsSwitch.setChecked(true);

        // Spinner：用 XML 里的 string-array 作为数据源
        ArrayAdapter<CharSequence> spinnerAdapter = ArrayAdapter.createFromResource(
                this, R.array.basics_spinner_items, android.R.layout.simple_spinner_item);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        basicsSpinner.setAdapter(spinnerAdapter);
        basicsSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Toast.makeText(BasicsActivity.this,
                        parent.getItemAtPosition(position).toString(),
                        Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // 不处理
            }
        });

        // CheckBox / Switch：任一个变化都刷新状态文字
        CompoundButton.OnCheckedChangeListener checkedListener =
                (buttonView, isChecked) -> updateWidgetStatus();
        basicsCheckBox.setOnCheckedChangeListener(checkedListener);
        basicsSwitch.setOnCheckedChangeListener(checkedListener);

        // SeekBar：拖动时实时显示数值
        basicsSeekBar.setProgress(30);
        basicsSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                basicsSeekText.setText(getString(R.string.basics_seek_format, progress));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                // 不处理
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                // 不处理
            }
        });

        // RatingBar：星级变化
        basicsRatingBar.setRating(3);
        basicsRatingBar.setOnRatingBarChangeListener(
                (ratingBar, rating, fromUser) ->
                        basicsRatingText.setText(getString(R.string.basics_rating_format, rating)));

        updateWidgetStatus();
        basicsSeekText.setText(getString(R.string.basics_seek_format, basicsSeekBar.getProgress()));
        basicsRatingText.setText(getString(R.string.basics_rating_format, basicsRatingBar.getRating()));
    }

    private void setupButtons() {
        findViewById(R.id.basicsShowButton).setOnClickListener(v -> {
            CharSequence text = basicsEditText.getText();
            basicsOutputText.setText(text == null || text.length() == 0
                    ? getString(R.string.basics_input_default)
                    : text);
        });

        findViewById(R.id.alertDialogButton).setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle(R.string.basics_dialog_title)
                        .setMessage(R.string.basics_dialog_message)
                        .setPositiveButton(R.string.dialog_ok, null)
                        .setNegativeButton(R.string.dialog_cancel, null)
                        .show());

        findViewById(R.id.datePickerButton).setOnClickListener(v -> showDatePicker());

        findViewById(R.id.toastButton).setOnClickListener(v ->
                Toast.makeText(this, R.string.basics_toast_message, Toast.LENGTH_SHORT).show());

        findViewById(R.id.snackbarButton).setOnClickListener(v ->
                Snackbar.make(findViewById(android.R.id.content),
                        R.string.basics_snackbar_message,
                        Snackbar.LENGTH_LONG).show());

        findViewById(R.id.openUrlButton).setOnClickListener(v -> openUrl());
        findViewById(R.id.shareButton).setOnClickListener(v -> shareText());
        findViewById(R.id.secondActivityButton).setOnClickListener(v -> openSecondActivity());
        findViewById(R.id.permissionButton).setOnClickListener(v -> requestNotificationPermission());
    }

    private void updateWidgetStatus() {
        String checkBoxState = getString(basicsCheckBox.isChecked()
                ? R.string.basics_on : R.string.basics_off);
        String switchState = getString(basicsSwitch.isChecked()
                ? R.string.basics_on : R.string.basics_off);
        basicsWidgetStatus.setText(getString(
                R.string.basics_selection_format, checkBoxState, switchState));
    }

    /** DatePickerDialog：系统自带日期选择器，回调里拿年月日。 */
    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    String date = String.format(Locale.US, "%04d-%02d-%02d",
                            year, month + 1, dayOfMonth);
                    Toast.makeText(this,
                            getString(R.string.basics_date_format, date),
                            Toast.LENGTH_SHORT).show();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    /** 隐式 Intent：让系统找浏览器打开网页。 */
    private void openUrl() {
        Intent intent = new Intent(Intent.ACTION_VIEW,
                Uri.parse("https://developer.android.com"));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            // 模拟器/真机没有浏览器时会走到这里
            Toast.makeText(this, R.string.basics_open_url, Toast.LENGTH_SHORT).show();
        }
    }

    /** 隐式 Intent：分享文字给其它 App。 */
    private void shareText() {
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_TEXT, getString(R.string.basics_share_text));
        startActivity(Intent.createChooser(send, getString(R.string.basics_share)));
    }

    /** 显式 Intent + ActivityResult：启动 SecondActivity 并等它返回。 */
    private void openSecondActivity() {
        CharSequence text = basicsEditText.getText();
        Intent intent = new Intent(this, SecondActivity.class);
        intent.putExtra(SecondActivity.EXTRA_MESSAGE,
                text == null ? "" : text.toString());
        secondLauncher.launch(intent);
    }

    /**
     * Android 13 (API 33) 起，发通知需要运行时申请 POST_NOTIFICATIONS；
     * 低版本不需要，直接发即可。
     */
    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            boolean granted = ContextCompat.checkSelfPermission(
                    this, Manifest.permission.POST_NOTIFICATIONS)
                    == PackageManager.PERMISSION_GRANTED;
            if (granted) {
                permissionStatusText.setText(R.string.basics_permission_granted);
                showNotification();
            } else {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        } else {
            permissionStatusText.setText(R.string.basics_permission_not_needed);
            showNotification();
        }
    }

    /** 发一条简单的通知（channel 是 Android 8.0+ 必须的）。 */
    private void showNotification() {
        NotificationManager manager =
                (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (manager == null) {
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    getString(R.string.app_name),
                    NotificationManager.IMPORTANCE_DEFAULT);
            manager.createNotificationChannel(channel);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(getString(R.string.app_name))
                .setContentText(getString(R.string.basics_permission_granted))
                .setAutoCancel(true);

        try {
            NotificationManagerCompat.from(this).notify(1, builder.build());
        } catch (SecurityException e) {
            // 用户拒绝权限时 notify 会抛 SecurityException，兜底避免崩溃
            Toast.makeText(this,
                    R.string.basics_permission_denied, Toast.LENGTH_SHORT).show();
        }
    }
}
