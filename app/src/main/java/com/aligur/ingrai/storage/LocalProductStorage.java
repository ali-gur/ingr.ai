package com.aligur.ingrai.storage;

import android.content.Context;
import com.aligur.ingrai.models.ProductResult;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class LocalProductStorage {
    private static final String FILE_NAME = "saved_products.json";

    public static void saveProduct(Context context, ProductResult product) {
        List<ProductResult> products = loadProducts(context);
        products.add(product);
        saveAllProducts(context, products);
    }

    public static void saveProducts(Context context, List<ProductResult> products) {
        saveAllProducts(context, products);
    }

    public static List<ProductResult> loadProducts(Context context) {
        List<ProductResult> products = new ArrayList<>();
        try {
            File file = new File(context.getFilesDir(), FILE_NAME);
            if (!file.exists()) {
                // Insert dummy data if file does not exist
                products = getDummyProducts();
                saveAllProducts(context, products);
                return products;
            }
            FileInputStream fis = new FileInputStream(file);
            byte[] data = new byte[(int) file.length()];
            fis.read(data);
            fis.close();
            String json = new String(data);
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                String name = obj.optString("productName", "Unknown Product");
                long timestamp = obj.optLong("timestamp", System.currentTimeMillis());
                List<ProductResult.IngredientResult> ingredients = new ArrayList<>();
                JSONArray ingArr = obj.optJSONArray("ingredients");
                if (ingArr != null) {
                    for (int j = 0; j < ingArr.length(); j++) {
                        JSONObject ing = ingArr.getJSONObject(j);
                        String ingName = ing.optString("name", "");
                        String explanation = ing.optString("explanation", "");
                        String warningLevel = ing.optString("warningLevel", "✅");
                        ingredients.add(new ProductResult.IngredientResult(ingName, explanation, warningLevel));
                    }
                }
                products.add(new ProductResult(name, ingredients, timestamp));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        // If still empty, add dummy data
        if (products.isEmpty()) {
            products = getDummyProducts();
            saveAllProducts(context, products);
        }
        return products;
    }

    private static void saveAllProducts(Context context, List<ProductResult> products) {
        try {
            JSONArray arr = new JSONArray();
            for (ProductResult product : products) {
                JSONObject obj = new JSONObject();
                obj.put("productName", product.getProductName());
                obj.put("timestamp", product.getTimestamp());
                JSONArray ingArr = new JSONArray();
                for (ProductResult.IngredientResult ing : product.getIngredients()) {
                    JSONObject ingObj = new JSONObject();
                    ingObj.put("name", ing.getName());
                    ingObj.put("explanation", ing.getExplanation());
                    ingObj.put("warningLevel", ing.getWarningLevel());
                    ingArr.put(ingObj);
                }
                obj.put("ingredients", ingArr);
                arr.put(obj);
            }
            File file = new File(context.getFilesDir(), FILE_NAME);
            FileOutputStream fos = new FileOutputStream(file);
            fos.write(arr.toString().getBytes());
            fos.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static List<ProductResult> getDummyProducts() {
        List<ProductResult.IngredientResult> ing1 = Arrays.asList(
            new ProductResult.IngredientResult("Water", "Just water.", "✅"),
            new ProductResult.IngredientResult("Sugar", "Sweetener.", "⚠️"),
            new ProductResult.IngredientResult("Milk", "Contains lactose.", "❌")
        );
        List<ProductResult.IngredientResult> ing2 = Arrays.asList(
            new ProductResult.IngredientResult("Rice", "Gluten-free grain.", "✅"),
            new ProductResult.IngredientResult("Salt", "Common seasoning.", "✅")
        );
        List<ProductResult> dummy = new ArrayList<>();
        dummy.add(new ProductResult("Bottled Drink", ing1, System.currentTimeMillis() - 86400000));
        dummy.add(new ProductResult("Rice Crackers", ing2, System.currentTimeMillis() - 43200000));
        return dummy;
    }
} 