package com.aligur.ingrai.activities;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.aligur.ingrai.R;
import com.aligur.ingrai.adapters.SavedProductsAdapter;
import com.aligur.ingrai.models.ProductResult;
import com.aligur.ingrai.storage.LocalProductStorage;
import java.util.List;

public class SavedProductsActivity extends Activity {
    private RecyclerView recyclerView;
    private View emptyState;
    private SavedProductsAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_saved_products);

        // Setup back button
        ImageButton btnBack = findViewById(R.id.btn_back);
        btnBack.setOnClickListener(v -> finish());

        recyclerView = findViewById(R.id.recycler_saved_products);
        emptyState = findViewById(R.id.empty_state);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        List<ProductResult> products = LocalProductStorage.loadProducts(this);
        
        if (products.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            emptyState.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            emptyState.setVisibility(View.GONE);
            
            adapter = new SavedProductsAdapter(products, (product, position) -> {
                Intent intent = new Intent(this, ProductDetailActivity.class);
                intent.putExtra("productIndex", position);
                startActivity(intent);
            });
            
            recyclerView.setAdapter(adapter);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh the list when returning from product detail
        List<ProductResult> products = LocalProductStorage.loadProducts(this);
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
        
        if (products.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            emptyState.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            emptyState.setVisibility(View.GONE);
        }
    }
} 