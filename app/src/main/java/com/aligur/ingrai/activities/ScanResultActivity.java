package com.aligur.ingrai.activities;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ProgressBar;
import android.view.View;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.aligur.ingrai.models.UserProfile;
import com.aligur.ingrai.models.ProductResult;
import com.aligur.ingrai.utils.PromptBuilder;
import com.aligur.ingrai.utils.ImageUtils;
import com.aligur.ingrai.utils.JsonParser;
import com.aligur.ingrai.network.GeminiClient;
import com.aligur.ingrai.storage.SharedPrefsManager;
import com.aligur.ingrai.storage.LocalProductStorage;
import com.aligur.ingrai.R;
import android.util.Log;
import java.util.Properties;
import java.io.InputStream;

public class ScanResultActivity extends Activity {
    private Bitmap labelBitmap;
    private String imagePath;
    private String productName;
    private ImageView imageView;
    private TextView resultText;
    private TextView ingredientCountText;
    private LinearLayout containerResults;
    private View cardLoading;
    private View cardResults;
    private View layoutResultPlaceholder;
    private LinearLayout scanStatusIndicator;
    private Button analyzeBtn;
    private Button retakeBtn;
    private Button saveBtn;
    private View layoutSaveSection;
    private ProgressBar progressBar;
    private String geminiApiKey;
    private ProductResult lastResult = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scan_result);

        // Load API key securely
        geminiApiKey = loadApiKey();

        // Setup back button
        ImageButton backButton = findViewById(R.id.btn_back);
        if (backButton != null) {
            backButton.setOnClickListener(v -> finish());
        }

        imageView = findViewById(R.id.image_label);
        resultText = findViewById(R.id.text_result_placeholder);
        ingredientCountText = findViewById(R.id.tv_ingredient_count);
        containerResults = findViewById(R.id.container_results);
        cardLoading = findViewById(R.id.card_loading);
        cardResults = findViewById(R.id.card_results);
        layoutResultPlaceholder = findViewById(R.id.layout_result_placeholder);
        scanStatusIndicator = findViewById(R.id.scan_status_indicator);
        analyzeBtn = findViewById(R.id.btn_analyze);
        retakeBtn = findViewById(R.id.btn_retake);
        saveBtn = findViewById(R.id.btn_save_product);
        layoutSaveSection = findViewById(R.id.layout_save_section);
        progressBar = findViewById(R.id.progress_bar);

        // Initially hide results and save section until analysis completes
        cardResults.setVisibility(View.GONE);
        layoutSaveSection.setVisibility(View.GONE);

        Intent intent = getIntent();
        imagePath = intent.getStringExtra("imagePath");
        productName = intent.getStringExtra("productName");
        
        // Load image from file path instead of Intent parcel
        if (imagePath != null) {
            try {
                // Load without orientation correction since it's already applied during save
                labelBitmap = ImageUtils.loadBitmapFromFile(imagePath, false);
                if (labelBitmap != null) {
                    Log.d("ScanResult", "Loaded bitmap dimensions: " + labelBitmap.getWidth() + "x" + labelBitmap.getHeight());
                    // Improve image quality
                    Bitmap highQualityBitmap = improveImageQuality(labelBitmap);
                    imageView.setImageBitmap(highQualityBitmap);
                    imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
                } else {
                    Toast.makeText(this, "Failed to load captured image", Toast.LENGTH_LONG).show();
                }
            } catch (Exception e) {
                Toast.makeText(this, "Error loading image: " + e.getMessage(), Toast.LENGTH_LONG).show();
                e.printStackTrace();
            }
        } else {
            // Fallback: try to get bitmap from Intent (for backward compatibility)
            labelBitmap = intent.getParcelableExtra("labelBitmap");
            if (labelBitmap != null) {
                // Improve image quality
                Bitmap highQualityBitmap = improveImageQuality(labelBitmap);
                imageView.setImageBitmap(highQualityBitmap);
                imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
            }
        }

        analyzeBtn.setOnClickListener(v -> {
            if (geminiApiKey == null) {
                Toast.makeText(this, "API key not configured. Please check your setup.", Toast.LENGTH_LONG).show();
                return;
            }
            
            setLoadingState(true);
            new Thread(() -> {
                try {
                    Log.d("GeminiDebug", "=== STARTING GEMINI ANALYSIS ===");
                    Log.d("GeminiDebug", "Thread ID: " + Thread.currentThread().getId());
                    Log.d("GeminiDebug", "Product name: " + productName);
                    
                    // Load user profile
                    long profileStartTime = System.currentTimeMillis();
                    UserProfile profile = SharedPrefsManager.loadUserProfile(this);
                    long profileEndTime = System.currentTimeMillis();
                    Log.d("GeminiDebug", "Profile loaded in " + (profileEndTime - profileStartTime) + "ms");
                    Log.d("GeminiDebug", "Profile - Vegan: " + profile.isVegan());
                    Log.d("GeminiDebug", "Profile - Gluten Free: " + profile.isGlutenFree());
                    Log.d("GeminiDebug", "Profile - Sugar Free: " + profile.isSugarFree());
                    Log.d("GeminiDebug", "Profile - Lactose Intolerant: " + profile.isLactoseIntolerant());
                    Log.d("GeminiDebug", "Profile - Allergies: " + profile.getAllergies());
                    
                    // Build prompt
                    long promptStartTime = System.currentTimeMillis();
                    String prompt = PromptBuilder.buildPrompt(profile);
                    long promptEndTime = System.currentTimeMillis();
                    Log.d("GeminiDebug", "Prompt built in " + (promptEndTime - promptStartTime) + "ms");
                    Log.d("GeminiDebug", "Prompt length: " + prompt.length());
                    Log.d("GeminiDebug", "Full prompt:\n" + prompt);
                    
                    // Convert image to base64
                    long imageStartTime = System.currentTimeMillis();
                    String base64Image = ImageUtils.bitmapToBase64(labelBitmap);
                    long imageEndTime = System.currentTimeMillis();
                    Log.d("GeminiDebug", "Image converted to base64 in " + (imageEndTime - imageStartTime) + "ms");
                    Log.d("GeminiDebug", "Base64 image length: " + (base64Image != null ? base64Image.length() : 0));
                    if (base64Image != null) {
                        Log.d("GeminiDebug", "Base64 image starts with: " + base64Image.substring(0, Math.min(50, base64Image.length())) + "...");
                    }
                    
                    // Check API key
                    Log.d("GeminiDebug", "API Key length: " + (geminiApiKey != null ? geminiApiKey.length() : 0));
                    Log.d("GeminiDebug", "API Key starts with: " + (geminiApiKey != null ? geminiApiKey.substring(0, Math.min(10, geminiApiKey.length())) + "..." : "null"));
                    
                    // Call Gemini API
                    long apiStartTime = System.currentTimeMillis();
                    Log.d("GeminiDebug", "Calling Gemini API...");
                    String response = GeminiClient.sendRequest(geminiApiKey, prompt, base64Image);
                    long apiEndTime = System.currentTimeMillis();
                    Log.d("GeminiDebug", "Gemini API call completed in " + (apiEndTime - apiStartTime) + "ms");
                    Log.d("GeminiDebug", "Raw Gemini response length: " + (response != null ? response.length() : 0));
                    Log.d("GeminiDebug", "Raw Gemini response:\n" + response);
                    
                    // Parse response
                    long parseStartTime = System.currentTimeMillis();
                    Log.d("GeminiDebug", "Parsing Gemini response...");
                    ProductResult result = JsonParser.parseGeminiResponse(response, productName);
                    long parseEndTime = System.currentTimeMillis();
                    Log.d("GeminiDebug", "Response parsed in " + (parseEndTime - parseStartTime) + "ms");
                    Log.d("GeminiDebug", "Parsed result - Product name: " + result.getProductName());
                    Log.d("GeminiDebug", "Parsed result - Ingredient count: " + result.getIngredients().size());
                    Log.d("GeminiDebug", "Parsed result - Timestamp: " + result.getTimestamp());
                    
                    lastResult = result;
                    
                    long totalTime = System.currentTimeMillis() - profileStartTime;
                    Log.d("GeminiDebug", "=== GEMINI ANALYSIS COMPLETE ===");
                    Log.d("GeminiDebug", "Total analysis time: " + totalTime + "ms");
                    Log.d("GeminiDebug", "Breakdown:");
                    Log.d("GeminiDebug", "  Profile loading: " + (profileEndTime - profileStartTime) + "ms");
                    Log.d("GeminiDebug", "  Prompt building: " + (promptEndTime - promptStartTime) + "ms");
                    Log.d("GeminiDebug", "  Image conversion: " + (imageEndTime - imageStartTime) + "ms");
                    Log.d("GeminiDebug", "  API call: " + (apiEndTime - apiStartTime) + "ms");
                    Log.d("GeminiDebug", "  Response parsing: " + (parseEndTime - parseStartTime) + "ms");
                    
                    runOnUiThread(() -> {
                        Log.d("GeminiDebug", "Updating UI with results...");
                        displayResults(result);
                        setLoadingState(false);
                        // Show results and save section after successful analysis
                        cardResults.setVisibility(View.VISIBLE);
                        layoutSaveSection.setVisibility(View.VISIBLE);
                        Log.d("GeminiDebug", "UI updated successfully");
                    });
                } catch (Exception e) {
                    Log.e("GeminiDebug", "=== GEMINI ANALYSIS FAILED ===");
                    Log.e("GeminiDebug", "Exception type: " + e.getClass().getSimpleName());
                    Log.e("GeminiDebug", "Exception message: " + e.getMessage());
                    Log.e("GeminiDebug", "Exception stack trace:", e);
                    
                    // Log additional context
                    Log.e("GeminiDebug", "Context at failure:");
                    Log.e("GeminiDebug", "  Product name: " + productName);
                    Log.e("GeminiDebug", "  API Key available: " + (geminiApiKey != null));
                    Log.e("GeminiDebug", "  Label bitmap available: " + (labelBitmap != null));
                    if (labelBitmap != null) {
                        Log.e("GeminiDebug", "  Label bitmap size: " + labelBitmap.getWidth() + "x" + labelBitmap.getHeight());
                    }
                    
                    e.printStackTrace();
                    runOnUiThread(() -> {
                        String errorMessage = "Analysis failed: " + e.getMessage();
                        Log.e("GeminiDebug", "Showing error to user: " + errorMessage);
                        showError(errorMessage);
                        setLoadingState(false);
                        Toast.makeText(this, "Analysis failed. Please try again.", Toast.LENGTH_LONG).show();
                    });
                }
            }).start();
        });

        retakeBtn.setOnClickListener(v -> {
            // Clean up image file before returning to camera
            cleanupImageFile();
            // Return to camera to retake photo
            finish();
        });

        saveBtn.setOnClickListener(v -> {
            if (lastResult != null) {
                showSaveProductDialog(lastResult);
            }
        });
    }

    private String loadApiKey() {
        Properties properties = new Properties();
        try (InputStream inputStream = getResources().openRawResource(R.raw.local)) {
            properties.load(inputStream);
            String apiKey = properties.getProperty("gemini_api_key");
            
            // Check if API key is the placeholder or invalid
            if (apiKey == null || apiKey.equals("YOUR_ACTUAL_API_KEY_HERE") || apiKey.equals("YOUR_GEMINI_API_KEY_HERE") || apiKey.trim().isEmpty()) {
                Log.e("GeminiDebug", "API key is not configured. Please add your Gemini API key to local.properties");
                runOnUiThread(() -> {
                    Toast.makeText(this, "API key not configured. Please add your Gemini API key.", Toast.LENGTH_LONG).show();
                    showError("API key not configured.\n\nTo fix this:\n1. Go to https://makersuite.google.com/app/apikey\n2. Create a new API key\n3. Replace 'YOUR_ACTUAL_API_KEY_HERE' in app/src/main/res/raw/local.properties with your real API key");
                });
                return null;
            }
            
            // Check if API key looks valid (should start with AIzaSy)
            if (!apiKey.startsWith("AIzaSy")) {
                Log.e("GeminiDebug", "API key format appears invalid. Should start with 'AIzaSy'");
                runOnUiThread(() -> {
                    Toast.makeText(this, "API key format appears invalid.", Toast.LENGTH_LONG).show();
                    showError("API key format appears invalid.\n\nPlease ensure your API key:\n1. Starts with 'AIzaSy'\n2. Is copied correctly from Google AI Studio\n3. Has no extra spaces or characters");
                });
                return null;
            }
            
            Log.d("GeminiDebug", "API key loaded successfully. Length: " + apiKey.length());
            return apiKey;
        } catch (Exception e) {
            Log.e("GeminiDebug", "Failed to load API key from local.properties", e);
            runOnUiThread(() -> {
                Toast.makeText(this, "Failed to load API key configuration.", Toast.LENGTH_LONG).show();
                showError("Failed to load API key configuration.\n\nPlease check that:\n1. The file app/src/main/res/raw/local.properties exists\n2. It contains a valid gemini_api_key property\n3. The file format is correct");
            });
            return null;
        }
    }

    private void setLoadingState(boolean isLoading) {
        runOnUiThread(() -> {
            if (isLoading) {
                cardLoading.setVisibility(View.VISIBLE);
                cardResults.setVisibility(View.GONE);
                analyzeBtn.setEnabled(false);
                retakeBtn.setEnabled(false);
            } else {
                cardLoading.setVisibility(View.GONE);
                cardResults.setVisibility(View.VISIBLE);
                analyzeBtn.setEnabled(true);
                retakeBtn.setEnabled(true);
            }
        });
    }

    private void displayResults(ProductResult result) {
        // Hide placeholder and show results
        if (layoutResultPlaceholder != null) {
            layoutResultPlaceholder.setVisibility(View.GONE);
        }
        
        containerResults.removeAllViews();
        
        if (result.getIngredients().isEmpty()) {
            // Show enhanced empty state
            LinearLayout emptyState = new LinearLayout(this);
            emptyState.setOrientation(LinearLayout.VERTICAL);
            emptyState.setGravity(android.view.Gravity.CENTER);
            emptyState.setPadding(32, 32, 32, 32);
            
            TextView emptyIcon = new TextView(this);
            emptyIcon.setText("🔍");
            emptyIcon.setTextSize(48);
            emptyIcon.setGravity(android.view.Gravity.CENTER);
            emptyIcon.setPadding(0, 0, 0, 16);
            
            TextView noResultsTitle = new TextView(this);
            noResultsTitle.setText("No Ingredients Detected");
            noResultsTitle.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            noResultsTitle.setTextColor(getResources().getColor(R.color.onSurface));
            noResultsTitle.setTextSize(18);
            noResultsTitle.setTypeface(null, android.graphics.Typeface.BOLD);
            noResultsTitle.setPadding(0, 0, 0, 8);
            
            TextView noResultsText = new TextView(this);
            noResultsText.setText("Try retaking the photo with better lighting or a clearer view of the ingredients list.");
            noResultsText.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            noResultsText.setTextColor(getResources().getColor(R.color.onSurfaceVariant));
            noResultsText.setTextSize(14);
            noResultsText.setPadding(16, 0, 16, 0);
            
            emptyState.addView(emptyIcon);
            emptyState.addView(noResultsTitle);
            emptyState.addView(noResultsText);
            containerResults.addView(emptyState);
            
            ingredientCountText.setText("0");
            return;
        }

        ingredientCountText.setText(String.valueOf(result.getIngredients().size()));

        for (ProductResult.IngredientResult ingredient : result.getIngredients()) {
            View ingredientView = createIngredientView(ingredient);
            containerResults.addView(ingredientView);
        }
        
        // Update scan status indicator
        updateScanStatusIndicator("analysis_complete");
    }

    private View createIngredientView(ProductResult.IngredientResult ingredient) {
        // Create an enhanced modern ingredient card
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(getResources().getDrawable(R.drawable.ingredient_card_background));
        card.setPadding(24, 20, 24, 20);
        card.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        ((LinearLayout.LayoutParams) card.getLayoutParams()).setMargins(0, 8, 0, 8);

        // Enhanced header with warning level badge
        LinearLayout headerRow = new LinearLayout(this);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(android.view.Gravity.CENTER_VERTICAL);

        TextView nameText = new TextView(this);
        nameText.setText(ingredient.getName());
        nameText.setTextSize(18);
        nameText.setTypeface(null, android.graphics.Typeface.BOLD);
        nameText.setTextColor(getResources().getColor(R.color.onSurface));
        nameText.setLayoutParams(new LinearLayout.LayoutParams(
            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1
        ));

        // Create warning badge
        LinearLayout warningBadge = new LinearLayout(this);
        warningBadge.setOrientation(LinearLayout.HORIZONTAL);
        warningBadge.setGravity(android.view.Gravity.CENTER);
        warningBadge.setPadding(12, 6, 12, 6);
        warningBadge.setBackground(getWarningBadgeBackground(ingredient.getWarningLevel()));

        TextView warningEmoji = new TextView(this);
        warningEmoji.setText(getWarningEmoji(ingredient.getWarningLevel()));
        warningEmoji.setTextSize(16);
        warningEmoji.setPadding(0, 0, 6, 0);

        TextView warningLabel = new TextView(this);
        warningLabel.setText(getWarningLabel(ingredient.getWarningLevel()));
        warningLabel.setTextSize(12);
        warningLabel.setTypeface(null, android.graphics.Typeface.BOLD);
        warningLabel.setTextColor(getWarningTextColor(ingredient.getWarningLevel()));

        warningBadge.addView(warningEmoji);
        warningBadge.addView(warningLabel);

        headerRow.addView(nameText);
        headerRow.addView(warningBadge);
        card.addView(headerRow);

        // Enhanced explanation with better spacing
        TextView explanationText = new TextView(this);
        explanationText.setText(ingredient.getExplanation());
        explanationText.setTextSize(15);
        explanationText.setTextColor(getResources().getColor(R.color.onSurfaceVariant));
        explanationText.setLineSpacing(6, 1.1f);
        explanationText.setPadding(0, 16, 0, 0);
        card.addView(explanationText);

        return card;
    }

    private String getWarningEmoji(String warningLevel) {
        switch (warningLevel.toLowerCase()) {
            case "safe":
            case "suitable":
                return "✅";
            case "caution":
            case "warning":
                return "⚠️";
            case "unsafe":
            case "avoid":
                return "❌";
            default:
                return "❓";
        }
    }

    private void showError(String errorMessage) {
        // Hide placeholder
        if (layoutResultPlaceholder != null) {
            layoutResultPlaceholder.setVisibility(View.GONE);
        }
        
        containerResults.removeAllViews();
        
        // Create enhanced error state
        LinearLayout errorState = new LinearLayout(this);
        errorState.setOrientation(LinearLayout.VERTICAL);
        errorState.setGravity(android.view.Gravity.CENTER);
        errorState.setPadding(32, 32, 32, 32);
        
        TextView errorIcon = new TextView(this);
        errorIcon.setText("⚠️");
        errorIcon.setTextSize(48);
        errorIcon.setGravity(android.view.Gravity.CENTER);
        errorIcon.setPadding(0, 0, 0, 16);
        
        TextView errorTitle = new TextView(this);
        errorTitle.setText("Analysis Failed");
        errorTitle.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        errorTitle.setTextColor(getResources().getColor(R.color.error));
        errorTitle.setTextSize(18);
        errorTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        errorTitle.setPadding(0, 0, 0, 8);
        
        TextView errorText = new TextView(this);
        errorText.setText(errorMessage);
        errorText.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        errorText.setTextColor(getResources().getColor(R.color.onSurfaceVariant));
        errorText.setTextSize(14);
        errorText.setPadding(16, 0, 16, 0);
        
        errorState.addView(errorIcon);
        errorState.addView(errorTitle);
        errorState.addView(errorText);
        containerResults.addView(errorState);
        
        ingredientCountText.setText("0");
        updateScanStatusIndicator("error");
    }

    private Bitmap improveImageQuality(Bitmap original) {
        // Enhance image quality for better analysis
        int width = original.getWidth();
        int height = original.getHeight();
        
        // Scale up if image is too small for good quality
        if (width < 800 || height < 600) {
            float scaleFactor = Math.max(800.0f / width, 600.0f / height);
            int newWidth = Math.round(width * scaleFactor);
            int newHeight = Math.round(height * scaleFactor);
            
            return Bitmap.createScaledBitmap(original, newWidth, newHeight, true);
        }
        
        return original;
    }

    private void showSaveProductDialog(ProductResult result) {
        // Create dialog
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_save_product, null);
        builder.setView(dialogView);
        
        android.app.AlertDialog dialog = builder.create();
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        dialog.setCanceledOnTouchOutside(false);
        
        // Get dialog views
        TextView tvProductSummary = dialogView.findViewById(R.id.tv_product_summary);
        TextInputEditText etProductName = dialogView.findViewById(R.id.et_product_name);
        MaterialButton btnCancel = dialogView.findViewById(R.id.btn_cancel_save);
        MaterialButton btnConfirm = dialogView.findViewById(R.id.btn_confirm_save);
        ImageButton btnClose = dialogView.findViewById(R.id.btn_close_dialog);
        
        // Set product summary
        int ingredientCount = result.getIngredients().size();
        int safeCount = 0, cautionCount = 0, avoidCount = 0;
        
        for (ProductResult.IngredientResult ingredient : result.getIngredients()) {
            String warningLevel = ingredient.getWarningLevel().toLowerCase();
            if (warningLevel.contains("safe") || warningLevel.contains("suitable")) {
                safeCount++;
            } else if (warningLevel.contains("caution") || warningLevel.contains("warning")) {
                cautionCount++;
            } else if (warningLevel.contains("unsafe") || warningLevel.contains("avoid")) {
                avoidCount++;
            }
        }
        
        StringBuilder summary = new StringBuilder();
        summary.append(ingredientCount).append(" ingredients analyzed • ");
        
        if (avoidCount > 0) {
            summary.append("❌ ").append(avoidCount).append(" to avoid");
        } else if (cautionCount > 0) {
            summary.append("⚠️ ").append(cautionCount).append(" caution");
        } else {
            summary.append("✅ ").append(safeCount).append(" safe");
        }
        
        tvProductSummary.setText(summary.toString());
        
        // Set default product name
        etProductName.setText(result.getProductName());
        etProductName.setSelection(etProductName.getText().length());
        
        // Set up click listeners
        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnClose.setOnClickListener(v -> dialog.dismiss());
        
        btnConfirm.setOnClickListener(v -> {
            String productName = etProductName.getText().toString().trim();
            if (productName.isEmpty()) {
                etProductName.setError("Please enter a product name");
                return;
            }
            
            // Update product name and save
            result.setProductName(productName);
            LocalProductStorage.saveProduct(this, result);
            
            Toast.makeText(this, "✅ Product saved successfully!", Toast.LENGTH_SHORT).show();
            saveBtn.setEnabled(false);
            dialog.dismiss();
        });
        
        // Show dialog
        dialog.show();
        
        // Focus on the text input
        etProductName.requestFocus();
    }

    private String getWarningLabel(String warningLevel) {
        switch (warningLevel.toLowerCase()) {
            case "safe":
            case "suitable":
                return "SAFE";
            case "caution":
            case "warning":
                return "CAUTION";
            case "unsafe":
            case "avoid":
                return "AVOID";
            default:
                return "UNKNOWN";
        }
    }

    private android.graphics.drawable.Drawable getWarningBadgeBackground(String warningLevel) {
        android.graphics.drawable.GradientDrawable drawable = new android.graphics.drawable.GradientDrawable();
        drawable.setCornerRadius(16);
        
        switch (warningLevel.toLowerCase()) {
            case "safe":
            case "suitable":
                drawable.setColor(0xFF388E3C); // Green - matches theme
                break;
            case "caution":
            case "warning":
                drawable.setColor(0xFFFFA000); // Yellow/Orange - matches theme
                break;
            case "unsafe":
            case "avoid":
                drawable.setColor(0xFFE65100); // Orange/Red - warmer tone
                break;
            default:
                drawable.setColor(0xFF616161); // Gray
                break;
        }
        
        return drawable;
    }

    private int getWarningTextColor(String warningLevel) {
        return getResources().getColor(android.R.color.white);
    }

    private void updateScanStatusIndicator(String status) {
        if (scanStatusIndicator == null) return;
        
        // Update the scan status indicator based on current status
        switch (status) {
            case "analysis_complete":
                scanStatusIndicator.setVisibility(View.VISIBLE);
                // Status indicator shows completion state
                break;
            case "error":
                scanStatusIndicator.setVisibility(View.VISIBLE);
                // Status indicator shows error state  
                break;
            default:
                scanStatusIndicator.setVisibility(View.VISIBLE);
                // Default state - ready for analysis
                break;
        }
    }

    /**
     * Clean up the image file to free storage space
     */
    private void cleanupImageFile() {
        if (imagePath != null) {
            boolean deleted = ImageUtils.deleteImageFile(imagePath);
            if (deleted) {
                Log.d("ScanResult", "Cleaned up image file: " + imagePath);
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Clean up image file when activity is destroyed
        cleanupImageFile();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            // Clean up image file when going back
            cleanupImageFile();
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}