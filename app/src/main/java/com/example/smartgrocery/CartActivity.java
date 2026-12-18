package com.example.smartgrocery;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class CartActivity extends AppCompatActivity {

    private LinearLayout layoutCartItems;
    private TextView textTotal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        layoutCartItems = findViewById(R.id.layoutCartItems);
        textTotal = findViewById(R.id.textTotal);

        Button buttonClearCart =
                findViewById(R.id.buttonClearCart);

        Button buttonContinueShopping =
                findViewById(R.id.buttonContinueShopping);

        buttonClearCart.setOnClickListener(v -> {
            CartManager.clearCart(this);
            displayCart();
        });

        buttonContinueShopping.setOnClickListener(v -> finish());

        displayCart();
    }

    @Override
    protected void onResume() {
        super.onResume();

        displayCart();
    }

    private void displayCart() {

        layoutCartItems.removeAllViews();

        ArrayList<CartItem> items =
                CartManager.getItems(this);

        if (items.isEmpty()) {

            TextView emptyMessage = new TextView(this);

            emptyMessage.setText(
                    "Your cart is empty!\n\nAdd some grocery products to get started."
            );

            emptyMessage.setTextSize(17);
            emptyMessage.setTextColor(Color.GRAY);
            emptyMessage.setGravity(Gravity.CENTER);
            emptyMessage.setPadding(20, 50, 20, 50);

            layoutCartItems.addView(emptyMessage);

        } else {

            for (CartItem item : items) {
                addCartItemView(item);
            }
        }

        int total = CartManager.getTotalBill(this);

        textTotal.setText("Total Bill: ₹" + total);
    }

    private void addCartItemView(CartItem item) {

        LinearLayout card = new LinearLayout(this);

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

        // Product name
        TextView name = new TextView(this);

        name.setText(item.getName());
        name.setTextSize(18);
        name.setTextColor(Color.BLACK);
        name.setTypeface(null, android.graphics.Typeface.BOLD);

        card.addView(name);

        // Price and unit
        TextView details = new TextView(this);

        details.setText(
                item.getUnit()
                        + " | ₹"
                        + item.getPrice()
                        + " each"
        );

        details.setTextSize(14);
        details.setTextColor(Color.DKGRAY);

        card.addView(details);

        // Subtotal
        TextView subtotal = new TextView(this);

        subtotal.setText(
                "Subtotal: ₹" + item.getSubtotal()
        );

        subtotal.setTextSize(16);
        subtotal.setTextColor(Color.rgb(35, 134, 54));
        subtotal.setTypeface(null, android.graphics.Typeface.BOLD);

        card.addView(subtotal);

        // Quantity controls
        LinearLayout quantityLayout = new LinearLayout(this);

        quantityLayout.setOrientation(LinearLayout.HORIZONTAL);
        quantityLayout.setGravity(Gravity.CENTER_VERTICAL);
        quantityLayout.setPadding(0, 8, 0, 0);

        Button buttonMinus = new Button(this);
        buttonMinus.setText("-");

        TextView quantity = new TextView(this);

        quantity.setText(
                "  " + item.getQuantity() + "  "
        );

        quantity.setTextSize(17);
        quantity.setTextColor(Color.BLACK);
        quantity.setGravity(Gravity.CENTER);

        Button buttonPlus = new Button(this);
        buttonPlus.setText("+");

        quantityLayout.addView(buttonMinus);
        quantityLayout.addView(quantity);
        quantityLayout.addView(buttonPlus);

        card.addView(quantityLayout);

        // Increase quantity
        buttonPlus.setOnClickListener(v -> {

            CartManager.increaseItem(
                    this,
                    item.getName()
            );

            displayCart();
        });

        // Decrease quantity
        buttonMinus.setOnClickListener(v -> {

            CartManager.decreaseItem(
                    this,
                    item.getName()
            );

            displayCart();
        });

        layoutCartItems.addView(card);
    }
}
