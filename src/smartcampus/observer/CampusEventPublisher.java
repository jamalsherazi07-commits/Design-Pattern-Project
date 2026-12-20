package smartcampus.observer;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * GoF Observer Pattern: Subject (Event Bus).
 * Maintains subscribed CampusEventListeners and broadcasts CampusEvents
 * from Course Registration and Room Booking subsystems.
 */
public class CampusEventPublisher {
    private final List<CampusEventListener> listeners = new CopyOnWriteArrayList<>();

    public void subscribe(CampusEventListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void unsubscribe(CampusEventListener listener) {
        listeners.remove(listener);
    }

    public void publish(CampusEvent event) {
        if (event == null) {
            return;
        }
        for (CampusEventListener listener : listeners) {
            listener.onCampusEvent(event);
        }
    }

    public int getListenerCount() {
        return listeners.size();
    }
}
