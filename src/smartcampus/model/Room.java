package smartcampus.model;

/**
 * Represents a physical campus space available for reservation.
 */
public class Room {
    private final String roomId;
    private final String building;
    private final int capacity;
    private final RoomType type;
    private final String equipment;

    public Room(String roomId, String building, int capacity, RoomType type, String equipment) {
        if (roomId == null || roomId.isBlank()) {
            throw new IllegalArgumentException("roomId must not be blank");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        if (type == null) {
            throw new IllegalArgumentException("type must not be null");
        }
        this.roomId = roomId;
        this.building = building == null ? "Main Block" : building;
        this.capacity = capacity;
        this.type = type;
        this.equipment = equipment == null ? "Standard" : equipment;
    }

    public String getRoomId() {
        return roomId;
    }

    public String getBuilding() {
        return building;
    }

    public int getCapacity() {
        return capacity;
    }

    public RoomType getType() {
        return type;
    }

    public String getEquipment() {
        return equipment;
    }

    @Override
    public String toString() {
        return String.format("%s [%s, %s, cap=%d]", roomId, type, building, capacity);
    }
}
