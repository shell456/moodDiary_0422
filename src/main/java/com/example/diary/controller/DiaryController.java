package com.example.diary.controller;

import com.example.diary.dto.DiaryRequest;
import com.example.diary.entity.Diary;
import com.example.diary.service.DiaryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Optional;

/**
 * 控制器层（Controller）：
 * 负责接收 HTTP 请求、参数校验、调用 Service、返回 HTTP 响应。
 */
// @Validated: 启用当前类方法参数的校验能力（和 @Valid 配合使用）
@Validated
// @RestController: 等价于 @Controller + @ResponseBody，方法返回值会自动转 JSON
@RestController
// @RequestMapping: 统一定义当前控制器的接口前缀
@RequestMapping("/api/diaries")
public class DiaryController {

    // 当前阶段先写死用户 ID，后续接入登录后可从 token/session 获取
    private static final Long TEMP_USER_ID = 1L;

    private final DiaryService diaryService;

    public DiaryController(DiaryService diaryService) {
        this.diaryService = diaryService;
    }

    // @PostMapping: 映射 HTTP POST /api/diaries
    @PostMapping
    public ResponseEntity<Diary> createDiary(@Valid @RequestBody DiaryRequest request) {
        // @RequestBody: 把请求体 JSON 转为 DiaryRequest
        // @Valid: 触发 DiaryRequest 中 @NotBlank 等校验规则
        Diary created = diaryService.createDiary(request, TEMP_USER_ID);
        // 创建成功通常返回 201 Created
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // @DeleteMapping: 映射 HTTP DELETE /api/diaries/{id}
    @DeleteMapping("/{id}")
    // @PathVariable: 读取 URL 路径中的 {id}
    public ResponseEntity<Void> deleteDiary(@PathVariable Long id) {
        diaryService.deleteDiary(id, TEMP_USER_ID);
        // 删除成功返回 204 No Content
        return ResponseEntity.noContent().build();
    }

    // @PutMapping: 映射 HTTP PUT /api/diaries/{id}
    @PutMapping("/{id}")
    public ResponseEntity<Diary> updateDiary(@PathVariable Long id, @Valid @RequestBody DiaryRequest request) {
        Diary updated = diaryService.updateDiary(id, request, TEMP_USER_ID);
        return ResponseEntity.ok(updated);
    }

    // @GetMapping: 映射 HTTP GET /api/diaries
    @GetMapping
    public ResponseEntity<List<Diary>> listDiaries(
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) String keyword) {
        // tag: 标签筛选；keyword: 搜索标题/内容
        return ResponseEntity.ok(diaryService.listUserDiaries(TEMP_USER_ID, tag, keyword));
    }

    // @GetMapping("/{id}"): 映射 HTTP GET /api/diaries/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Diary> getDiary(@PathVariable Long id) {
        return ResponseEntity.ok(diaryService.getDiaryById(id, TEMP_USER_ID));
    }

    // @GetMapping("/today"): 映射 HTTP GET /api/diaries/today
    @GetMapping("/today")
    public ResponseEntity<Diary> getTodayDiary() {
        Optional<Diary> todayDiary = diaryService.getTodayDiary(TEMP_USER_ID);
        // 有数据返回 200；没有数据返回 204（无响应体）
        return todayDiary.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.noContent().build());
    }
}
