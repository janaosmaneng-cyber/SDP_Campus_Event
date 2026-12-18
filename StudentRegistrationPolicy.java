package com.mycompany.campusevent;

import java.time.LocalDate;

public class StudentRegistrationPolicy implements RegistrationPolicy {

    @Override
    public RegistrationResult execute(Participant p, Event e) {
        System.out.println("[Student Policy] Checking " + p.getName() + " for " + e.getTitle());
        if (e.isAlreadyRegistered(p)) {
            return RegistrationResult.ALREADY_REGISTERED;
        }
        if (!LocalDate.now().isBefore(e.getDate())) {
            return RegistrationResult.NOT_ELIGIBLE;
        }
        return e.register(p);
    }
}
