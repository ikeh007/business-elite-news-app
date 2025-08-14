package com.businesselitesafrica;
import com.google.gson.annotations.SerializedName;

public class Post {
    private int id;
    private Title title;
    private Content content;
    private String date;
    private String link; // ✅ This field is important!

    @SerializedName("_embedded")
    private Embedded embedded;

    // Getter methods
    public String getTitle() {
        return title != null ? title.rendered : "No Title";
    }

    public String getContent() {
        return content != null ? content.rendered : "No Content";
    }

    public String getDate() {
        return date;
    }

    public String getImageUrl() {
        if (embedded != null && embedded.featuredMedia != null && embedded.featuredMedia.length > 0) {
            return embedded.featuredMedia[0].sourceUrl;
        }
        return null;
    }

    public String getLink() {
        return link;
    }

    // Inner classes
    public static class Title {
        String rendered;
    }

    public static class Content {
        String rendered;
    }

    public static class Embedded {
        @SerializedName("wp:featuredmedia")
        Media[] featuredMedia;
    }

    public static class Media {
        @SerializedName("source_url")
        String sourceUrl;
    }
}
