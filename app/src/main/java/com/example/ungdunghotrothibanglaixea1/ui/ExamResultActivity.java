package com.example.ungdunghotrothibanglaixea1.ui;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.ungdunghotrothibanglaixea1.R;
import com.example.ungdunghotrothibanglaixea1.models.Question;
import java.util.ArrayList;
import java.util.List;

public class ExamResultActivity extends AppCompatActivity {
    private int examNumber, correctCount, wrongCount;
    private int[] questionStatus; // 1: Đúng, 2: Sai, 0: Chưa làm
    private static List<Question> staticQuestions = new ArrayList<>();

    public static void setQuestionList(List<Question> list) {
        staticQuestions = list;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exam_result);

        String mode = getIntent().getStringExtra("MODE");
        examNumber = getIntent().getIntExtra("EXAM_NUMBER", 1);
        correctCount = getIntent().getIntExtra("CORRECT_COUNT", 0);
        wrongCount = getIntent().getIntExtra("WRONG_COUNT", 0);
        questionStatus = getIntent().getIntArrayExtra("QUESTION_STATUS");

        TextView tvToolbarTitle = findViewById(R.id.tv_result_toolbar_title);
        TextView tvStatus = findViewById(R.id.tv_result_status);
        TextView tvScore = findViewById(R.id.tv_result_score);
        TextView tvPercent = findViewById(R.id.tv_result_percent);
        GridView gridView = findViewById(R.id.grid_view_result_numbers);
        ImageView ivBack = findViewById(R.id.iv_result_back);

        ivBack.setOnClickListener(v -> finish());

        if ("RANDOM".equals(mode)) {
            tvToolbarTitle.setText("Kết quả thi thử");
        } else {
            tvToolbarTitle.setText("Kết quả đề thi số " + examNumber);
        }
        
        int totalQuestions = staticQuestions != null ? staticQuestions.size() : 25;
        tvScore.setText(correctCount + "/" + totalQuestions);

        int percent = (totalQuestions > 0) ? (correctCount * 100) / totalQuestions : 0;
        tvPercent.setText(percent + "%");

        // Check Đạt/Không đạt
        boolean hasCriticalError = false;
        if (questionStatus != null && staticQuestions != null && staticQuestions.size() == questionStatus.length) {
            for (int i = 0; i < questionStatus.length; i++) {
                if (questionStatus[i] == 2 && "1".equals(staticQuestions.get(i).getIs_diem_liet())) {
                    hasCriticalError = true;
                    break;
                }
            }
        }

        if (correctCount >= 21 && !hasCriticalError) {
            tvStatus.setText("Bạn ĐÃ ĐẠT.");
            tvStatus.setTextColor(Color.parseColor("#2E7D32"));
        } else {
            tvStatus.setText("Bạn KHÔNG ĐẠT.");
            tvStatus.setTextColor(Color.parseColor("#D32F2F"));
        }

        TextView tvFilterCorrect = findViewById(R.id.tv_filter_correct);
        TextView tvFilterWrong = findViewById(R.id.tv_filter_wrong);
        TextView tvFilterUnanswered = findViewById(R.id.tv_filter_unanswered);

        tvFilterCorrect.setText("✓ " + correctCount);
        tvFilterWrong.setText("✗ " + wrongCount);
        tvFilterUnanswered.setText("⊘ " + (totalQuestions - correctCount - wrongCount));

        gridView.setAdapter(new ResultCircleAdapter());
        gridView.setOnItemClickListener((parent, view, p, id) -> {
            Intent intent = new Intent(ExamResultActivity.this, ExamDetailActivity.class);
            intent.putExtra("MODE", "REVIEW");
            intent.putExtra("EXAM_NUMBER", examNumber);
            intent.putExtra("POSITION", p);
            startActivity(intent);
        });
    }

    private class ResultCircleAdapter extends BaseAdapter {
        @Override public int getCount() { return staticQuestions != null ? staticQuestions.size() : 25; }
        @Override public Object getItem(int p) { return p; }
        @Override public long getItemId(int p) { return p; }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            View view = LayoutInflater.from(ExamResultActivity.this).inflate(R.layout.item_result_circle, parent, false);
            TextView tvCircle = view.findViewById(R.id.tv_circle_number);
            ImageView ivStar = view.findViewById(R.id.iv_star);

            tvCircle.setText(String.valueOf(position + 1));

            GradientDrawable drawable = new GradientDrawable();
            drawable.setShape(GradientDrawable.OVAL);

            if (questionStatus != null && position < questionStatus.length) {
                int status = questionStatus[position];
                if (status == 1) {
                    drawable.setColor(Color.parseColor("#E8F5E9"));
                    tvCircle.setTextColor(Color.parseColor("#2E7D32"));
                } else if (status == 2) {
                    drawable.setColor(Color.parseColor("#FFEBEE"));
                    tvCircle.setTextColor(Color.parseColor("#D32F2F"));
                } else {
                    drawable.setColor(Color.parseColor("#EEEEEE"));
                    tvCircle.setTextColor(Color.DKGRAY);
                }
            }
            tvCircle.setBackground(drawable);

            if (staticQuestions != null && position < staticQuestions.size() && "1".equals(staticQuestions.get(position).getIs_diem_liet())) {
                ivStar.setVisibility(View.VISIBLE);
            } else {
                ivStar.setVisibility(View.GONE);
            }

            return view;
        }
    }
}