package com.aligur.ingrai.utils;

import com.aligur.ingrai.models.ProductResult;
import com.aligur.ingrai.models.ProductResult.IngredientResult;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONException;
import java.util.ArrayList;
import java.util.List;
import android.util.Log;
import java.util.Iterator;

public class JsonParser {
    private static final String TAG = "JsonParser";

    public static ProductResult parseGeminiResponse(String json, String productName) {
        long startTime = System.currentTimeMillis();
        Log.d(TAG, "=== PARSING GEMINI RESPONSE ===");
        Log.d(TAG, "Product name: " + productName);
        Log.d(TAG, "Input JSON length: " + (json != null ? json.length() : 0));
        Log.d(TAG, "Raw JSON input:\n" + json);

        try {
            if (json == null || json.trim().isEmpty()) {
                Log.e(TAG, "Input JSON is null or empty");
                throw new JSONException("Input JSON is null or empty");
            }

            JSONObject obj = new JSONObject(json);  // Already cleaned by GeminiClient
            Log.d(TAG, "Successfully created JSONObject from input");
            Log.d(TAG, "JSONObject keys: " + getJsonKeys(obj));

            if (!obj.has("ingredients")) {
                Log.w(TAG, "No 'ingredients' field found in response.");
                Log.w(TAG, "Available fields: " + getJsonKeys(obj));
                throw new JSONException("'ingredients' array not found in response JSON.");
            }

            JSONArray ingredientsArray = obj.getJSONArray("ingredients");
            Log.d(TAG, "Found 'ingredients' array with " + ingredientsArray.length() + " items");

            List<IngredientResult> ingredients = new ArrayList<>();
            for (int i = 0; i < ingredientsArray.length(); i++) {
                Log.d(TAG, "Processing ingredient #" + (i + 1) + "...");
                
                JSONObject ing = ingredientsArray.getJSONObject(i);
                Log.d(TAG, "  Ingredient #" + (i + 1) + " keys: " + getJsonKeys(ing));
                
                String name = ing.optString("name", "Unknown");
                String explanation = ing.optString("explanation", "No explanation provided.");
                String warningLevel = ing.optString("warningLevel", "UNKNOWN");

                Log.d(TAG, "  Ingredient #" + (i + 1) + " details:");
                Log.d(TAG, "    Name: '" + name + "'");
                Log.d(TAG, "    Explanation: '" + explanation + "'");
                Log.d(TAG, "    Warning Level: '" + warningLevel + "'");

                // Validate warning level
                if (!isValidWarningLevel(warningLevel)) {
                    Log.w(TAG, "    Warning: Invalid warning level '" + warningLevel + "', using 'UNKNOWN'");
                    warningLevel = "UNKNOWN";
                }

                IngredientResult ingredient = new IngredientResult(name, explanation, warningLevel);
                ingredients.add(ingredient);
                Log.d(TAG, "  Ingredient #" + (i + 1) + " added successfully");
            }

            long timestamp = System.currentTimeMillis();
            Log.d(TAG, "Creating ProductResult object...");
            ProductResult result = new ProductResult(productName, ingredients, timestamp);
            
            long totalTime = System.currentTimeMillis() - startTime;
            Log.d(TAG, "=== PARSING COMPLETE ===");
            Log.d(TAG, "Total parsing time: " + totalTime + "ms");
            Log.d(TAG, "Parsed " + ingredients.size() + " ingredients");
            Log.d(TAG, "Product name: " + result.getProductName());
            Log.d(TAG, "Timestamp: " + result.getTimestamp());
            
            return result;

        } catch (JSONException e) {
            Log.e(TAG, "=== PARSING FAILED ===");
            Log.e(TAG, "JSONException details:");
            Log.e(TAG, "  Message: " + e.getMessage());
            Log.e(TAG, "  Cause: " + (e.getCause() != null ? e.getCause().getMessage() : "null"));
            Log.e(TAG, "Raw JSON that caused error:\n" + json);
            throw new RuntimeException("Failed to parse Gemini response: " + e.getMessage(), e);
        } catch (Exception e) {
            Log.e(TAG, "=== PARSING FAILED (UNEXPECTED ERROR) ===");
            Log.e(TAG, "Unexpected exception type: " + e.getClass().getSimpleName());
            Log.e(TAG, "Exception message: " + e.getMessage());
            Log.e(TAG, "Raw JSON that caused error:\n" + json);
            throw new RuntimeException("Unexpected error parsing Gemini response: " + e.getMessage(), e);
        }
    }
    
    private static boolean isValidWarningLevel(String warningLevel) {
        if (warningLevel == null) return false;
        
        String upper = warningLevel.toUpperCase();
        return upper.equals("SUITABLE") || 
               upper.equals("AVOID") || 
               upper.equals("SAFE") || 
               upper.equals("UNSAFE") || 
               upper.equals("CAUTION") || 
               upper.equals("WARNING") || 
               upper.equals("UNKNOWN");
    }

    private static String getJsonKeys(JSONObject obj) {
        StringBuilder keys = new StringBuilder();
        try {
            Iterator<String> iterator = obj.keys();
            boolean first = true;
            while (iterator.hasNext()) {
                String key = iterator.next();
                if (!first) {
                    keys.append(", ");
                }
                keys.append(key);
                first = false;
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting JSON keys", e);
            return "Error getting keys";
        }
        return keys.toString();
    }
}
