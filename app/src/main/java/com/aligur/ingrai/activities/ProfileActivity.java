package com.aligur.ingrai.activities;

import android.app.Activity;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;
import com.aligur.ingrai.R;
import com.aligur.ingrai.models.UserProfile;
import com.aligur.ingrai.storage.SharedPrefsManager;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ProfileActivity extends Activity {
    private static final String[] DIETARY_PREFERENCES = {"Vegan", "Vegetarian", "Gluten-Free", "Sugar-Free", "Keto", "Paleo", "Mediterranean"};
    private static final String[] COMMON_ALLERGIES = {"Lactose", "Gluten", "Nuts", "Soy", "Eggs", "Fish", "Shellfish", "Sesame", "Peanuts", "Tree Nuts"};
    private static final String[] ADDITIVE_SENSITIVITIES = {"MSG", "Artificial Colors", "Preservatives", "Sulfites", "Nitrates", "Aspartame", "Saccharin"};

    // UI Components
    private ChipGroup chipGroupDietary;
    private ChipGroup chipGroupAllergies;
    private ChipGroup chipGroupAdditives;
    private TextInputEditText etCustomDietary;
    private TextInputEditText etCustomAllergy;
    private TextInputEditText etCustomAdditive;
    private TextInputEditText etNotes;
    private Button btnSave;
    private ImageButton btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        initializeViews();
        setupChipGroups();
        loadProfile();
        setupListeners();
    }

    private void initializeViews() {
        chipGroupDietary = findViewById(R.id.chip_group_dietary);
        chipGroupAllergies = findViewById(R.id.chip_group_allergies);
        chipGroupAdditives = findViewById(R.id.chip_group_additives);
        etCustomDietary = findViewById(R.id.et_custom_dietary);
        etCustomAllergy = findViewById(R.id.et_custom_allergy);
        etCustomAdditive = findViewById(R.id.et_custom_additive);
        etNotes = findViewById(R.id.et_notes);
        btnSave = findViewById(R.id.btn_save_profile);
        btnBack = findViewById(R.id.btn_back);
    }

    private void setupChipGroups() {
        // Setup Dietary Preferences
        for (String preference : DIETARY_PREFERENCES) {
            Chip chip = createChip(preference);
            chipGroupDietary.addView(chip);
        }

        // Setup Allergies
        for (String allergy : COMMON_ALLERGIES) {
            Chip chip = createChip(allergy);
            chipGroupAllergies.addView(chip);
        }

        // Setup Additive Sensitivities
        for (String additive : ADDITIVE_SENSITIVITIES) {
            Chip chip = createChip(additive);
            chipGroupAdditives.addView(chip);
        }
    }

    private Chip createChip(String text) {
        Chip chip = new Chip(this);
        chip.setText(text);
        chip.setCheckable(true);
        chip.setChipBackgroundColorResource(R.color.button_bg);
        chip.setChipStrokeColorResource(R.color.accent_yellow);
        chip.setChipStrokeWidth(3f);
        chip.setTextColor(getResources().getColor(R.color.onAccent));
        chip.setCheckedIconTint(getResources().getColorStateList(R.color.accent_yellow_dark));
        chip.setRippleColorResource(R.color.accent_yellow);
        return chip;
    }

    private void loadProfile() {
        UserProfile profile = SharedPrefsManager.loadUserProfile(this);
        
        // Load dietary preferences
        if (profile.isVegan()) selectChip(chipGroupDietary, "Vegan");
        if (profile.isGlutenFree()) selectChip(chipGroupDietary, "Gluten-Free");
        if (profile.isSugarFree()) selectChip(chipGroupDietary, "Sugar-Free");
        
        // Load allergies
        for (String allergy : profile.getAllergies()) {
            selectChip(chipGroupAllergies, allergy);
        }
        
        // Load additive sensitivities
        for (String sensitivity : profile.getTasteSensitivities()) {
            selectChip(chipGroupAdditives, sensitivity);
        }
        
        // Load notes
        etNotes.setText(profile.getFreeformNote());
    }

    private void selectChip(ChipGroup chipGroup, String text) {
        for (int i = 0; i < chipGroup.getChildCount(); i++) {
            Chip chip = (Chip) chipGroup.getChildAt(i);
            if (chip.getText().equals(text)) {
                chip.setChecked(true);
                break;
            }
        }
    }

    private void setupListeners() {
        // Custom dietary preference input
        etCustomDietary.setOnEditorActionListener((v, actionId, event) -> {
            if (!etCustomDietary.getText().toString().trim().isEmpty()) {
                addCustomChip(chipGroupDietary, etCustomDietary.getText().toString().trim());
                etCustomDietary.setText("");
            }
            return true;
        });

        // Custom allergy input
        etCustomAllergy.setOnEditorActionListener((v, actionId, event) -> {
            if (!etCustomAllergy.getText().toString().trim().isEmpty()) {
                addCustomChip(chipGroupAllergies, etCustomAllergy.getText().toString().trim());
                etCustomAllergy.setText("");
            }
            return true;
        });

        // Custom additive sensitivity input
        etCustomAdditive.setOnEditorActionListener((v, actionId, event) -> {
            if (!etCustomAdditive.getText().toString().trim().isEmpty()) {
                addCustomChip(chipGroupAdditives, etCustomAdditive.getText().toString().trim());
                etCustomAdditive.setText("");
            }
            return true;
        });

        btnSave.setOnClickListener(v -> saveProfile());
        btnBack.setOnClickListener(v -> finish());
    }

    private void addCustomChip(ChipGroup chipGroup, String text) {
        Chip chip = createChip(text);
        chip.setChecked(true);
        chipGroup.addView(chip);
    }

    private void saveProfile() {
        // Collect dietary preferences
        List<String> dietaryPreferences = getSelectedChips(chipGroupDietary);
        boolean isVegan = dietaryPreferences.contains("Vegan");
        boolean isGlutenFree = dietaryPreferences.contains("Gluten-Free");
        boolean isSugarFree = dietaryPreferences.contains("Sugar-Free");
        boolean isLactoseIntolerant = false; // Will be determined from allergies

        // Collect allergies
        List<String> allergies = getSelectedChips(chipGroupAllergies);
        if (allergies.contains("Lactose")) {
            isLactoseIntolerant = true;
        }

        // Collect additive sensitivities
        List<String> additiveSensitivities = getSelectedChips(chipGroupAdditives);

        // Get notes
        String notes = etNotes.getText().toString().trim();

        UserProfile newProfile = new UserProfile(
            isVegan,
            isGlutenFree,
            isSugarFree,
            isLactoseIntolerant,
            allergies,
            new ArrayList<>(), // healthConditions
            additiveSensitivities,
            notes
        );

        SharedPrefsManager.saveUserProfile(this, newProfile);
        Toast.makeText(this, "Profile saved successfully! 💾", Toast.LENGTH_SHORT).show();
        finish();
    }

    private List<String> getSelectedChips(ChipGroup chipGroup) {
        List<String> selected = new ArrayList<>();
        for (int i = 0; i < chipGroup.getChildCount(); i++) {
            Chip chip = (Chip) chipGroup.getChildAt(i);
            if (chip.isChecked()) {
                selected.add(chip.getText().toString());
            }
        }
        return selected;
    }
} 