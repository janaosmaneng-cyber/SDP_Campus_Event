/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.campusevent;

/**
 *
 * @author LCQ
 */
import java.util.LinkedList;
import java.util.Queue;

public class WaitingList {
    private Queue<Participant> participants;

    public WaitingList() {
        participants = new LinkedList<>();
    }

    public void addParticipant(Participant p) {
        if(!participants.contains(p))
          {participants.add(p);}
    }

    public Participant pollNextParticipant () {
        return participants.poll();
    }

    public boolean isEmpty() {
        return participants.isEmpty();
    }

    public int size() {
        return participants.size();
    }
}

