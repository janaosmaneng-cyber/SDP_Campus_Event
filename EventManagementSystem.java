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
import java.util.ArrayList;
import java.util.List;



public class EventManagementSystem {

    private static EventManagementSystem instance;
    private List<Event> allEvents;

    // Private constructor 
    private EventManagementSystem() { allEvents = new ArrayList<>();}

    //Thread singleton
    public static synchronized EventManagementSystem getInstance() {

        if (instance == null) {
            instance = new EventManagementSystem();
        }

        return instance;
    }

    
    public Event createEvent(int id,String title,LocalDate date,int capacity) {

        
        if (getEventById(id) != null) {
            throw new IllegalArgumentException( "Event ID already exists: " + id);
        }

        
        if (capacity < 0) {
            throw new IllegalArgumentException( "Capacity cannot be negative.");
        }

        Event event = new Event(id, title, date, capacity);
        allEvents.add(event);
        return event;
    }

     
    public List<Event> getAllEvents() {
         return allEvents;
    }

    
    public Event getEventById(int eventId) {

        for (Event event : allEvents) {

            if (event.getId() == eventId) {
                return event;
            }
        }
        return null;
    }
}
  

