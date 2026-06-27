package com.example.ungdunghotrothibanglaixea1.ui;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.ungdunghotrothibanglaixea1.R;
import com.example.ungdunghotrothibanglaixea1.database.QuestionAccess;
import com.example.ungdunghotrothibanglaixea1.database.WrongQuestionManager;
import com.example.ungdunghotrothibanglaixea1.models.Question;
import java.util.ArrayList;
import java.util.List;

public class ReviewChapterActivity extends AppCompatActivity {
    private TextView tvExamTitle, tvQuestionNumber, tvQuestionText;
    private ImageView ivQuestionImage;
    private RadioGroup rgOptions;
    private RadioButton rbA, rbB, rbC, rbD;
    private GridView gridViewNumbers;
    private Button btnShowAnswer, btnClearContent;

    private List<Question> questionList = new ArrayList<>();
    private int currentPosition = 0;
    private int chapterNumber = 1;
    private ArrayAdapter<String> gridAdapter;
    private List<String> listNums = new ArrayList<>();
    private int[] questionStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exam_detail); // Tái sử dụng layout cũ của bạn

        initViews();
        chapterNumber = getIntent().getIntExtra("CHAPTER_NUMBER", 1);
        tvExamTitle.setText("Ôn tập câu hỏi - Chương " + chapterNumber);

        // Ẩn các thành phần thi thử, hiện thành phần ôn tập chương
        findViewById(R.id.tv_timer).setVisibility(View.GONE);
        findViewById(R.id.btn_submit_exam).setVisibility(View.GONE);
        btnShowAnswer.setVisibility(View.VISIBLE);
        btnClearContent.setVisibility(View.VISIBLE);

        loadChapterQuestions();

        if (questionList.isEmpty()) {
            Toast.makeText(this, "Không có dữ liệu câu hỏi chương này!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        questionStatus = new int[questionList.size()];

        // KHÔI PHỤC TIẾN TRÌNH: Đọc chuẩn dữ liệu cũ từ SQLite lên để hiển thị màu sắc Xanh/Đỏ
        for (int i = 0; i < questionList.size(); i++) {
            Question q = questionList.get(i);
            String userAns = q.getUser_answer();
            if (userAns != null && !userAns.trim().isEmpty()) {
                if (userAns.trim().equals(q.getAnswer().trim())) {
                    questionStatus[i] = 1;
                } else {
                    questionStatus[i] = 2;
                }
            }
        }

        displayQuestion(currentPosition);
        setupQuestionGrid();

        // XỬ LÝ NÚT ĐÁP ÁN: Nơi DUY NHẤT thực hiện chấm điểm và ghi SQLite
        btnShowAnswer.setOnClickListener(v -> {
            Question q = questionList.get(currentPosition);
            String userAns = q.getUser_answer();

            if (userAns == null || userAns.isEmpty()) {
                Toast.makeText(this, "Bạn chưa chọn phương án nào!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (userAns.equals(q.getAnswer())) {
                questionStatus[currentPosition] = 1;
                Toast.makeText(this, "Chính xác!", Toast.LENGTH_SHORT).show();
            } else {
                questionStatus[currentPosition] = 2;
                WrongQuestionManager.addWrongQuestion(this, q.getId());
                Toast.makeText(this, "Sai rồi! Đáp án đúng là: " + q.getAnswer(), Toast.LENGTH_SHORT).show();
            }

            // Ghi nhận trực tiếp dữ liệu đáp án xuống SQLite
            QuestionAccess access = QuestionAccess.getInstance(this);
            access.open();
            access.updateUserAnswer(q.getId(), userAns);
            access.close();

            setRadioGroupEnabled(false);
            gridAdapter.notifyDataSetChanged();
        });

        btnClearContent.setOnClickListener(v -> showClearDialog());
    }

    private void initViews() {
        tvExamTitle = findViewById(R.id.tv_exam_title);
        tvQuestionNumber = findViewById(R.id.tv_question_number);
        tvQuestionText = findViewById(R.id.tv_question_text);
        ivQuestionImage = findViewById(R.id.iv_question_image);
        rgOptions = findViewById(R.id.rg_options);
        rbA = findViewById(R.id.rb_option_a);
        rbB = findViewById(R.id.rb_option_b);
        rbC = findViewById(R.id.rb_option_c);
        rbD = findViewById(R.id.rb_option_d);
        gridViewNumbers = findViewById(R.id.grid_view_numbers);
        btnShowAnswer = findViewById(R.id.btn_show_answer);
        btnClearContent = findViewById(R.id.btn_clear_content);
    }

    private void loadChapterQuestions() {
        QuestionAccess access = QuestionAccess.getInstance(this);
        access.open();
        questionList = access.getQuestionsByChapter(chapterNumber);
        access.close();
    }

    private void displayQuestion(int position) {
        Question q = questionList.get(position);
        tvQuestionNumber.setText("Câu " + (position + 1) + "/" + questionList.size() + ":");

        if ("1".equals(q.getIs_diem_liet())) {
            tvQuestionText.setTextColor(Color.RED);
            tvQuestionText.setText("[ĐIỂM LIỆT] " + q.getQuestion());
        } else {
            tvQuestionText.setTextColor(Color.parseColor("#212121"));
            tvQuestionText.setText(q.getQuestion());
        }

        rgOptions.setOnCheckedChangeListener(null);
        rgOptions.clearCheck();

        rbA.setText(q.getOption_a());
        rbB.setText(q.getOption_b());

        if (q.getOption_c() != null && !q.getOption_c().trim().isEmpty()) {
            rbC.setVisibility(View.VISIBLE); rbC.setText(q.getOption_c());
        } else rbC.setVisibility(View.GONE);

        if (q.getOption_d() != null && !q.getOption_d().trim().isEmpty()) {
            rbD.setVisibility(View.VISIBLE); rbD.setText(q.getOption_d());
        } else rbD.setVisibility(View.GONE);

        String imgName = q.getImage_name();
        if (imgName != null && !imgName.trim().isEmpty()) {
            int resId = getResources().getIdentifier(imgName.trim(), "drawable", getPackageName());
            if (resId != 0) {
                ivQuestionImage.setImageResource(resId);
                ivQuestionImage.setVisibility(View.VISIBLE);
            } else ivQuestionImage.setVisibility(View.GONE);
        } else ivQuestionImage.setVisibility(View.GONE);

        String userAns = q.getUser_answer();
        if ("1".equals(userAns)) rbA.setChecked(true);
        else if ("2".equals(userAns)) rbB.setChecked(true);
        else if ("3".equals(userAns)) rbC.setChecked(true);
        else if ("4".equals(userAns)) rbD.setChecked(true);

        // Khóa tương tác nếu câu này đã nhấn Kiểm tra đáp án trước đó
        if (questionStatus[position] != 0) {
            setRadioGroupEnabled(false);
        } else {
            setRadioGroupEnabled(true);
        }

        rgOptions.setOnCheckedChangeListener((group, checkedId) -> {
            String ansSelected = "";
            if (checkedId == R.id.rb_option_a) ansSelected = "1";
            else if (checkedId == R.id.rb_option_b) ansSelected = "2";
            else if (checkedId == R.id.rb_option_c) ansSelected = "3";
            else if (checkedId == R.id.rb_option_d) ansSelected = "4";

            q.setUser_answer(ansSelected); // Chỉ đổi trên RAM tạm thời
            gridAdapter.notifyDataSetChanged();
        });
    }

    private void setRadioGroupEnabled(boolean enabled) {
        rbA.setEnabled(enabled);
        rbB.setEnabled(enabled);
        rbC.setEnabled(enabled);
        rbD.setEnabled(enabled);
    }

    private void setupQuestionGrid() {
        listNums.clear();
        for (int i = 1; i <= questionList.size(); i++) {
            listNums.add(String.valueOf(i));
        }

        gridAdapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, listNums) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView tv = (TextView) super.getView(position, convertView, parent);
                tv.setGravity(android.view.Gravity.CENTER);
                Question q = questionList.get(position);

                if (questionStatus[position] == 1) {
                    tv.setBackgroundColor(Color.parseColor("#4CAF50")); // Đúng -> Xanh lá
                    tv.setTextColor(Color.WHITE);
                } else if (questionStatus[position] == 2) {
                    tv.setBackgroundColor(Color.parseColor("#F44336")); // Sai -> Đỏ
                    tv.setTextColor(Color.WHITE);
                } else if (position == currentPosition) {
                    tv.setBackgroundColor(Color.parseColor("#BBDEFB")); // Câu hiện hành
                    tv.setTextColor(Color.BLACK);
                } else if (q.getUser_answer() != null && !q.getUser_answer().isEmpty()) {
                    tv.setBackgroundColor(Color.parseColor("#FFE082")); // Chọn hờ chưa kiểm tra -> Màu Vàng
                    tv.setTextColor(Color.BLACK);
                } else {
                    tv.setBackgroundColor(Color.parseColor("#EEEEEE"));
                    tv.setTextColor(Color.DKGRAY);
                }
                return tv;
            }
        };

        gridViewNumbers.setAdapter(gridAdapter);
        gridViewNumbers.setOnItemClickListener((p, v, position, id) -> {
            // Không thực hiện chấm điểm ẩn khi chuyển câu
            currentPosition = position;
            displayQuestion(currentPosition);
            gridAdapter.notifyDataSetChanged();
        });
    }

    private void showClearDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Làm mới chương")
                .setMessage("Bạn muốn xóa toàn bộ tiến trình đã làm của chương này chứ?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    QuestionAccess access = QuestionAccess.getInstance(this);
                    access.open();
                    for (Question q : questionList) {
                        q.setUser_answer("");
                        access.updateUserAnswer(q.getId(), "");
                    }
                    access.close();

                    questionStatus = new int[questionList.size()];
                    currentPosition = 0;
                    displayQuestion(currentPosition);
                    gridAdapter.notifyDataSetChanged();
                    Toast.makeText(this, "Đã làm trống dữ liệu chương này!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", null).show();
    }
}