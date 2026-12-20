package smartcampus.booking;

import smartcampus.model.Room;
import smartcampus.model.TimeSlot;
import smartcampus.model.User;

/**
 * GoF Factory Method Pattern: ConcreteProduct for Staff Classroom bookings.
 */
public class ClassroomBooking extends RoomBooking {
    private final boolean avEquipmentEnabled;

    public ClassroomBooking(String bookingId, Room room, User bookedBy,
                            TimeSlot timeSlot, String purpose, int attendees, boolean avEquipmentEnabled) {
        super(bookingId, room, bookedBy, timeSlot, purpose, attendees);
        this.avEquipmentEnabled = avEquipmentEnabled;
    }

    public boolean isAvEquipmentEnabled() {
        return avEquipmentEnabled;
    }

    @Override
    public String getBookingCategory() {
        return "CLASSROOM_BOOKING";
    }

    @Override
    public String getPolicySummary() {
        return "Staff lecture policy: AV/Projector " + (avEquipmentEnabled ? "enabled" : "off")
                + ", attendance logged for " + getAttendees() + " seats.";
    }
}
