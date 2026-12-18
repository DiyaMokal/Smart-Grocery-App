
package com.example.smartgrocery;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

public class ProductsFragment extends Fragment {

    private static final String PRODUCTS_URL =
            "http://10.0.2.2:8000/products";

    private LinearLayout layoutProducts;
    private ProgressBar progressBar;
    private TextView messageView;
    private RequestQueue requestQueue;

    public ProductsFragment() {
        super(R.layout.fragment_products);
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        layoutProducts = view.findViewById(R.id.layoutProducts);
        progressBar = view.findViewById(R.id.productsProgress);
        messageView = view.findViewById(R.id.textProductsMessage);

        requestQueue = Volley.newRequestQueue(requireContext());
        loadProducts();
    }

    private void loadProducts() {
        progressBar.setVisibility(View.VISIBLE);
        messageView.setVisibility(View.GONE);
        layoutProducts.removeAllViews();

        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                PRODUCTS_URL,
                null,
                response -> {
                    if (!isAdded()) return;

                    progressBar.setVisibility(View.GONE);

                    if (response.length() == 0) {
                        showMessage("No products are available.");
                        return;
                    }

                    for (int i = 0; i < response.length(); i++) {
                        JSONObject product = response.optJSONObject(i);
                        if (product == null) continue;

                        String name = product.optString(
                                "name",
                                product.optString("product_name",
                                        product.optString("title",
                                                "Grocery item"))
                        );

                        String price = product.optString(
                                "price",
                                product.optString("selling_price", "")
                        );

                        addProductCard(name, price);
                    }

                    if (layoutProducts.getChildCount() == 0) {
                        showMessage("The API returned no readable products.");
                    }
                },
                error -> {
                    if (!isAdded()) return;

                    progressBar.setVisibility(View.GONE);
                    showMessage(
                            "Could not load products. Check that your REST "
                                    + "API is running and the emulator can reach it."
                    );
                }
        );

        requestQueue.add(request);
    }

    private void addProductCard(String name, String price) {
        LinearLayout card = new LinearLayout(requireContext());
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(16, 14, 16, 14);
        card.setBackgroundColor(Color.WHITE);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
        cardParams.setMargins(0, 0, 0, 12);
        card.setLayoutParams(cardParams);

        TextView productName = new TextView(requireContext());
        productName.setText("🛍  " + name);
        productName.setTextColor(Color.rgb(32, 40, 32));
        productName.setTextSize(17);
        productName.setTypeface(null, Typeface.BOLD);

        TextView productPrice = new TextView(requireContext());
        productPrice.setText(
                price.isEmpty() ? "Price not provided by API"
                        : "Price: " + (price.startsWith("₹")
                                       ? price : "₹" + price)
        );
        productPrice.setTextColor(Color.rgb(35, 134, 54));
        productPrice.setTextSize(15);
        productPrice.setPadding(0, 8, 0, 0);

        card.addView(productName);
        card.addView(productPrice);
        layoutProducts.addView(card);
    }

    private void showMessage(String message) {
        messageView.setText(message);
        messageView.setVisibility(View.VISIBLE);
    }

    @Override
    public void onDestroyView() {
        if (requestQueue != null) {
            requestQueue.cancelAll(request -> true);
        }
        super.onDestroyView();
    }
}
