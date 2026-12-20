package library;

/**
 * Second level of INHERITANCE: Person -> Member -> StudentMember / TeacherMember.
 * Each member type has its own borrowing limit and fine discount.
 */
public abstract class Member extends Person {

    public Member(int id, String name, String phone) {
        super(id, name, phone);
    }

    public abstract int getMaxItems();

    /** Fraction of the fine that is waived (0.0 = none, 0.5 = half). */
    public abstract double getFineDiscount();

    @Override
    public String getRole() {
        return "Member";
    }

    public abstract String getMemberType();

    @Override
    public String toString() {
        return getName() + " [" + getMemberType() + " #" + getId() + "]";
    }
}
