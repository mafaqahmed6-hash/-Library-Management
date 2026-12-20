package library;

public class TeacherMember extends Member {

    public TeacherMember(int id, String name, String phone) { super(id, name, phone); }

    @Override public String getMemberType() { return "Teacher"; }
    @Override public int getMaxItems() { return 6; }
    @Override public double getFineDiscount() { return 0.5; }
}
