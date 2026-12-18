/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.campusevent;

/**
 *
 * @author lenovo
 */
public class FullState implements EventState {
    private Event event;

    public FullState(Event event) {
        this.event = event;
    }

    @Override
    public RegistrationResult register(Participant p) {
    if (event.isAlreadyRegistered(p)) {
        return RegistrationResult.ALREADY_REGISTERED;
    }
    int before = event.getWaitingList().size();
    event.getWaitingList().addParticipant(p);
    if (event.getWaitingList().size() == before) {
        return RegistrationResult.ALREADY_REGISTERED; // already waiting
    }
    event.notifyObservers(p, "ADDED_TO_WAITING_LIST");
    return RegistrationResult.ADDED_TO_WAITING_LIST;
}

    @Override
    public RegistrationResult cancel(Participant p) {
        if (!event.isCancellationConfirmed(p)) {
            return RegistrationResult.NOT_REGISTERED;
        }
        if (!event.getWaitingList().isEmpty()) {
            Participant nextParticipant = event.getWaitingList().pollNextParticipant();
            if (nextParticipant != null) {
                event.confirmRegistration(nextParticipant);
                event.notifyObservers(nextParticipant, "PROMOTED_FROM_WAITING_LIST");
            }
        }
        if (event.getAvailableSeats() > 0) {
            event.setState(new OpenState(event));
        }
        return RegistrationResult.CANCELLED;
    }

    
    }
