package com.pos.invoice;

import java.math.BigDecimal;

public class DiscountRule {
    private final BigDecimal minAmount;
    private final BigDecimal discountRate; // e.g. 0.10 = 10%

    public DiscountRule(double minAmount, double discountRate) {
        this.minAmount    = BigDecimal.valueOf(minAmount);
        this.discountRate = BigDecimal.valueOf(discountRate);
    }

    public boolean applies(BigDecimal total) {
        return total.compareTo(minAmount) >= 0;
    }

    public BigDecimal getDiscountRate() { return discountRate; }
    public BigDecimal getMinAmount()    { return minAmount; }
}
