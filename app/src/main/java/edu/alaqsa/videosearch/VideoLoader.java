package edu.alaqsa.videosearch;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.loader.content.AsyncTaskLoader;

public class VideoLoader extends
        AsyncTaskLoader<NetworkUtils.SearchResult> {

    // Search Query
    private final String query;

    // Sorting Order
    private final String order;

    // YouTube API Key
    private final String apiKey;

    // Store Previous Result
    private NetworkUtils.SearchResult cachedResult;

    // Loading State
    private boolean loadingStarted = false;


    // Constructor
    public VideoLoader(@NonNull Context context,
                       String query,
                       String order,
                       String apiKey) {

        super(context);

        this.query = query;
        this.order = order;
        this.apiKey = apiKey;

    }


    // Start Loading Data
    @Override
    protected void onStartLoading() {

        super.onStartLoading();

        if (cachedResult != null) {

            deliverResult(cachedResult);

        } else if (!loadingStarted) {

            loadingStarted = true;

            forceLoad();

        }

    }


    // Execute Network Request in Background
    @Override
    public NetworkUtils.SearchResult loadInBackground() {

        return NetworkUtils.getVideos(
                query,
                order,
                apiKey
        );

    }


    // Deliver Search Results
    @Override
    public void deliverResult(
            NetworkUtils.SearchResult data) {

        if (isReset()) {

            return;

        }

        cachedResult = data;

        if (isStarted()) {

            super.deliverResult(data);

        }

    }


    // Reset Loader
    @Override
    protected void onReset() {

        super.onReset();

        cancelLoad();

        cachedResult = null;

        loadingStarted = false;

    }

}