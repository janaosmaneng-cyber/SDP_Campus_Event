/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.campusevent;

/**
 *
 * @author LCQ
 */
import java.util.HashMap;
import java.util.Map;

public class RegistrationService {
     private Map<ParticipantType, RegistrationPolicy> policies;

    public RegistrationService() {

        policies = new HashMap<>();

        policies.put(ParticipantType.STUDENT,new StudentRegistrationPolicy());

        policies.put(ParticipantType.STAFF, new StaffRegistrationPolicy());
    }

    public RegistrationResult register(Participant participant,Event event) {

        RegistrationPolicy policy = policies.get(participant.getType());

        if (policy == null) {
            return RegistrationResult.NOT_ELIGIBLE;
        }

        return policy.execute(participant, event);
    }

    public RegistrationResult cancel(Participant participant,
                                     Event event) {

        return event.cancel(participant);
    }
}
