/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.campusevent;

/**
 *
 * @author lenovo
 */
public class ClosedState implements EventState {
    private Event event;

    public ClosedState(Event event) {
        this.event = event;
    }

    @Override
    public RegistrationResult register(Participant p) {
        return RegistrationResult.EVENT_CLOSED;
    }

    @Override
    public RegistrationResult cancel(Participant p) {
        if (event.isCancellationConfirmed(p)) {
            if (event.getAvailableSeats() > 0) {
                event.setState(new OpenState(event));
            }
            return RegistrationResult.CANCELLED;
        }
        return RegistrationResult.NOT_REGISTERED;
    }

    @Override
    public String toString() {
        return "CLOSED";
    }
}
