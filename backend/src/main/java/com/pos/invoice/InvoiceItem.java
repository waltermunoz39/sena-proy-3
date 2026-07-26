package com.pos.invoice;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class InvoiceItem {
    private String name;
    private BigDecimal unitPrice;
    private int quantity;

    public InvoiceItem(String name, double unitPrice, int quantity) {
        if (unitPrice < 0) throw new IllegalArgumentException("El precio no puede ser negativo.");
        if (quantity <= 0) throw new IllegalArgumentException("La cantidad debe ser mayor a cero.");
        this.name = name;
        this.unitPrice = BigDecimal.valueOf(unitPrice).setScale(2, RoundingMode.HALF_UP);
        this.quantity = quantity;
    }

    public BigDecimal getSubtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
    }

    public String getName()          { return name; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public int getQuantity()         { return quantity; }
}
