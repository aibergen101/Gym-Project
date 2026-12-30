package model;

/**
 * Module 1: a membership that a gym member buys.
 *
 * @author TODO_NAME_SURNAME
 */
public abstract class Membership implements Billable {

    private String memberName;
    private int age;

    protected Membership(String memberName, int age) throws InvalidMembershipException {
        setMemberName(memberName);
        setAge(age);
    }

    /** Every membership type has its own price rule. */
    public abstract double calculatePrice();

    public abstract String getType();

    public abstract String getDetails();

    /** Returns this object as one line of the CSV file. */
    public abstract String toCsv();

    @Override
    public double getAmount() {
        return calculatePrice();
    }

    public String getMemberName() {
        return memberName;
    }

    public void setMemberName(String memberName) throws InvalidMembershipException {
        if (memberName == null || memberName.isBlank()) {
            throw new InvalidMembershipException("Member name cannot be empty.");
        }
        // ';' separates the values in the CSV file, so it is not allowed in text
        if (memberName.contains(";")) {
            throw new InvalidMembershipException("Member name cannot contain ';'.");
        }
        this.memberName = memberName.trim();
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) throws InvalidMembershipException {
        if (age < 14 || age > 100) {
            throw new InvalidMembershipException("Age must be between 14 and 100.");
        }
        this.age = age;
    }
}
