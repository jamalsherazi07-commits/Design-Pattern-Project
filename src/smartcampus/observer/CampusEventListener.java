package smartcampus.observer;

/**
 * GoF Observer Pattern: Observer interface.
 * Implemented by NotificationService and AnalyticsDashboard to react
 * to campus-wide events without tight coupling to event producers.
 */
public interface CampusEventListener {
    void onCampusEvent(CampusEvent event);
}
