package com.example.ungdunghotrothibanglaixea1.database;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.example.ungdunghotrothibanglaixea1.models.Question;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class QuestionAccess {
    private final SQLiteOpenHelper openHelper;
    private SQLiteDatabase database;
    private static QuestionAccess instance;

    private QuestionAccess(Context context) {
        this.openHelper = new DatabaseHelper(context);
    }

    public static QuestionAccess getInstance(Context context) {
        if (instance == null) {
            instance = new QuestionAccess(context);
        }
        return instance;
    }

    public void open() { this.database = openHelper.getWritableDatabase(); }
    public void close() { if (database != null) this.database.close(); }

    private List<Question> getQuestionsFromQuery(String query, String[] args) {
        List<Question> list = new ArrayList<>();
        if (database == null || !database.isOpen()) return list;

        Cursor cursor = database.rawQuery(query, args);
        if (cursor.moveToFirst()) {
            do {
                Question q = new Question();
                q.setId(cursor.getInt(0));
                q.setQuestion(cursor.getString(1));
                q.setOption_a(cursor.getString(2));
                q.setOption_b(cursor.getString(3));
                q.setOption_c(cursor.getString(4));
                q.setOption_d(cursor.getString(5));
                q.setAnswer(cursor.getString(6));
                q.setIs_diem_liet(cursor.getString(7));
                q.setCategory(cursor.getString(8));
                q.setImage_name(cursor.getString(9));

                if (cursor.getColumnCount() > 10) {
                    String ans = cursor.getString(10);
                    q.setUser_answer(ans != null ? ans : "");
                } else {
                    q.setUser_answer("");
                }
                list.add(q);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<Question> generateRandomExam() {
        List<Question> examList = new ArrayList<>();
        List<Question> criticals = getQuestionsFromQuery("SELECT * FROM gplx WHERE is_diem_liet = '1' OR is_diem_liet = 1 ORDER BY RANDOM() LIMIT 1", null);
        if (!criticals.isEmpty()) examList.addAll(criticals);
        String excludeId = (!criticals.isEmpty()) ? String.valueOf(criticals.get(0).getId()) : "-1";

        examList.addAll(getQuestionsFromQuery("SELECT * FROM gplx WHERE category = 'quy_tac' AND id != ? AND (is_diem_liet != '1' AND is_diem_liet != 1) ORDER BY RANDOM() LIMIT 8", new String[]{excludeId}));
        examList.addAll(getQuestionsFromQuery("SELECT * FROM gplx WHERE category = 'tinh_huong' AND id != ? AND (is_diem_liet != '1' AND is_diem_liet != 1) ORDER BY RANDOM() LIMIT 2", new String[]{excludeId}));
        examList.addAll(getQuestionsFromQuery("SELECT * FROM gplx WHERE category = 'bien_bao' AND id != ? AND (is_diem_liet != '1' AND is_diem_liet != 1) ORDER BY RANDOM() LIMIT 8", new String[]{excludeId}));
        examList.addAll(getQuestionsFromQuery("SELECT * FROM gplx WHERE category = 'sa_hinh' AND id != ? AND (is_diem_liet != '1' AND is_diem_liet != 1) ORDER BY RANDOM() LIMIT 6", new String[]{excludeId}));

        Collections.shuffle(examList);
        return examList;
    }

    public List<Question> getFixedExam(int examNumber) {
        List<Question> examList = new ArrayList<>();
        java.util.Random seededRandom = new java.util.Random(examNumber * 999L);

        List<Question> criticals = getQuestionsFromQuery("SELECT * FROM gplx WHERE is_diem_liet = '1' OR is_diem_liet = 1", null);
        if (!criticals.isEmpty()) {
            examList.add(criticals.get(seededRandom.nextInt(criticals.size())));
        }
        String excludeId = (!examList.isEmpty()) ? String.valueOf(examList.get(0).getId()) : "-1";

        List<Question> quyTacList = getQuestionsFromQuery("SELECT * FROM gplx WHERE category = 'quy_tac' AND id != ? AND (is_diem_liet != '1' AND is_diem_liet != 1)", new String[]{excludeId});
        List<Question> bienBaoList = getQuestionsFromQuery("SELECT * FROM gplx WHERE category = 'bien_bao' AND id != ? AND (is_diem_liet != '1' AND is_diem_liet != 1)", new String[]{excludeId});
        List<Question> saHinhList = getQuestionsFromQuery("SELECT * FROM gplx WHERE category = 'sa_hinh' AND id != ? AND (is_diem_liet != '1' AND is_diem_liet != 1)", new String[]{excludeId});

        if (quyTacList.size() >= 10) {
            Collections.shuffle(quyTacList, seededRandom);
            for(int i=0; i<10; i++) examList.add(quyTacList.get(i));
        }
        if (bienBaoList.size() >= 8) {
            Collections.shuffle(bienBaoList, seededRandom);
            for(int i=0; i<8; i++) examList.add(bienBaoList.get(i));
        }
        if (saHinhList.size() >= 6) {
            Collections.shuffle(saHinhList, seededRandom);
            for(int i=0; i<6; i++) examList.add(saHinhList.get(i));
        }

        Collections.shuffle(examList, seededRandom);
        return examList;
    }

    public List<Question> getQuestionsByChapter(int chapterNumber) {
        String query = "";
        switch (chapterNumber) {
            case 1: query = "SELECT * FROM gplx WHERE id BETWEEN 1 AND 100"; break;
            case 2: query = "SELECT * FROM gplx WHERE id BETWEEN 101 AND 110"; break;
            case 3: query = "SELECT * FROM gplx WHERE id BETWEEN 111 AND 125"; break;
            case 4: query = "SELECT * FROM gplx WHERE id BETWEEN 126 AND 160"; break;
            case 5: query = "SELECT * FROM gplx WHERE id BETWEEN 161 AND 250"; break;
            default: query = "SELECT * FROM gplx LIMIT 25";
        }
        return getQuestionsFromQuery(query, null);
    }

    public List<Question> getCriticalQuestions() {
        return getQuestionsFromQuery("SELECT * FROM gplx WHERE is_diem_liet = '1' OR is_diem_liet = 1", null);
    }

    public List<Question> getTop50Questions() {
        return getQuestionsFromQuery("SELECT * FROM gplx ORDER BY id DESC LIMIT 50", null);
    }

    public List<Question> getWrongQuestionsList(List<Integer> wrongIds) {
        List<Question> list = new ArrayList<>();
        if (wrongIds == null || wrongIds.isEmpty()) return list;

        StringBuilder query = new StringBuilder("SELECT * FROM gplx WHERE id IN (");
        for (int i = 0; i < wrongIds.size(); i++) {
            query.append(wrongIds.get(i));
            if (i < wrongIds.size() - 1) query.append(",");
        }
        query.append(")");
        return getQuestionsFromQuery(query.toString(), null);
    }

    public void updateUserAnswer(int questionId, String userAnswer) {
        try {
            database.execSQL("UPDATE gplx SET user_answer = ? WHERE id = ?", new Object[]{userAnswer, questionId});
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void resetAllUserAnswers() {
        try {
            database.execSQL("UPDATE gplx SET user_answer = ''");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}