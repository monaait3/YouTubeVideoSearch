package edu.alaqsa.videosearch;

import android.net.Uri;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

import java.net.HttpURLConnection;
import java.net.URL;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Locale;

public class NetworkUtils {

    // YouTube API Base URL
    private static final String BASE_URL =
            "https://www.googleapis.com/youtube/v3/search";

    // Maximum number of videos
    private static final String MAX_RESULTS = "10";


    // Search Status
    public enum Status {

        SUCCESS,
        EMPTY,
        NETWORK_ERROR,
        INVALID_KEY,
        ACCESS_ERROR,
        QUOTA_ERROR,
        SERVER_ERROR

    }


    // Search Result Class
    public static class SearchResult {

        private final ArrayList<Video> videos;
        private final Status status;


        public SearchResult(ArrayList<Video> videos) {

            this.videos = videos;

            if (videos.isEmpty()) {
                this.status = Status.EMPTY;
            } else {
                this.status = Status.SUCCESS;
            }

        }


        public SearchResult(Status status) {

            this.videos = new ArrayList<>();
            this.status = status;

        }


        public ArrayList<Video> getVideos() {
            return videos;
        }


        public Status getStatus() {
            return status;
        }

    }


    // Get Videos From YouTube API
    public static SearchResult getVideos(
            String query,
            String order,
            String apiKey) {

        HttpURLConnection urlConnection = null;

        // Check API Key
        if (apiKey == null || apiKey.trim().isEmpty()) {

            return new SearchResult(Status.INVALID_KEY);

        }

        try {

            // Build URI
            Uri builtURI = Uri.parse(BASE_URL)
                    .buildUpon()
                    .appendQueryParameter("part", "snippet")
                    .appendQueryParameter("type", "video")
                    .appendQueryParameter("q", query.trim())
                    .appendQueryParameter("maxResults", MAX_RESULTS)
                    .appendQueryParameter("order", order)
                    .appendQueryParameter("key", apiKey.trim())
                    .build();


            // Convert URI to URL
            URL requestURL = new URL(builtURI.toString());


            // Open HTTP Connection
            urlConnection =
                    (HttpURLConnection) requestURL.openConnection();


            // Set Request Method
            urlConnection.setRequestMethod("GET");


            // Set Connection Timeout
            urlConnection.setConnectTimeout(10000);


            // Set Read Timeout
            urlConnection.setReadTimeout(15000);


            // Connect to API
            urlConnection.connect();


            // Get Response Code
            int responseCode =
                    urlConnection.getResponseCode();


            // Successful Response
            if (responseCode == HttpURLConnection.HTTP_OK) {

                InputStream inputStream =
                        urlConnection.getInputStream();

                String jsonResponse =
                        readStream(inputStream);

                return parseJSON(jsonResponse);

            } else {

                // Read Error Response
                InputStream errorStream =
                        urlConnection.getErrorStream();

                String errorResponse =
                        readStream(errorStream);

                return handleError(
                        responseCode,
                        errorResponse
                );

            }

        } catch (IOException e) {

            return new SearchResult(Status.NETWORK_ERROR);

        } finally {

            // Close Connection
            if (urlConnection != null) {

                urlConnection.disconnect();

            }

        }

    }


    // Convert InputStream to String
    private static String readStream(
            InputStream inputStream) throws IOException {

        if (inputStream == null) {
            return "";
        }

        StringBuilder builder = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        inputStream,
                        StandardCharsets.UTF_8))) {

            String line;

            while ((line = reader.readLine()) != null) {

                builder.append(line);

            }

        }

        return builder.toString();

    }


    // Parse JSON Response
    private static SearchResult parseJSON(
            String jsonResponse) {

        ArrayList<Video> videoList = new ArrayList<>();

        try {

            // Convert String to JSONObject
            JSONObject jsonObject =
                    new JSONObject(jsonResponse);


            // Get Videos Array
            JSONArray items =
                    jsonObject.getJSONArray("items");


            // Loop Through Videos
            for (int i = 0; i < items.length(); i++) {

                JSONObject item =
                        items.optJSONObject(i);

                if (item == null) {
                    continue;
                }


                // Get Video ID Object
                JSONObject idObject =
                        item.optJSONObject("id");


                // Get Video Information
                JSONObject snippet =
                        item.optJSONObject("snippet");


                if (idObject == null || snippet == null) {

                    continue;

                }


                // Video ID
                String videoId =
                        idObject.optString("videoId", "");


                if (videoId.isEmpty()) {
                    continue;
                }


                // Video Title
                String title =
                        snippet.optString("title", "");


                // Video Description
                String description =
                        snippet.optString("description", "");


                // Channel Name
                String channel =
                        snippet.optString("channelTitle", "");


                // Publish Date and Time
                String publishedAt =
                        snippet.optString("publishedAt", "");


                // Get Thumbnail URL
                String thumbnail =
                        getThumbnailUrl(snippet);


                // Create Video Object
                Video video = new Video(
                        videoId,
                        title,
                        description,
                        channel,
                        publishedAt,
                        thumbnail
                );


                // Add Video to ArrayList
                videoList.add(video);

            }


            // Check Invalid Response
            if (items.length() > 0 && videoList.isEmpty()) {

                return new SearchResult(Status.SERVER_ERROR);

            }


            // Return Videos
            return new SearchResult(videoList);


        } catch (JSONException e) {

            return new SearchResult(Status.SERVER_ERROR);

        }

    }


    // Get Thumbnail Image URL
    private static String getThumbnailUrl(
            JSONObject snippet) {

        JSONObject thumbnails =
                snippet.optJSONObject("thumbnails");

        if (thumbnails == null) {

            return "";

        }


        String[] sizes = {
                "medium",
                "high",
                "default"
        };


        for (String size : sizes) {

            JSONObject image =
                    thumbnails.optJSONObject(size);

            if (image != null) {

                String url = image.optString("url", "");

                if (!url.isEmpty()) {

                    return url;

                }

            }

        }

        return "";

    }


    // Handle API Errors
    private static SearchResult handleError(
            int responseCode,
            String errorResponse) {

        String error =
                errorResponse.toLowerCase(Locale.ROOT);


        // API Quota Error
        if (responseCode == 429
                || error.contains("quota")
                || error.contains("dailylimit")
                || error.contains("ratelimit")) {

            return new SearchResult(Status.QUOTA_ERROR);

        }


        // Invalid API Key
        if (responseCode == 401
                || error.contains("keyinvalid")
                || error.contains("api_key_invalid")
                || error.contains("api key not valid")
                || error.contains("api_key_expired")) {

            return new SearchResult(Status.INVALID_KEY);

        }


        // Access Denied
        if (responseCode == 403) {

            return new SearchResult(Status.ACCESS_ERROR);

        }


        // Other Errors
        return new SearchResult(Status.SERVER_ERROR);

    }

}