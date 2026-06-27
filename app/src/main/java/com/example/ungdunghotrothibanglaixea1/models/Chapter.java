package com.example.ungdunghotrothibanglaixea1.models;

public class Chapter {
    private int chapterNumber;
    private String title;
    private int startQuestion;
    private int endQuestion;
    private int totalQuestions;

    public Chapter(int chapterNumber, String title, int startQuestion, int endQuestion) {
        this.chapterNumber = chapterNumber;
        this.title = title;
        this.startQuestion = startQuestion;
        this.endQuestion = endQuestion;
        this.totalQuestions = (endQuestion - startQuestion) + 1;
    }

    public int getChapterNumber() { return chapterNumber; }
    public String getTitle() { return title; }
    public int getStartQuestion() { return startQuestion; }
    public int getEndQuestion() { return endQuestion; }
    public int getTotalQuestions() { return totalQuestions; }
}