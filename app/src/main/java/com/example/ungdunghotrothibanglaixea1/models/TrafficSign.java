package com.example.ungdunghotrothibanglaixea1.models;

public class TrafficSign {
    private int id;
    private String title;
    private String description;
    private String imageName;
    private String type;

    public TrafficSign(int id, String title, String description, String imageName, String type) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.imageName = imageName;
        this.type = type;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getImageName() { return imageName; }
    public String getType() { return type; }
}