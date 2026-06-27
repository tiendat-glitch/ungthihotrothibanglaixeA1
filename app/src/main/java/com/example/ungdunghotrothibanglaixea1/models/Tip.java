package com.example.ungdunghotrothibanglaixea1.models;

public class Tip {
    private String title;
    private String description;
    private String content;
    private int iconRes;
    private boolean isExpanded;

    public Tip(String title, String description, String content, int iconRes) {
        this.title = title;
        this.description = description;
        this.content = content;
        this.iconRes = iconRes;
        this.isExpanded = false;
    }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getContent() { return content; }
    public int getIconRes() { return iconRes; }
    public boolean isExpanded() { return isExpanded; }
    public void setExpanded(boolean expanded) { isExpanded = expanded; }
}
