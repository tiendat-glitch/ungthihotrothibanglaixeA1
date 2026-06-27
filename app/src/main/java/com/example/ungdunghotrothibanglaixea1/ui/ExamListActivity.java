package com.example.ungdunghotrothibanglaixea1.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.ungdunghotrothibanglaixea1.R;
import com.example.ungdunghotrothibanglaixea1.database.ExamResultStorage;
import com.example.ungdunghotrothibanglaixea1.database.QuestionAccess;
import com.example.ungdunghotrothibanglaixea1.database.WrongQuestionManager;
import com.example.ungdunghotrothibanglaixea1.models.Exam;
import com.example.ungdunghotrothibanglaixea1.models.Question;
import java.util.ArrayList;
import java.util.List;

public class ExamListActivity extends AppCompatActivity {
    private Button btnClearAllData;
    private GridView gridViewExams;
    private ImageView ivBack;
    private List<Exam> examList = new ArrayList<>();
    private ExamAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exam_list);

        gridViewExams = findViewById(R.id.grid_view_exams);
        btnClearAllData = findViewById(R.id.btn_clear_all_data);
        ivBack = findViewById(R.id.iv_back);

        if (ivBack != null) {
            ivBack.setOnClickListener(v -> finish());
        }

        for (int i = 1; i <= 10; i++) {
            examList.add(new Exam(i, "Bộ đề số " + i));
        }

        adapter = new ExamAdapter(this, examList);
        gridViewExams.setAdapter(adapter);

        gridViewExams.setOnItemClickListener((parent, view, position, id) -> {
            int examNum = examList.get(position).getExamNumber();
            if (ExamResultStorage.isExamDone(this, examNum)) {
                openResult(examNum);
            } else {
                Intent intent = new Intent(ExamListActivity.this, ExamDetailActivity.class);
                intent.putExtra("MODE", "FIXED");
                intent.putExtra("EXAM_NUMBER", examNum);
                startActivity(intent);
            }
        });

        btnClearAllData.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Xóa dữ liệu ôn thi")
                    .setMessage("Bạn có muốn xóa toàn bộ lịch sử câu hỏi sai và nội dung làm bài trước đó?")
                    .setPositiveButton("Xóa", (dialog, which) -> {
                        WrongQuestionManager.clearWrongQuestions(this);
                        getSharedPreferences("GPLX_Exam_Results", MODE_PRIVATE).edit().clear().apply();
                        QuestionAccess access = QuestionAccess.getInstance(this);
                        access.open();
                        access.resetAllUserAnswers();
                        access.close();
                        Toast.makeText(this, "Đã xóa sạch toàn bộ lịch sử!", Toast.LENGTH_SHORT).show();
                        adapter.notifyDataSetChanged();
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });
    }

    public void setContentView(int activityExamList) {
    }

    private void openResult(int examNum) {
        QuestionAccess access = QuestionAccess.getInstance(this);
        access.open();
        List<Question> questions = access.getFixedExam(examNum);
        String savedAnswers = ExamResultStorage.getExamAnswers(this, examNum);
        int[] questionStatus = new int[questions.size()];
        int correct = ExamResultStorage.getCorrectCount(this, examNum);
        int wrong = ExamResultStorage.getWrongCount(this, examNum);
        
        if (!savedAnswers.isEmpty()) {
            String[] ansArray = savedAnswers.split(",", -1);
            for (int i = 0; i < questions.size() && i < ansArray.length; i++) {
                String uAns = ansArray[i];
                questions.get(i).setUser_answer(uAns);
                if (!uAns.isEmpty()) {
                    if (uAns.equals(questions.get(i).getAnswer())) {
                        questionStatus[i] = 1;
                    } else {
                        questionStatus[i] = 2;
                    }
                }
            }
        }
        access.close();

        ExamResultActivity.setQuestionList(questions);
        Intent intent = new Intent(this, ExamResultActivity.class);
        intent.putExtra("MODE", "FIXED");
        intent.putExtra("EXAM_NUMBER", examNum);
        intent.putExtra("CORRECT_COUNT", correct);
        intent.putExtra("WRONG_COUNT", wrong);
        intent.putExtra("QUESTION_STATUS", questionStatus);
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }
}