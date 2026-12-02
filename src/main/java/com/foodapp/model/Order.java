package com.foodapp.model;

import java.util.ArrayList;
import java.util.List;

public class Order {
    public int id, userId;
    public String customerName, address, status, createdAt, paymentMethod, paymentStatus;
    public double subtotal, deliveryFee, total;
    public List<Line> items = new ArrayList<>();

    public static class Line {
        public String name;
        public int quantity;
        public double price;
    }
}