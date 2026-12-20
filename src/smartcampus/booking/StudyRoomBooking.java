package smartcampus.booking;

import smartcampus.model.Room;
import smartcampus.model.TimeSlot;
import smartcampus.model.User;

/**
 * GoF Factory Method Pattern: ConcreteProduct for Student/Staff Study Room reservations.
 */
public class StudyRoomBooking extends RoomBooking {
    private final int maxHoursAllowed;

    public StudyRoomBooking(String bookingId, Room room, User bookedBy,
                            TimeSlot timeSlot, String purpose, int attendees, int maxHoursAllowed) {
        super(bookingId, room, bookedBy, timeSlot, purpose, attendees);
        this.maxHoursAllowed = maxHoursAllowed;
    }

    public int getMaxHoursAllowed() {
        return maxHoursAllowed;
    }

    @Override
    public String getBookingCategory() {
        return "STUDY_ROOM_RESERVATION";
    }

    @Override
    public String getPolicySummary() {
        return "Study zone policy: Quiet collaboration, max " + maxHoursAllowed
                + "h window, group size " + getAttendees() + ".";
    }
}
