# SDP Campus Event

A Java application for managing campus events. Students and staff can register for events, join a waiting list when an event is full, and get notified when something changes. The project uses seven design patterns: Singleton, Facade, Command, Strategy, State, Observer and MVC.

## Project information

| | |
| --- | --- |
| Course | CSE336s – Software Design Patterns, Fall 2026 |
| Assigned scenario | **Scenario B – Campus Event Management** |
| Java version | Java 11 or newer |

| Member | ID |
| --- | --- |
| Heba Osama Mohamed | 2300522 |
| Begad Mohamed Ramadan | 2301080 |
| Sama Alaa Abdelgwad | 2300119 |
| Omnia Magdy Hamouda | 2301146 |
| Jana Ahmed Kassem | 2300914 |

## Features

- Create events and list, view or look them up by id
- Register or cancel a participant for an event
- Different registration rules for students and staff
- Waiting list when an event is full, with automatic promotion when a seat opens
- Close and reopen registration, change an event's date
- Email notifications and an activity log for every change
- Console menu (`Main`) and a JavaFX window (`GuiLauncher`)

## Design patterns

| Pattern | Classes | What it does here |
| --- | --- | --- |
| Singleton | `EventManagementSystem` | One shared list of all events |
| Facade | `EventManagementFacade` | One simple entry point over the system, the registration service and the commands |
| Command | `Command`, `RegisterCommand`, `CancelRegistrationCommand` | Each registration or cancellation is an object; the facade runs it and keeps a `commandHistory` |
| Strategy | `RegistrationPolicy`, `StudentRegistrationPolicy`, `StaffRegistrationPolicy`, `RegistrationService` | Students must register at least one day before the event; staff can register up to the event day |
| State | `EventState`, `OpenState`, `FullState`, `ClosedState` | An event accepts, waitlists or refuses registrations depending on its state |
| Observer | `EventObserver`, `NotificationService`, `ActivityLogger` | `Event` notifies every observer when someone registers, cancels or is promoted |
| MVC | `EventManagementController`, `EventManagementView`, model classes | The controller takes the request, the facade does the work, the view displays |

Every registration and cancellation returns a `RegistrationResult` (`REGISTERED`, `ADDED_TO_WAITING_LIST`, `ALREADY_REGISTERED`, `NOT_ELIGIBLE`, `EVENT_CLOSED`, `CANCELLED`, `NOT_REGISTERED`, `ALREADY_WAITING`).

## How to run

All classes are in the package `com.mycompany.campusevent`. Java 11 or newer is required.

### Console version

In NetBeans: put the `.java` files in `src/main/java/com/mycompany/campusevent/`, right-click `Main.java` and choose **Run File**.

From the terminal, inside the cloned repository folder (the `.java` files are at its root):

```
git clone https://github.com/janaosmaneng-cyber/SDP_Campus_Event.git
cd SDP_Campus_Event
javac -d out $(ls *.java | grep -v -e CampusEventApp -e GuiLauncher)
java -cp out com.mycompany.campusevent.Main
```

The program loads 4 sample events and 6 sample participants, then shows a menu:

```
 EVENTS
   1) List all events
   2) Show event details
   3) Show available seats
   4) Show waiting list
   5) Create a new event
   6) Update an event date
   7) Close registration
   8) Reopen registration
 REGISTRATION
   9) Register a participant
  10) Cancel a registration
 PARTICIPANTS
  11) List participants
  12) Add a participant
   0) Exit
```

### GUI version

The GUI needs the JavaFX SDK. Run `GuiLauncher` with JavaFX on the module path:

```
javac --module-path <path-to-javafx-sdk>/lib --add-modules javafx.controls -d out *.java
java --module-path <path-to-javafx-sdk>/lib --add-modules javafx.controls -cp out com.mycompany.campusevent.GuiLauncher
```

## Demo sequence

Run the console version (`Main`) and enter the steps below in order. For options 9 and 10 the program asks for the **Participant ID** first and then the **Event ID**.

Sample data used: events `3` Robotics Hackathon (3 seats) and `4` Open Mic (Today, 5 seats); participants `1` Ali, `2` Sara, `3` Omar (students) and `5` Dr. Hoda (staff). Step 1 creates event `5`.

| Step | Menu choice | Input | Expected result | Pattern shown |
| --- | --- | --- | --- | --- |
| 1 | `5` | Event ID `5`, title `LLMS and Gen AI Talk`, date `2027-01-01`, capacity `2` | Event created, both observers attached; status `OPEN`, 2 seats | MVC, Singleton, Observer |
| 2 | `1` | – | The 5 events are listed, including the new one | MVC |
| 3 | `9` | 1 (Ali), 5 | `REGISTERED`; one email and one log line | Strategy (student), Command, Facade, Observer |
| 4 | `9` | 2 (Sara), 5 | `REGISTERED`; status becomes `FULL` | State (Open to Full) |
| 5 | `9` | 3 (Omar), 5 | `ADDED_TO_WAITING_LIST`; email and log line | State (Full), Observer |
| 6 | `9` | 2 (Sara), 4 | `NOT_ELIGIBLE` (a student must register before the event day) | Strategy (student) |
| 7 | `9` | 5 (Dr. Hoda), 4 | `REGISTERED` (staff can register on the event day); email and log line | Strategy (staff), Observer |
| 8 | `10` | 1 (Ali), 5 | `CANCELLED`; Omar is promoted from the waiting list and gets an email and a log line | Command, State, Observer |
| 9 | `7` | Event ID 3 | Registration for Robotics Hackathon is closed (`REGISTRATION_CLOSED` log line) | State (Closed) |
| 10 | `9` | 1 (Ali), 3 | `EVENT_CLOSED` | State (Closed) |
| 11 | `9` | 2 (Sara), 5 | `ALREADY_REGISTERED` (duplicate rejected) | State, Command |
| 12 | `12` | ID `7`, name `Dr Salma`, email `salma@gmail.com`, type `2` | Participant added as `STAFF` | MVC |
| 13 | `11` | – | The 7 participants are listed, including Dr Salma | MVC |
| 14 | `0` | – | Program exits | – |

All seven patterns are visible in this run: Singleton (every step uses the one shared `EventManagementSystem`), MVC (every step goes view, controller, facade), Strategy (steps 3, 6 and 7), Observer (the email and log lines in steps 3, 5, 7 and 8), State (steps 4, 5, 8, 9, 10 and 11), Command (every register and cancel is a command run by the facade and stored in `commandHistory`) and Facade (the controller only talks to `EventManagementFacade`).

We created an event "LLMS and Gen AI Talk" with 2 seats and registered Ali, Sara and tried Omar(waiting). Then we tried both policies on "Open Mic (Today)", cancelled Ali, closed "Robotics Hackathon" and tried invalid requests.
The event becomes FULL after Sara, Omar joins the waiting list and takes Ali's seat after the cancellation.The student policy rejects Sara on "Open Mic (Today)" while the staff policy accepts Dr. Hoda.Each change gives an email and a log line, and the closed event and the duplicate are rejected.


## Team

| Member | Part |
| --- | --- |
| Sama | Uml class diagram, Command, WaitingList, RegistrationResult, RegistrationService, |
| Omnia | State, Event, RegistrationStatus |
| Jana | MVC, Singleton (EventManagementSystem), Main and GUI |
| Heba | Observer (EventObserver, NotificationService, ActivityLogger), Registration |
| Begad | Facade, Strategy policies, Participant, ParticipantType |
