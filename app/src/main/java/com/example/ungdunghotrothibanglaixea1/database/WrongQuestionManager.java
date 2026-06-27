package com.example.ungdunghotrothibanglaixea1.database;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.List;

public class WrongQuestionManager {
    private static final String PREF_NAME = "gplx_prefs";
    private static final String KEY_WRONG_QUESTIONS = "wrong_ids";

    public static void addWrongQuestion(Context context, int questionId) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String savedIds = prefs.getString(KEY_WRONG_QUESTIONS, "");

        String idStr = String.valueOf(questionId);
        if (!savedIds.contains("," + idStr + ",") && !savedIds.startsWith(idStr + ",") && !savedIds.equals(idStr)) {
            if (savedIds.isEmpty()) {
                savedIds = idStr;
            } else {
                savedIds += "," + idStr;
            }
            prefs.edit().putString(KEY_WRONG_QUESTIONS, savedIds).apply();
        }
    }

    public static List<Integer> getWrongQuestionIds(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String savedIds = prefs.getString(KEY_WRONG_QUESTIONS, "");
        List<Integer> list = new ArrayList<>();

        if (!savedIds.trim().isEmpty()) {
            String[] split = savedIds.split(",");
            for (String id : split) {
                try {
                    list.add(Integer.parseInt(id.trim()));
                } catch (NumberFormatException e) {
                    e.printStackTrace();
                }
            }
        }
        return list;
    }

    public static void clearWrongQuestions(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().remove(KEY_WRONG_QUESTIONS).apply();
    }
}
