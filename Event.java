/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.campusevent;

/**
 *
 * @author lenovo
 */
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Event {
    private int id;
    private String title;
    private LocalDate date;
    private int capacity;
    private List<Registration> registrations = new ArrayList<>();
    private WaitingList waitingList = new WaitingList();
    private EventState state;
    private List<EventObserver> observers = new ArrayList<>();
   

    public Event(int id, String title, LocalDate date, int capacity) {
        this.id = id;
        this.title = title;
        this.date = date;
        this.capacity = capacity;
        this.state = capacity > 0 ? new OpenState(this) : new FullState(this);
    }

    public RegistrationResult register(Participant p) {
        return state.register(p);
    }

    public RegistrationResult cancel(Participant p) {
        return state.cancel(p);
    }

    public void confirmRegistration(Participant p) {
        Registration existing = findRegistration(p);
        if (existing != null) {
            existing.cancel();
            registrations.remove(existing);
        }
        Registration reg = new Registration(registrations.size() + 1, p, this, LocalDate.now());
        registrations.add(reg);
        notifyObservers(p, "REGISTERED");
    }

    public boolean isAlreadyRegistered(Participant p) {
        for (Registration r : registrations) {
            if (r.getParticipant().getId() == p.getId() && r.getStatus() == RegistrationStatus.CONFIRMED) {
                return true;
            }
        }
        return false;
    }

    public boolean isCancellationConfirmed(Participant p) {
        Registration reg = findRegistration(p);
        if (reg != null && reg.getStatus() == RegistrationStatus.CONFIRMED) {
            reg.cancel();
            notifyObservers(p, "CANCELLED");
            return true;
        }
        return false;
    }

    private Registration findRegistration(Participant p) {
        for (Registration r : registrations) {
            if (r.getParticipant().getId() == p.getId() && r.getStatus() == RegistrationStatus.CONFIRMED) {
                return r;
            }
        }
        return null;
    }

    public int getAvailableSeats() {
        long confirmedCount = registrations.stream()
                .filter(r -> r.getStatus() == RegistrationStatus.CONFIRMED)
                .count();
        return Math.max(0, capacity - (int) confirmedCount);
    }

    public int getId() {
        return id;
    }

    public int getCapacity() {
        return capacity;
    }

    public WaitingList getWaitingList() {
        return waitingList;
    }

    public String getTitle() {
        return title;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setState(EventState state) {
        this.state = state;
    }

    public EventState getState() {
        return state;
    }

    public void updateDate(LocalDate newDate) {
        this.date = newDate;
        notifyObservers(null, "DATE_UPDATED_TO_" + newDate);
    }

    public void addObserver(EventObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void removeObserver(EventObserver observer) {
        observers.remove(observer);
    }

    public void notifyObservers(Participant p, String action) {
        for (EventObserver observer : observers) {
            observer.update(this, p, action);
        }
    }

    public void closeRegistration() {
        this.state = new ClosedState(this);
        notifyObservers(null, "REGISTRATION_CLOSED");
    }

   public void reopenRegistration() {
    while (getAvailableSeats() > 0 && !waitingList.isEmpty()) {
        Participant next = waitingList.pollNextParticipant();
        if (next != null) {
            confirmRegistration(next);
        }
    }
    if (getAvailableSeats() > 0) {
        this.state = new OpenState(this);
    } else {
        this.state = new FullState(this);
    }
    notifyObservers(null, "REGISTRATION_REOPENED");
}
}
