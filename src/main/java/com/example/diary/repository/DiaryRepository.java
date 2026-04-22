package com.example.diary.repository;

import com.example.diary.entity.Diary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 数据访问层（DAO/Repository）。
 * 继承 JpaRepository 后可直接获得基础 CRUD 能力。
 */
public interface DiaryRepository extends JpaRepository<Diary, Long> {

    // 查询某个用户在某一天是否已经写过日记（用于“每天一篇”校验）
    boolean existsByUserIdAndDiaryDate(Long userId, LocalDate diaryDate);

    // 查询某个用户在某一天的日记（比如“查询今天日记”）
    Optional<Diary> findByUserIdAndDiaryDate(Long userId, LocalDate diaryDate);

    // 按 id + userId 查询，避免访问到别人的数据
    Optional<Diary> findByIdAndUserId(Long id, Long userId);

    // 查询当前用户全部日记，并按创建时间倒序
    List<Diary> findAllByUserIdOrderByCreatedTimeDesc(Long userId);

    // 组合筛选：按用户 + 标签 + 关键词（标题/内容）查询
    @Query("SELECT d FROM Diary d " +
            "WHERE d.userId = :userId " +
            "AND (:tag IS NULL OR :tag = '' OR LOWER(d.tags) LIKE LOWER(CONCAT('%', :tag, '%'))) " +
            "AND (:keyword IS NULL OR :keyword = '' " +
            "OR LOWER(d.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(d.content) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
            "ORDER BY d.createdTime DESC")
    List<Diary> searchByUserIdAndTagAndKeyword(@Param("userId") Long userId,
                                                @Param("tag") String tag,
                                                @Param("keyword") String keyword);
}
