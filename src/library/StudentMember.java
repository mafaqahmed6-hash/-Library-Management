package library;

public class StudentMember extends Member {

    public StudentMember(int id, String name, String phone) { super(id, name, phone); }

    @Override public String getMemberType() { return "Student"; }
    @Override public int getMaxItems() { return 3; }
    @Override public double getFineDiscount() { return 0.0; }
}
