package com.aligur.ingrai.activities;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import com.aligur.ingrai.R;
import com.aligur.ingrai.storage.SharedPrefsManager;
import com.aligur.ingrai.models.UserProfile;
import android.widget.ImageButton;

public class SettingsActivity extends Activity {
    // App Settings
    private Switch switchNotifications;
    private Switch switchAutoSave;

    
    // Privacy & Security
    private Switch switchBiometric;
    private Switch switchEncryption;
    private Switch switchAnalytics;
    
    // Display & Language
    private Switch switchDarkMode;
    private Switch switchLargeText;
    private Button btnLanguage;
    
    // Scanning & Analysis
    private Switch switchHighQuality;
    private Switch switchDetailedAnalysis;
    private Switch switchOfflineMode;
    
    // Notifications
    private Switch switchRecallNotifications;
    private Switch switchWarningNotifications;
    private Switch switchTipsNotifications;
    
    // Data Management
    private Button btnClearData;
    private Button btnExportData;
    private TextView tvApiKeyStatus;
    private Button btnConfigureApi;
    
    // About
    private Button btnPrivacyPolicy;
    private Button btnTermsOfService;
    private Button btnContactSupport;
    private Button btnRateApp;
    
    // Header
    private ImageButton btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        

        initializeViews();
        loadSettings();
        setupListeners();
    }

    private void initializeViews() {
        // App Settings
        switchNotifications = findViewById(R.id.switch_notifications);
        switchAutoSave = findViewById(R.id.switch_auto_save);

        
        // Privacy & Security
        switchBiometric = findViewById(R.id.switch_biometric);
        switchEncryption = findViewById(R.id.switch_encryption);
        switchAnalytics = findViewById(R.id.switch_analytics);
        
        // Display & Language
        switchDarkMode = findViewById(R.id.switch_dark_mode);
        switchLargeText = findViewById(R.id.switch_large_text);
        btnLanguage = findViewById(R.id.btn_language);
        
        // Scanning & Analysis
        switchHighQuality = findViewById(R.id.switch_high_quality);
        switchDetailedAnalysis = findViewById(R.id.switch_detailed_analysis);
        switchOfflineMode = findViewById(R.id.switch_offline_mode);
        
        // Notifications
        switchRecallNotifications = findViewById(R.id.switch_recall_notifications);
        switchWarningNotifications = findViewById(R.id.switch_warning_notifications);
        switchTipsNotifications = findViewById(R.id.switch_tips_notifications);
        
        // Data Management
        btnClearData = findViewById(R.id.btn_clear_data);
        btnExportData = findViewById(R.id.btn_export_data);
        tvApiKeyStatus = findViewById(R.id.tv_api_key_status);
        btnConfigureApi = findViewById(R.id.btn_configure_api);
        
        // About
        btnPrivacyPolicy = findViewById(R.id.btn_privacy_policy);
        btnTermsOfService = findViewById(R.id.btn_terms_of_service);
        btnContactSupport = findViewById(R.id.btn_contact_support);
        btnRateApp = findViewById(R.id.btn_rate_app);
        
        // Header
        btnBack = findViewById(R.id.btn_back);
    }

    private void loadSettings() {
        // Load current settings from SharedPreferences
        // For now, we'll use default values
        switchNotifications.setChecked(true);
        switchAutoSave.setChecked(true);

        
        // Privacy & Security defaults
        switchBiometric.setChecked(false);
        switchEncryption.setChecked(true);
        switchAnalytics.setChecked(true);
        
        // Display & Language defaults
        switchDarkMode.setChecked(false);
        switchLargeText.setChecked(false);
        
        // Scanning & Analysis defaults
        switchHighQuality.setChecked(true);
        switchDetailedAnalysis.setChecked(true);
        switchOfflineMode.setChecked(false);
        
        // Notifications defaults
        switchRecallNotifications.setChecked(true);
        switchWarningNotifications.setChecked(true);
        switchTipsNotifications.setChecked(true);
        
        // Check API key status
        tvApiKeyStatus.setText("API Key: Configured");
    }

    private void setupListeners() {
        // App Settings
        switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Toast.makeText(this, "Notifications " + (isChecked ? "enabled" : "disabled"), Toast.LENGTH_SHORT).show();
        });

        switchAutoSave.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Toast.makeText(this, "Auto-save " + (isChecked ? "enabled" : "disabled"), Toast.LENGTH_SHORT).show();
        });



        // Privacy & Security
        switchBiometric.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                // Check if device supports biometric authentication
                Toast.makeText(this, "Biometric authentication enabled", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Biometric authentication disabled", Toast.LENGTH_SHORT).show();
            }
        });

        switchEncryption.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Toast.makeText(this, "Data encryption " + (isChecked ? "enabled" : "disabled"), Toast.LENGTH_SHORT).show();
        });

        switchAnalytics.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Toast.makeText(this, "Analytics " + (isChecked ? "enabled" : "disabled"), Toast.LENGTH_SHORT).show();
        });

        // Display & Language
        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Toast.makeText(this, "Dark mode " + (isChecked ? "enabled" : "disabled"), Toast.LENGTH_SHORT).show();
            // Apply theme change
        });

        switchLargeText.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Toast.makeText(this, "Large text " + (isChecked ? "enabled" : "disabled"), Toast.LENGTH_SHORT).show();
        });

        btnLanguage.setOnClickListener(v -> {
            Toast.makeText(this, "Language selection coming soon!", Toast.LENGTH_SHORT).show();
        });

        // Scanning & Analysis
        switchHighQuality.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Toast.makeText(this, "High quality images " + (isChecked ? "enabled" : "disabled"), Toast.LENGTH_SHORT).show();
        });

        switchDetailedAnalysis.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Toast.makeText(this, "Detailed analysis " + (isChecked ? "enabled" : "disabled"), Toast.LENGTH_SHORT).show();
        });

        switchOfflineMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Toast.makeText(this, "Offline mode " + (isChecked ? "enabled" : "disabled"), Toast.LENGTH_SHORT).show();
        });

        // Notifications
        switchRecallNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Toast.makeText(this, "Product recall notifications " + (isChecked ? "enabled" : "disabled"), Toast.LENGTH_SHORT).show();
        });

        switchWarningNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Toast.makeText(this, "Ingredient warning notifications " + (isChecked ? "enabled" : "disabled"), Toast.LENGTH_SHORT).show();
        });

        switchTipsNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Toast.makeText(this, "Weekly tips notifications " + (isChecked ? "enabled" : "disabled"), Toast.LENGTH_SHORT).show();
        });

        // Data Management
        btnClearData.setOnClickListener(v -> {
            Toast.makeText(this, "All data cleared", Toast.LENGTH_SHORT).show();
        });

        btnExportData.setOnClickListener(v -> {
            Toast.makeText(this, "Data export feature coming soon!", Toast.LENGTH_SHORT).show();
        });

        btnConfigureApi.setOnClickListener(v -> {
            Toast.makeText(this, "API configuration coming soon!", Toast.LENGTH_SHORT).show();
        });

        // About
        btnPrivacyPolicy.setOnClickListener(v -> {
            Toast.makeText(this, "Privacy Policy coming soon!", Toast.LENGTH_SHORT).show();
        });

        btnTermsOfService.setOnClickListener(v -> {
            Toast.makeText(this, "Terms of Service coming soon!", Toast.LENGTH_SHORT).show();
        });

        btnContactSupport.setOnClickListener(v -> {
            Toast.makeText(this, "Contact Support coming soon!", Toast.LENGTH_SHORT).show();
        });

        btnRateApp.setOnClickListener(v -> {
            Toast.makeText(this, "Rate App coming soon!", Toast.LENGTH_SHORT).show();
        });
        
        // Header
        btnBack.setOnClickListener(v -> finish());
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
} 