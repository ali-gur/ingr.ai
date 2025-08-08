package com.aligur.ingrai.activities;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Toast;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import com.aligur.ingrai.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Button;
import androidx.annotation.Nullable;
import com.aligur.ingrai.models.DailyTip;
import com.aligur.ingrai.models.UserProfile;
import com.aligur.ingrai.utils.TipsManager;
import com.aligur.ingrai.utils.ProfileSummaryHelper;
import com.aligur.ingrai.utils.ImageUtils;
import com.aligur.ingrai.storage.SharedPrefsManager;
import java.io.File;
import java.io.IOException;

public class MainActivity extends Activity {
    private static final int REQUEST_IMAGE_CAPTURE = 1001;
    private static final int REQUEST_CAMERA_PERMISSION = 2001;
    private boolean pendingCameraLaunch = false;
    
    // Camera image file storage
    private File currentCameraImageFile;
    
    // UI Components
    private TextView tvTipIcon;
    private TextView tvTipTitle;
    private TextView tvTipContent;
    private TextView tvProfileSummary;
    private Button btnEditProfile;
    private android.view.View btnScanProduct;
    private android.view.View btnSavedProducts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initializeViews();
        setupTipOfTheDay();
        setupProfileSummary();
        setupQuickActions();

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                // Already on home, do nothing
                return true;
            } else if (id == R.id.nav_blog) {
                startActivity(new Intent(this, BlogTopicsActivity.class));
                return true;
            } else if (id == R.id.nav_scan) {
                if (ContextCompat.checkSelfPermission(MainActivity.this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(MainActivity.this, new String[]{Manifest.permission.CAMERA}, REQUEST_CAMERA_PERMISSION);
                    pendingCameraLaunch = true;
                } else {
                    launchCamera();
                }
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                return true;
            } else if (id == R.id.nav_settings) {
                startActivity(new Intent(this, SettingsActivity.class));
                return true;
            }
            return false;
        });
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Refresh profile summary when returning from ProfileActivity
        setupProfileSummary();
    }
    
    private void initializeViews() {
        tvTipIcon = findViewById(R.id.tv_tip_icon);
        tvTipTitle = findViewById(R.id.tv_tip_title);
        tvTipContent = findViewById(R.id.tv_tip_content);
        tvProfileSummary = findViewById(R.id.tv_profile_summary);
        btnEditProfile = findViewById(R.id.btn_edit_profile);
        btnScanProduct = findViewById(R.id.btn_scan_product);
        btnSavedProducts = findViewById(R.id.btn_saved_products);
    }
    
    private void setupTipOfTheDay() {
        DailyTip tip = TipsManager.getRandomTip();
        tvTipIcon.setText(tip.getIcon());
        tvTipTitle.setText(tip.getTitle());
        tvTipContent.setText(tip.getContent());
    }
    
    private void setupProfileSummary() {
        UserProfile profile = SharedPrefsManager.loadUserProfile(this);
        String summary = ProfileSummaryHelper.generateProfileSummary(profile);
        
        if (ProfileSummaryHelper.hasAnyPreferences(profile)) {
            tvProfileSummary.setText(summary);
        } else {
            tvProfileSummary.setText("No preferences set yet. Tap 'Edit' to configure your dietary needs.");
        }
        
        btnEditProfile.setOnClickListener(v -> {
            startActivity(new Intent(this, ProfileActivity.class));
        });
    }
    
    private void setupQuickActions() {
        btnScanProduct.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(MainActivity.this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(MainActivity.this, new String[]{Manifest.permission.CAMERA}, REQUEST_CAMERA_PERMISSION);
                pendingCameraLaunch = true;
            } else {
                launchCamera();
            }
        });
        
        btnSavedProducts.setOnClickListener(v -> {
            startActivity(new Intent(this, SavedProductsActivity.class));
        });
    }

    private void launchCamera() {
        Toast.makeText(this, "Launching camera...", Toast.LENGTH_SHORT).show();
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            try {
                // Create a temporary file to store the full-resolution image
                currentCameraImageFile = ImageUtils.createTempImageFile(this);
                
                // Create a content URI for the file using FileProvider
                Uri photoURI = FileProvider.getUriForFile(this,
                        "com.aligur.ingrai.fileprovider",
                        currentCameraImageFile);
                
                // Tell the camera to save the full-resolution image to our file
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
                
                startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
            } catch (IOException e) {
                Toast.makeText(this, "Failed to create image file: " + e.getMessage(), Toast.LENGTH_LONG).show();
                e.printStackTrace();
            }
        } else {
            Toast.makeText(this, "No camera app found!", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Camera permission granted", Toast.LENGTH_SHORT).show();
                if (pendingCameraLaunch) {
                    pendingCameraLaunch = false;
                    launchCamera();
                }
            } else {
                Toast.makeText(this, "Camera permission is required to scan products.", Toast.LENGTH_LONG).show();
                pendingCameraLaunch = false;
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_IMAGE_CAPTURE) {
            if (resultCode == RESULT_OK) {
                try {
                    if (currentCameraImageFile != null && currentCameraImageFile.exists()) {
                        Toast.makeText(this, "High-quality image captured!", Toast.LENGTH_SHORT).show();
                        
                        // Load the full-resolution image from the file
                        Bitmap imageBitmap = ImageUtils.loadBitmapFromFile(currentCameraImageFile.getAbsolutePath());
                        
                        if (imageBitmap != null) {
                            try {
                                // Save bitmap WITHOUT orientation correction for now
                                String savedImagePath = ImageUtils.saveBitmapToInternalStorage(this, imageBitmap);
                                
                                Intent intent = new Intent(this, ScanResultActivity.class);
                                intent.putExtra("imagePath", savedImagePath);
                                intent.putExtra("productName", "Scanned Product"); // Placeholder
                                startActivity(intent);
                                
                                // Clean up the temporary camera file
                                if (currentCameraImageFile.delete()) {
                                    currentCameraImageFile = null;
                                }
                            } catch (IOException e) {
                                Toast.makeText(this, "Failed to save image: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                e.printStackTrace();
                            }
                        } else {
                            Toast.makeText(this, "Failed to load captured image.", Toast.LENGTH_LONG).show();
                        }
                    } else {
                        Toast.makeText(this, "Image file not found.", Toast.LENGTH_LONG).show();
                    }
                } catch (Exception e) {
                    Toast.makeText(this, "Error processing image: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    e.printStackTrace();
                }
            } else {
                Toast.makeText(this, "Camera cancelled or failed.", Toast.LENGTH_SHORT).show();
                // Clean up the temporary file if camera was cancelled
                if (currentCameraImageFile != null && currentCameraImageFile.exists()) {
                    currentCameraImageFile.delete();
                    currentCameraImageFile = null;
                }
            }
        }
    }
} 