package edu.alaqsa.videosearch;

public class Video {

    // Video ID
    private final String id;

    // Video Title
    private final String title;

    // Video Description
    private final String description;

    // Channel Name
    private final String channel;

    // Publish Date and Time
    private final String publishedAt;

    // Thumbnail Image URL
    private final String thumbnail;


    // Constructor
    public Video(String id, String title,
                 String description, String channel,
                 String publishedAt, String thumbnail) {

        this.id = id;
        this.title = title;
        this.description = description;
        this.channel = channel;
        this.publishedAt = publishedAt;
        this.thumbnail = thumbnail;

    }


    // Get Video ID
    public String getId() {
        return id;
    }


    // Get Video Title
    public String getTitle() {
        return title;
    }


    // Get Video Description
    public String getDescription() {
        return description;
    }


    // Get Channel Name
    public String getChannel() {
        return channel;
    }


    // Get Publish Date and Time
    public String getPublishedAt() {
        return publishedAt;
    }


    // Get Thumbnail Image URL
    public String getThumbnail() {
        return thumbnail;
    }

}