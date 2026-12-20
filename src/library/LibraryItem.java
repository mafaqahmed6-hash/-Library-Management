package library;

/**
 * ABSTRACTION + POLYMORPHISM: every item in the library is a LibraryItem.
 * Book, Magazine and DVD each define their own loan period and daily fine.
 */
public abstract class LibraryItem {

    private final int id;
    private String title;
    private boolean available = true;

    public LibraryItem(int id, String title) {
        this.id = id;
        this.title = title;
    }

    public abstract String getType();
    public abstract int getLoanDays();
    public abstract double getFinePerDay();
    /** Type-specific detail: author, issue number, duration... */
    public abstract String getDetail();

    public int getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    @Override
    public String toString() {
        return title + " [" + getType() + " #" + id + "]";
    }
}
