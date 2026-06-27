package com.example.ungdunghotrothibanglaixea1.ui;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.ungdunghotrothibanglaixea1.R;
import com.example.ungdunghotrothibanglaixea1.database.QuestionAccess;
import com.example.ungdunghotrothibanglaixea1.models.Chapter;
import com.example.ungdunghotrothibanglaixea1.models.Question;
import java.util.ArrayList;
import java.util.List;

public class ChapterListActivity extends AppCompatActivity {
    private ListView lvChapters;
    private Button btnClearChapters;
    private ImageView ivBack;
    private List<Chapter> chapterList = new ArrayList<>();
    private ChapterAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chapter_list);

        lvChapters = findViewById(R.id.lv_chapters);
        btnClearChapters = findViewById(R.id.btn_clear_chapters);
        ivBack = findViewById(R.id.iv_back);

        ivBack.setOnClickListener(v -> finish());

        chapterList.add(new Chapter(1, "Chương I. Quy định chung và quy tắc giao thông đường bộ", 1, 100));
        chapterList.add(new Chapter(2, "Chương II. Văn hóa giao thông, đạo đức người lái xe, kỹ năng phòng cháy, chữa cháy và cứu hộ, cứu nạn", 101, 110));
        chapterList.add(new Chapter(3, "Chương III. Kỹ thuật lái xe", 111, 125));
        chapterList.add(new Chapter(4, "Chương V. Báo hiệu đường bộ", 126, 215));
        chapterList.add(new Chapter(5, "Chương VI. Giải thế sa hình và kỹ năng xử lý tình huống giao thông", 216, 250));

        adapter = new ChapterAdapter(this, chapterList);
        lvChapters.setAdapter(adapter);

        // ĐỔI LUỒNG: Gọi sang ReviewChapterActivity mới tạo chuyên biệt ôn tập
        lvChapters.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(ChapterListActivity.this, ReviewChapterActivity.class);
            intent.putExtra("CHAPTER_NUMBER", chapterList.get(position).getChapterNumber());
            startActivity(intent);
        });

        btnClearChapters.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Xóa nội dung ôn tập")
                    .setMessage("Bạn muốn bỏ qua hoặc thực hiện xóa sạch tiến độ làm bài của tất cả các chương?")
                    .setNeutralButton("Bỏ qua", null)
                    .setPositiveButton("Thực hiện Xóa", (dialog, which) -> {
                        QuestionAccess access = QuestionAccess.getInstance(ChapterListActivity.this);
                        access.open();
                        for (Chapter ch : chapterList) {
                            List<Question> list = access.getQuestionsByChapter(ch.getChapterNumber());
                            for (Question q : list) {
                                access.updateUserAnswer(q.getId(), "");
                            }
                        }
                        access.close();

                        Toast.makeText(ChapterListActivity.this, "Đã dọn sạch tiến độ ôn tập!", Toast.LENGTH_SHORT).show();
                        adapter.notifyDataSetChanged();
                    })
                    .show();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adapter != null) {
            adapter.notifyDataSetChanged(); // Cập nhật lại số liệu thực tế mỗi lần từ màn hình ôn tập quay ra ngoài
        }
    }

    private class ChapterAdapter extends ArrayAdapter<Chapter> {
        public ChapterAdapter(Context context, List<Chapter> objects) {
            super(context, 0, objects);
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_chapter, parent, false);
            }

            Chapter chapter = getItem(position);

            TextView tvTitle = convertView.findViewById(R.id.tv_chapter_title);
            TextView tvRange = convertView.findViewById(R.id.tv_chapter_range);
            ProgressBar progressBar = convertView.findViewById(R.id.pb_chapter_progress);
            TextView tvCorrect = convertView.findViewById(R.id.tv_correct_count);
            TextView tvWrong = convertView.findViewById(R.id.tv_wrong_count);
            TextView tvSelected = convertView.findViewById(R.id.tv_selected_count);
            TextView tvTotal = convertView.findViewById(R.id.tv_total_count);

            tvTitle.setText(chapter.getTitle());
            tvRange.setText(chapter.getTotalQuestions() + " câu: từ câu " + chapter.getStartQuestion() + " đến câu " + chapter.getEndQuestion());
            tvTotal.setText("Số câu: " + chapter.getTotalQuestions());

            // ĐỌC DỮ LIỆU THỰC TẾ TỪ SQLITE
            int realCorrect = 0;
            int realWrong = 0;
            int realSelected = 0;

            QuestionAccess access = QuestionAccess.getInstance(getContext());
            access.open();
            List<Question> questions = access.getQuestionsByChapter(chapter.getChapterNumber());
            access.close();

            for (Question q : questions) {
                String userAns = q.getUser_answer();
                if (userAns != null && !userAns.trim().isEmpty()) {
                    realSelected++;
                    if (userAns.trim().equals(q.getAnswer().trim())) {
                        realCorrect++;
                    } else {
                        realWrong++;
                    }
                }
            }

            tvCorrect.setText("Đúng: " + realCorrect);
            tvWrong.setText("Sai: " + realWrong);
            tvSelected.setText("Đã chọn: " + realSelected);

            progressBar.setMax(chapter.getTotalQuestions());
            progressBar.setProgress(realSelected);

            return convertView;
        }
    }
}