package com.diary;

import android.os.Bundle;
import android.text.InputFilter;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.diary.api.DiaryApi;
import com.diary.model.Diary;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.Gson;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditActivity extends AppCompatActivity {

    private static final String USER_ID = "1";

    private DiaryApi diaryApi;
    private TextInputEditText etTitle;
    private TextInputEditText etContent;
    private MaterialButton btnSubmit;
    private MaterialButton btnAddTag;
    private String selectedTag = "";
    @Nullable
    private Long editingId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit);

        diaryApi = DiaryApi.Factory.getInstance();
        etTitle = findViewById(R.id.etTitle);
        etContent = findViewById(R.id.etContent);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnAddTag = findViewById(R.id.btnAddTag);

        MaterialToolbar toolbar = findViewById(R.id.toolbarEdit);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        TextView tvDate = findViewById(R.id.tvDate);
        tvDate.setText(new SimpleDateFormat("yyyy年MM月dd日", Locale.getDefault()).format(new Date()));

        // 编辑模式：接收列表页传来的 id/title/content
        if (getIntent() != null && getIntent().hasExtra("id")) {
            editingId = getIntent().getLongExtra("id", -1L);
            if (editingId != -1L) {
                toolbar.setTitle("编辑日记");
                etTitle.setText(getIntent().getStringExtra("title"));
                etContent.setText(getIntent().getStringExtra("content"));
                selectedTag = normalizeTag(getIntent().getStringExtra("tags"));
            }
        }
        refreshTagButtonText();

        btnAddTag.setOnClickListener(v -> showTagInputDialog());
        btnSubmit.setOnClickListener(v -> submitDiary());
    }

    /**
     * 提交日记：
     * - 新增：POST /api/diaries
     * - 编辑：PUT /api/diaries/{id}
     * Header 固定 X-UserId: 1
     */
    private void submitDiary() {
        String title = etTitle.getText() == null ? "" : etTitle.getText().toString().trim();
        String content = etContent.getText() == null ? "" : etContent.getText().toString().trim();
        if (title.isEmpty() || content.isEmpty()) {
            Toast.makeText(this, "标题和内容不能为空", Toast.LENGTH_SHORT).show();
            return;
        }

        btnSubmit.setEnabled(false);
        Map<String, String> body = new HashMap<>();
        body.put("title", title);
        body.put("content", content);
        body.put("tags", selectedTag);

        Callback<Diary> callback = new Callback<Diary>() {
            @Override
            public void onResponse(Call<Diary> call, Response<Diary> response) {
                btnSubmit.setEnabled(true);
                if (response.isSuccessful()) {
                    Toast.makeText(EditActivity.this, "保存成功", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    // 特别处理 400（如“今天已经写过日记了”）
                    Toast.makeText(EditActivity.this, parseError(response), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Diary> call, Throwable t) {
                btnSubmit.setEnabled(true);
                Toast.makeText(EditActivity.this, "网络错误，请检查后端是否启动", Toast.LENGTH_SHORT).show();
            }
        };

        if (editingId == null || editingId == -1L) {
            diaryApi.createDiary(USER_ID, body).enqueue(callback);
        } else {
            diaryApi.updateDiary(USER_ID, editingId, body).enqueue(callback);
        }
    }

    private String parseError(Response<?> response) {
        try {
            if (response.errorBody() == null) return "请求失败";
            String json = response.errorBody().string();
            Map<?, ?> map = new Gson().fromJson(json, HashMap.class);
            Object msg = map.get("message");
            return msg == null ? "请求失败" : msg.toString();
        } catch (Exception e) {
            return "请求失败";
        }
    }

    private void showTagInputDialog() {
        EditText input = new EditText(this);
        input.setHint("输入1-5个字标签");
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(5)});
        input.setText(selectedTag);
        new AlertDialog.Builder(this)
                .setTitle("设置标签")
                .setView(input)
                .setPositiveButton("确定", (dialog, which) -> {
                    String value = normalizeTag(input.getText() == null ? "" : input.getText().toString());
                    if (value.isEmpty()) {
                        Toast.makeText(this, "标签需为1-5个字", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    selectedTag = value;
                    refreshTagButtonText();
                })
                .setNeutralButton("清空", (dialog, which) -> {
                    selectedTag = "";
                    refreshTagButtonText();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void refreshTagButtonText() {
        if (selectedTag.isEmpty()) {
            btnAddTag.setText("添加标签");
            return;
        }
        btnAddTag.setText("标签: " + selectedTag);
    }

    private String normalizeTag(@Nullable String raw) {
        if (raw == null) return "";
        String normalized = raw.trim().replace("#", "").replace("，", ",");
        if (normalized.contains(",")) {
            String[] parts = normalized.split(",");
            normalized = parts.length == 0 ? "" : parts[0].trim();
        }
        if (normalized.length() > 5) {
            normalized = normalized.substring(0, 5);
        }
        return normalized;
    }
}
