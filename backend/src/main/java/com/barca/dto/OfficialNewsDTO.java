package com.barca.dto;

import java.util.ArrayList;
import java.util.List;

public class OfficialNewsDTO {

    private String title;
    private String category;
    private String publishTimeText;
    private String dateText;
    private List<String> contentParagraphs = new ArrayList<>();
    private String coverImageUrl;
    private List<String> imageUrls = new ArrayList<>();
    private String url;
    private String source;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getPublishTimeText() {
        return publishTimeText;
    }

    public void setPublishTimeText(String publishTimeText) {
        this.publishTimeText = publishTimeText;
    }

    public String getDateText() {
        return dateText;
    }

    public void setDateText(String dateText) {
        this.dateText = dateText;
    }

    public List<String> getContentParagraphs() {
        return contentParagraphs;
    }

    public void setContentParagraphs(List<String> contentParagraphs) {
        this.contentParagraphs = contentParagraphs == null ? new ArrayList<>() : contentParagraphs;
    }

    public String getCoverImageUrl() {
        return coverImageUrl;
    }

    public void setCoverImageUrl(String coverImageUrl) {
        this.coverImageUrl = coverImageUrl;
    }

    public List<String> getImageUrls() {
        return imageUrls;
    }

    public void setImageUrls(List<String> imageUrls) {
        this.imageUrls = imageUrls == null ? new ArrayList<>() : imageUrls;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }
}
