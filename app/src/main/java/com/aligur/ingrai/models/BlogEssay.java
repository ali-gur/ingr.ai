package com.aligur.ingrai.models;

public class BlogEssay {
    private String id;
    private String title;
    private String content;
    private String author;
    private int readingTimeMinutes;
    private String publishDate;
    private String tags;

    public BlogEssay(String id, String title, String content, String author, int readingTimeMinutes, String publishDate, String tags) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.author = author;
        this.readingTimeMinutes = readingTimeMinutes;
        this.publishDate = publishDate;
        this.tags = tags;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public int getReadingTimeMinutes() { return readingTimeMinutes; }
    public void setReadingTimeMinutes(int readingTimeMinutes) { this.readingTimeMinutes = readingTimeMinutes; }

    public String getPublishDate() { return publishDate; }
    public void setPublishDate(String publishDate) { this.publishDate = publishDate; }

    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }
} 