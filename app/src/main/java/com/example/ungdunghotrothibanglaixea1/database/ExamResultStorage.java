package com.example.ungdunghotrothibanglaixea1.database;

import android.content.Context;
import android.content.SharedPreferences;

public class ExamResultStorage {
    private static final String PREF_NAME = "GPLX_Exam_Results";

    public static void saveResult(Context context, int examNum, int correct, int wrong, String answers) {
        SharedPreferences pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = pref.edit();
        editor.putBoolean("EXAM_" + examNum + "_DONE", true);
        editor.putInt("EXAM_" + examNum + "_CORRECT", correct);
        editor.putInt("EXAM_" + examNum + "_WRONG", wrong);
        editor.putString("EXAM_" + examNum + "_ANSWERS", answers);
        editor.apply();
    }

    public static boolean isExamDone(Context context, int examNum) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).getBoolean("EXAM_" + examNum + "_DONE", false);
    }

    public static int getCorrectCount(Context context, int examNum) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).getInt("EXAM_" + examNum + "_CORRECT", 0);
    }

    public static int getWrongCount(Context context, int examNum) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).getInt("EXAM_" + examNum + "_WRONG", 0);
    }

    public static String getExamAnswers(Context context, int examNum) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).getString("EXAM_" + examNum + "_ANSWERS", "");
    }
}