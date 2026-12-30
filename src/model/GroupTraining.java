package model;

/**
 * One trainer with several participants. The cost depends on the group size.
 *
 * @author TODO_NAME_SURNAME
 */
public class GroupTraining extends Training {

    private static final int DISCOUNT_GROUP_SIZE = 10;

    private double pricePerPerson;
    private int participants;

    public GroupTraining(String title, String trainerName, int durationMinutes, double pricePerPerson,
            int participants) throws InvalidTrainingException {
        super(title, trainerName, durationMinutes);
        setPricePerPerson(pricePerPerson);
        setParticipants(participants);
    }

    /** Price per person multiplied by the group size; 10% discount from 10 people. */
    @Override
    public double calculateCost() {
        double cost = pricePerPerson * participants;
        if (participants >= DISCOUNT_GROUP_SIZE) {
            cost = cost * 0.90;
        }
        return cost;
    }

    @Override
    public String getType() {
        return "Group";
    }

    @Override
    public String getDetails() {
        return participants + " people, " + pricePerPerson + " each";
    }

    @Override
    public String toCsv() {
        return "GROUP;" + getTitle() + ";" + getTrainerName() + ";" + getDurationMinutes() + ";" + pricePerPerson
                + ";" + participants;
    }

    public double getPricePerPerson() {
        return pricePerPerson;
    }

    public void setPricePerPerson(double pricePerPerson) throws InvalidTrainingException {
        // written with "!" so that NaN (not a number) is also rejected
        if (!(pricePerPerson > 0 && pricePerPerson <= 500)) {
            throw new InvalidTrainingException("Price per person must be greater than 0 and at most 500.");
        }
        this.pricePerPerson = pricePerPerson;
    }

    public int getParticipants() {
        return participants;
    }

    public void setParticipants(int participants) throws InvalidTrainingException {
        if (participants < 2 || participants > 30) {
            throw new InvalidTrainingException("Participants must be between 2 and 30.");
        }
        this.participants = participants;
    }
}
