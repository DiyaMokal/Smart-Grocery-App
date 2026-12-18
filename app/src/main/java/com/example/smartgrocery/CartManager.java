package com.example.smartgrocery;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class CartManager {

    private static final String PREF_NAME = "SmartGroceryCart";
    private static final String CART_KEY = "cart_items";

    private static final ArrayList<CartItem> cartItems =
            new ArrayList<>();

    private static boolean loaded = false;

    private static void loadCart(Context context) {

        if (loaded) return;

        SharedPreferences preferences =
                context.getSharedPreferences(
                        PREF_NAME,
                        Context.MODE_PRIVATE
                );

        String savedData =
                preferences.getString(CART_KEY, "[]");

        try {
            JSONArray array = new JSONArray(savedData);

            for (int i = 0; i < array.length(); i++) {

                JSONObject object = array.getJSONObject(i);

                cartItems.add(new CartItem(
                        object.getString("name"),
                        object.getString("unit"),
                        object.getInt("price"),
                        object.getInt("quantity")
                ));
            }

        } catch (Exception e) {
            cartItems.clear();
        }

        loaded = true;
    }

    private static void saveCart(Context context) {

        JSONArray array = new JSONArray();

        try {
            for (CartItem item : cartItems) {

                JSONObject object = new JSONObject();

                object.put("name", item.getName());
                object.put("unit", item.getUnit());
                object.put("price", item.getPrice());
                object.put("quantity", item.getQuantity());

                array.put(object);
            }

            SharedPreferences preferences =
                    context.getSharedPreferences(
                            PREF_NAME,
                            Context.MODE_PRIVATE
                    );

            preferences.edit()
                    .putString(CART_KEY, array.toString())
                    .apply();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void addItem(
            Context context,
            String name,
            String unit,
            int price) {

        loadCart(context);

        for (CartItem item : cartItems) {

            if (item.getName().equalsIgnoreCase(name)) {
                item.increaseQuantity();
                saveCart(context);
                return;
            }
        }

        cartItems.add(
                new CartItem(name, unit, price, 1)
        );

        saveCart(context);
    }

    public static void increaseItem(Context context, String name) {

        loadCart(context);

        for (CartItem item : cartItems) {
            if (item.getName().equalsIgnoreCase(name)) {
                item.increaseQuantity();
                break;
            }
        }

        saveCart(context);
    }

    public static void decreaseItem(Context context, String name) {

        loadCart(context);

        for (int i = 0; i < cartItems.size(); i++) {

            CartItem item = cartItems.get(i);

            if (item.getName().equalsIgnoreCase(name)) {

                item.decreaseQuantity();

                if (item.getQuantity() == 0) {
                    cartItems.remove(i);
                }

                break;
            }
        }

        saveCart(context);
    }

    public static ArrayList<CartItem> getItems(Context context) {

        loadCart(context);

        return new ArrayList<>(cartItems);
    }

    public static int getTotalQuantity(Context context) {

        loadCart(context);

        int total = 0;

        for (CartItem item : cartItems) {
            total += item.getQuantity();
        }

        return total;
    }

    public static int getTotalBill(Context context) {

        loadCart(context);

        int total = 0;

        for (CartItem item : cartItems) {
            total += item.getSubtotal();
        }

        return total;
    }

    public static void clearCart(Context context) {

        loadCart(context);
        cartItems.clear();
        saveCart(context);
    }
}
