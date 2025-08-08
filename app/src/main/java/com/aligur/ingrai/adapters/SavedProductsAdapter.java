package com.aligur.ingrai.adapters;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.recyclerview.widget.RecyclerView;
import com.aligur.ingrai.R;
import com.aligur.ingrai.models.ProductResult;
import com.aligur.ingrai.storage.LocalProductStorage;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import java.util.List;

public class SavedProductsAdapter extends RecyclerView.Adapter<SavedProductsAdapter.ViewHolder> {
    private List<ProductResult> products;
    private OnProductClickListener listener;
    private Context context;

    public interface OnProductClickListener {
        void onProductClick(ProductResult product, int position);
    }

    public SavedProductsAdapter(List<ProductResult> products, OnProductClickListener listener) {
        this.products = products;
        this.listener = listener;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_saved_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        ProductResult product = products.get(position);
        holder.bind(product, position);
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        private TextView tvProductName;
        private TextView tvIngredientCount;
        private TextView tvWarningSummary;
        private TextView tvScanDate;

        public ViewHolder(View itemView) {
            super(itemView);
            tvProductName = itemView.findViewById(R.id.tv_product_name);
            tvIngredientCount = itemView.findViewById(R.id.tv_ingredient_count);
            tvWarningSummary = itemView.findViewById(R.id.tv_warning_summary);
            tvScanDate = itemView.findViewById(R.id.tv_scan_date);
        }

        public void bind(ProductResult product, int position) {
            tvProductName.setText(product.getProductName());
            tvIngredientCount.setText(product.getIngredients().size() + " ingredients analyzed");
            
            // Calculate warning summary
            int safeCount = 0, cautionCount = 0, avoidCount = 0;
            for (ProductResult.IngredientResult ingredient : product.getIngredients()) {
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
            if (avoidCount > 0) {
                summary.append("❌ ").append(avoidCount).append(" to avoid");
            }
            if (cautionCount > 0) {
                if (summary.length() > 0) summary.append(" • ");
                summary.append("⚠️ ").append(cautionCount).append(" caution");
            }
            if (safeCount > 0) {
                if (summary.length() > 0) summary.append(" • ");
                summary.append("✅ ").append(safeCount).append(" safe");
            }
            
            tvWarningSummary.setText(summary.toString());
            tvScanDate.setText("Scanned recently"); // You can add actual date if available
            
            // Click to open product detail
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onProductClick(product, position);
                }
            });

            // Long press for context menu
            itemView.setOnLongClickListener(v -> {
                showContextMenu(product, position);
                return true;
            });
        }

        private void showContextMenu(ProductResult product, int position) {
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_context_menu, null);
            builder.setView(dialogView);

            AlertDialog dialog = builder.create();
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            dialog.setCanceledOnTouchOutside(true);

            // Rename option
            MaterialCardView optionRename = dialogView.findViewById(R.id.option_rename);
            optionRename.setOnClickListener(v -> {
                dialog.dismiss();
                showRenameDialog(product, position);
            });

            // Delete option
            MaterialCardView optionDelete = dialogView.findViewById(R.id.option_delete);
            optionDelete.setOnClickListener(v -> {
                dialog.dismiss();
                showDeleteConfirmation(product, position);
            });

            dialog.show();
        }

        private void showRenameDialog(ProductResult product, int position) {
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_rename_product, null);
            builder.setView(dialogView);

            AlertDialog dialog = builder.create();
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

            EditText etProductName = dialogView.findViewById(R.id.et_product_name);
            etProductName.setText(product.getProductName());
            etProductName.setSelection(etProductName.getText().length());

            // Confirm rename
            MaterialButton btnConfirmRename = dialogView.findViewById(R.id.btn_confirm_rename);
            btnConfirmRename.setOnClickListener(v -> {
                String newName = etProductName.getText().toString().trim();
                if (newName.isEmpty()) {
                    Toast.makeText(context, "Product name cannot be empty", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                product.setProductName(newName);
                LocalProductStorage.saveProducts(context, products);
                notifyItemChanged(position);
                Toast.makeText(context, "Product renamed successfully", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            });

            // Cancel rename
            MaterialButton btnCancelRename = dialogView.findViewById(R.id.btn_cancel_rename);
            btnCancelRename.setOnClickListener(v -> dialog.dismiss());

            dialog.show();
        }

        private void showDeleteConfirmation(ProductResult product, int position) {
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_delete_confirmation, null);
            builder.setView(dialogView);

            AlertDialog dialog = builder.create();
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

            // Cancel button
            MaterialButton btnCancelDelete = dialogView.findViewById(R.id.btn_cancel_delete);
            btnCancelDelete.setOnClickListener(v -> dialog.dismiss());

            // Confirm delete button
            MaterialButton btnConfirmDelete = dialogView.findViewById(R.id.btn_confirm_delete);
            btnConfirmDelete.setOnClickListener(v -> {
                products.remove(position);
                LocalProductStorage.saveProducts(context, products);
                notifyItemRemoved(position);
                Toast.makeText(context, "Product deleted successfully", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
                
                // Check if list is empty and update UI
                if (products.isEmpty()) {
                    // This will be handled by the activity's onResume
                }
            });

            dialog.show();
        }
    }
} 