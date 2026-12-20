package library;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** COMPOSITION: a Loan connects one Member with one LibraryItem. */
public class Loan implements Fineable {

    private final int id;
    private final LibraryItem item;
    private final Member member;
    private final LocalDate issueDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;
    private double fine;

    public Loan(int id, LibraryItem item, Member member, LocalDate issueDate) {
        this.id = id;
        this.item = item;
        this.member = member;
        this.issueDate = issueDate;
        this.dueDate = issueDate.plusDays(item.getLoanDays());
    }

    public int getId() { return id; }
    public LibraryItem getItem() { return item; }
    public Member getMember() { return member; }
    public LocalDate getIssueDate() { return issueDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public boolean isReturned() { return returnDate != null; }
    public double getFine() { return fine; }

    @Override
    public double calculateFine(LocalDate when) {
        long lateDays = ChronoUnit.DAYS.between(dueDate, when);
        if (lateDays <= 0) return 0;
        double base = lateDays * item.getFinePerDay();
        return base * (1 - member.getFineDiscount());
    }

    public void markReturned(LocalDate when) {
        this.returnDate = when;
        this.fine = calculateFine(when);
    }
}
