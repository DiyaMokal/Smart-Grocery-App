
package com.example.smartgrocery;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URLEncoder;

public class UserDashboardActivity extends AppCompatActivity {

    private FirebaseAuth firebaseAuth;

    private EditText editSearch;
    private TextView textCartCount;
    private TextView textApiResult;

    private Button buttonAddMilk;
    private Button buttonAddApple;
    private Button buttonAddBread;

    private Button buttonAddBanana;
    private Button buttonAddEggs;
    private Button buttonAddRice;
    private Button buttonAddTomatoes;
    private Button buttonAddPotatoes;

    private Button buttonSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_user_dashboard);

        // Firebase Authentication
        firebaseAuth = FirebaseAuth.getInstance();

        // Connect XML components
        editSearch = findViewById(R.id.editSearch);
        textCartCount = findViewById(R.id.textCartCount);
        textApiResult = findViewById(R.id.textApiResult);

        // Existing products
        buttonAddMilk = findViewById(R.id.buttonAddMilk);
        buttonAddApple = findViewById(R.id.buttonAddApple);
        buttonAddBread = findViewById(R.id.buttonAddBread);

        // Additional products
        buttonAddBanana = findViewById(R.id.buttonAddBanana);
        buttonAddEggs = findViewById(R.id.buttonAddEggs);
        buttonAddRice = findViewById(R.id.buttonAddRice);
        buttonAddTomatoes = findViewById(R.id.buttonAddTomatoes);
        buttonAddPotatoes = findViewById(R.id.buttonAddPotatoes);

        buttonSearch = findViewById(R.id.buttonSearch);

        TextView navCart = findViewById(R.id.navCart);
        TextView navProfile = findViewById(R.id.navProfile);

        // Capture Image
        Button buttonCaptureImage =
                findViewById(R.id.buttonCaptureImage);

        buttonCaptureImage.setOnClickListener(v -> {
            Intent intent = new Intent(
                    UserDashboardActivity.this,
                    CaptureImageActivity.class
            );
            startActivity(intent);
        });

        // Explore App Sections
        Button buttonMultiScreen =
                findViewById(R.id.buttonMultiScreen);

        buttonMultiScreen.setOnClickListener(v -> {
            Intent intent = new Intent(
                    UserDashboardActivity.this,
                    MultiScreenActivity.class
            );
            startActivity(intent);
        });

        // Music Player
        Button buttonOpenMusicPlayer =
                findViewById(R.id.buttonOpenMusicPlayer);

        buttonOpenMusicPlayer.setOnClickListener(v -> {
            Intent intent = new Intent(
                    UserDashboardActivity.this,
                    MusicPlayerActivity.class
            );
            startActivity(intent);
        });

        // Google Maps
        Button buttonFindStores =
                findViewById(R.id.buttonFindStores);

        buttonFindStores.setOnClickListener(v -> {
            Intent intent = new Intent(
                    UserDashboardActivity.this,
                    MapsActivity.class
            );
            startActivity(intent);
        });

        // Add existing products to cart
        buttonAddMilk.setOnClickListener(v ->
                addToCart("Fresh Milk", "1 litre", 60));

        buttonAddApple.setOnClickListener(v ->
                addToCart("Fresh Apples", "1 kg", 120));

        buttonAddBread.setOnClickListener(v ->
                addToCart("Brown Bread", "1 packet", 40));

        // Add additional products to cart
        buttonAddBanana.setOnClickListener(v ->
                addToCart("Bananas", "1 dozen", 50));

        buttonAddEggs.setOnClickListener(v ->
                addToCart("Eggs", "6 pieces", 45));

        buttonAddRice.setOnClickListener(v ->
                addToCart("Rice", "1 kg", 70));

        buttonAddTomatoes.setOnClickListener(v ->
                addToCart("Tomatoes", "1 kg", 50));

        buttonAddPotatoes.setOnClickListener(v ->
                addToCart("Potatoes", "1 kg", 35));

        // Search using Open Food Facts
        buttonSearch.setOnClickListener(v -> searchProduct());

        // Cart navigation
        navCart.setOnClickListener(v -> openCart());

        // Make the top cart counter clickable too
        textCartCount.setOnClickListener(v -> openCart());

        // Logout
        navProfile.setOnClickListener(v -> {

            firebaseAuth.signOut();

            Intent intent = new Intent(
                    UserDashboardActivity.this,
                    MainActivity.class
            );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
        });

        // Display saved cart quantity
        updateCartCount();
    }

    // Open Cart Activity
    private void openCart() {

        Intent intent = new Intent(
                UserDashboardActivity.this,
                CartActivity.class
        );

        startActivity(intent);
    }

    // Add product to shared cart
    private void addToCart(
            String productName,
            String unit,
            int price) {

        CartManager.addItem(
                this,
                productName,
                unit,
                price
        );

        updateCartCount();

        Toast.makeText(
                this,
                productName + " added to cart",
                Toast.LENGTH_SHORT
        ).show();
    }

    // Update cart counter
    private void updateCartCount() {

        int totalItems =
                CartManager.getTotalQuantity(this);

        textCartCount.setText("🛒 " + totalItems);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (textCartCount != null) {
            updateCartCount();
        }
    }

    // =========================================
    // OPEN FOOD FACTS REST API
    // =========================================

    private void searchProduct() {

        String productName = editSearch
                .getText()
                .toString()
                .trim();

        if (productName.isEmpty()) {
            editSearch.setError("Enter a product name");
            editSearch.requestFocus();
            return;
        }

        try {

            String encodedProduct =
                    URLEncoder.encode(productName, "UTF-8");

            String url =
                    "https://world.openfoodfacts.org/api/v2/search"
                            + "?categories_tags_en="
                            + encodedProduct
                            + "&page_size=5"
                            + "&fields=product_name,brands,categories,nutriscore_grade";

            RequestQueue requestQueue =
                    Volley.newRequestQueue(this);

            JsonObjectRequest request =
                    new JsonObjectRequest(
                            Request.Method.GET,
                            url,
                            null,

                            response -> {

                                try {

                                    JSONArray products =
                                            response.getJSONArray("products");

                                    if (products.length() == 0) {
                                        textApiResult.setText(
                                                "No products found."
                                        );
                                        return;
                                    }

                                    JSONObject product =
                                            products.getJSONObject(0);

                                    String name =
                                            product.optString(
                                                    "product_name",
                                                    "Unknown"
                                            );

                                    String brand =
                                            product.optString(
                                                    "brands",
                                                    "Unknown"
                                            );

                                    String category =
                                            product.optString(
                                                    "categories",
                                                    "Unknown"
                                            );

                                    String nutriScore =
                                            product.optString(
                                                    "nutriscore_grade",
                                                    "Not available"
                                            );

                                    String result =
                                            "PRODUCT DETAILS\n\n"
                                                    + "Product: " + name
                                                    + "\n\n"
                                                    + "Brand: " + brand
                                                    + "\n\n"
                                                    + "Category: " + category
                                                    + "\n\n"
                                                    + "Nutri-Score: "
                                                    + nutriScore;

                                    textApiResult.setText(result);

                                } catch (Exception e) {

                                    textApiResult.setText(
                                            "Error reading product data: "
                                                    + e.getMessage()
                                    );
                                }
                            },

                            error -> {
                                textApiResult.setText(
                                        "Unable to connect to Open Food Facts."
                                );

                                Toast.makeText(
                                        UserDashboardActivity.this,
                                        "API request failed. Please try again.",
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                    );

            requestQueue.add(request);

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Error: " + e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();
        }
    }
}
