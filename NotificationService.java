package com.mycompany.campusevent;

public class NotificationService implements EventObserver {

    @Override
    public void update(Event event, Participant p, String action) {
        if (p == null) return;
        String message;
        switch (action) {
            case "REGISTERED": message = "you are registered"; break;
            case "ADDED_TO_WAITING_LIST": message = "you are on the waiting list"; break;
            case "PROMOTED_FROM_WAITING_LIST": message = "a seat is available, you are registered now"; break;
            case "CANCELLED": message = "your registration is cancelled"; break;
            default: message = action;
        }
        sendNotification(p.getEmail(), event.getTitle() + ": " + message);
    }

    public void sendNotification(String email, String message) {
        System.out.println("Email to " + email + ": " + message);
    }
}
