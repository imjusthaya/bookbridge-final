package bookbridge_tsa2;

/** Capability for a domain object to produce a user-facing notification message. */
public interface Notifiable {
    String getNotificationMessage();
}
