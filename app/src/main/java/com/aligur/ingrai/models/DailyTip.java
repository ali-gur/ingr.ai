package com.aligur.ingrai.models;

public class DailyTip {
    private String title;
    private String content;
    private String category;
    private String icon;

    public DailyTip(String title, String content, String category, String icon) {
        this.title = title;
        this.content = content;
        this.category = category;
        this.icon = icon;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }
} 