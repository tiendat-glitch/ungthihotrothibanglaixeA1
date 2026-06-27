package com.example.ungdunghotrothibanglaixea1.ui;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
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
import com.example.ungdunghotrothibanglaixea1.database.ExamResultStorage;
import com.example.ungdunghotrothibanglaixea1.database.QuestionAccess;
import com.example.ungdunghotrothibanglaixea1.database.WrongQuestionManager;
import com.example.ungdunghotrothibanglaixea1.models.Question;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class ExamDetailActivity extends AppCompatActivity {
    private TextView tvExamTitle, tvTimer, tvQuestionNumber, tvQuestionText;
    private ImageView ivQuestionImage;
    private RadioGroup rgOptions;
    private RadioButton rbA, rbB, rbC, rbD;
    private GridView gridViewNumbers;
    private Button btnSubmit, btnShowAnswer, btnClearContent;
    private View layoutMainContent, layoutEmptyState;
    private TextView tvEmptyMessage;

    private List<Question> questionList = new ArrayList<>();
    private int currentPosition = 0;
    private String mode = "FIXED";
    private int examNumber = 1;

    private CountDownTimer countDownTimer;
    private long timeLeftInMillis = 20 * 60 * 1000;
    private ArrayAdapter<String> gridAdapter;
    private List<String> listNums = new ArrayList<>();
    
    // Lưu các câu đã khóa (sau khi nhấn Đáp án hoặc ở chế độ Xem lại)
    private Set<Integer> lockedPositions = new HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exam_detail);

        initViews();
        mode = getIntent().getStringExtra("MODE");
        if (mode == null) mode = "FIXED";
        examNumber = getIntent().getIntExtra("EXAM_NUMBER", 1);

        setupInterfaceByMode();
        loadQuestionsBasedOnMode();

        if (questionList.isEmpty()) {
            layoutMainContent.setVisibility(View.GONE);
            layoutEmptyState.setVisibility(View.VISIBLE);
            if ("WRONG_LIST".equals(mode)) {
                tvEmptyMessage.setText(getString(R.string.empty_wrong_list));
            } else {
                tvEmptyMessage.setText(getString(R.string.empty_no_data));
            }
            return;
        }

        displayQuestion(currentPosition);
        setupQuestionGrid();

        btnSubmit.setOnClickListener(v -> showSubmitDialog());
        
        btnShowAnswer.setOnClickListener(v -> {
            Question q = questionList.get(currentPosition);
            String userAns = q.getUser_answer();
            if (userAns != null && !userAns.isEmpty()) {
                lockedPositions.add(currentPosition);

                // Chỉ lưu vào cơ sở dữ liệu nếu đang ở các chế độ ôn tập
                if (!"FIXED".equals(mode) && !"RANDOM".equals(mode) && !"REVIEW".equals(mode)) {
                    QuestionAccess access = QuestionAccess.getInstance(this);
                    access.open();
                    access.updateUserAnswer(q.getId(), userAns);
                    access.close();
                }

                // Nếu sai, lưu vào danh sách câu sai
                if (!userAns.equals(q.getAnswer())) {
                    WrongQuestionManager.addWrongQuestion(this, q.getId());
                }

                displayQuestion(currentPosition);
                gridAdapter.notifyDataSetChanged();
            } else {
                Toast.makeText(this, "Vui lòng chọn đáp án trước!", Toast.LENGTH_SHORT).show();
            }
        });

        btnClearContent.setOnClickListener(v -> showClearDialog());
    }

    private void initViews() {
        tvExamTitle = findViewById(R.id.tv_exam_title);
        tvTimer = findViewById(R.id.tv_timer);
        tvQuestionNumber = findViewById(R.id.tv_question_number);
        tvQuestionText = findViewById(R.id.tv_question_text);
        ivQuestionImage = findViewById(R.id.iv_question_image);
        rgOptions = findViewById(R.id.rg_options);
        rbA = findViewById(R.id.rb_option_a);
        rbB = findViewById(R.id.rb_option_b);
        rbC = findViewById(R.id.rb_option_c);
        rbD = findViewById(R.id.rb_option_d);
        gridViewNumbers = findViewById(R.id.grid_view_numbers);
        btnSubmit = findViewById(R.id.btn_submit_exam);
        btnShowAnswer = findViewById(R.id.btn_show_answer);
        btnClearContent = findViewById(R.id.btn_clear_content);
        layoutMainContent = findViewById(R.id.layout_main_content);
        layoutEmptyState = findViewById(R.id.layout_empty_state);
        tvEmptyMessage = findViewById(R.id.tv_empty_message);
    }

    private void setupInterfaceByMode() {
        btnShowAnswer.setVisibility(View.VISIBLE);
        if ("FIXED".equals(mode) || "RANDOM".equals(mode)) {
            tvExamTitle.setText("FIXED".equals(mode) ? "Bộ đề số " + examNumber : "Đề thi ngẫu nhiên");
            tvTimer.setVisibility(View.VISIBLE);
            btnSubmit.setVisibility(View.VISIBLE);
            btnClearContent.setVisibility(View.GONE);
            startTimer();
        } else {
            tvTimer.setVisibility(View.GONE);
            btnSubmit.setVisibility(View.GONE);
            btnClearContent.setVisibility(View.VISIBLE);

            if ("CRITICAL".equals(mode)) tvExamTitle.setText("20 câu điểm liệt");
            else if ("TOP50".equals(mode)) tvExamTitle.setText("Top 50 câu cần chú ý");
            else if ("WRONG_LIST".equals(mode)) tvExamTitle.setText("Câu hay bị sai");
            else if ("CHAPTER".equals(mode)) tvExamTitle.setText("Ôn tập theo chương");
            else if ("REVIEW".equals(mode)) {
                tvExamTitle.setText("Xem lại kết quả đề " + examNumber);
                btnClearContent.setVisibility(View.GONE);
                btnShowAnswer.setVisibility(View.GONE);
                currentPosition = getIntent().getIntExtra("POSITION", 0);
            }
        }
    }

    private void loadQuestionsBasedOnMode() {
        QuestionAccess access = QuestionAccess.getInstance(this);
        access.open();
        if ("FIXED".equals(mode)) {
            questionList = access.getFixedExam(examNumber);
        } else if ("RANDOM".equals(mode)) {
            questionList = access.generateRandomExam();
        } else if ("CRITICAL".equals(mode)) {
            questionList = access.getCriticalQuestions();
        } else if ("TOP50".equals(mode)) {
            questionList = access.getTop50Questions();
        } else if ("CHAPTER".equals(mode)) {
            int chapter = getIntent().getIntExtra("CHAPTER_NUMBER", 1);
            questionList = access.getQuestionsByChapter(chapter);
        } else if ("WRONG_LIST".equals(mode)) {
            questionList = access.getWrongQuestionsList(WrongQuestionManager.getWrongQuestionIds(this));
        } else if ("REVIEW".equals(mode)) {
            questionList = access.getFixedExam(examNumber);
            String savedAnswers = ExamResultStorage.getExamAnswers(this, examNumber);
            if (!savedAnswers.isEmpty()) {
                String[] ansArray = savedAnswers.split(",", -1);
                for (int i = 0; i < questionList.size() && i < ansArray.length; i++) {
                    questionList.get(i).setUser_answer(ansArray[i]);
                    if (!ansArray[i].isEmpty()) lockedPositions.add(i);
                }
            }
        }
        
        // Khi thi bộ đề hoặc đề ngẫu nhiên, không lấy dữ liệu đã lưu từ phần Ôn tập
        if ("FIXED".equals(mode) || "RANDOM".equals(mode)) {
            for (Question q : questionList) {
                q.setUser_answer("");
            }
        }
        
        // Với các mode ôn tập, nếu đã có user_answer thì cũng coi như là đã khóa để hiện màu
        if (!"FIXED".equals(mode) && !"RANDOM".equals(mode) && !"REVIEW".equals(mode)) {
             for (int i = 0; i < questionList.size(); i++) {
                 String ans = questionList.get(i).getUser_answer();
                 if (ans != null && !ans.isEmpty()) {
                     lockedPositions.add(i);
                 }
             }
        }
        access.close();
    }

    private void displayQuestion(int position) {
        Question q = questionList.get(position);
        
        if ("WRONG_LIST".equals(mode)) {
            tvQuestionNumber.setText("Câu " + q.getId() + ":");
        } else {
            tvQuestionNumber.setText("Câu " + (position + 1) + "/" + questionList.size() + ":");
        }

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

        resetOptionsUI();

        String userAns = q.getUser_answer();
        String correctAns = q.getAnswer();

        if ("1".equals(userAns)) rbA.setChecked(true);
        else if ("2".equals(userAns)) rbB.setChecked(true);
        else if ("3".equals(userAns)) rbC.setChecked(true);
        else if ("4".equals(userAns)) rbD.setChecked(true);

        boolean isLocked = lockedPositions.contains(position);
        
        if (isLocked || "REVIEW".equals(mode)) {
            highlightResults(userAns, correctAns);
            enableRadioButtons(false);
        }

        String imgName = q.getImage_name();
        if (imgName != null && !imgName.trim().isEmpty()) {
            int resId = getResources().getIdentifier(imgName.trim(), "drawable", getPackageName());
            if (resId != 0) {
                ivQuestionImage.setImageResource(resId);
                ivQuestionImage.setVisibility(View.VISIBLE);
            } else ivQuestionImage.setVisibility(View.GONE);
        } else ivQuestionImage.setVisibility(View.GONE);

        rgOptions.setOnCheckedChangeListener((group, checkedId) -> {
            String ansSelected = "";
            if (checkedId == R.id.rb_option_a) ansSelected = "1";
            else if (checkedId == R.id.rb_option_b) ansSelected = "2";
            else if (checkedId == R.id.rb_option_c) ansSelected = "3";
            else if (checkedId == R.id.rb_option_d) ansSelected = "4";

            q.setUser_answer(ansSelected);

            gridAdapter.notifyDataSetChanged();
        });
    }

    private void resetOptionsUI() {
        rbA.setEnabled(true); rbB.setEnabled(true); rbC.setEnabled(true); rbD.setEnabled(true);
        rbA.setTextColor(Color.BLACK); rbB.setTextColor(Color.BLACK); rbC.setTextColor(Color.BLACK); rbD.setTextColor(Color.BLACK);
    }

    private void enableRadioButtons(boolean enabled) {
        rbA.setEnabled(enabled);
        rbB.setEnabled(enabled);
        rbC.setEnabled(enabled);
        rbD.setEnabled(enabled);
    }

    private void highlightResults(String userAns, String correctAns) {
        if ("1".equals(correctAns)) rbA.setTextColor(Color.parseColor("#2E7D32"));
        else if ("2".equals(correctAns)) rbB.setTextColor(Color.parseColor("#2E7D32"));
        else if ("3".equals(correctAns)) rbC.setTextColor(Color.parseColor("#2E7D32"));
        else if ("4".equals(correctAns)) rbD.setTextColor(Color.parseColor("#2E7D32"));

        if (!userAns.isEmpty() && !userAns.equals(correctAns)) {
            if ("1".equals(userAns)) rbA.setTextColor(Color.RED);
            else if ("2".equals(userAns)) rbB.setTextColor(Color.RED);
            else if ("3".equals(userAns)) rbC.setTextColor(Color.RED);
            else if ("4".equals(userAns)) rbD.setTextColor(Color.RED);
        }
    }

    private void setupQuestionGrid() {
        listNums.clear();
        for (int i = 0; i < questionList.size(); i++) {
            if ("WRONG_LIST".equals(mode)) {
                listNums.add(String.valueOf(questionList.get(i).getId()));
            } else {
                listNums.add(String.valueOf(i + 1));
            }
        }

        gridAdapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, listNums) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView tv = (TextView) super.getView(position, convertView, parent);
                tv.setGravity(android.view.Gravity.CENTER);
                Question q = questionList.get(position);

                if (position == currentPosition) {
                    tv.setBackgroundColor(Color.parseColor("#BBDEFB"));
                    tv.setTextColor(Color.BLACK);
                } else if (q.getUser_answer() != null && !q.getUser_answer().isEmpty()) {
                    if (lockedPositions.contains(position) || "REVIEW".equals(mode)) {
                        if (q.getUser_answer().equals(q.getAnswer())) {
                            tv.setBackgroundColor(Color.parseColor("#C8E6C9"));
                        } else {
                            tv.setBackgroundColor(Color.parseColor("#FFCDD2"));
                        }
                    } else {
                        tv.setBackgroundColor(Color.parseColor("#FFE082"));
                    }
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
            currentPosition = position;
            displayQuestion(currentPosition);
            gridAdapter.notifyDataSetChanged();
        });
    }

    private void startTimer() {
        countDownTimer = new CountDownTimer(timeLeftInMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftInMillis = millisUntilFinished;
                int minutes = (int) (timeLeftInMillis / 1000) / 60;
                int seconds = (int) (timeLeftInMillis / 1000) % 60;
                tvTimer.setText(String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds));
            }

            @Override
            public void onFinish() {
                tvTimer.setText("00:00");
                checkFinalResult();
            }
        }.start();
    }

    private void showSubmitDialog() {
        new AlertDialog.Builder(this).setTitle("Nộp bài").setMessage("Bạn muốn kết thúc và nộp bài thi này?")
                .setPositiveButton("Có", (d, w) -> {
                    if (countDownTimer != null) countDownTimer.cancel();
                    checkFinalResult();
                })
                .setNegativeButton("Không", null)
                .show();
    }

    private void showClearDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận")
                .setMessage("Bạn có muốn xóa hết câu trả lời trong phần này không?")
                .setPositiveButton("Có", (dialog, which) -> {
                    QuestionAccess access = QuestionAccess.getInstance(this);
                    access.open();
                    for (Question q : questionList) {
                        q.setUser_answer("");
                        access.updateUserAnswer(q.getId(), "");
                    }
                    access.close();
                    lockedPositions.clear();
                    displayQuestion(currentPosition);
                    gridAdapter.notifyDataSetChanged();
                })
                .setNegativeButton("Không", null)
                .show();
    }

    private void checkFinalResult() {
        int correct = 0;
        int wrong = 0;
        int[] questionStatus = new int[questionList.size()];
        StringBuilder answers = new StringBuilder();

        for (int i = 0; i < questionList.size(); i++) {
            Question q = questionList.get(i);
            String userAns = q.getUser_answer();
            answers.append(userAns);
            if (i < questionList.size() - 1) answers.append(",");

            if (!userAns.isEmpty()) {
                if (userAns.equals(q.getAnswer())) {
                    questionStatus[i] = 1;
                    correct++;
                } else {
                    questionStatus[i] = 2;
                    wrong++;
                    WrongQuestionManager.addWrongQuestion(this, q.getId());
                }
            } else {
                questionStatus[i] = 0;
            }
        }

        ExamResultStorage.saveResult(this, examNumber, correct, wrong, answers.toString());

        ExamResultActivity.setQuestionList(questionList);
        Intent intent = new Intent(this, ExamResultActivity.class);
        intent.putExtra("MODE", mode);
        intent.putExtra("EXAM_NUMBER", examNumber);
        intent.putExtra("CORRECT_COUNT", correct);
        intent.putExtra("WRONG_COUNT", wrong);
        intent.putExtra("QUESTION_STATUS", questionStatus);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) countDownTimer.cancel();
    }
}