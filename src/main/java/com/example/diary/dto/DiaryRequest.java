package com.example.diary.dto;

import javax.validation.constraints.NotBlank;

/**
 * 请求参数 DTO（Data Transfer Object）。
 * Controller 接收前端 JSON 时，会先映射到这个类。
 */
public class DiaryRequest {

    // @NotBlank: 不能为 null，且去掉空白后长度必须 > 0
    // message: 校验失败时返回给前端的错误信息
    @NotBlank(message = "标题不能为空")
    private String title;

    // 同上，保证内容字段不为空字符串
    @NotBlank(message = "内容不能为空")
    private String content;

    // 可选字段：单个标签（1~5个字），不允许逗号和特殊字符
    private String tags;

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
}
