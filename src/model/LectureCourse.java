package model;

/**
 * A course in a normal classroom.
 *
 * @author Nurmukhammed Zholymbek
 */
public class LectureCourse extends Course {

    private int roomSeats;

    public LectureCourse(String code, String title, int credits, Instructor instructor, int roomSeats)
            throws InvalidCourseException {
        super(code, title, credits, instructor);
        setRoomSeats(roomSeats);
    }

    /** 10% of the seats stay free, the result is rounded down. */
    @Override
    public int getCapacity() {
        return roomSeats * 90 / 100;
    }

    @Override
    public String getType() {
        return "Lecture";
    }

    @Override
    public String toCsv() {
        return "LECTURE," + getCode() + "," + getTitle() + "," + getCredits() + ","
                + getInstructor().getStaffNo() + "," + roomSeats;
    }

    public int getRoomSeats() {
        return roomSeats;
    }

    public void setRoomSeats(int roomSeats) throws InvalidCourseException {
        if (roomSeats < 10 || roomSeats > 300) {
            throw new InvalidCourseException("Room seats must be between 10 and 300.");
        }
        this.roomSeats = roomSeats;
    }
}
