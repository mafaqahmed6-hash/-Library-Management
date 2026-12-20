package library;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/** Business logic. All data is stored in ArrayLists (no database). */
public class LibraryService {

    private final ArrayList<LibraryItem> items = new ArrayList<>();
    private final ArrayList<Member> members = new ArrayList<>();
    private final ArrayList<Loan> loans = new ArrayList<>();
    private int itemSeq = 1;
    private int memberSeq = 1;
    private int loanSeq = 1;

    public LibraryService() {
        items.add(new Book(itemSeq++, "Head First Java", "Kathy Sierra"));
        items.add(new Book(itemSeq++, "Clean Code", "Robert C. Martin"));
        items.add(new Magazine(itemSeq++, "National Geographic", "March 2026"));
        items.add(new DVD(itemSeq++, "Introduction to OOP", 95));
        members.add(new StudentMember(memberSeq++, "Ali Hassan", "0300-1234567"));
        members.add(new TeacherMember(memberSeq++, "Dr. Nadia Iqbal", "0311-7654321"));
    }

    // --------------------------------------------------------------- items
    public LibraryItem addItem(String type, String title, String extra) throws LibraryException {
        if (title == null || title.trim().isEmpty()) throw new LibraryException("Title is required.");
        if (extra == null || extra.trim().isEmpty()) throw new LibraryException("The extra detail is required.");
        LibraryItem item;
        switch (type) {
            case "Book":
                item = new Book(itemSeq, title.trim(), extra.trim());
                break;
            case "Magazine":
                item = new Magazine(itemSeq, title.trim(), extra.trim());
                break;
            case "DVD":
                try {
                    int mins = Integer.parseInt(extra.trim());
                    if (mins <= 0) throw new LibraryException("Duration must be positive.");
                    item = new DVD(itemSeq, title.trim(), mins);
                } catch (NumberFormatException e) {
                    throw new LibraryException("DVD duration must be a number of minutes.");
                }
                break;
            default:
                throw new LibraryException("Unknown item type.");
        }
        itemSeq++;
        items.add(item);
        return item;
    }

    public void removeItem(int id) throws LibraryException {
        LibraryItem item = findItem(id);
        if (!item.isAvailable()) throw new LibraryException("This item is currently issued.");
        items.remove(item);
    }

    public LibraryItem findItem(int id) throws LibraryException {
        for (LibraryItem i : items) {
            if (i.getId() == id) return i;
        }
        throw new LibraryException("Item #" + id + " not found.");
    }

    public List<LibraryItem> searchItems(String query) {
        String q = query == null ? "" : query.trim().toLowerCase();
        ArrayList<LibraryItem> result = new ArrayList<>();
        for (LibraryItem i : items) {
            if (q.isEmpty() || i.getTitle().toLowerCase().contains(q)
                    || i.getDetail().toLowerCase().contains(q)
                    || i.getType().toLowerCase().contains(q)) {
                result.add(i);
            }
        }
        return result;
    }

    public List<LibraryItem> getAvailableItems() {
        ArrayList<LibraryItem> list = new ArrayList<>();
        for (LibraryItem i : items) {
            if (i.isAvailable()) list.add(i);
        }
        return list;
    }

    // ------------------------------------------------------------- members
    public Member addMember(String type, String name, String phone) throws LibraryException {
        if (name == null || name.trim().isEmpty()) throw new LibraryException("Name is required.");
        if (phone == null || phone.trim().isEmpty()) throw new LibraryException("Phone is required.");
        Member m = type.equals("Teacher")
                ? new TeacherMember(memberSeq, name.trim(), phone.trim())
                : new StudentMember(memberSeq, name.trim(), phone.trim());
        memberSeq++;
        members.add(m);
        return m;
    }

    public void removeMember(int id) throws LibraryException {
        Member m = null;
        for (Member x : members) {
            if (x.getId() == id) m = x;
        }
        if (m == null) throw new LibraryException("Member not found.");
        if (activeLoansOf(m) > 0) throw new LibraryException("Member still has issued items.");
        members.remove(m);
    }

    public int activeLoansOf(Member m) {
        int count = 0;
        for (Loan l : loans) {
            if (l.getMember() == m && !l.isReturned()) count++;
        }
        return count;
    }

    // --------------------------------------------------------------- loans
    public Loan issue(Member member, LibraryItem item, String date) throws LibraryException {
        if (member == null || item == null) throw new LibraryException("Select a member and an item.");
        if (!item.isAvailable()) throw new LibraryException("Item is not available.");
        if (activeLoansOf(member) >= member.getMaxItems()) {
            throw new LibraryException(member.getName() + " reached the limit of "
                    + member.getMaxItems() + " items.");
        }
        LocalDate d = parseDate(date);
        Loan loan = new Loan(loanSeq++, item, member, d);
        item.setAvailable(false);
        loans.add(loan);
        return loan;
    }

    /** Returns the fine (0 if on time). */
    public double returnItem(int loanId, String date) throws LibraryException {
        Loan loan = null;
        for (Loan l : loans) {
            if (l.getId() == loanId) loan = l;
        }
        if (loan == null) throw new LibraryException("Loan not found.");
        if (loan.isReturned()) throw new LibraryException("This item was already returned.");
        LocalDate d = parseDate(date);
        if (d.isBefore(loan.getIssueDate())) throw new LibraryException("Return date is before the issue date.");
        loan.markReturned(d);
        loan.getItem().setAvailable(true);
        return loan.getFine();
    }

    private LocalDate parseDate(String text) throws LibraryException {
        try {
            return LocalDate.parse(text.trim());
        } catch (DateTimeParseException e) {
            throw new LibraryException("Date must be in the format yyyy-MM-dd.");
        }
    }

    public double totalFinesCollected() {
        double sum = 0;
        for (Loan l : loans) sum += l.getFine();
        return sum;
    }

    public List<LibraryItem> getItems() { return items; }
    public List<Member> getMembers() { return members; }
    public List<Loan> getLoans() { return loans; }
}
