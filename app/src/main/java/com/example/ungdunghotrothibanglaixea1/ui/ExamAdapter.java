package com.example.ungdunghotrothibanglaixea1.ui;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.ungdunghotrothibanglaixea1.R;
import com.example.ungdunghotrothibanglaixea1.database.ExamResultStorage;
import com.example.ungdunghotrothibanglaixea1.models.Exam;

import java.util.List;

public class ExamAdapter extends BaseAdapter {
    private final Context context;
    private final List<Exam> examList;

    public ExamAdapter(Context context, List<Exam> examList) {
        this.context = context;
        this.examList = examList;
    }

    @Override
    public int getCount() {
        return examList.size();
    }

    @Override
    public Object getItem(int position) {
        return examList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_exam_grid, parent, false);
        }

        Exam exam = examList.get(position);
        int examNum = exam.getExamNumber();

        TextView tvId = convertView.findViewById(R.id.tv_exam_id);
        LinearLayout container = convertView.findViewById(R.id.layout_container);
        LinearLayout layoutStats = convertView.findViewById(R.id.layout_stats);
        TextView tvCorrect = convertView.findViewById(R.id.tv_stat_correct);
        TextView tvWrong = convertView.findViewById(R.id.tv_stat_wrong);

        tvId.setText(String.valueOf(examNum));

        if (ExamResultStorage.isExamDone(context, examNum)) {
            container.setBackgroundColor(Color.parseColor("#FFEBEE"));
            layoutStats.setVisibility(View.VISIBLE);
            tvCorrect.setText(String.valueOf(ExamResultStorage.getCorrectCount(context, examNum)));
            tvWrong.setText(String.valueOf(ExamResultStorage.getWrongCount(context, examNum)));
        } else {
            container.setBackgroundColor(Color.WHITE);
            layoutStats.setVisibility(View.INVISIBLE);
        }

        return convertView;
    }
}