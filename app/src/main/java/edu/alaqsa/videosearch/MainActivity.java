package edu.alaqsa.videosearch;

import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Bundle;
import android.text.InputType;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import androidx.loader.app.LoaderManager;
import androidx.loader.content.Loader;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class MainActivity extends AppCompatActivity
        implements LoaderManager.LoaderCallbacks
        <NetworkUtils.SearchResult> {

    // Loader ID
    private static final int VIDEO_LOADER_ID = 1;

    // Sorting Options
    private static final String[] SORT_OPTIONS = {

            "relevance",
            "viewCount",
            "rating",
            "date"

    };


    // User Interface Elements
    private EditText query;

    private Button searchButton;

    private Button enterKeyButton;

    private Spinner order;

    private RecyclerView recyclerView;

    private ProgressBar progressBar;

    private TextView count;

    private TextView message;

    private TextView detail;

    private ImageView art;

    private View feedback;


    // Video Adapter
    private VideoAdapter videoAdapter;


    // Loader Manager
    private LoaderManager loaderManager;


    // Search Session
    private SearchSession session;


    // Keep Search Data During Rotation
    public static class SearchSession extends ViewModel {

        String apiKey = "";


        String lastQuery = "";

        int lastOrder = 0;

    }


    // ================= ON CREATE =================

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());

        setContentView(R.layout.activity_main);


        // Handle System Bars
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                                    | WindowInsetsCompat.Type.displayCutout()
                                    | WindowInsetsCompat.Type.ime()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;

                });


        // Initialize Search Session
        session = new ViewModelProvider(this)
                .get(SearchSession.class);


        // Initialize Loader Manager
        loaderManager = LoaderManager.getInstance(this);


        // Initialize Views
        initializeViews();


        // Setup RecyclerView
        setupRecyclerView();


        // Setup Search Events
        setupSearchEvents();


        // Setup Sorting
        setupSorting();


        // Restore Previous Search
        if (loaderManager.getLoader(VIDEO_LOADER_ID) != null) {

            showLoading();

            loaderManager.initLoader(
                    VIDEO_LOADER_ID,
                    null,
                    this
            );

        }

    }


    // ================= INITIALIZE VIEWS =================

    private void initializeViews() {

        query = findViewById(R.id.query);

        searchButton = findViewById(R.id.search);

        enterKeyButton = findViewById(R.id.enter_key);

        order = findViewById(R.id.order);

        recyclerView = findViewById(R.id.list);

        progressBar = findViewById(R.id.progress);

        count = findViewById(R.id.count);

        message = findViewById(R.id.message);

        detail = findViewById(R.id.detail);

        art = findViewById(R.id.art);

        feedback = findViewById(R.id.feedback);

    }


    // ================= RECYCLER VIEW =================

    private void setupRecyclerView() {

        int screenWidth =
                getResources().getConfiguration().screenWidthDp;

        int columns;

        if (screenWidth >= 600) {

            columns = 2;

        } else {

            columns = 1;

        }


        GridLayoutManager layoutManager =
                new GridLayoutManager(this, columns);


        recyclerView.setLayoutManager(layoutManager);


        videoAdapter = new VideoAdapter();


        videoAdapter.setStateRestorationPolicy(
                RecyclerView.Adapter.StateRestorationPolicy
                        .PREVENT_WHEN_EMPTY
        );


        recyclerView.setAdapter(videoAdapter);

    }


    // ================= SEARCH EVENTS =================

    private void setupSearchEvents() {

        // Search Button
        searchButton.setOnClickListener(v -> {

            searchVideos();

        });


        // API Key Button
        enterKeyButton.setOnClickListener(v -> {

            showApiKeyDialog();

        });


        // Keyboard Search
        query.setOnEditorActionListener(
                (v, actionId, event) -> {

                    if (actionId == EditorInfo.IME_ACTION_SEARCH
                            || (event != null
                            && event.getKeyCode()
                            == KeyEvent.KEYCODE_ENTER
                            && event.getAction()
                            == KeyEvent.ACTION_DOWN)) {

                        searchVideos();

                        return true;

                    }

                    return false;

                });

    }


    // ================= SORTING =================

    private void setupSorting() {

        order.setSelection(session.lastOrder);

        order.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        String currentQuery =
                                query.getText().toString().trim();


                        if (position != session.lastOrder
                                && !session.lastQuery.isEmpty()
                                && currentQuery.equals(
                                session.lastQuery)) {

                            searchVideos();

                        }

                    }


                    @Override
                    public void onNothingSelected(
                            AdapterView<?> parent) {

                    }

                });

    }


    // ================= SEARCH VIDEOS =================

    private void searchVideos() {

        String searchText =
                query.getText().toString().trim();


        // Check Empty Input
        if (searchText.isEmpty()) {

            loaderManager.destroyLoader(VIDEO_LOADER_ID);

            session.lastQuery = "";

            query.setError(
                    getString(R.string.empty_query)
            );

            query.requestFocus();

            showMessage(
                    R.string.empty_query,
                    R.string.start
            );

            return;

        }


        query.setError(null);


        // Hide Keyboard
        hideKeyboard();


        // Check Internet Connection
        if (!isNetworkAvailable()) {

            loaderManager.destroyLoader(VIDEO_LOADER_ID);

            showMessage(
                    R.string.error,
                    R.string.network
            );

            return;

        }


        // Check API Key
        if (session.apiKey == null
                || session.apiKey.trim().isEmpty()) {

            showMessage(
                    R.string.key_change,
                    R.string.key_missing
            );

            showApiKeyDialog();

            return;

        }


        // Get Selected Sorting
        int selectedPosition =
                order.getSelectedItemPosition();


        if (selectedPosition < 0
                || selectedPosition >= SORT_OPTIONS.length) {

            selectedPosition = 0;

        }


        String selectedOrder =
                SORT_OPTIONS[selectedPosition];


        // Save Search Information
        session.lastQuery = searchText;

        session.lastOrder = selectedPosition;


        // Create Bundle
        Bundle queryBundle = new Bundle();

        queryBundle.putString("query", searchText);

        queryBundle.putString("order", selectedOrder);


        // Show ProgressBar
        showLoading();


        // Scroll to First Result
        recyclerView.scrollToPosition(0);


        // Start or Restart Loader
        loaderManager.restartLoader(
                VIDEO_LOADER_ID,
                queryBundle,
                this
        );

    }


    // ================= INTERNET CONNECTION =================

    private boolean isNetworkAvailable() {

        ConnectivityManager connectivityManager =
                getSystemService(ConnectivityManager.class);


        if (connectivityManager == null) {

            return false;

        }


        Network network =
                connectivityManager.getActiveNetwork();


        if (network == null) {

            return false;

        }


        NetworkCapabilities capabilities =
                connectivityManager.getNetworkCapabilities(
                        network
                );


        return capabilities != null
                && capabilities.hasCapability(
                NetworkCapabilities.NET_CAPABILITY_INTERNET
        );

    }


    // ================= HIDE KEYBOARD =================

    private void hideKeyboard() {

        InputMethodManager inputMethodManager =
                getSystemService(InputMethodManager.class);


        if (inputMethodManager != null) {

            inputMethodManager.hideSoftInputFromWindow(
                    query.getWindowToken(),
                    0
            );

        }


        query.clearFocus();

    }


    // ================= API KEY DIALOG =================

    private void showApiKeyDialog() {

        EditText apiInput = new EditText(this);


        apiInput.setHint(R.string.key_hint);


        apiInput.setInputType(
                InputType.TYPE_CLASS_TEXT
                        | InputType.TYPE_TEXT_VARIATION_PASSWORD
        );


        apiInput.setSingleLine(true);

        apiInput.setSaveEnabled(false);

        apiInput.setImportantForAutofill(
                View.IMPORTANT_FOR_AUTOFILL_NO
        );


        AlertDialog dialog =
                new AlertDialog.Builder(this)

                        .setTitle(R.string.key_change)

                        .setMessage(R.string.key_missing)

                        .setView(apiInput)

                        .setNegativeButton(
                                android.R.string.cancel,
                                null
                        )

                        .setPositiveButton(
                                R.string.search,
                                null
                        )

                        .create();


        if (dialog.getWindow() != null) {

            dialog.getWindow().addFlags(
                    WindowManager.LayoutParams.FLAG_SECURE
            );

        }


        dialog.show();


        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {

                    String key =
                            apiInput.getText().toString().trim();


                    if (key.isEmpty()) {

                        apiInput.setError(
                                getString(R.string.key_invalid)
                        );

                        return;

                    }


                    session.apiKey = key;

                    dialog.dismiss();

                    searchVideos();

                });

    }


    // ================= CREATE LOADER =================

    @NonNull
    @Override
    public Loader<NetworkUtils.SearchResult> onCreateLoader(
            int id,
            @Nullable Bundle args) {

        String searchQuery = session.lastQuery;

        String searchOrder =
                SORT_OPTIONS[session.lastOrder];


        if (args != null) {

            searchQuery = args.getString(
                    "query",
                    session.lastQuery
            );

            searchOrder = args.getString(
                    "order",
                    searchOrder
            );

        }


        return new VideoLoader(
                this,
                searchQuery,
                searchOrder,
                session.apiKey
        );

    }


    // ================= LOAD FINISHED =================

    @Override
    public void onLoadFinished(
            @NonNull Loader<NetworkUtils.SearchResult> loader,
            NetworkUtils.SearchResult data) {

        // Hide ProgressBar
        progressBar.setVisibility(View.GONE);


        if (data == null) {

            showMessage(
                    R.string.error,
                    R.string.server
            );

            return;

        }


        switch (data.getStatus()) {

            // Successful Search
            case SUCCESS:

                feedback.setVisibility(View.GONE);

                recyclerView.setVisibility(View.VISIBLE);

                videoAdapter.setVideos(
                        data.getVideos()
                );

                count.setText(
                        getString(
                                R.string.results,
                                data.getVideos().size()
                        )
                );

                break;


            // No Results
            case EMPTY:

                showMessage(
                        R.string.no_results,
                        R.string.try_again
                );

                break;


            // Internet Error
            case NETWORK_ERROR:

                showMessage(
                        R.string.error,
                        R.string.network
                );

                break;


            // Invalid API Key
            case INVALID_KEY:

                session.apiKey = "";

                showMessage(
                        R.string.error,
                        R.string.key_invalid
                );

                break;


            // Access Denied
            case ACCESS_ERROR:

                showMessage(
                        R.string.error,
                        R.string.access
                );

                break;


            // API Limit
            case QUOTA_ERROR:

                showMessage(
                        R.string.error,
                        R.string.quota
                );

                break;


            // Server Error
            case SERVER_ERROR:

            default:

                showMessage(
                        R.string.error,
                        R.string.server
                );

                break;

        }

    }


    // ================= LOADER RESET =================

    @Override
    public void onLoaderReset(
            @NonNull Loader<NetworkUtils.SearchResult> loader) {

        // The next search controls the displayed results.

    }


    // ================= SHOW LOADING =================

    private void showLoading() {

        count.setText("");

        recyclerView.setVisibility(View.GONE);

        feedback.setVisibility(View.VISIBLE);

        art.setVisibility(View.GONE);

        enterKeyButton.setVisibility(View.GONE);

        progressBar.setVisibility(View.VISIBLE);

        message.setText(R.string.loading);

        detail.setVisibility(View.GONE);

    }


    // ================= SHOW MESSAGES =================

    private void showMessage(
            int titleResource,
            int descriptionResource) {

        count.setText("");

        recyclerView.setVisibility(View.GONE);

        feedback.setVisibility(View.VISIBLE);

        progressBar.setVisibility(View.GONE);

        art.setVisibility(View.VISIBLE);

        message.setText(titleResource);

        detail.setVisibility(View.VISIBLE);

        detail.setText(descriptionResource);


        if (descriptionResource == R.string.key_missing
                || descriptionResource == R.string.key_invalid
                || descriptionResource == R.string.access
                || descriptionResource == R.string.quota) {

            enterKeyButton.setVisibility(View.VISIBLE);

        } else {

            enterKeyButton.setVisibility(View.GONE);

        }

    }

}