package library;

public class Book extends LibraryItem {

    private final String author;

    public Book(int id, String title, String author) {
        super(id, title);
        this.author = author;
    }

    @Override public String getType() { return "Book"; }
    @Override public int getLoanDays() { return 14; }
    @Override public double getFinePerDay() { return 20; }
    @Override public String getDetail() { return "Author: " + author; }
}
