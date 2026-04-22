package com.diary;

import android.content.Intent;
import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.diary.api.DiaryApi;
import com.diary.model.Diary;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.Gson;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ListActivity extends AppCompatActivity {

    private static final String USER_ID = "1";

    private DiaryApi diaryApi;
    private DiaryAdapter adapter;
    private TextView tvListStatus;
    private TextInputEditText etSearch;
    private LinearLayout llTagContainer;
    private List<Diary> currentDiaries = Collections.emptyList();
    private String selectedTag = "";
    private String keyword = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);

        diaryApi = DiaryApi.Factory.getInstance();
        tvListStatus = findViewById(R.id.tvListStatus);
        etSearch = findViewById(R.id.etSearch);
        llTagContainer = findViewById(R.id.llTagContainer);
        View rootListContainer = findViewById(R.id.rootListContainer);

        MaterialToolbar toolbar = findViewById(R.id.toolbarList);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v ->
                Toast.makeText(this, "菜单功能预留", Toast.LENGTH_SHORT).show());

        RecyclerView rvDiaryList = findViewById(R.id.rvDiaryList);
        rvDiaryList.setLayoutManager(new LinearLayoutManager(this));
        rootListContainer.setOnClickListener(v -> clearSearchFocus());
        llTagContainer.setOnClickListener(v -> clearSearchFocus());
        rvDiaryList.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                clearSearchFocus();
            }
            return false;
        });
        adapter = new DiaryAdapter(new DiaryAdapter.OnDiaryActionListener() {
            @Override
            public void onEdit(Diary diary) {
                Intent intent = new Intent(ListActivity.this, EditActivity.class);
                intent.putExtra("id", diary.getId());
                intent.putExtra("title", diary.getTitle());
                intent.putExtra("content", diary.getContent());
                intent.putExtra("tags", diary.getTags());
                startActivity(intent);
            }

            @Override
            public void onDelete(Diary diary) {
                showDeleteDialog(diary);
            }
        });
        rvDiaryList.setAdapter(adapter);
        bindSearchAction();

        FloatingActionButton fab = findViewById(R.id.fabCreateDiary);
        fab.setOnClickListener(v -> openTodayDiaryOrCreate());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDiaries();
    }

    /**
     * 加载日记列表：
     * GET http://10.0.2.2:8080/api/diaries
     * Header: X-UserId: 1
     */
    private void loadDiaries() {
        tvListStatus.setVisibility(TextView.VISIBLE);
        tvListStatus.setText("加载中...");

        diaryApi.getDiaries(USER_ID).enqueue(new Callback<List<Diary>>() {
            @Override
            public void onResponse(Call<List<Diary>> call, Response<List<Diary>> response) {
                if (!response.isSuccessful()) {
                    tvListStatus.setText("加载失败");
                    Toast.makeText(ListActivity.this, "加载失败：" + parseError(response), Toast.LENGTH_SHORT).show();
                    return;
                }

                List<Diary> diaries = response.body() == null ? Collections.emptyList() : response.body();
                currentDiaries = diaries;
                rebuildTagChips();
                applyFilters();
                if (diaries.isEmpty()) {
                    tvListStatus.setVisibility(TextView.VISIBLE);
                    tvListStatus.setText("暂无日记，去写一篇吧");
                }
            }

            @Override
            public void onFailure(Call<List<Diary>> call, Throwable t) {
                tvListStatus.setVisibility(TextView.VISIBLE);
                tvListStatus.setText("加载失败，请检查网络");
                Toast.makeText(ListActivity.this, "网络错误，请检查后端是否启动", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showDeleteDialog(Diary diary) {
        new AlertDialog.Builder(this)
                .setTitle("删除确认")
                .setMessage("确定删除这篇日记吗？")
                .setPositiveButton("删除", (dialog, which) -> doDelete(diary))
                .setNegativeButton("取消", null)
                .show();
    }

    /**
     * 删除日记：
     * DELETE /api/diaries/{id}
     */
    private void doDelete(Diary diary) {
        diaryApi.deleteDiary(USER_ID, diary.getId()).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ListActivity.this, "删除成功", Toast.LENGTH_SHORT).show();
                    loadDiaries();
                } else {
                    Toast.makeText(ListActivity.this, "删除失败：" + parseError(response), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(ListActivity.this, "网络错误，请检查后端是否启动", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String parseError(Response<?> response) {
        try {
            if (response.errorBody() == null) return "未知错误";
            String json = response.errorBody().string();
            Map<?, ?> map = new Gson().fromJson(json, HashMap.class);
            Object msg = map.get("message");
            return msg == null ? "请求失败" : msg.toString();
        } catch (Exception e) {
            return "请求失败";
        }
    }

    private void openTodayDiaryOrCreate() {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        Diary todayDiary = findTodayDiary(today);
        if (todayDiary == null) {
            startActivity(new Intent(this, EditActivity.class));
            return;
        }
        Intent intent = new Intent(this, EditActivity.class);
        intent.putExtra("id", todayDiary.getId());
        intent.putExtra("title", todayDiary.getTitle());
        intent.putExtra("content", todayDiary.getContent());
        intent.putExtra("tags", todayDiary.getTags());
        startActivity(intent);
    }

    private Diary findTodayDiary(String today) {
        for (Diary diary : currentDiaries) {
            String dateKey = extractDateKey(diary.getDiaryDate());
            if (dateKey == null) {
                dateKey = extractDateKey(diary.getCreatedTime());
            }
            if (today.equals(dateKey)) {
                return diary;
            }
        }
        return null;
    }

    private void bindSearchAction() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                keyword = s == null ? "" : s.toString().trim();
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void rebuildTagChips() {
        llTagContainer.removeAllViews();
        Set<String> tags = new LinkedHashSet<>();
        for (Diary diary : currentDiaries) {
            tags.addAll(parseTags(diary.getTags()));
        }
        addTagChip("全部", selectedTag.isEmpty());
        for (String tag : tags) {
            addTagChip(tag, tag.equals(selectedTag));
        }
    }

    private void addTagChip(String tag, boolean selected) {
        TextView chip = new TextView(this);
        chip.setText("全部".equals(tag) ? tag : "# " + tag);
        chip.setTextSize(11f);
        chip.setPadding(dp(12), dp(6), dp(12), dp(6));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMarginEnd(dp(8));
        chip.setLayoutParams(params);
        chip.setBackgroundResource(selected ? R.drawable.chip_bg_selected : R.drawable.chip_bg_normal);
        chip.setTextColor(getColor(selected ? R.color.color_on_surface : R.color.color_on_surface_variant));
        chip.setOnClickListener(v -> selectTag("全部".equals(tag) ? "" : tag));
        llTagContainer.addView(chip);
    }

    private void selectTag(String tag) {
        if (tag.equals(selectedTag) || tag.isEmpty() && selectedTag.isEmpty()) {
            selectedTag = "";
        } else {
            selectedTag = tag;
        }
        rebuildTagChips();
        applyFilters();
    }

    private void applyFilters() {
        List<Diary> filtered = new ArrayList<>();
        for (Diary diary : currentDiaries) {
            if (!selectedTag.isEmpty() && !containsTag(diary.getTags(), selectedTag)) {
                continue;
            }
            if (!keyword.isEmpty() && !matchesKeyword(diary, keyword)) {
                continue;
            }
            filtered.add(diary);
        }
        adapter.submitList(filtered);
        if (currentDiaries.isEmpty()) {
            tvListStatus.setVisibility(TextView.VISIBLE);
            tvListStatus.setText("暂无日记，去写一篇吧");
            return;
        }
        if (filtered.isEmpty()) {
            tvListStatus.setVisibility(TextView.VISIBLE);
            tvListStatus.setText("没有匹配的日记");
        } else {
            tvListStatus.setVisibility(TextView.GONE);
        }
    }

    private boolean containsTag(String rawTags, String targetTag) {
        return parseTags(rawTags).contains(targetTag);
    }

    private boolean matchesKeyword(Diary diary, String key) {
        String keywordLower = key.toLowerCase(Locale.ROOT);
        return diary.getTitle().toLowerCase(Locale.ROOT).contains(keywordLower)
                || diary.getContent().toLowerCase(Locale.ROOT).contains(keywordLower)
                || diary.getTags().toLowerCase(Locale.ROOT).contains(keywordLower);
    }

    private List<String> parseTags(String rawTags) {
        List<String> tags = new ArrayList<>();
        if (rawTags == null || rawTags.trim().isEmpty()) return tags;
        String[] parts = rawTags.replace("，", ",").replace("#", "").split(",");
        for (String part : parts) {
            String tag = part == null ? "" : part.trim();
            if (!tag.isEmpty()) tags.add(tag);
        }
        return tags;
    }

    private int dp(int value) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(value * density);
    }

    private void clearSearchFocus() {
        if (!etSearch.hasFocus()) return;
        etSearch.clearFocus();
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(etSearch.getWindowToken(), 0);
        }
    }

    private String extractDateKey(String value) {
        if (value == null) return null;
        String normalized = value.trim();
        if (normalized.length() < 10) return null;
        if (normalized.charAt(4) == '-' && normalized.charAt(7) == '-') {
            return normalized.substring(0, 10);
        }
        return null;
    }
}
