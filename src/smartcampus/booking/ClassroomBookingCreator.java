package smartcampus.booking;

import smartcampus.model.Room;
import smartcampus.model.RoomType;
import smartcampus.model.TimeSlot;
import smartcampus.model.User;
import smartcampus.model.UserRole;

/**
 * GoF Factory Method Pattern: ConcreteCreator for Classroom bookings (Staff only).
 */
public class ClassroomBookingCreator extends RoomBookingCreator {

    @Override
    protected void validateSpecificRules(User requester, Room room, TimeSlot slot, int attendees) {
        if (room.getType() != RoomType.CLASSROOM) {
            throw new IllegalArgumentException("Room " + room.getRoomId() + " is not a classroom.");
        }
        if (requester.getRole() != UserRole.STAFF) {
            throw new SecurityException("Access denied: Only staff members can book classrooms.");
        }
    }

    @Override
    protected RoomBooking createBooking(String bookingId, User requester, Room room,
                                        TimeSlot slot, String purpose, int attendees) {
        boolean enableAv = room.getEquipment().toLowerCase().contains("projector")
                || room.getEquipment().toLowerCase().contains("smart");
        return new ClassroomBooking(bookingId, room, requester, slot, purpose, attendees, enableAv);
    }
}
