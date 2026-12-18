package com.mycompany.campusevent;

public interface RegistrationPolicy {
    RegistrationResult execute(Participant p, Event e);
}
