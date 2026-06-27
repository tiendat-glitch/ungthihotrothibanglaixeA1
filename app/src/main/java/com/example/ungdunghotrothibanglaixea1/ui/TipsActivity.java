package com.example.ungdunghotrothibanglaixea1.ui;

import android.os.Bundle;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.ungdunghotrothibanglaixea1.R;
import com.example.ungdunghotrothibanglaixea1.models.Tip;
import java.util.ArrayList;
import java.util.List;

public class TipsActivity extends AppCompatActivity {

    private RecyclerView rvTips;
    private TipAdapter adapter;
    private List<Tip> tipList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tips);

        ImageView ivBack = findViewById(R.id.iv_tips_back);
        ivBack.setOnClickListener(v -> finish());

        rvTips = findViewById(R.id.rv_tips);
        rvTips.setLayoutManager(new LinearLayoutManager(this));

        loadDemoData();

        adapter = new TipAdapter(tipList);
        rvTips.setAdapter(adapter);
    }

    private void loadDemoData() {
        // Mẹo 1
        String content1 = "• Câu hỏi về hành vi bị cấm: nếu một đáp án nêu rõ \"bị nghiêm cấm / không được phép / không được\" và bám đúng câu hỏi thì thường là đáp án đúng.\n" +
                "• Xe đi tốc độ chậm hơn phải đi về bên phải theo chiều đi của mình.\n" +
                "• Trong khu đông dân cư, khu vực cơ sở khám chữa bệnh (trừ nơi có biển cấm còi), chỉ được dùng còi từ 05:00 đến 22:00.\n" +
                "• Trong đô thị/khu đông dân cư có hệ thống chiếu sáng đang hoạt động: dùng đèn chiếu gần.\n" +
                "• Chuyển làn: phải bật tín hiệu báo rẽ trước khi chuyển làn.\n" +
                "• Chuyển hướng: quan sát, giảm tốc độ, có tín hiệu rẽ, chuyển dần vào làn gần hướng rẽ rồi mới rẽ khi an toàn.\n" +
                "• Khi xe sau xin vượt và đủ điều kiện an toàn: giảm tốc độ, bật tín hiệu rẽ phải, đi sát phải để nhường.";
        
        tipList.add(new Tip("1. Quy tắc giao thông", 
                "Hành vi bị cấm, tốc độ, chuyển làn, nhường đường", 
                content1, 
                android.R.drawable.ic_menu_edit));

        // Mẹo 2
        String content2 = "Không vượt trên\n" +
                "• Cầu hẹp chỉ có 1 làn xe.\n" +
                "• Đường cong có tầm nhìn hạn chế.\n" +
                "• Nơi đường giao nhau.\n" +
                "• Nơi đường bộ giao nhau cùng mức với đường sắt.\n" +
                "• Khi gặp xe ưu tiên đang phát tín hiệu.\n\n" +
                "Được vượt bên phải khi\n" +
                "• Xe phía trước có tín hiệu rẽ trái hoặc đang rẽ trái.\n" +
                "• Xe chuyên dùng đang làm việc trên đường mà không thể vượt bên trái.\n" +
                "• Xe phía trước đang đi sát lề trái.\n\n" +
                "Cấm quay đầu\n" +
                "• Phần đường dành cho người đi bộ qua đường.\n" +
                "• Trên cầu, đầu cầu, gầm cầu vượt, ngầm.\n" +
                "• Nơi giao nhau cùng mức với đường sắt.\n" +
                "• Đường hẹp, đường dốc, đoạn cong khuất tầm nhìn.\n" +
                "• Đường cao tốc, trong hầm, đường một chiều.";

        tipList.add(new Tip("2. Vượt xe – Quay đầu – Lùi xe – Dừng đỗ", 
                "Các trường hợp cấm vượt, cấm quay đầu, cấm lùi", 
                content2, 
                android.R.drawable.ic_menu_share));

        // Mẹo 3
        String content3 = "Người lái và người chở phải\n" +
                "• Đội mũ bảo hiểm đúng quy chuẩn.\n" +
                "• Cài quai đúng quy cách.\n\n" +
                "Xe mô tô/xe gắn máy không được\n" +
                "• Kéo, đẩy xe khác.\n" +
                "• Đi dàn hàng ngang.\n" +
                "• Buông cả hai tay.\n" +
                "• Dùng chân chống quẹt xuống đường.\n" +
                "• Dùng ô.\n" +
                "• Dùng tay cầm điện thoại hay thiết bị điện tử khi đang điều khiển.\n" +
                "• Người ngồi sau không được bám, kéo hoặc đẩy phương tiện khác.";

        tipList.add(new Tip("3. Mô tô – Xe gắn máy", 
                "Mũ bảo hiểm, hành vi bị cấm, chở người", 
                content3, 
                android.R.drawable.ic_menu_directions));
    }
}
