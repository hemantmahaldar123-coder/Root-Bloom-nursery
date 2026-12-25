package com.plantnursery.model;

import java.math.BigDecimal;

public class CartItem {
    private Plant plant;
    private int quantity;

    public CartItem(Plant plant, int quantity) {
        this.plant = plant;
        this.quantity = quantity;
    }

    public Plant getPlant() { return plant; }
    public void setPlant(Plant plant) { this.plant = plant; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public BigDecimal getSubtotal() {
        return plant.getPrice().multiply(BigDecimal.valueOf(quantity));
    }
}
