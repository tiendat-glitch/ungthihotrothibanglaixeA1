package com.example.ungdunghotrothibanglaixea1.ui;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.ListView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.ungdunghotrothibanglaixea1.R;
import com.example.ungdunghotrothibanglaixea1.database.TrafficSignAccess;
import com.example.ungdunghotrothibanglaixea1.models.TrafficSign;
import com.google.android.material.tabs.TabLayout;
import java.util.ArrayList;
import java.util.List;

public class TrafficSignActivity extends AppCompatActivity {
    private TabLayout tabLayout;
    private ListView lvSigns;
    private List<TrafficSign> signList;
    private TrafficSignAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_traffic_sign);

        tabLayout = findViewById(R.id.tab_layout_signs);
        lvSigns = findViewById(R.id.lv_traffic_signs);
        signList = new ArrayList<>();

        // Khởi tạo các Tab đúng theo cấu trúc thư mục và file CSV của bạn
        tabLayout.addTab(tabLayout.newTab().setText("Biển báo cấm").setTag("cam"));
        tabLayout.addTab(tabLayout.newTab().setText("Biển báo nguy hiểm").setTag("nguy_hiem"));
        tabLayout.addTab(tabLayout.newTab().setText("Biển hiệu lệnh").setTag("hieu_lenh"));
        tabLayout.addTab(tabLayout.newTab().setText("Biển chỉ dẫn").setTag("chi_dan"));
        tabLayout.addTab(tabLayout.newTab().setText("Biển phụ").setTag("phu"));
        tabLayout.addTab(tabLayout.newTab().setText("Vạch kẻ đường").setTag("vach_ke"));

        // Mặc định nạp dữ liệu cho Tab đầu tiên (Biển báo cấm) ngay khi mở màn hình
        loadDataBySignType("cam");

        // Lắng nghe sự kiện khi người dùng click hoặc vuốt chuyển đổi giữa các Tab
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                String selectedType = (String) tab.getTag();
                loadDataBySignType(selectedType);
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    // Hàm gọi vào SQLite lấy biển báo theo "type" và cập nhật lên ListView
    private void loadDataBySignType(String type) {
        signList.clear();

        TrafficSignAccess access = TrafficSignAccess.getInstance(this);
        access.open();

        // Gọi hàm vừa cập nhật ở tầng database sạch sẽ
        List<TrafficSign> data = access.getTrafficSignsByType(type);
        if (data != null) {
            signList.addAll(data);
        }

        access.close();

        if (signList.isEmpty()) {
            android.widget.Toast.makeText(this, "Không tìm thấy dữ liệu biển báo cho mục này", android.widget.Toast.LENGTH_SHORT).show();
        }

        adapter = new TrafficSignAdapter(this, signList);
        lvSigns.setAdapter(adapter);
    }
}