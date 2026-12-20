package smartcampus.analytics;

import smartcampus.model.RoomType;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * GoF Strategy Pattern: ConcreteStrategy analyzing room utilization across Classrooms, Labs, and Study Rooms.
 */
public class RoomUsageStrategy implements AnalyticsReportStrategy {

    @Override
    public String getReportName() {
        return "Room Usage & Utilization Report";
    }

    @Override
    public AnalyticsReport generateReport(AnalyticsSnapshot snapshot) {
        List<AnalyticsSnapshot.RoomStat> rooms = new ArrayList<>(snapshot.getRoomStats().values());
        rooms.sort(Comparator.comparingInt((AnalyticsSnapshot.RoomStat r) -> r.totalBookings).reversed());

        List<String> lines = new ArrayList<>();
        Map<String, Object> metrics = new LinkedHashMap<>();

        if (rooms.isEmpty()) {
            lines.add("No rooms registered in analytics snapshot.");
            metrics.put("totalRooms", 0);
            return new AnalyticsReport(getReportName(), lines, metrics);
        }

        Map<RoomType, Integer> bookingsByType = new EnumMap<>(RoomType.class);
        for (RoomType type : RoomType.values()) {
            bookingsByType.put(type, 0);
        }

        int totalActiveBookings = 0;
        int totalBookings = 0;
        int totalCancellations = 0;
        int roomsUsedCount = 0;

        for (AnalyticsSnapshot.RoomStat stat : rooms) {
            totalActiveBookings += stat.activeBookings;
            totalBookings += stat.totalBookings;
            totalCancellations += stat.totalCancellations;
            if (stat.totalBookings > 0) {
                roomsUsedCount++;
            }
            bookingsByType.put(stat.roomType, bookingsByType.get(stat.roomType) + stat.totalBookings);

            lines.add(String.format("%s [%s]: %d active | %d total bookings | %d cancelled | slots=%s",
                    stat.roomId, stat.roomType, stat.activeBookings, stat.totalBookings,
                    stat.totalCancellations, stat.bookedSlots.isEmpty() ? "none" : String.join(", ", stat.bookedSlots)));
        }

        double utilizationRate = (roomsUsedCount * 100.0) / rooms.size();
        lines.add(String.format("Facility Utilization: %d/%d rooms booked (%.1f%%) | Breakdown: %s",
                roomsUsedCount, rooms.size(), utilizationRate, bookingsByType));

        metrics.put("totalRooms", rooms.size());
        metrics.put("roomsUsedCount", roomsUsedCount);
        metrics.put("utilizationPercent", utilizationRate);
        metrics.put("totalActiveBookings", totalActiveBookings);
        metrics.put("totalBookings", totalBookings);
        metrics.put("totalCancellations", totalCancellations);
        metrics.put("bookingsByType", bookingsByType);

        return new AnalyticsReport(getReportName(), lines, metrics);
    }
}
