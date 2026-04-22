package com.example.diary.service;

import com.example.diary.dto.DiaryRequest;
import com.example.diary.entity.Diary;

import java.util.List;
import java.util.Optional;

public interface DiaryService {

    Diary createDiary(DiaryRequest request, Long userId);

    void deleteDiary(Long id, Long userId);

    Diary updateDiary(Long id, DiaryRequest request, Long userId);

    List<Diary> listUserDiaries(Long userId, String tag, String keyword);

    Diary getDiaryById(Long id, Long userId);

    Optional<Diary> getTodayDiary(Long userId);
}
