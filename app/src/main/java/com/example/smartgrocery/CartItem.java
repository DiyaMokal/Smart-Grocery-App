package com.example.smartgrocery;

public class CartItem {

    private String name;
    private String unit;
    private int price;
    private int quantity;

    public CartItem(String name, String unit, int price, int quantity) {
        this.name = name;
        this.unit = unit;
        this.price = price;
        this.quantity = quantity;
    }

    public String getName() {
        return name;
    }

    public String getUnit() {
        return unit;
    }

    public int getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void increaseQuantity() {
        quantity++;
    }

    public void decreaseQuantity() {
        if (quantity > 0) {
            quantity--;
        }
    }

    public int getSubtotal() {
        return price * quantity;
    }
}
