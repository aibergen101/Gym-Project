package model;

/**
 * A pack with a fixed number of visits. Visits after the 20th are cheaper.
 *
 * @author TODO_NAME_SURNAME
 */
public class VisitPackMembership extends Membership {

    private static final int FULL_PRICE_VISITS = 20;
    private static final double FULL_PRICE = 5.0;
    private static final double REDUCED_PRICE = 3.0;

    private int visits;

    public VisitPackMembership(String memberName, int age, int visits) throws InvalidMembershipException {
        super(memberName, age);
        setVisits(visits);
    }

    /** The first 20 visits cost 5 each, every visit after that costs 3. */
    @Override
    public double calculatePrice() {
        if (visits <= FULL_PRICE_VISITS) {
            return visits * FULL_PRICE;
        }
        int reducedVisits = visits - FULL_PRICE_VISITS;
        return FULL_PRICE_VISITS * FULL_PRICE + reducedVisits * REDUCED_PRICE;
    }

    @Override
    public String getType() {
        return "Visit pack";
    }

    @Override
    public String getDetails() {
        return visits + " visit(s)";
    }

    @Override
    public String toCsv() {
        return "VISITPACK;" + getMemberName() + ";" + getAge() + ";" + visits;
    }

    public int getVisits() {
        return visits;
    }

    public void setVisits(int visits) throws InvalidMembershipException {
        if (visits < 1 || visits > 100) {
            throw new InvalidMembershipException("Visits must be between 1 and 100.");
        }
        this.visits = visits;
    }
}
