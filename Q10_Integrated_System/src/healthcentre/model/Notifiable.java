package healthcentre.model;

public interface Notifiable {
    String getPhone();

    default String notificationFor(String message) {
        return "SMS to " + getPhone() + ": " + message;
    }
}
