package com.anhthu.jewelry.model;

public class CartItem {
    private Integer productId;
    private String productName;
    private Double price;
    private int quantity = 1;
    private String imagePath;

    public CartItem() {
    }

    public CartItem(Integer productId, String productName, Double price, int quantity, String imagePath) {
        this.productId = productId;
        this.productName = productName;
        this.price = price;
        this.quantity = quantity;
        this.imagePath = imagePath;
    }

    // --- GETTER & SETTER ---
    public Integer getProductId() { return productId; }
    public void setProductId(Integer productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
}