package com.pos.invoice;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class InvoiceProcessor {

    // Reglas de negocio por defecto (configurables)
    private static final List<DiscountRule> DEFAULT_RULES = List.of(
        new DiscountRule(500_000, 0.05),   //  5% desde $500.000
        new DiscountRule(1_000_000, 0.10), // 10% desde $1.000.000
        new DiscountRule(2_000_000, 0.15)  // 15% desde $2.000.000
    );

    private final List<InvoiceItem> items = new ArrayList<>();
    private final List<DiscountRule> rules;
    private final BigDecimal vatRate;

    public InvoiceProcessor() {
        this(DEFAULT_RULES, 0.19);
    }

    public InvoiceProcessor(List<DiscountRule> rules, double vatRate) {
        this.rules   = rules;
        this.vatRate = BigDecimal.valueOf(vatRate);
    }

    public void addItem(InvoiceItem item) { items.add(item); }

    public InvoiceSummary calculate() {
        BigDecimal gross = items.stream()
            .map(InvoiceItem::getSubtotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .setScale(2, RoundingMode.HALF_UP);

        BigDecimal discountRate = rules.stream()
            .filter(r -> r.applies(gross))
            .max(Comparator.comparing(DiscountRule::getMinAmount))
            .map(DiscountRule::getDiscountRate)
            .orElse(BigDecimal.ZERO);

        BigDecimal discount    = gross.multiply(discountRate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal taxBase     = gross.subtract(discount).setScale(2, RoundingMode.HALF_UP);
        BigDecimal vat         = taxBase.multiply(vatRate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal netTotal    = taxBase.add(vat).setScale(2, RoundingMode.HALF_UP);

        if (netTotal.compareTo(BigDecimal.ZERO) < 0)
            throw new ArithmeticException("El total neto no puede ser negativo.");

        return new InvoiceSummary(gross, discountRate, discount, taxBase, vat, netTotal);
    }

    public List<InvoiceItem> getItems() { return List.copyOf(items); }

    // ── Resumen inmutable ──────────────────────────────────────────────────────
    public record InvoiceSummary(
        BigDecimal grossTotal,
        BigDecimal discountRate,
        BigDecimal discountAmount,
        BigDecimal taxBase,
        BigDecimal vat,
        BigDecimal netTotal
    ) {}
}
