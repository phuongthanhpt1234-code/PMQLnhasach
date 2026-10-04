package com.bookstore.model;

public class Book {
    private String bookId, title, author, categoryId, categoryName, publisher;
    private double price;
    private int quantity;

    public Book() {}
    public Book(String bookId, String title, String author, String categoryId, double price, int quantity, String publisher) {
        this.bookId = bookId; this.title = title; this.author = author; this.categoryId = categoryId;
        this.price = price; this.quantity = quantity; this.publisher = publisher;
    }

    public String getBookId() { return bookId; }
    public void setBookId(String bookId) { this.bookId = bookId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public String getCategoryId() { return categoryId; }
    public void setCategoryId(String categoryId) { this.categoryId = categoryId; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public String getPublisher() { return publisher; }
    public void setPublisher(String publisher) { this.publisher = publisher; }
}
