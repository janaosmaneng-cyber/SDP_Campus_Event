/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.campusevent;

import java.util.List;

/**
 *
 * @author mm
 */
public class EventManagementView {
    
    // only names
    public void displayEvents(List<Event> events) {

        System.out.println("\n===== ALL EVENTS =====");

        if (events == null || events.isEmpty()) {
            System.out.println("No events available.");
            return;
        }

        for (Event event : events) {
            System.out.println("Event ID: " + event.getId());
            System.out.println("Title: " + event.getTitle());
            System.out.println("----------------------");
        }
    }

    //details
    public void displayEventDetails(Event event) {

        System.out.println("\n===== EVENT DETAILS =====");

        if (event == null) {
            System.out.println("Event not found.");
            return;
        }

        System.out.println("Event ID: " + event.getId());
        System.out.println("Title: " + event.getTitle());
        System.out.println("Date: " + event.getDate());

        System.out.println("Status: " +
                event.getState().getClass().getSimpleName()
                        .replace("State", "").toUpperCase());

        System.out.println("Capacity: " + event.getCapacity());
        System.out.println("Available Seats: " +
                event.getAvailableSeats());
    }

  
    public void displayAvailableSeats(Event event) {

        System.out.println("\n===== AVAILABLE SEATS =====");

        if (event == null) {
            System.out.println("Event not found.");
            return;
        }

        System.out.println("Event: " + event.getTitle());
        System.out.println("Status: " + event.getState().getClass().getSimpleName().replace("State", "").toUpperCase());
        System.out.println("Capacity: " + event.getCapacity());
        System.out.println("Available Seats: " + event.getAvailableSeats());
    }

    
    public void displayWaitingList(Event event) {

        System.out.println("\n===== WAITING LIST =====");

        if (event == null) {
            System.out.println("Event not found.");
            return;
        }

        WaitingList waitingList = event.getWaitingList();

        System.out.println("Event: " + event.getTitle());
        System.out.println("Number of Waiting Participants: " +waitingList.size());
    }
}
