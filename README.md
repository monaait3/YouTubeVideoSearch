# YouTube Video Search

Mobile App Development 2 · Assignment 2 · Al-Aqsa University

This Android app searches YouTube from a Java and XML interface. Each search returns up to 10 videos. A scrollable list shows each video's thumbnail, title, channel, local publication date and time, and description. Tap a card to open the video in YouTube or a browser.

## Run the app

1. Clone this repository and open the folder containing `settings.gradle.kts` in Android Studio.
2. Install Android SDK Platform 37 if prompted. Let the included Gradle wrapper sync the project dependencies.
3. Select the **app** configuration and an Android 8.0 (API 26) or newer device or emulator. Connect the device to the internet and press **Run**.
4. Type a query such as `Android Studio` and tap **Search**. When prompted, enter a valid YouTube Data API v3 key and tap **Search** again.

The app keeps the key in memory for the current session. It may ask for it again after you close the app. Keep the key out of source control, screenshots and recordings.

## Try it

- Scroll through the results, then change **Relevance** to **Most viewed**, **Top rated** or **Newest** to repeat the search in that order.
- Rotate the device. The layout uses two columns when the available width reaches 600 dp and one column on narrower screens.
- Submit an empty search, try a phrase with no matches or search while offline. The app displays a message for each case. It also handles invalid keys, access restrictions and exhausted API quotas.

## Implementation

- `MainActivity.java` handles input, sorting, loading feedback and errors.
- `VideoLoader.java` runs searches in the background using AndroidX AsyncTaskLoader.
- `NetworkUtils.java` builds the [YouTube Data API search request](https://developers.google.com/youtube/v3/docs/search/list) with HttpURLConnection and parses the JSON response.
- `Video.java` represents a single video.
- `VideoAdapter.java` binds videos to RecyclerView cards defined in `item_video.xml`. Glide loads and caches thumbnails.
