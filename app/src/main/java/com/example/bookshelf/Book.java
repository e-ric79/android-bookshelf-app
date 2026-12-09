package com.example.bookshelf;

public class Book {
    public long id;
    public String title;
    public String author;
    public int yearPublished;
    public boolean available;

    public Book(long id, String title, String author, int yearPublished, boolean available) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.yearPublished = yearPublished;
        this.available = available;
    }

    // ListView uses this to display each row
    @Override
    public String toString() {
        return title + "\n" + author + " (" + yearPublished + ") - "
                + (available ? "Available" : "Not available");
    }
}