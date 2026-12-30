package model;

/**
 * @author Nurmukhammed Zholymbek
 */
public class GraduateStudent extends Student {

    private static final int FULL_LIMIT = 12;

    private int assistantHours;

    public GraduateStudent(String studentNo, String fullName, int assistantHours) throws InvalidStudentException {
        super(studentNo, fullName);
        setAssistantHours(assistantHours);
    }

    @Override
    public int getCreditLimit() {
        return FULL_LIMIT - assistantHours / 2;
    }

    @Override
    public String getType() {
        return "Graduate";
    }

    @Override
    public String toCsv() {
        return "GRADUATE," + getStudentNo() + "," + getFullName() + "," + assistantHours;
    }

    public int getAssistantHours() {
        return assistantHours;
    }

    public void setAssistantHours(int assistantHours) throws InvalidStudentException {
        if (assistantHours < 0 || assistantHours > 16) {
            throw new InvalidStudentException("Assistant hours must be between 0 and 16.");
        }
        this.assistantHours = assistantHours;
    }
}
