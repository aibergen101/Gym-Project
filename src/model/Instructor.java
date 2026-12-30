package model;

/**
 * @author Nurmukhammed Zholymbek
 */
public abstract class Instructor implements CsvRecord {

    private int staffNo;
    private String fullName;

    protected Instructor(int staffNo, String fullName) throws InvalidInstructorException {
        setStaffNo(staffNo);
        setFullName(fullName);
    }

    public abstract double calculateSalary();

    public abstract String getType();

    public int getStaffNo() {
        return staffNo;
    }

    public void setStaffNo(int staffNo) throws InvalidInstructorException {
        if (staffNo < 100 || staffNo > 999) {
            throw new InvalidInstructorException("Staff number must be between 100 and 999.");
        }
        this.staffNo = staffNo;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) throws InvalidInstructorException {
        if (fullName == null || fullName.isBlank()) {
            throw new InvalidInstructorException("Instructor name is empty.");
        }
        if (fullName.contains(",")) {
            throw new InvalidInstructorException("Instructor name cannot contain a comma.");
        }
        this.fullName = fullName.trim();
    }

    @Override
    public String toString() {
        return staffNo + " " + fullName;
    }
}
