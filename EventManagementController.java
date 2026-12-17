/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.campusevent;

/**
 *
 * @author mm
 */

import java.time.LocalDate;

public class EventManagementController {

    private EventManagementView view;
    private EventManagementFacade facade;

    
    public EventManagementController( EventManagementView view,EventManagementFacade facade) {

        this.view = view;
        this.facade = facade;
    }

    
    public void showEvents() {

        view.displayEvents(facade.getAllEvents());
    }

   
    public void showEventDetails(int eventId) {

        view.displayEventDetails(facade.getEventById(eventId));
    }

    
    public void showAvailableSeats(int eventId) {

        view.displayAvailableSeats(facade.getEventById(eventId));
    }

   
    public void showWaitingList(int eventId) {

        view.displayWaitingList(facade.getEventById(eventId));
    }

   
    public void createEvent(int id,String title,LocalDate date,int capacity) {

        facade.createEvent(id, title, date, capacity);
    }

    
    public void updateEventDate(int eventId, LocalDate newDate) {

        facade.updateEventDate(eventId, newDate);
    }

    
    public void closeEvent(int eventId) {

        facade.closeEvent(eventId);
    }

    
    public void reopenEvent(int eventId) {

        facade.reopenEvent(eventId);
    }

    
    public RegistrationResult register(Participant p, int eventId) {

        return facade.register(p, eventId);
    }

    
    public RegistrationResult cancel(Participant p, int eventId) {

        return facade.cancel(p, eventId);
    }
}

