package smartcampus.booking;

import smartcampus.model.Room;
import smartcampus.model.TimeSlot;
import smartcampus.model.User;

/**
 * GoF Factory Method Pattern: ConcreteProduct for Staff Laboratory bookings.
 */
public class LabBooking extends RoomBooking {
    private final boolean labAssistantRequired;

    public LabBooking(String bookingId, Room room, User bookedBy,
                      TimeSlot timeSlot, String purpose, int attendees, boolean labAssistantRequired) {
        super(bookingId, room, bookedBy, timeSlot, purpose, attendees);
        this.labAssistantRequired = labAssistantRequired;
    }

    public boolean isLabAssistantRequired() {
        return labAssistantRequired;
    }

    @Override
    public String getBookingCategory() {
        return "LAB_BOOKING";
    }

    @Override
    public String getPolicySummary() {
        return "Lab safety policy: Equipment checklist (" + getRoom().getEquipment() + "), lab assistant "
                + (labAssistantRequired ? "assigned" : "not required") + ".";
    }
}
