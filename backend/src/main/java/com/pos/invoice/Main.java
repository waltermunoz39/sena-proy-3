package com.pos.invoice;

public class Main {
    public static void main(String[] args) {
        InvoiceProcessor processor = new InvoiceProcessor();
        processor.addItem(new InvoiceItem("Laptop",   2_500_000, 1));
        processor.addItem(new InvoiceItem("Mouse",       80_000, 2));
        processor.addItem(new InvoiceItem("Teclado",    150_000, 1));

        InvoiceProcessor.InvoiceSummary s = processor.calculate();

        System.out.printf("Valor Original  : $%,.2f%n", s.grossTotal());
        System.out.printf("Descuento (%.0f%%): $%,.2f%n",
            s.discountRate().multiply(java.math.BigDecimal.valueOf(100)), s.discountAmount());
        System.out.printf("Base Gravable   : $%,.2f%n", s.taxBase());
        System.out.printf("IVA (19%%)       : $%,.2f%n", s.vat());
        System.out.printf("Total Neto      : $%,.2f%n", s.netTotal());
    }
}
