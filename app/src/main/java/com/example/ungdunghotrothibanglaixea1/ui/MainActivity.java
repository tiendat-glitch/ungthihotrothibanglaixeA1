package com.example.ungdunghotrothibanglaixea1.ui;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.example.ungdunghotrothibanglaixea1.R;
import com.example.ungdunghotrothibanglaixea1.database.DatabaseHelper;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Khởi tạo database ngay lập tức. Việc copy từ assets thường rất nhanh.
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        dbHelper.checkAndCopyDatabase();

        CardView btnThiBoDe = findViewById(R.id.btn_thi_theo_bo_de);
        CardView btnDeNgauNhien = findViewById(R.id.btn_de_ngau_nhien);
        CardView btnOnTap = findViewById(R.id.btn_on_tap_chuong);
        CardView btnDiemLiet = findViewById(R.id.btn_cau_diem_liet);
        CardView btnHaySai = findViewById(R.id.btn_cau_hay_sai);
        CardView btnTop50 = findViewById(R.id.btn_top_50);
        CardView btnBienBao = findViewById(R.id.btn_bien_bao);
        CardView btnMeo = findViewById(R.id.btn_meo_ghi_nho);

        btnThiBoDe.setOnClickListener(v -> startActivity(new Intent(this, ExamListActivity.class)));

        btnDeNgauNhien.setOnClickListener(v -> {
            Intent intent = new Intent(this, ExamDetailActivity.class);
            intent.putExtra("MODE", "RANDOM");
            startActivity(intent);
        });

        btnDiemLiet.setOnClickListener(v -> {
            Intent intent = new Intent(this, ExamDetailActivity.class);
            intent.putExtra("MODE", "CRITICAL");
            startActivity(intent);
        });

        btnHaySai.setOnClickListener(v -> {
            Intent intent = new Intent(this, ExamDetailActivity.class);
            intent.putExtra("MODE", "WRONG_LIST");
            startActivity(intent);
        });

        btnOnTap.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ChapterListActivity.class);
            startActivity(intent);
        });

        btnTop50.setOnClickListener(v -> {
            Intent intent = new Intent(this, ExamDetailActivity.class);
            intent.putExtra("MODE", "TOP50");
            startActivity(intent);
        });
        if (btnBienBao != null) {
            btnBienBao.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, TrafficSignActivity.class);
                startActivity(intent);
            });
        }
        if (btnMeo != null) {
            btnMeo.setOnClickListener(v -> {
                startActivity(new Intent(this, TipsActivity.class));
            });
        }
    }
}