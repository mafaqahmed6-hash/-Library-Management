package library;

public class DVD extends LibraryItem {

    private final int minutes;

    public DVD(int id, String title, int minutes) {
        super(id, title);
        this.minutes = minutes;
    }

    @Override public String getType() { return "DVD"; }
    @Override public int getLoanDays() { return 3; }
    @Override public double getFinePerDay() { return 50; }
    @Override public String getDetail() { return "Duration: " + minutes + " min"; }
}
