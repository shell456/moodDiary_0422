package com.diary.api;

import com.diary.model.Diary;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface DiaryApi {

    @GET("api/diaries")
    Call<List<Diary>> getDiaries(@Header("X-UserId") String userId);

    @POST("api/diaries")
    Call<Diary> createDiary(@Header("X-UserId") String userId, @Body Map<String, String> body);

    @PUT("api/diaries/{id}")
    Call<Diary> updateDiary(@Header("X-UserId") String userId, @Path("id") long id, @Body Map<String, String> body);

    @DELETE("api/diaries/{id}")
    Call<Void> deleteDiary(@Header("X-UserId") String userId, @Path("id") long id);

    class Factory {
        private static final String BASE_URL = "http://10.0.2.2:8080/";
        private static DiaryApi instance;

        public static DiaryApi getInstance() {
            if (instance == null) {
                Retrofit retrofit = new Retrofit.Builder()
                        .baseUrl(BASE_URL)
                        .addConverterFactory(GsonConverterFactory.create())
                        .build();
                instance = retrofit.create(DiaryApi.class);
            }
            return instance;
        }
    }
}
