package com.mycompany.campusevent;

public interface EventObserver {
    void update(Event event, Participant p, String action);
}
