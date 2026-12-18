/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.campusevent;

/**
 *
 * @author lenovo
 */
public class OpenState implements EventState {
    private Event event;

    public OpenState(Event event) {
        this.event = event;
    }

    @Override
    public RegistrationResult register(Participant p) {
        if (event.isAlreadyRegistered(p)) {
            return RegistrationResult.ALREADY_REGISTERED;
        }
        if (event.getAvailableSeats() > 0) {
            event.confirmRegistration(p);
            event.notifyObservers(p, "REGISTERED");
            if (event.getAvailableSeats() == 0) {
                event.setState(new FullState(event));
            }
            return RegistrationResult.REGISTERED;
        } else {
            event.setState(new FullState(event));
            return event.getState().register(p);
        }
    }

    @Override
    public RegistrationResult cancel(Participant p) {
        if (event.isCancellationConfirmed(p)) {
            return RegistrationResult.CANCELLED;
        }
        return RegistrationResult.NOT_REGISTERED;
    }

   
}
