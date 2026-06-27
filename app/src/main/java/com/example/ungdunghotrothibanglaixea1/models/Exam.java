package com.example.ungdunghotrothibanglaixea1.models;

import java.util.List;

public class Exam {
    private int examNumber;
    private String examName;
    private List<Question> listQuestion;
    private int numberCorrect;
    private int numberWrong;
    private boolean isPassed;
    private boolean isTaken;

    public Exam(int examNumber, String examName) {
        this.examNumber = examNumber;
        this.examName = examName;
        this.numberCorrect = 0;
        this.numberWrong = 0;
        this.isPassed = false;
        this.isTaken = false;
    }

    public int getExamNumber() { return examNumber; }
    public void setExamNumber(int examNumber) { this.examNumber = examNumber; }

    public String getExamName() { return examName; }
    public void setExamName(String examName) { this.examName = examName; }

    public List<Question> getListQuestion() { return listQuestion; }
    public void setListQuestion(List<Question> listQuestion) { this.listQuestion = listQuestion; }

    public int getNumberCorrect() { return numberCorrect; }
    public void setNumberCorrect(int numberCorrect) { this.numberCorrect = numberCorrect; }

    public int getNumberWrong() { return numberWrong; }
    public void setNumberWrong(int numberWrong) { this.numberWrong = numberWrong; }

    public boolean isPassed() { return isPassed; }
    public void setPassed(boolean passed) { isPassed = passed; }

    public boolean isTaken() { return isTaken; }
    public void setTaken(boolean taken) { isTaken = taken; }
}