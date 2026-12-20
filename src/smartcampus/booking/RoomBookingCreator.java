package smartcampus.booking;

import smartcampus.model.Room;
import smartcampus.model.TimeSlot;
import smartcampus.model.User;

/**
 * GoF Factory Method Pattern: Abstract Creator.
 * Defines the unified booking creation pipeline (validation + factoryMethod createBooking)
 * while delegating ConcreteProduct instantiation and role-specific checks to subclasses.
 */
public abstract class RoomBookingCreator {

    public final RoomBooking createValidatedBooking(String bookingId, User requester, Room room,
                                                    TimeSlot slot, String purpose, int attendees) {
        if (requester == null || room == null || slot == null) {
            throw new IllegalArgumentException("Requester, room, and time slot must not be null.");
        }
        if (attendees <= 0) {
            throw new IllegalArgumentException("Attendees must be at least 1.");
        }
        if (attendees > room.getCapacity()) {
            throw new IllegalArgumentException(String.format(
                    "Requested attendees (%d) exceed capacity (%d) of room %s.",
                    attendees, room.getCapacity(), room.getRoomId()));
        }
        validateSpecificRules(requester, room, slot, attendees);
        return createBooking(bookingId, requester, room, slot, purpose, attendees);
    }

    protected abstract void validateSpecificRules(User requester, Room room, TimeSlot slot, int attendees);

    /**
     * GoF Factory Method overridden by ConcreteCreators.
     */
    protected abstract RoomBooking createBooking(String bookingId, User requester, Room room,
                                                 TimeSlot slot, String purpose, int attendees);
}
