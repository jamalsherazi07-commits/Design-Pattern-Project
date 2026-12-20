package smartcampus.booking;

import smartcampus.model.Room;
import smartcampus.model.RoomType;
import smartcampus.model.TimeSlot;
import smartcampus.model.User;

/**
 * GoF Factory Method Pattern: ConcreteCreator for Study Room reservations (Students & Staff).
 */
public class StudyRoomBookingCreator extends RoomBookingCreator {
    private static final int MAX_STUDY_HOURS = 2;

    @Override
    protected void validateSpecificRules(User requester, Room room, TimeSlot slot, int attendees) {
        if (room.getType() != RoomType.STUDY_ROOM) {
            throw new IllegalArgumentException("Room " + room.getRoomId() + " is not a study room.");
        }
        int duration = slot.getEndHour() - slot.getStartHour();
        if (duration > MAX_STUDY_HOURS) {
            throw new IllegalArgumentException("Study room reservations are limited to "
                    + MAX_STUDY_HOURS + " hours per slot (requested " + duration + "h).");
        }
    }

    @Override
    protected RoomBooking createBooking(String bookingId, User requester, Room room,
                                        TimeSlot slot, String purpose, int attendees) {
        return new StudyRoomBooking(bookingId, room, requester, slot, purpose, attendees, MAX_STUDY_HOURS);
    }
}
