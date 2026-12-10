package com.example.herfa;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.TextView;
import android.widget.Toast;

// Member 4: Search and filter imports
import android.view.View;
import android.widget.EditText;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

import java.util.ArrayList;
import java.util.List;
import android.view.KeyEvent;

/** The catalog screen (U1 and A2): shows every craft and opens its details. */
public class MainActivity extends AppCompatActivity {

    // Keys for keeping the search when the phone rotates (Lab 5).
    private static final String KEY_SEARCH = "search_text";
    private static final String KEY_REGION = "region";

    // Request code for the location permission (Lab 12).
    private static final int REQUEST_LOCATION = 1;

    private CraftListAdapter mAdapter;
    private TextView mCraftCount;
    private List<Craft> mAllCrafts = new ArrayList<>(); // Full list, kept for search and filter.

    // Admin mode views (A2)
    private TextView mAdminBanner;
    private View mFab;
    private Menu mMenu;

    // Member 4: Search and filter
    private TextView mListTitle;
    private TextView mEmptyMessage;
    private EditText mSearchEditText;
    private String mSearchText = "";
    private String mRegion;
    private RadioGroup mRegionRadioGroup;

    // Location Services: finds the user's region (Lab 12).
    private FusedLocationProviderClient mLocationClient;

    /** Sets up the toolbar, the list, search and filter, and the link to the database. */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // The toolbar becomes the app bar, so the lock menu shows in it (Lab 6).
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        mListTitle = findViewById(R.id.list_title);
        mListTitle.setText(R.string.all_crafts);
        mCraftCount = findViewById(R.id.craft_count);

        // Admin banner and the + button, hidden until the PIN is entered.
        mAdminBanner = findViewById(R.id.admin_banner);
        mFab = findViewById(R.id.fab);
        mFab.setOnClickListener(v ->
                startActivity(new Intent(this, AddEditCraftActivity.class)));

        // The list: one card per craft (Lab 9).
        RecyclerView recyclerView = findViewById(R.id.recyclerview);
        mAdapter = new CraftListAdapter(this, this::openCraftDetail);
        recyclerView.setAdapter(mAdapter);

        // Member 4: Search and filter views
        mEmptyMessage = findViewById(R.id.empty_message);
        mEmptyMessage.setText(R.string.no_results);

        mSearchEditText = findViewById(R.id.searchEditText);
        Button searchButton = findViewById(R.id.searchButton);
        mRegionRadioGroup = findViewById(R.id.regionRadioGroup);

        mRegion = getString(R.string.region_all);

        // Bring back the search and region after the phone rotates (Lab 5).
        if (savedInstanceState != null) {
            mSearchText = savedInstanceState.getString(KEY_SEARCH, "");
            mRegion = savedInstanceState.getString(KEY_REGION, mRegion);
        }

        // Search with the button.
        searchButton.setOnClickListener(v -> runSearch());

        // Search with the search key on the phone keyboard, or Enter on a real keyboard.
        mSearchEditText.setOnEditorActionListener((v, actionId, event) -> {
            boolean searchKey = actionId == EditorInfo.IME_ACTION_SEARCH;
            boolean enterKey = event != null
                    && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                    && event.getAction() == KeyEvent.ACTION_DOWN;
            if (searchKey || enterKey) {
                runSearch();
                return true;
            }
            return false;
        });

        // When the search box is cleared, show all crafts again.
        mSearchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { }

            @Override
            public void afterTextChanged(Editable s) {
                if (s.toString().trim().isEmpty() && !mSearchText.isEmpty()) {
                    mSearchText = "";
                    applyFilters();
                }
            }
        });

        // Member 4: Region filter (Lab 7)
        mRegionRadioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            RadioButton selectedRegion = group.findViewById(checkedId);

            if (selectedRegion != null) {
                mRegion = selectedRegion.getText().toString();
                applyFilters();
            }
        });

        // Location Services client, used by the "my region" button (Lab 12).
        mLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Watch the crafts; the list updates by itself after add, edit, or delete (FR1).
        CraftViewModel viewModel = new ViewModelProvider(this).get(CraftViewModel.class);
        viewModel.getAllCrafts().observe(this, crafts -> {
            mAllCrafts = crafts;
            applyFilters(); // Member 4: Keep search and filter after database updates.
        });
    }

    /** Keeps the screen in the right mode after coming back from another screen. */
    @Override
    protected void onResume() {
        super.onResume();
        updateAdminMode();
    }

    /** Saves the search and region so they survive rotation (Lab 5). */
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_SEARCH, mSearchText);
        outState.putString(KEY_REGION, mRegion);
    }

    /** Reads the search box, filters the list, and hides the keyboard. */
    private void runSearch() {
        mSearchText = mSearchEditText.getText().toString().trim();
        applyFilters();
        hideKeyboard();
    }

    /** Closes the keyboard so it does not cover the results. */
    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(mSearchEditText.getWindowToken(), 0);
        }
    }

    // Member 4: Returns and displays matching crafts.
    private void applyFilters() {

        List<Craft> results = CraftFilter.apply(
                mAllCrafts, mSearchText, mRegion);

        showCrafts(results);

        // Update the list title.
        if (!mRegion.equals(getString(R.string.region_all))) {

            mListTitle.setText(getString(
                    R.string.filtered_crafts, mRegion));

        } else if (!mSearchText.isEmpty()) {

            mListTitle.setText(R.string.search_results);

        } else {

            mListTitle.setText(R.string.all_crafts);
        }

        // Show a message when no results are found.
        if (results.isEmpty()) {
            mEmptyMessage.setVisibility(View.VISIBLE);
        } else {
            mEmptyMessage.setVisibility(View.GONE);
        }
    }

    /** Shows a list of crafts and updates the count. Search and filter call this too. */
    void showCrafts(List<Craft> crafts) {
        mAdapter.setCrafts(crafts);
        mCraftCount.setText(getString(R.string.craft_count, crafts.size()));
    }

    /** Opens the detail screen for the tapped craft (Lab 3). */
    private void openCraftDetail(Craft craft) {
        Intent intent = new Intent(this, CraftDetailActivity.class);
        intent.putExtra("craft_id", craft.getId());
        intent.putExtra("is_admin", AdminSession.isAdmin(this));
        startActivity(intent);
    }

    /** Adds the lock icon to the toolbar (Lab 6). */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        mMenu = menu;
        updateAdminMode();
        return true;
    }

    /** Lock tapped: opens the PIN dialog, or leaves admin mode if already in it. */
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_lock) {
            if (AdminSession.isAdmin(this)) {
                AdminSession.logout(this);
                updateAdminMode();
            } else {
                PinDialog.show(this, this::updateAdminMode);
            }
            return true;
        }
        if (item.getItemId() == R.id.action_my_region) {
            findMyRegion();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Gets the phone's current location with Location Services (Lab 12) and selects the user's region.
     * Asks for the location permission first if it was not given yet.
     */
    @SuppressLint("MissingPermission") // The permission is checked at the top of this method.
    private void findMyRegion() {
        boolean fine = ContextCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        boolean coarse = ContextCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;

        // Ask for both: Android shows one dialog where the user picks precise or approximate.
        if (!fine && !coarse) {
            ActivityCompat.requestPermissions(this, new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION}, REQUEST_LOCATION);
            return;
        }

        // Let the user know the button worked while we wait for the location.
        Toast.makeText(this, R.string.location_searching, Toast.LENGTH_SHORT).show();

        // Precise permission lets the phone use GPS; approximate uses Wi-Fi and the network.
        int priority = fine ? Priority.PRIORITY_HIGH_ACCURACY
                : Priority.PRIORITY_BALANCED_POWER_ACCURACY;

        mLocationClient.getCurrentLocation(priority, null)
                .addOnSuccessListener(this, location -> {
                    if (location != null) {
                        showRegionFor(location);
                    } else {
                        Toast.makeText(this, R.string.location_unknown,
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(this, e ->
                        Toast.makeText(this, R.string.location_unknown,
                                Toast.LENGTH_SHORT).show());
    }

    /** Called after the user answers the permission dialog. */
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_LOCATION) {
            boolean granted = false;
            for (int result : grantResults) {
                if (result == PackageManager.PERMISSION_GRANTED) {
                    granted = true;
                }
            }
            if (granted) {
                findMyRegion();
            } else {
                Toast.makeText(this, R.string.location_denied, Toast.LENGTH_LONG).show();
            }
        }
    }

    /** Turns a location into one of the five regions and selects it in the filter. */
    private void showRegionFor(Location location) {
        int regionName = RegionLocator.regionFor(location.getLatitude(), location.getLongitude());
        if (regionName == 0) {
            Toast.makeText(this, R.string.location_outside, Toast.LENGTH_LONG).show();
            return;
        }
        // Checking the radio button runs the region filter above.
        mRegionRadioGroup.check(radioIdFor(regionName));
        Toast.makeText(this, getString(R.string.my_region_found, getString(regionName)),
                Toast.LENGTH_SHORT).show();
    }

    /** Returns the filter button that matches a region name. */
    private int radioIdFor(int regionName) {
        if (regionName == R.string.region_east) {
            return R.id.radioEast;
        } else if (regionName == R.string.region_central) {
            return R.id.radioCentral;
        } else if (regionName == R.string.region_west) {
            return R.id.radioWest;
        } else if (regionName == R.string.region_south) {
            return R.id.radioSouth;
        }
        return R.id.radioNorth;
    }

    /** Shows or hides the admin banner and the + button, and swaps the lock icon (A2). */
    private void updateAdminMode() {
        boolean admin = AdminSession.isAdmin(this);
        mAdminBanner.setVisibility(admin ? View.VISIBLE : View.GONE);
        mFab.setVisibility(admin ? View.VISIBLE : View.GONE);
        if (mMenu != null) {
            mMenu.findItem(R.id.action_lock)
                    .setIcon(admin ? R.drawable.ic_lock_open : R.drawable.ic_lock);
        }
    }
}