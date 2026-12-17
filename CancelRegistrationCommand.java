/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.campusevent;

/**
 *
 * @author LCQ
 */
public class CancelRegistrationCommand implements Command{
    private RegistrationService service;
    private Participant participant;
    private Event event;

    public CancelRegistrationCommand(RegistrationService service,Participant participant,Event event) {
        this.service = service;
        this.participant = participant;
        this.event = event;
    }

    @Override
    public RegistrationResult execute() {
        return service.cancel(participant, event);
    }
    
}
