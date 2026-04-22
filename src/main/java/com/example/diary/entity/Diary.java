package com.example.diary.entity;

import javax.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 日记实体，对应数据库中的 diary 表。
 * 这里使用 JPA 注解把 Java 类映射到 MySQL 表结构。
 */
// @Entity: 声明这是一个 JPA 实体类，会被映射为数据库表
@Entity
// @Table: 指定表名和表级约束（例如联合唯一约束）
@Table(name = "diary", uniqueConstraints = {
        // 组合唯一约束：同一个用户在同一天只能有一篇日记
        @UniqueConstraint(columnNames = {"userId", "diaryDate"})
})
public class Diary {

    // @Id: 主键字段
    @Id
    // @GeneratedValue(strategy = IDENTITY): 主键自增，交给数据库生成
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // @Column(nullable = false): 数据库层面 NOT NULL 约束
    @Column(nullable = false, length = 255)
    private String title;

    // columnDefinition = TEXT: 使用 MySQL 的 TEXT 类型存储长内容
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    // 单个标签字符串（1~5个字，不允许逗号和特殊字符）
    @Column(length = 255)
    private String tags;

    @Column(name = "userId", nullable = false)
    private Long userId;

    @Column(name = "createdTime", nullable = false)
    private LocalDateTime createdTime;

    @Column(name = "updatedTime", nullable = false)
    private LocalDateTime updatedTime;

    @Column(name = "diaryDate", nullable = false)
    private LocalDate diaryDate;

    /**
     * 在 insert 之前自动执行：
     * 1) createdTime 为空时自动补当前时间
     * 2) updatedTime 为空时自动补当前时间
     * 3) diaryDate 从 createdTime 中提取“日期部分”
     */
    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        if (createdTime == null) {
            createdTime = now;
        }
        if (updatedTime == null) {
            updatedTime = now;
        }
        diaryDate = createdTime.toLocalDate();
    }

    /**
     * 在 update 之前自动执行：
     * 1) 每次更新都刷新 updatedTime
     * 2) diaryDate 与 createdTime 保持一致（只取日期，不含时间）
     */
    @PreUpdate
    public void preUpdate() {
        updatedTime = LocalDateTime.now();
        if (createdTime != null) {
            diaryDate = createdTime.toLocalDate();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    public void setCreatedTime(LocalDateTime createdTime) {
        this.createdTime = createdTime;
    }

    public LocalDateTime getUpdatedTime() {
        return updatedTime;
    }

    public void setUpdatedTime(LocalDateTime updatedTime) {
        this.updatedTime = updatedTime;
    }

    public LocalDate getDiaryDate() {
        return diaryDate;
    }

    public void setDiaryDate(LocalDate diaryDate) {
        this.diaryDate = diaryDate;
    }
}
