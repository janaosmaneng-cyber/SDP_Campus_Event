package com.mycompany.campusevent;

import java.time.LocalDate;

public class Registration {
    private int id;
    private Participant participant;
    private Event event;
    private LocalDate registrationDate;
    private RegistrationStatus status;

    public Registration(int id, Participant participant, Event event, LocalDate registrationDate) {
        this.id = id;
        this.participant = participant;
        this.event = event;
        this.registrationDate = registrationDate;
        this.status = RegistrationStatus.CONFIRMED;
    }

    public void cancel() {
        status = RegistrationStatus.CANCELLED;
    }

    public RegistrationStatus getStatus() {
        return status;
    }

    public Participant getParticipant() {
        return participant;
    }
}
