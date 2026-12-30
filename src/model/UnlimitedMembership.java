package model;

/**
 * Unlimited visits for a number of months. Longer memberships get a discount.
 *
 * @author TODO_NAME_SURNAME
 */
public class UnlimitedMembership extends Membership {

    private static final double PRICE_PER_MONTH = 40.0;

    private int months;

    public UnlimitedMembership(String memberName, int age, int months) throws InvalidMembershipException {
        super(memberName, age);
        setMonths(months);
    }

    /** 40 per month; 10% discount from 6 months, 20% discount from 12 months. */
    @Override
    public double calculatePrice() {
        double price = months * PRICE_PER_MONTH;
        if (months >= 12) {
            return price * 0.80;
        }
        if (months >= 6) {
            return price * 0.90;
        }
        return price;
    }

    @Override
    public String getType() {
        return "Unlimited";
    }

    @Override
    public String getDetails() {
        return months + " month(s)";
    }

    @Override
    public String toCsv() {
        return "UNLIMITED;" + getMemberName() + ";" + getAge() + ";" + months;
    }

    public int getMonths() {
        return months;
    }

    public void setMonths(int months) throws InvalidMembershipException {
        if (months < 1 || months > 24) {
            throw new InvalidMembershipException("Months must be between 1 and 24.");
        }
        this.months = months;
    }
}
