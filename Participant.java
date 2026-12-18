package com.mycompany.campusevent;

public class Participant {
    private final int id;
    private final String name;
    private final String email;
    private final ParticipantType type;

    public Participant(int id, String name, String email, ParticipantType type) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.type = type;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public ParticipantType getType() {
        return type;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Participant && ((Participant) o).id == id;
    }

    @Override
    public int hashCode() {
        return id;
    }
}
