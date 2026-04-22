package com.diary;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class GuideActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_guide);

        MaterialButton btnStart = findViewById(R.id.btnStartJourney);
        btnStart.setOnClickListener(v -> {
            // 点击“开启治愈之旅”后进入列表页，并结束当前页
            startActivity(new Intent(this, ListActivity.class));
            finish();
        });
    }
}
