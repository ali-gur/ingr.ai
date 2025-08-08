package com.aligur.ingrai.activities;

import android.app.Activity;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.aligur.ingrai.R;
import com.aligur.ingrai.models.ProductResult;
import com.aligur.ingrai.storage.LocalProductStorage;
import com.google.android.material.card.MaterialCardView;
import java.util.List;

public class ProductDetailActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        TextView productNameText = findViewById(R.id.text_product_name);
        TextView ingredientCountText = findViewById(R.id.text_ingredient_count);
        TextView ingredientCountDisplay = findViewById(R.id.text_ingredient_count_display);
        TextView detailText = findViewById(R.id.text_product_detail);
        LinearLayout containerIngredients = findViewById(R.id.container_ingredients);
        ImageButton backBtn = findViewById(R.id.btn_back);
        
        backBtn.setOnClickListener(v -> finish());
        
        int index = getIntent().getIntExtra("productIndex", -1);
        List<ProductResult> products = LocalProductStorage.loadProducts(this);
        
        if (index >= 0 && index < products.size()) {
            ProductResult product = products.get(index);
            
            // Set product name
            productNameText.setText(product.getProductName());
            
            // Set ingredient count in both places
            int ingredientCount = product.getIngredients().size();
            ingredientCountText.setText(String.valueOf(ingredientCount));
            ingredientCountDisplay.setText(String.valueOf(ingredientCount));
            
            // Hide placeholder text
            detailText.setVisibility(View.GONE);
            
            // Create ingredient cards
            for (ProductResult.IngredientResult ing : product.getIngredients()) {
                View ingredientCard = createIngredientCard(ing);
                containerIngredients.addView(ingredientCard);
            }
        } else {
            productNameText.setText("Product not found");
            ingredientCountText.setText("0");
            ingredientCountDisplay.setText("0");
            detailText.setText("The requested product could not be found in your saved products.");
        }
    }
    
    private View createIngredientCard(ProductResult.IngredientResult ingredient) {
        // Create an enhanced modern ingredient card (similar to ScanResultActivity)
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
} 