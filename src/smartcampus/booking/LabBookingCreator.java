package smartcampus.booking;

import smartcampus.model.Room;
import smartcampus.model.RoomType;
import smartcampus.model.TimeSlot;
import smartcampus.model.User;
import smartcampus.model.UserRole;

/**
 * GoF Factory Method Pattern: ConcreteCreator for Laboratory bookings (Staff only).
 */
public class LabBookingCreator extends RoomBookingCreator {

    @Override
    protected void validateSpecificRules(User requester, Room room, TimeSlot slot, int attendees) {
        if (room.getType() != RoomType.LAB) {
            throw new IllegalArgumentException("Room " + room.getRoomId() + " is not a laboratory.");
        }
        if (requester.getRole() != UserRole.STAFF) {
            throw new SecurityException("Access denied: Only staff members can book laboratories.");
        }
    }

    @Override
    protected RoomBooking createBooking(String bookingId, User requester, Room room,
                                        TimeSlot slot, String purpose, int attendees) {
        boolean requiresAssistant = attendees >= 15;
        return new LabBooking(bookingId, room, requester, slot, purpose, attendees, requiresAssistant);
    }
}
