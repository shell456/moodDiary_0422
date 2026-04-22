package com.diary.model;

public class Diary {
    private Long id;
    private String title;
    private String content;
    private String tags;
    private String createdTime;
    private String updatedTime;
    private String diaryDate;

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title == null ? "" : title;
    }

    public String getContent() {
        return content == null ? "" : content;
    }

    public String getCreatedTime() {
        return createdTime;
    }

    public String getDiaryDate() {
        return diaryDate;
    }

    public String getTags() {
        return tags == null ? "" : tags;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
