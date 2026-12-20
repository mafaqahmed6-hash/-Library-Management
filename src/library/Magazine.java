package library;

public class Magazine extends LibraryItem {

    private final String issue;

    public Magazine(int id, String title, String issue) {
        super(id, title);
        this.issue = issue;
    }

    @Override public String getType() { return "Magazine"; }
    @Override public int getLoanDays() { return 7; }
    @Override public double getFinePerDay() { return 10; }
    @Override public String getDetail() { return "Issue: " + issue; }
}
