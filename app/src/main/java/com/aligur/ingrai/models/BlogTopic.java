package com.aligur.ingrai.models;

import java.util.List;

public class BlogTopic {
    private String id;
    private String title;
    private String description;
    private String icon;
    private String color;
    private List<BlogEssay> essays;

    public BlogTopic(String id, String title, String description, String icon, String color, List<BlogEssay> essays) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.icon = icon;
        this.color = color;
        this.essays = essays;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public List<BlogEssay> getEssays() { return essays; }
    public void setEssays(List<BlogEssay> essays) { this.essays = essays; }
} 