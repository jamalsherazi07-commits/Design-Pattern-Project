package smartcampus.booking;

import smartcampus.model.Room;
import smartcampus.model.RoomType;
import smartcampus.model.TimeSlot;
import smartcampus.model.User;
import smartcampus.observer.CampusEvent;
import smartcampus.observer.CampusEventPublisher;
import smartcampus.observer.EventType;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Module 3: Room Booking Service.
 * Uses the Factory Method hierarchy (RoomBookingCreator) to instantiate room-specific bookings,
 * prevents schedule clashes, and publishes ROOM_BOOKED / BOOKING_CANCELLED events.
 */
public class RoomBookingService {
    private final Map<String, Room> rooms = new LinkedHashMap<>();
    private final Map<String, RoomBooking> bookings = new LinkedHashMap<>();
    private final Map<RoomType, RoomBookingCreator> creators = new EnumMap<>(RoomType.class);
    private final CampusEventPublisher eventPublisher;
    private int bookingCounter = 100;

    public RoomBookingService(CampusEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
        this.creators.put(RoomType.CLASSROOM, new ClassroomBookingCreator());
        this.creators.put(RoomType.LAB, new LabBookingCreator());
        this.creators.put(RoomType.STUDY_ROOM, new StudyRoomBookingCreator());
    }

    public void addRoom(Room room) {
        if (room == null) {
            throw new IllegalArgumentException("Room must not be null");
        }
        rooms.put(room.getRoomId(), room);
    }

    public Room getRoom(String roomId) {
        Room room = rooms.get(roomId);
        if (room == null) {
            throw new IllegalArgumentException("Unknown room ID: " + roomId);
        }
        return room;
    }

    public Collection<Room> getAllRooms() {
        return Collections.unmodifiableCollection(rooms.values());
    }

    public RoomBooking bookRoom(User requester, String roomId, TimeSlot slot, String purpose, int attendees) {
        Room room = getRoom(roomId);
        for (RoomBooking existing : bookings.values()) {
            if (existing.isActive()
                    && existing.getRoom().getRoomId().equals(roomId)
                    && existing.getTimeSlot().overlaps(slot)) {
                throw new IllegalStateException("Room " + roomId + " is already booked during " + existing.getTimeSlot());
            }
        }

        RoomBookingCreator creator = creators.get(room.getType());
        if (creator == null) {
            throw new IllegalStateException("No booking creator configured for room type: " + room.getType());
        }

        String bookingId = "BK-" + (bookingCounter + 1);
        RoomBooking booking = creator.createValidatedBooking(bookingId, requester, room, slot, purpose, attendees);
        bookingCounter++;
        bookings.put(bookingId, booking);

        Map<String, Object> meta = new LinkedHashMap<>();
        meta.put("bookingId", bookingId);
        meta.put("roomId", room.getRoomId());
        meta.put("roomType", room.getType().name());
        meta.put("timeSlot", slot.toString());
        meta.put("purpose", booking.getPurpose());
        meta.put("attendees", attendees);
        meta.put("policy", booking.getPolicySummary());

        eventPublisher.publish(new CampusEvent(
                EventType.ROOM_BOOKED,
                requester,
                room.getRoomId(),
                String.format("%s booked %s (%s) at %s [%s]",
                        requester.getName(), room.getRoomId(), room.getType(), slot, bookingId),
                false,
                meta
        ));

        return booking;
    }

    public void cancelBooking(String bookingId, User actor) {
        RoomBooking booking = bookings.get(bookingId);
        if (booking == null) {
            throw new IllegalArgumentException("Unknown booking ID: " + bookingId);
        }
        if (!booking.isActive()) {
            throw new IllegalStateException("Booking " + bookingId + " is already cancelled.");
        }
        if (!booking.getBookedBy().getUserId().equals(actor.getUserId())) {
            throw new SecurityException("Only the original requester can cancel booking " + bookingId);
        }

        booking.cancel();

        Map<String, Object> meta = new LinkedHashMap<>();
        meta.put("bookingId", bookingId);
        meta.put("roomId", booking.getRoom().getRoomId());
        meta.put("roomType", booking.getRoom().getType().name());
        meta.put("timeSlot", booking.getTimeSlot().toString());

        eventPublisher.publish(new CampusEvent(
                EventType.BOOKING_CANCELLED,
                actor,
                booking.getRoom().getRoomId(),
                String.format("Booking %s for room %s (%s) was cancelled by %s",
                        bookingId, booking.getRoom().getRoomId(), booking.getTimeSlot(), actor.getName()),
                true,
                meta
        ));
    }

    public List<RoomBooking> getActiveBookings() {
        List<RoomBooking> active = new ArrayList<>();
        for (RoomBooking booking : bookings.values()) {
            if (booking.isActive()) {
                active.add(booking);
            }
        }
        return Collections.unmodifiableList(active);
    }

    public Collection<RoomBooking> getAllBookings() {
        return Collections.unmodifiableCollection(bookings.values());
    }
}
