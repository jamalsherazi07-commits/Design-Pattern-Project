package smartcampus.model;

import java.util.Objects;

/**
 * Immutable scheduled time block used to detect course schedule clashes
 * and room double-booking conflicts.
 */
public final class TimeSlot {
    private final String day;
    private final int startHour;
    private final int endHour;

    public TimeSlot(String day, int startHour, int endHour) {
        if (day == null || day.isBlank()) {
            throw new IllegalArgumentException("day must not be blank");
        }
        if (startHour < 0 || endHour > 24 || startHour >= endHour) {
            throw new IllegalArgumentException("Invalid hour range: " + startHour + " to " + endHour);
        }
        this.day = day.trim();
        this.startHour = startHour;
        this.endHour = endHour;
    }

    public String getDay() {
        return day;
    }

    public int getStartHour() {
        return startHour;
    }

    public int getEndHour() {
        return endHour;
    }

    public boolean overlaps(TimeSlot other) {
        if (other == null || !this.day.equalsIgnoreCase(other.day)) {
            return false;
        }
        return this.startHour < other.endHour && other.startHour < this.endHour;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TimeSlot)) return false;
        TimeSlot timeSlot = (TimeSlot) o;
        return startHour == timeSlot.startHour
                && endHour == timeSlot.endHour
                && day.equalsIgnoreCase(timeSlot.day);
    }

    @Override
    public int hashCode() {
        return Objects.hash(day.toLowerCase(), startHour, endHour);
    }

    @Override
    public String toString() {
        return String.format("%s %02d:00-%02d:00", day, startHour, endHour);
    }
}
