package com.example.ungdunghotrothibanglaixea1.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.ungdunghotrothibanglaixea1.R;
import com.example.ungdunghotrothibanglaixea1.models.Tip;
import java.util.List;

public class TipAdapter extends RecyclerView.Adapter<TipAdapter.TipViewHolder> {

    private List<Tip> tipList;

    public TipAdapter(List<Tip> tipList) {
        this.tipList = tipList;
    }

    @NonNull
    @Override
    public TipViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_tip, parent, false);
        return new TipViewHolder(view);
    }
    public static class TipViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDesc, tvContent;
        ImageView ivIcon, ivArrow;
        LinearLayout layoutHeader, layoutContent;

        public TipViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_tip_title);
            tvDesc = itemView.findViewById(R.id.tv_tip_desc);
            tvContent = itemView.findViewById(R.id.tv_tip_content);
            ivIcon = itemView.findViewById(R.id.iv_tip_icon);
            ivArrow = itemView.findViewById(R.id.iv_arrow);
            layoutHeader = itemView.findViewById(R.id.layout_header);
            layoutContent = itemView.findViewById(R.id.layout_content);
        }
    }
    @Override
    public void onBindViewHolder(@NonNull TipViewHolder holder, int position) {
        Tip tip = tipList.get(position);
        holder.tvTitle.setText(tip.getTitle());
        holder.tvDesc.setText(tip.getDescription());
        holder.tvContent.setText(tip.getContent());
        holder.ivIcon.setImageResource(tip.getIconRes());

        boolean isExpanded = tip.isExpanded();
        holder.layoutContent.setVisibility(isExpanded ? View.VISIBLE : View.GONE);
        holder.ivArrow.setRotation(isExpanded ? 180 : 0);

        holder.layoutHeader.setOnClickListener(v -> {
            tip.setExpanded(!tip.isExpanded());
            notifyItemChanged(position);
        });
    }

    @Override
    public int getItemCount() {
        return tipList.size();
    }

}