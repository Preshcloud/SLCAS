package com.miva.slcas.model;

public class Book extends LibraryItem {

    private String isbn;
    private String genre;

    public Book(String id, String title, String author, int year, String isbn, String genre) {
        super(id, title, author, year);
        this.isbn = isbn;
        this.genre = genre;
    }

    @Override
    public double getDailyLateFeeRate() {
        return 50.0; // books are the core lending stock, highest fee
    }

    @Override
    public String getCategory() {
        return "Book";
    }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }
}
