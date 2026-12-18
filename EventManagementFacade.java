package com.mycompany.campusevent;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EventManagementFacade {
    private final EventManagementSystem system;
    private final RegistrationService service;
    private final List<Command> commandHistory;

    public EventManagementFacade() {
        this.system = EventManagementSystem.getInstance();
        this.service = new RegistrationService();
        this.commandHistory = new ArrayList<>();
    }

    public Event createEvent(int id, String title, LocalDate date, int capacity) {
        if (title == null || title.isBlank() || date == null) {
            throw new IllegalArgumentException("Event title and date are required.");
        }
        return system.createEvent(id, title, date, capacity);
    }

    public List<Event> getAllEvents() {
        return system.getAllEvents();
    }

    public Event getEventById(int eventId) {
        return system.getEventById(eventId);
    }

    public void updateEventDate(int eventId, LocalDate newDate) {
        Event event = getEventById(eventId);
        if (event != null && newDate != null) {
            event.updateDate(newDate);
        }
    }

    public void closeEvent(int eventId) {
        Event event = getEventById(eventId);
        if (event != null) {
            event.closeRegistration();
        }
    }

    public void reopenEvent(int eventId) {
        Event event = getEventById(eventId);
        if (event != null) {
            event.reopenRegistration();
        }
    }

    public RegistrationResult register(Participant p, int eventId) {
        Event event = getEventById(eventId);
        if (p == null || event == null) {
            return RegistrationResult.NOT_ELIGIBLE;
        }
        return executeCommand(new RegisterCommand(service, p, event));
    }

    public RegistrationResult cancel(Participant p, int eventId) {
        Event event = getEventById(eventId);
        if (p == null || event == null) {
            return RegistrationResult.NOT_REGISTERED;
        }
        return executeCommand(new CancelRegistrationCommand(service, p, event));
    }

    private RegistrationResult executeCommand(Command command) {
        RegistrationResult result = command.execute();
        commandHistory.add(command);
        return result;
    }
}
