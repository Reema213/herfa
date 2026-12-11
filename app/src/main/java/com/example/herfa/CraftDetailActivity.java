
package com.example.herfa;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.content.Intent;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

public class CraftDetailActivity extends AppCompatActivity {

    private ImageView imgCraft;
    private TextView txtCraftName, txtRegion;
    private TextView txtDescription, txtTools;
    private LinearLayout toolsSection;

    private LinearLayout adminButtons;
    private TextView adminBanner;

    private CraftViewModel viewModel;
    private Craft currentCraft;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_craft_detail);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top,
                            systemBars.right, systemBars.bottom);
                    return insets;
                });

        imgCraft = findViewById(R.id.imgCraft);
        txtCraftName = findViewById(R.id.txtCraftName);
        txtRegion = findViewById(R.id.txtRegion);
        txtDescription = findViewById(R.id.txtDescription);
        txtTools = findViewById(R.id.txtTools);
        toolsSection = findViewById(R.id.toolsSection);

        ImageButton btnBack = findViewById(R.id.btnBack);
        ImageButton btnShare = findViewById(R.id.btnShare);
        Button btnEdit = findViewById(R.id.btnEdit);
        Button btnDelete = findViewById(R.id.btnDelete);

        adminButtons = findViewById(R.id.adminButtons);
        adminBanner = findViewById(R.id.adminBanner);

        btnBack.setOnClickListener(v -> finish());

        // Check admin mode
        updateAdminMode();

        // Edit button
        btnEdit.setOnClickListener(v -> {
            if (AdminSession.isAdmin(this) && currentCraft != null) {
                Intent intent = new Intent(
                        this, AddEditCraftActivity.class);

                intent.putExtra(
                        AddEditCraftActivity.EXTRA_CRAFT_ID,
                        currentCraft.getId());

                startActivity(intent);
            } else {
                updateAdminMode();
            }
        });

        // Delete button
        btnDelete.setOnClickListener(v -> {
            if (AdminSession.isAdmin(this) && currentCraft != null) {
                showDeleteDialog();
            } else {
                updateAdminMode();
            }
        });

        // Share button
        btnShare.setOnClickListener(v -> {
            if (currentCraft != null) {
                shareCraft();
            }
        });

        // Receive the selected craft ID
        int craftId = getIntent().getIntExtra("craft_id", -1);

        if (craftId == -1) {
            finish();
            return;
        }

        // Connect to the ViewModel
        viewModel = new ViewModelProvider(this)
                .get(CraftViewModel.class);

        // Get craft details from the database
        viewModel.getCraftById(craftId).observe(this, craft -> {

            if (craft != null) {
                currentCraft = craft;
                displayCraft(craft);
            } else {
                finish();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateAdminMode();
    }

    // Update admin controls based on the current session
    private void updateAdminMode() {
        boolean isAdmin = AdminSession.isAdmin(this);

        adminButtons.setVisibility(
                isAdmin ? View.VISIBLE : View.GONE);

        adminBanner.setVisibility(
                isAdmin ? View.VISIBLE : View.GONE);
    }

    private void displayCraft(Craft craft) {

        txtCraftName.setText(craft.getCraftName());

        txtRegion.setText(getString(
                R.string.detail_region, craft.getRegion()));

        txtDescription.setText(craft.getDescription());

        // Hide tools section if empty
        if (craft.getTools() == null ||
                craft.getTools().trim().isEmpty()) {

            toolsSection.setVisibility(View.GONE);

        } else {

            toolsSection.setVisibility(View.VISIBLE);
            txtTools.setText(craft.getTools());
        }

        // Display craft image
        int imageId = 0;

        if (craft.getImagePath() != null) {

            imageId = getResources().getIdentifier(
                    craft.getImagePath(),
                    "drawable",
                    getPackageName());
        }

        if (imageId != 0) {
            imgCraft.setImageResource(imageId);
        } else {
            imgCraft.setImageResource(
                    R.drawable.default_craft);
        }
    }

    private void showDeleteDialog() {

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.detail_delete_title)
                .setMessage(R.string.detail_delete_message)
                .setPositiveButton(R.string.detail_delete,
                        (d, which) -> {
                            if (AdminSession.isAdmin(this)
                                    && currentCraft != null) {
                                viewModel.delete(currentCraft);
                                finish();
                            } else {
                                updateAdminMode();
                            }
                        })
                .setNegativeButton(R.string.detail_cancel,
                        (d, which) -> d.dismiss())
                .create();

        dialog.show();

        if (dialog.getWindow() != null) {
            dialog.getWindow().getDecorView()
                    .setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        }

        int primaryColor = ContextCompat.getColor(
                this, R.color.primary);

        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setTextColor(primaryColor);

        dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                .setTextColor(primaryColor);
    }

    private void shareCraft() {

        String shareText = currentCraft.getCraftName()
                + "\n"
                + currentCraft.getRegion()
                + "\n\n"
                + currentCraft.getDescription();

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);

        startActivity(Intent.createChooser(
                shareIntent, getString(R.string.detail_share)));
    }
}
