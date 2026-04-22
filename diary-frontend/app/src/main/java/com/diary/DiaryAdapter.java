package com.diary;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.diary.model.Diary;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * 日记列表适配器：
 * 1) 负责把后端返回的日记数据映射到 item_diary.xml
 * 2) 暴露编辑/删除点击事件给 ListActivity
 */
public class DiaryAdapter extends RecyclerView.Adapter<DiaryAdapter.DiaryViewHolder> {

    public interface OnDiaryActionListener {
        void onEdit(Diary diary);
        void onDelete(Diary diary);
    }

    private final List<Diary> data = new ArrayList<>();
    private final OnDiaryActionListener listener;
    private final Random random = new Random();

    public DiaryAdapter(OnDiaryActionListener listener) {
        this.listener = listener;
    }

    public void submitList(List<Diary> list) {
        data.clear();
        if (list != null) {
            data.addAll(list);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DiaryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_diary, parent, false);
        return new DiaryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DiaryViewHolder holder, int position) {
        Diary diary = data.get(position);
        holder.tvTitle.setText(diary.getTitle());
        holder.tvContent.setText(getSummary(diary.getContent()));
        holder.tvDate.setText(formatDate(diary.getCreatedTime()));
        holder.tvMoodTag.setText(getDisplayTag(diary.getTags()));

        // 情感分数占位逻辑：
        // 后端当前未返回情绪分值，这里先用 30~95 的随机值模拟。
        // 后续可直接改为 diary.getEmotionScore()。
        holder.tvScore.setText(String.valueOf(30 + random.nextInt(66)));

        holder.itemView.setOnClickListener(v -> listener.onEdit(diary));
        holder.btnEdit.setOnClickListener(v -> listener.onEdit(diary));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(diary));
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    private String getSummary(String content) {
        if (content == null) return "";
        return content.length() > 50 ? content.substring(0, 50) + "..." : content;
    }

    private String formatDate(String source) {
        try {
            if (source == null || source.isEmpty()) return "";
            String normalized = source.replace("T", " ");
            Date date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).parse(normalized);
            if (date == null) return source;
            return new SimpleDateFormat("yyyy年MM月dd日", Locale.getDefault()).format(date);
        } catch (Exception e) {
            return source == null ? "" : source;
        }
    }

    private String getDisplayTag(String rawTags) {
        if (rawTags == null || rawTags.trim().isEmpty()) return "未标记";
        String[] parts = rawTags.replace("，", ",").replace("#", "").split(",");
        for (String part : parts) {
            String tag = part == null ? "" : part.trim();
            if (!tag.isEmpty()) {
                return tag;
            }
        }
        return "未标记";
    }

    static class DiaryViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDate, tvMoodTag, tvScore, tvContent;
        ImageButton btnEdit, btnDelete;

        DiaryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvMoodTag = itemView.findViewById(R.id.tvMoodTag);
            tvScore = itemView.findViewById(R.id.tvScore);
            tvContent = itemView.findViewById(R.id.tvContent);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
