package com.mycompany.campusevent;

public class ActivityLogger implements EventObserver {

    @Override
    public void update(Event event, Participant p, String action) {
        String name = (p == null) ? "-" : p.getName();
        System.out.println("[LOG] " + event.getTitle() + " | " + action + " | " + name);
    }
}
