package com.example.ungdunghotrothibanglaixea1.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.example.ungdunghotrothibanglaixea1.R;
import com.example.ungdunghotrothibanglaixea1.models.TrafficSign;
import java.util.List;

public class TrafficSignAdapter extends ArrayAdapter<TrafficSign> {

    public TrafficSignAdapter(Context context, List<TrafficSign> objects) {
        super(context, 0, objects);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_traffic_sign, parent, false);
        }

        TrafficSign sign = getItem(position);

        ImageView ivImage = convertView.findViewById(R.id.iv_sign_image);
        TextView tvTitle = convertView.findViewById(R.id.tv_sign_title);
        TextView tvDesc = convertView.findViewById(R.id.tv_sign_desc);

        if (sign != null) {
            tvTitle.setText(sign.getTitle());
            tvDesc.setText(sign.getDescription());

            // LOGIC TỰ ĐỘNG MAP CHỮ THÀNH ID ẢNH TRONG DRAWABLE
            String imgName = sign.getImageName();
            if (imgName != null && !imgName.trim().isEmpty()) {
                // Lấy ID động của tài nguyên ảnh dựa vào tên file lưu trong SQLite
                int resId = getContext().getResources().getIdentifier(
                        imgName.trim(),
                        "drawable",
                        getContext().getPackageName()
                );

                if (resId != 0) {
                    ivImage.setImageResource(resId);
                } else {
                    // Nếu gõ sai tên file ảnh hoặc chưa copy ảnh vào drawable thì hiện ảnh mặc định hệ thống
                    ivImage.setImageResource(android.R.drawable.ic_menu_gallery);
                }
            } else {
                ivImage.setImageResource(android.R.drawable.ic_menu_gallery);
            }
        }

        return convertView;
    }
}