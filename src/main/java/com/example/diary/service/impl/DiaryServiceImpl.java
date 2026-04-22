package com.example.diary.service.impl;

import com.example.diary.dto.DiaryRequest;
import com.example.diary.entity.Diary;
import com.example.diary.exception.BusinessException;
import com.example.diary.exception.ResourceNotFoundException;
import com.example.diary.repository.DiaryRepository;
import com.example.diary.service.DiaryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * 业务层实现：
 * 1) 处理业务规则（每天只能写一篇）
 * 2) 处理“当前用户”的数据边界
 * 3) 调用 Repository 完成数据库读写
 */
// @Service: 把当前类交给 Spring 容器管理，标识为业务层组件
@Service
public class DiaryServiceImpl implements DiaryService {

    // 仅允许中文/英文/数字，不允许标点和特殊字符
    private static final Pattern TAG_PATTERN = Pattern.compile("^[\\p{L}\\p{N}]+$");

    private final DiaryRepository diaryRepository;

    public DiaryServiceImpl(DiaryRepository diaryRepository) {
        this.diaryRepository = diaryRepository;
    }

    @Override
    // @Transactional: 当前方法在事务中执行，出现运行时异常会回滚
    @Transactional
    public Diary createDiary(DiaryRequest request, Long userId) {
        // 先拿到今天日期（不含时分秒）
        LocalDate today = LocalDate.now();
        // 创建前先校验：当前用户今天是否已写过
        boolean alreadyExists = diaryRepository.existsByUserIdAndDiaryDate(userId, today);
        if (alreadyExists) {
            throw new BusinessException("今天已经写过日记了");
        }

        // 初始化实体并设置时间字段
        LocalDateTime now = LocalDateTime.now();
        Diary diary = new Diary();
        // trim() 避免用户只在前后输入空格
        diary.setTitle(request.getTitle().trim());
        diary.setContent(request.getContent().trim());
        diary.setTags(normalizeTags(request.getTags()));
        diary.setUserId(userId);
        diary.setCreatedTime(now);
        diary.setUpdatedTime(now);
        diary.setDiaryDate(now.toLocalDate());
        return diaryRepository.save(diary);
    }

    @Override
    // 删除属于写操作，需要事务保证一致性
    @Transactional
    public void deleteDiary(Long id, Long userId) {
        // 先做权限范围查询（id + userId），找不到则抛 404
        Diary diary = getDiaryById(id, userId);
        diaryRepository.delete(diary);
    }

    @Override
    // 更新属于写操作，需要事务
    @Transactional
    public Diary updateDiary(Long id, DiaryRequest request, Long userId) {
        // 只允许修改当前用户自己的日记
        Diary diary = getDiaryById(id, userId);
        diary.setTitle(request.getTitle().trim());
        diary.setContent(request.getContent().trim());
        diary.setTags(normalizeTags(request.getTags()));
        // 更新时间在这里手动刷新，实体的 @PreUpdate 也会兜底更新
        diary.setUpdatedTime(LocalDateTime.now());
        return diaryRepository.save(diary);
    }

    @Override
    // readOnly = true: 只读事务，提示底层优化，不做写入
    @Transactional(readOnly = true)
    public List<Diary> listUserDiaries(Long userId, String tag, String keyword) {
        return diaryRepository.searchByUserIdAndTagAndKeyword(
                userId,
                normalizeQueryParam(tag),
                normalizeQueryParam(keyword)
        );
    }

    @Override
    // 查询单条也是只读事务
    @Transactional(readOnly = true)
    public Diary getDiaryById(Long id, Long userId) {
        // Optional + orElseThrow 是常见写法：找不到直接抛业务异常
        return diaryRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("日记不存在"));
    }

    @Override
    // 查询今天日记也是只读事务
    @Transactional(readOnly = true)
    public Optional<Diary> getTodayDiary(Long userId) {
        return diaryRepository.findByUserIdAndDiaryDate(userId, LocalDate.now());
    }

    private String normalizeQueryParam(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String normalizeTags(String tags) {
        String normalized = normalizeQueryParam(tags);
        if (normalized == null) {
            return null;
        }
        // 逗号也不允许：当前 tags 字段只接受单个标签值
        if (normalized.contains(",")) {
            throw new BusinessException("标签不能包含逗号");
        }
        // 限制标签字符集：仅中文/英文/数字
        if (!TAG_PATTERN.matcher(normalized).matches()) {
            throw new BusinessException("标签只能包含中文、英文或数字，不能包含标点或特殊字符");
        }
        // 标签长度限制为 1~5 个字符
        if (normalized.length() < 1 || normalized.length() > 5) {
            throw new BusinessException("标签长度必须为1到5个字");
        }
        return normalized;
    }
}
