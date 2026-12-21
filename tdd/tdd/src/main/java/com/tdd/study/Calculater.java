package com.tdd.study;

public class Calculater {
     public static double calculateDiscountedPrice(double price, double discountRate) {
        if (price < 0 || discountRate < 0 || discountRate > 100) {
            throw new IllegalArgumentException("Invalid price or discount rate");
        }
        return price * (1 - discountRate / 100);
    }
}
