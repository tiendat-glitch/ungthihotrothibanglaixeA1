package com.example.ungdunghotrothibanglaixea1.models;

public class Question {
    private int id;
    private String question;
    private String option_a;
    private String option_b;
    private String option_c;
    private String option_d;
    private String answer;
    private String is_diem_liet;
    private String category;
    private String image_name;
    private String user_answer;

    public Question() {
        this.user_answer = "";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }

    public String getOption_a() { return option_a; }
    public void setOption_a(String option_a) { this.option_a = option_a; }

    public String getOption_b() { return option_b; }
    public void setOption_b(String option_b) { this.option_b = option_b; }

    public String getOption_c() { return option_c; }
    public void setOption_c(String option_c) { this.option_c = option_c; }

    public String getOption_d() { return option_d; }
    public void setOption_d(String option_d) { this.option_d = option_d; }

    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }

    public String getIs_diem_liet() { return is_diem_liet; }
    public void setIs_diem_liet(String is_diem_liet) { this.is_diem_liet = is_diem_liet; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getImage_name() { return image_name; }
    public void setImage_name(String image_name) { this.image_name = image_name; }

    public String getUser_answer() { return user_answer; }
    public void setUser_answer(String user_answer) { this.user_answer = user_answer; }
}