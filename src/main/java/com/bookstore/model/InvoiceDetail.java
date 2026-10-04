package com.bookstore.model;

public class InvoiceDetail {
    private String invoiceId, bookId, bookTitle;
    private int quantity;
    private double unitPrice;

    public InvoiceDetail() {}
    public InvoiceDetail(String bookId, String bookTitle, int quantity, double unitPrice) {
        this.bookId = bookId; this.bookTitle = bookTitle; this.quantity = quantity; this.unitPrice = unitPrice;
    }

    public double getAmount() { return quantity * unitPrice; }

    public String getInvoiceId() { return invoiceId; }
    public void setInvoiceId(String invoiceId) { this.invoiceId = invoiceId; }
    public String getBookId() { return bookId; }
    public void setBookId(String bookId) { this.bookId = bookId; }
    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }
}
