package com.mycompany.campusevent;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Entry point of the Smart Campus Services - Campus Events application.
 *
 * Main only wires the objects together and talks to the user. All the real
 * work is delegated to the MVC Controller, so no business logic lives here.
 *
 * Patterns used by the running application:
 *   1. MVC       - EventManagementController / EventManagementView / model classes
 *   2. Strategy  - StudentRegistrationPolicy / StaffRegistrationPolicy (via RegistrationService)
 *   3. Observer  - Event notifies NotificationService and ActivityLogger
 *   4. State     - OpenState / FullState / ClosedState
 *   5. Command   - RegisterCommand / CancelRegistrationCommand (run by the Facade)
 *   6. Facade    - EventManagementFacade is the only door into the model
 * (Singleton: EventManagementSystem is the single shared event store.)
 */
public class Main {

    // ---- MVC wiring ----
    private static EventManagementFacade facade;
    private static EventManagementView view;
    private static EventManagementController controller;

    // ---- Observer pattern: two independent reactions, shared by every event ----
    private static NotificationService notifier;
    private static ActivityLogger logger;

    // ---- In-memory sample data for the participants ----
    private static final List<Participant> participants = new ArrayList<>();

    private static Scanner in;

    // =====================================================================
    //  main
    // =====================================================================
    public static void main(String[] args) {
        setUp();

        try (Scanner scanner = new Scanner(System.in)) {
            in = scanner;
            banner();
            boolean running = true;
            while (running) {
                printMenu();
                int choice = readInt("Your choice");
                running = handle(choice);
            }
        } catch (NoSuchElementException endOfInput) {
            // input stream closed (for example piped input finished)
        }
        System.out.println("\nGoodbye!");
    }

    // =====================================================================
    //  Setup: build the MVC objects, observers and sample data
    // =====================================================================
    private static void setUp() {
        facade = new EventManagementFacade();            // Facade (uses the Singleton store)
        view = new EventManagementView();                // MVC: View
        controller = new EventManagementController(view, facade);   // MVC: Controller

        notifier = new NotificationService();            // Observer 1: tells the participant
        logger = new ActivityLogger();                   // Observer 2: audit log

        participants.add(new Participant(1, "Ali",         "ali@campus.edu",   ParticipantType.STUDENT));
        participants.add(new Participant(2, "Sara",        "sara@campus.edu",  ParticipantType.STUDENT));
        participants.add(new Participant(3, "Omar",        "omar@campus.edu",  ParticipantType.STUDENT));
        participants.add(new Participant(4, "Mona",        "mona@campus.edu",  ParticipantType.STUDENT));
        participants.add(new Participant(5, "Dr. Hoda",    "hoda@campus.edu",  ParticipantType.STAFF));
        participants.add(new Participant(6, "Eng. Karim",  "karim@campus.edu", ParticipantType.STAFF));

        addEvent(1, "AI Workshop",        LocalDate.now().plusDays(10), 2);
        addEvent(2, "Career Fair",        LocalDate.now().plusDays(20), 50);
        addEvent(3, "Robotics Hackathon", LocalDate.now().plusDays(5),  3);
        addEvent(4, "Open Mic (Today)",   LocalDate.now(),              5);
    }

    /** Creates an event through the Controller and attaches both observers to it. */
    private static void addEvent(int id, String title, LocalDate date, int capacity) {
        controller.createEvent(id, title, date, capacity);
        Event event = facade.getEventById(id);
        event.addObserver(notifier);
        event.addObserver(logger);
    }

    // =====================================================================
    //  Menu
    // =====================================================================
    private static void banner() {
        System.out.println("==============================================");
        System.out.println("   SMART CAMPUS SERVICES - EVENT MANAGEMENT   ");
        System.out.println("==============================================");
        System.out.println("Sample data loaded: 4 events, 6 participants.");
    }

    private static void printMenu() {
        System.out.println("\n---------------- MAIN MENU ----------------");
        System.out.println(" EVENTS");
        System.out.println("   1) List all events");
        System.out.println("   2) Show event details");
        System.out.println("   3) Show available seats");
        System.out.println("   4) Show waiting list");
        System.out.println("   5) Create a new event");
        System.out.println("   6) Update an event date");
        System.out.println("   7) Close registration");
        System.out.println("   8) Reopen registration");
        System.out.println(" REGISTRATION");
        System.out.println("   9) Register a participant");
        System.out.println("  10) Cancel a registration");
        System.out.println(" PARTICIPANTS");
        System.out.println("  11) List participants");
        System.out.println("  12) Add a participant");
        System.out.println("   0) Exit");
        System.out.println("-------------------------------------------");
    }

    /** Runs the chosen menu action. Returns false when the user wants to exit. */
    private static boolean handle(int choice) {
        switch (choice) {
            case 1:
                controller.showEvents();
                break;
            case 2:
                controller.showEventDetails(readInt("Event ID"));
                break;
            case 3:
                controller.showAvailableSeats(readInt("Event ID"));
                break;
            case 4:
                controller.showWaitingList(readInt("Event ID"));
                break;
            case 5:
                createEventFlow();
                break;
            case 6:
                updateDateFlow();
                break;
            case 7:
                controller.closeEvent(readInt("Event ID to close"));
                System.out.println("Close request sent.");
                break;
            case 8:
                controller.reopenEvent(readInt("Event ID to reopen"));
                System.out.println("Reopen request sent.");
                break;
            case 9:
                registerFlow(true);
                break;
            case 10:
                registerFlow(false);
                break;
            case 11:
                listParticipants();
                break;
            case 12:
                addParticipantFlow();
                break;
            case 0:
                return false;
            default:
                System.out.println("Please choose a number from the menu.");
        }
        return true;
    }

    // =====================================================================
    //  Menu flows
    // =====================================================================
    private static void createEventFlow() {
        try {
            int id = readInt("New event ID");
            String title = readText("Title");
            LocalDate date = readDate("Date (yyyy-MM-dd)");
            int capacity = readInt("Capacity");
            addEvent(id, title, date, capacity);
            System.out.println("Event created and observers attached.");
            controller.showEventDetails(id);
        } catch (IllegalArgumentException e) {
            // duplicate ID, negative capacity, blank title ...
            System.out.println("Could not create event: " + e.getMessage());
        }
    }

    private static void updateDateFlow() {
        int id = readInt("Event ID");
        LocalDate date = readDate("New date (yyyy-MM-dd)");
        controller.updateEventDate(id, date);
        controller.showEventDetails(id);
    }

    /** register == true -> register, otherwise cancel. */
    private static void registerFlow(boolean register) {
        listParticipants();
        Participant p = findParticipant(readInt("Participant ID"));
        if (p == null) {
            System.out.println("Participant not found.");
            return;
        }
        int eventId = readInt("Event ID");
        RegistrationResult result = register
                ? controller.register(p, eventId)
                : controller.cancel(p, eventId);
        printResult(p, eventId, register ? "REGISTER" : "CANCEL", result);
        controller.showAvailableSeats(eventId);
    }

    private static void listParticipants() {
        System.out.println("\n===== PARTICIPANTS =====");
        for (Participant p : participants) {
            System.out.println(p.getId() + ") " + p.getName()
                    + " | " + p.getType() + " | " + p.getEmail());
        }
    }

    private static void addParticipantFlow() {
        int id = readInt("New participant ID");
        if (findParticipant(id) != null) {
            System.out.println("A participant with this ID already exists.");
            return;
        }
        String name = readText("Name");
        String email = readText("Email");
        int type = readInt("Type (1 = STUDENT, 2 = STAFF)");
        ParticipantType pt = (type == 2) ? ParticipantType.STAFF : ParticipantType.STUDENT;
        participants.add(new Participant(id, name, email, pt));
        System.out.println("Participant added as " + pt + ".");
    }

    // =====================================================================
    //  Output helpers
    // =====================================================================
    private static void printResult(Participant p, int eventId, String action, RegistrationResult result) {
        System.out.println("\n" + action + " | " + p.getName() + " (" + p.getType() + ") | event " + eventId);
        System.out.println("Result: " + result + " - " + explain(result));
    }

    private static String explain(RegistrationResult result) {
        switch (result) {
            case REGISTERED:            return "seat confirmed.";
            case ADDED_TO_WAITING_LIST: return "event is full, added to the waiting list.";
            case ALREADY_REGISTERED:    return "this person already has a seat.";
            case ALREADY_WAITING:       return "this person is already on the waiting list.";
            case NOT_ELIGIBLE:          return "not allowed (policy, unknown event or date passed).";
            case EVENT_CLOSED:          return "registration is closed.";
            case CANCELLED:             return "registration cancelled.";
            case NOT_REGISTERED:        return "no confirmed registration to cancel.";
            default:                    return "";
        }
    }

    // =====================================================================
    //  Input helpers (all validation is done here, never in the model)
    // =====================================================================
    private static Participant findParticipant(int id) {
        for (Participant p : participants) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt + ": ");
            String line = in.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private static String readText(String prompt) {
        while (true) {
            System.out.print(prompt + ": ");
            String line = in.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("This field cannot be empty.");
        }
    }

    private static LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt + ": ");
            String line = in.nextLine().trim();
            try {
                return LocalDate.parse(line);
            } catch (DateTimeParseException e) {
                System.out.println("Use the format yyyy-MM-dd, for example 2027-01-15.");
            }
        }
    }
}
