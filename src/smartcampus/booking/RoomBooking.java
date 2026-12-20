package smartcampus.booking;

import smartcampus.model.Room;
import smartcampus.model.TimeSlot;
import smartcampus.model.User;

/**
 * GoF Factory Method Pattern: Product abstract base class.
 * Represents a confirmed campus room reservation with room-specific operational policies.
 */
public abstract class RoomBooking {
    private final String bookingId;
    private final Room room;
    private final User bookedBy;
    private final TimeSlot timeSlot;
    private final String purpose;
    private final int attendees;
    private boolean active = true;

    protected RoomBooking(String bookingId, Room room, User bookedBy,
                          TimeSlot timeSlot, String purpose, int attendees) {
        this.bookingId = bookingId;
        this.room = room;
        this.bookedBy = bookedBy;
        this.timeSlot = timeSlot;
        this.purpose = purpose == null || purpose.isBlank() ? "Academic Session" : purpose;
        this.attendees = attendees;
    }

    public String getBookingId() {
        return bookingId;
    }

    public Room getRoom() {
        return room;
    }

    public User getBookedBy() {
        return bookedBy;
    }

    public TimeSlot getTimeSlot() {
        return timeSlot;
    }

    public String getPurpose() {
        return purpose;
    }

    public int getAttendees() {
        return attendees;
    }

    public boolean isActive() {
        return active;
    }

    public void cancel() {
        this.active = false;
    }

    public abstract String getBookingCategory();

    public abstract String getPolicySummary();

    @Override
    public String toString() {
        return String.format("%s [%s | %s | %s | by %s | active=%s]",
                bookingId, getBookingCategory(), room.getRoomId(), timeSlot, bookedBy.getName(), active);
    }
}
