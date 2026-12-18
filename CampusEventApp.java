package com.mycompany.campusevent;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Optional;
import java.util.function.Function;


import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * JavaFX front-end for the Campus Event Management system.
 *
 * Architecture note (MVC):
 *   - Every ACTION (register, cancel, create, close, reopen, change date) goes through
 *     EventManagementController, exactly like the console version.
 *   - The four "Print ..." buttons call the Controller's show...() methods, so the
 *     original console EventManagementView still does the printing. Its output, together
 *     with the Observer output (NotificationService / ActivityLogger), is captured and
 *     displayed in the Activity panel.
 *   - The tables only READ the model (Event getters), which is normal for an MVC view.
 */
public class CampusEventApp extends Application {

    // =====================================================================
    //  Theme: maroon + gold + cream (no black, no blue)
    // =====================================================================
    private static final String CSS = String.join("\n",
        ".root { -fx-font-family: 'Segoe UI', 'Helvetica Neue', Arial, sans-serif; -fx-font-size: 13px;",
        "  -fx-accent: #D9A62E; -fx-focus-color: #D9A62E; -fx-faint-focus-color: transparent;",
        "  -fx-base: #F3E9D6; -fx-control-inner-background: #FFFDF8; -fx-background: #FBF5EA;",
        "  -fx-text-base-color: #3A1A24; -fx-text-background-color: #3A1A24;",
        "  -fx-selection-bar: #F2D58A; -fx-selection-bar-non-focused: #F2D58A; -fx-selection-bar-text: #4A1220; }",
        ".app-root { -fx-background-color: #FBF5EA; }",

        /* header */
        ".header { -fx-background-color: linear-gradient(to right, #5A1426, #7B2038); -fx-padding: 14 24 14 24; }",
        ".gold-bar { -fx-background-color: linear-gradient(to right, #D9A62E, #EBC766, #D9A62E); -fx-min-height: 4; -fx-pref-height: 4; -fx-max-height: 4; }",
        ".logo-text { -fx-text-fill: #5A1426; -fx-font-size: 17px; -fx-font-weight: bold; }",
        ".app-title { -fx-text-fill: #FBF5EA; -fx-font-size: 24px; -fx-font-weight: bold; }",
        ".app-subtitle { -fx-text-fill: #EBC766; -fx-font-size: 12px; }",
        ".chip { -fx-background-color: rgba(251,245,234,0.13); -fx-background-radius: 12; -fx-padding: 6 16 6 16; -fx-alignment: center; }",
        ".chip-value { -fx-text-fill: #EBC766; -fx-font-size: 20px; -fx-font-weight: bold; }",
        ".chip-label { -fx-text-fill: #FBF5EA; -fx-font-size: 11px; }",

        /* sidebar */
        ".sidebar { -fx-background-color: #5A1426; -fx-padding: 16 14 16 14; }",
        ".sidebar-scroll { -fx-background-color: #5A1426; -fx-background: #5A1426; -fx-border-color: transparent; }",
        ".sidebar-scroll > .viewport { -fx-background-color: #5A1426; }",
        ".side-heading { -fx-text-fill: #EBC766; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 8 0 2 4; }",
        ".side-button { -fx-background-color: rgba(251,245,234,0.10); -fx-text-fill: #FBF5EA; -fx-background-radius: 9;",
        "  -fx-padding: 8 14 8 14; -fx-alignment: center-left; -fx-cursor: hand; -fx-font-size: 13px; }",
        ".side-button:hover { -fx-background-color: rgba(251,245,234,0.24); }",
        ".side-button:pressed { -fx-background-color: rgba(251,245,234,0.34); }",
        ".side-primary { -fx-background-color: #D9A62E; -fx-text-fill: #4A1220; -fx-font-weight: bold; }",
        ".side-primary:hover { -fx-background-color: #EBC766; }",
        ".side-primary:pressed { -fx-background-color: #C0901F; }",
        ".side-outline { -fx-background-color: transparent; -fx-border-color: #EBC766; -fx-border-radius: 9; -fx-text-fill: #EBC766; }",
        ".side-outline:hover { -fx-background-color: rgba(235,199,102,0.18); }",
        ".side-small { -fx-padding: 7 6 7 6; -fx-alignment: center; -fx-font-size: 12px; }",

        /* cards */
        ".card { -fx-background-color: white; -fx-background-radius: 14; -fx-border-color: #EADCC0; -fx-border-radius: 14;",
        "  -fx-effect: dropshadow(gaussian, rgba(90,20,38,0.13), 12, 0, 0, 3); -fx-padding: 14 16 14 16; }",
        ".card-title { -fx-text-fill: #6D1A2F; -fx-font-size: 16px; -fx-font-weight: bold; }",
        ".card-hint { -fx-text-fill: #8E7A6B; -fx-font-size: 11px; }",
        ".detail-title { -fx-text-fill: #5A1426; -fx-font-size: 21px; -fx-font-weight: bold; }",
        ".detail-meta { -fx-text-fill: #7A6558; -fx-font-size: 12px; }",
        ".detail-key { -fx-text-fill: #8E7A6B; -fx-font-size: 11px; -fx-font-weight: bold; }",
        ".detail-value { -fx-text-fill: #3A1A24; -fx-font-size: 13px; }",
        ".detail-rule { -fx-text-fill: #5A1426; -fx-font-size: 12px; -fx-background-color: #FBF1D9; -fx-background-radius: 8; -fx-padding: 8 10 8 10; }",

        /* inputs */
        ".text-field { -fx-background-color: #FFFDF8; -fx-background-radius: 9; -fx-border-color: #E3D2AE; -fx-border-radius: 9; -fx-padding: 6 10 6 10; }",
        ".text-field:focused { -fx-border-color: #D9A62E; }",
        ".gold-button { -fx-background-color: #D9A62E; -fx-text-fill: #4A1220; -fx-font-weight: bold; -fx-background-radius: 9; -fx-padding: 6 16 6 16; -fx-cursor: hand; }",
        ".gold-button:hover { -fx-background-color: #EBC766; }",
        ".maroon-button { -fx-background-color: #6D1A2F; -fx-text-fill: #FBF5EA; -fx-font-weight: bold; -fx-background-radius: 9; -fx-padding: 6 16 6 16; -fx-cursor: hand; }",
        ".maroon-button:hover { -fx-background-color: #8A2A45; }",

        /* tables */
        ".table-view { -fx-background-color: transparent; -fx-padding: 0; }",
        ".table-view .column-header-background { -fx-background-color: #6D1A2F; -fx-background-radius: 8 8 0 0; }",
        ".table-view .column-header, .table-view .filler { -fx-background-color: #6D1A2F; -fx-border-color: transparent; -fx-size: 34; }",
        ".table-view .column-header .label { -fx-text-fill: #FBF5EA; -fx-font-weight: bold; -fx-font-size: 12px; }",
        ".table-row-cell { -fx-cell-size: 40; -fx-background-color: white; -fx-border-color: transparent transparent #F1E7D2 transparent; }",
        ".table-row-cell:odd { -fx-background-color: #FDF8EC; }",
        ".table-row-cell:selected { -fx-background-color: #F2D58A; }",
        ".table-row-cell:selected .table-cell { -fx-text-fill: #4A1220; }",
        ".table-cell { -fx-alignment: center-left; -fx-text-fill: #3A1A24; -fx-border-color: transparent; }",
        ".table-view:focused .table-row-cell:selected { -fx-background-color: #F2D58A; }",

        /* badges */
        ".badge { -fx-padding: 3 11 3 11; -fx-background-radius: 11; -fx-font-size: 11px; -fx-font-weight: bold; }",
        ".badge-open { -fx-background-color: #D9A62E; -fx-text-fill: #4A1220; }",
        ".badge-full { -fx-background-color: #6D1A2F; -fx-text-fill: #FBF5EA; }",
        ".badge-closed { -fx-background-color: #C9BBA6; -fx-text-fill: #3A1A24; }",
        ".badge-student { -fx-background-color: #F2D58A; -fx-text-fill: #4A1220; }",
        ".badge-staff { -fx-background-color: #8A2A45; -fx-text-fill: #FBF5EA; }",
        ".badge-seated { -fx-background-color: #D9A62E; -fx-text-fill: #4A1220; }",
        ".muted { -fx-text-fill: #B3A394; }",

        /* progress bars */
        ".progress-bar > .track { -fx-background-color: #EFE3CB; -fx-background-radius: 6; -fx-pref-height: 9; }",
        ".progress-bar > .bar { -fx-background-color: #D9A62E; -fx-background-radius: 6; -fx-background-insets: 0; -fx-padding: 4.5; }",
        ".progress-bar.bar-full > .bar { -fx-background-color: #6D1A2F; }",

        /* activity log */
        ".log-list { -fx-background-color: #FFFDF8; -fx-background-radius: 10; -fx-border-color: #EADCC0; -fx-border-radius: 10; }",
        ".log-list .list-cell { -fx-background-color: transparent; -fx-padding: 3 8 3 8; -fx-font-family: 'Consolas', 'Menlo', 'Monospaced'; -fx-font-size: 11.5px; -fx-text-fill: #5C4A40; }",
        ".log-list .list-cell.log-header { -fx-text-fill: #6D1A2F; -fx-font-weight: bold; -fx-background-color: #FBF1D9; }",
        ".log-list .list-cell.log-step { -fx-text-fill: #FBF5EA; -fx-font-weight: bold; -fx-background-color: #6D1A2F; }",
        ".log-list .list-cell.log-audit { -fx-text-fill: #6D1A2F; }",
        ".log-list .list-cell.log-mail { -fx-text-fill: #A8761A; }",
        ".log-list .list-cell.log-policy { -fx-text-fill: #8E7A6B; -fx-font-style: italic; }",
        ".log-list .list-cell.log-result { -fx-text-fill: #4A1220; -fx-font-weight: bold; }",
        ".legend { -fx-font-size: 11px; -fx-padding: 2 8 2 8; -fx-background-radius: 8; }",

        /* status bar */
        ".status-bar { -fx-background-color: #F1E6D0; -fx-padding: 9 20 9 20; -fx-border-color: #E3D2AE transparent transparent transparent; }",
        ".status-good { -fx-text-fill: #7A5A0E; -fx-font-weight: bold; }",
        ".status-warn { -fx-text-fill: #8A1F35; -fx-font-weight: bold; }",
        ".status-foot { -fx-text-fill: #8E7A6B; -fx-font-size: 11px; }",

        /* dialogs */
        ".dialog-pane { -fx-background-color: #FBF5EA; }",
        ".dialog-pane > .header-panel { -fx-background-color: #6D1A2F; -fx-padding: 14 18 14 18; }",
        ".dialog-pane > .header-panel > .label { -fx-text-fill: #FBF5EA; -fx-font-size: 16px; -fx-font-weight: bold; }",
        ".dialog-pane .label { -fx-text-fill: #3A1A24; }",
        ".dialog-pane > .header-panel > .label { -fx-text-fill: #FBF5EA; }",
        ".dialog-pane .button { -fx-background-color: #EFE3CB; -fx-text-fill: #3A1A24; -fx-background-radius: 9; -fx-padding: 7 18 7 18; }",
        ".dialog-pane .button:default { -fx-background-color: #D9A62E; -fx-text-fill: #4A1220; -fx-font-weight: bold; }",
        ".scroll-bar:vertical, .scroll-bar:horizontal { -fx-background-color: transparent; }"
    );

    // =====================================================================
    //  Model / MVC objects (same wiring as the console Main)
    // =====================================================================
    private EventManagementFacade facade;
    private EventManagementView view;
    private EventManagementController controller;
    private NotificationService notifier;
    private ActivityLogger logger;

    private final ObservableList<Participant> people = FXCollections.observableArrayList();
    private final ObservableList<Event> events = FXCollections.observableArrayList();
    private FilteredList<Event> filteredEvents;

    // =====================================================================
    //  UI parts
    // =====================================================================
    private TableView<Event> eventTable;
    private TableView<Participant> peopleTable;
    private final ObservableList<String> logItems = FXCollections.observableArrayList();
    private ListView<String> logList;

    private Label statusLabel;

    private Label detailTitle;
    private Label detailMeta;
    private HBox detailBadgeBox;
    private ProgressBar detailBar;
    private Label detailSeats;
    private Label detailWaiting;

    private Label chipEvents;
    private Label chipOpen;
    private Label chipFull;
    private Label chipClosed;
    private Label chipPeople;

   
    private String cssUrl;

    public static void main(String[] args) {
        launch(args);
    }

    // =====================================================================
    //  Start-up
    // =====================================================================
    @Override
    public void start(Stage stage) {
        redirectConsole();
        setUpModel();
        cssUrl = writeCss();

        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-root");
        root.setTop(buildHeader());
        root.setLeft(buildSidebar());
        root.setCenter(buildCenter());
        root.setRight(buildLogPanel());
        root.setBottom(buildStatusBar());

        Scene scene = new Scene(root, 1460, 880);
        scene.getStylesheets().add(cssUrl);

        stage.setTitle("Smart Campus Services - Event Management");
        stage.setScene(scene);
        stage.setMinWidth(1240);
        stage.setMinHeight(740);
        stage.show();

        refreshAll();
        eventTable.getSelectionModel().selectFirst();
        toast("Welcome! Select an event and a participant, then use the buttons on the left.", true);
    }

    private void setUpModel() {
        facade = new EventManagementFacade();
        view = new EventManagementView();
        controller = new EventManagementController(view, facade);
        notifier = new NotificationService();
        logger = new ActivityLogger();

        people.add(new Participant(1, "Ali",        "ali@campus.edu",   ParticipantType.STUDENT));
        people.add(new Participant(2, "Sara",       "sara@campus.edu",  ParticipantType.STUDENT));
        people.add(new Participant(3, "Omar",       "omar@campus.edu",  ParticipantType.STUDENT));
        people.add(new Participant(4, "Mona",       "mona@campus.edu",  ParticipantType.STUDENT));
        people.add(new Participant(5, "Dr. Hoda",   "hoda@campus.edu",  ParticipantType.STAFF));
        people.add(new Participant(6, "Eng. Karim", "karim@campus.edu", ParticipantType.STAFF));

        addEvent(1, "AI Workshop",        LocalDate.now().plusDays(10), 2);
        addEvent(2, "Career Fair",        LocalDate.now().plusDays(20), 50);
        addEvent(3, "Robotics Hackathon", LocalDate.now().plusDays(5),  3);
        addEvent(4, "Open Mic (Today)",   LocalDate.now(),              5);
    }

    /** Creates the event through the Controller and attaches both observers. */
    private void addEvent(int id, String title, LocalDate date, int capacity) {
        controller.createEvent(id, title, date, capacity);
        Event event = facade.getEventById(id);
        event.addObserver(notifier);
        event.addObserver(logger);
    }

    private String writeCss() {
        try {
            Path file = Files.createTempFile("campus-event-theme", ".css");
            Files.write(file, CSS.getBytes(StandardCharsets.UTF_8));
            file.toFile().deleteOnExit();
            return file.toUri().toString();
        } catch (IOException e) {
            throw new IllegalStateException("Could not write the theme file", e);
        }
    }

    // =====================================================================
    //  Console capture: everything printed by the View / Observers / Policies
    //  is shown in the Activity panel (and still printed to the real console).
    // =====================================================================
    private void redirectConsole() {
        final PrintStream original = System.out;
        OutputStream sink = new OutputStream() {
            private final ByteArrayOutputStream buffer = new ByteArrayOutputStream();

            @Override
            public void write(int b) {
                original.write(b);
                if (b == '\n') {
                    String line = new String(buffer.toByteArray(), StandardCharsets.UTF_8).replace("\r", "");
                    buffer.reset();
                    pushLog(line);
                } else {
                    buffer.write(b);
                }
            }
        };
        System.setOut(new PrintStream(sink, true));
    }

    private void pushLog(String line) {
        if (line.trim().isEmpty()) {
            return;
        }
        if (Platform.isFxApplicationThread()) {
            appendLog(line);
        } else {
            Platform.runLater(() -> appendLog(line));
        }
    }

    private void appendLog(String line) {
        logItems.add(line);
        if (logItems.size() > 1500) {
            logItems.remove(0, 200);
        }
        if (logList != null) {
            logList.scrollTo(logItems.size() - 1);
        }
    }

    // =====================================================================
    //  Header
    // =====================================================================
    private VBox buildHeader() {
        StackPane logo = new StackPane(new Circle(24, javafx.scene.paint.Color.web("#D9A62E")), styled(new Label("SC"), "logo-text"));

        Label title = styled(new Label("Smart Campus Services"), "app-title");
        Label subtitle = styled(new Label("Campus Event Management  |  Registration Portal"), "app-subtitle");
        VBox titles = new VBox(2, title, subtitle);
        titles.setAlignment(Pos.CENTER_LEFT);

        chipEvents = new Label("0");
        chipOpen = new Label("0");
        chipFull = new Label("0");
        chipClosed = new Label("0");
        chipPeople = new Label("0");

        HBox chips = new HBox(10,
                chip(chipEvents, "EVENTS"), chip(chipOpen, "OPEN"), chip(chipFull, "FULL"),
                chip(chipClosed, "CLOSED"), chip(chipPeople, "PEOPLE"));
        chips.setAlignment(Pos.CENTER_RIGHT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox bar = new HBox(14, logo, titles, spacer, chips);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().add("header");

        Region gold = new Region();
        gold.getStyleClass().add("gold-bar");
        return new VBox(bar, gold);
    }

    private VBox chip(Label value, String caption) {
        value.getStyleClass().add("chip-value");
        Label cap = styled(new Label(caption), "chip-label");
        VBox box = new VBox(0, value, cap);
        box.getStyleClass().add("chip");
        box.setMinWidth(72);
        return box;
    }

    // =====================================================================
    //  Sidebar (all the buttons)
    // =====================================================================
    private ScrollPane buildSidebar() {
    VBox box = new VBox(7);
    box.getStyleClass().add("sidebar");
    box.setPrefWidth(222);

    box.getChildren().add(heading("EVENTS"));
    box.getChildren().add(sideButton("+   New Event", "side-primary", "Create a new event", this::onNewEvent));
    box.getChildren().add(sideButton("Change Event Date", null, "Update the date of the selected event", this::onChangeDate));
    box.getChildren().add(sideButton("Close Registration", null, "Stop accepting new registrations (State: Closed)", this::onClose));
    box.getChildren().add(sideButton("Reopen Registration", null, "Reopen the event; the waiting list is served first", this::onReopen));

    box.getChildren().add(heading("REGISTRATION"));
    box.getChildren().add(sideButton("Register Person", "side-primary", "Register the selected participant in the selected event", () -> onRegister(true)));
    box.getChildren().add(sideButton("Cancel Registration", "side-outline", "Cancel the selected participant's registration", () -> onRegister(false)));

    box.getChildren().add(heading("PEOPLE"));
    box.getChildren().add(sideButton("Add Participant", null, "Add a student or a staff member", this::onAddParticipant));

    box.getChildren().add(heading("VIEW (MVC)"));
    GridPane views = new GridPane();
    views.setHgap(6);
    views.setVgap(6);

    Button b1 = sideButton("All Events", "side-small", "Controller.showEvents() - printed in the Activity panel", () -> controller.showEvents());
    Button b2 = sideButton("Details", "side-small", "Controller.showEventDetails()", () -> withEvent(e -> controller.showEventDetails(e.getId())));
    Button b3 = sideButton("Seats", "side-small", "Controller.showAvailableSeats()", () -> withEvent(e -> controller.showAvailableSeats(e.getId())));
    Button b4 = sideButton("Waiting", "side-small", "Controller.showWaitingList()", () -> withEvent(e -> controller.showWaitingList(e.getId())));

    views.add(b1, 0, 0);
    views.add(b2, 1, 0);
    views.add(b3, 0, 1);
    views.add(b4, 1, 1);

    for (Button b : new Button[] {b1, b2, b3, b4}) {
        GridPane.setHgrow(b, Priority.ALWAYS);
    }

    box.getChildren().add(views);

    box.getChildren().add(heading("TOOLS"));
    box.getChildren().add(sideButton(
            "Clear Activity Log",
            null,
            "Empty the activity panel",
            () -> logItems.clear()
    ));
    box.getChildren().add(sideButton(
            "Exit",
            "side-outline",
            "Close the application",
            Platform::exit
    ));

    ScrollPane scroll = new ScrollPane(box);
    scroll.setFitToWidth(true);
    scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    scroll.getStyleClass().add("sidebar-scroll");
    scroll.setPrefWidth(240);

    return scroll;
}

    private Label heading(String text) {
        return styled(new Label(text), "side-heading");
    }

    private Button sideButton(String text, String extraClass, String tip, Runnable action) {
        Button b = new Button(text);
        b.getStyleClass().add("side-button");
        if (extraClass != null) {
            b.getStyleClass().add(extraClass);
        }
        b.setMaxWidth(Double.MAX_VALUE);
        b.setTooltip(new Tooltip(tip));
        b.setOnAction(e -> action.run());
        return b;
    }

    // =====================================================================
    //  Centre: events table, details card, participants table
    // =====================================================================
    private VBox buildCenter() {
        VBox center = new VBox(14, buildEventsCard(), buildBottomRow());
        center.setPadding(new Insets(16, 8, 16, 16));
        return center;
    }

    @SuppressWarnings("unchecked")
    private VBox buildEventsCard() {
        Label title = styled(new Label("Campus Events"), "card-title");
        Label hint = styled(new Label("Click a row to select it, then use the buttons on the left"), "card-hint");
        VBox titles = new VBox(1, title, hint);

        TextField search = new TextField();
        search.setPromptText("Search by title or ID...");
        search.setPrefWidth(230);

        Button refresh = new Button("Refresh");
        refresh.getStyleClass().add("maroon-button");
        refresh.setOnAction(e -> {
            refreshAll();
            toast("Tables refreshed.", true);
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox top = new HBox(10, titles, spacer, search, refresh);
        top.setAlignment(Pos.CENTER_LEFT);

        eventTable = new TableView<>();
        filteredEvents = new FilteredList<>(events, e -> true);
        eventTable.setItems(filteredEvents);
        eventTable.setPlaceholder(new Label("No events match your search."));

        TableColumn<Event, Integer> idCol = column("ID", 50, Event::getId);
        TableColumn<Event, String> titleCol = column("Title", 280, Event::getTitle);
        TableColumn<Event, LocalDate> dateCol = column("Date", 105, Event::getDate);
        TableColumn<Event, String> statusCol = column("Status", 90, CampusEventApp::statusOf);
        statusCol.setCellFactory(c -> new TableCell<Event, String>() {
            @Override
            protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                setText(null);
                setGraphic(empty || s == null ? null : badge(s, "badge-" + s.toLowerCase()));
            }
        });
        TableColumn<Event, Event> seatsCol = column("Seats taken", 165, e -> e);
        seatsCol.setCellFactory(c -> new TableCell<Event, Event>() {
            @Override
            protected void updateItem(Event e, boolean empty) {
                super.updateItem(e, empty);
                setText(null);
                if (empty || e == null) {
                    setGraphic(null);
                    return;
                }
                int cap = e.getCapacity();
                int taken = cap - e.getAvailableSeats();
                ProgressBar bar = new ProgressBar(cap == 0 ? 1.0 : (double) taken / cap);
                bar.setPrefWidth(80);
                if (e.getAvailableSeats() == 0) {
                    bar.getStyleClass().add("bar-full");
                }
                HBox box = new HBox(8, bar, new Label(taken + " / " + cap));
                box.setAlignment(Pos.CENTER_LEFT);
                setGraphic(box);
            }
        });
        TableColumn<Event, Integer> waitCol = column("Waiting", 70, e -> e.getWaitingList().size());

        eventTable.getColumns().addAll(idCol, titleCol, dateCol, statusCol, seatsCol, waitCol);
        share(eventTable, idCol, 0.07);
        share(eventTable, titleCol, 0.27);
        share(eventTable, dateCol, 0.15);
        share(eventTable, statusCol, 0.13);
        share(eventTable, seatsCol, 0.23);
        share(eventTable, waitCol, 0.10);

        search.textProperty().addListener((obs, old, text) -> {
            String q = text == null ? "" : text.trim().toLowerCase();
            filteredEvents.setPredicate(e -> q.isEmpty()
                    || e.getTitle().toLowerCase().contains(q)
                    || String.valueOf(e.getId()).equals(q));
        });
        eventTable.getSelectionModel().selectedItemProperty().addListener((obs, old, e) -> {
            updateDetails(e);
            if (peopleTable != null) {
                peopleTable.refresh();
            }
        });

        VBox card = new VBox(10, top, eventTable);
        card.getStyleClass().add("card");
        VBox.setVgrow(eventTable, Priority.ALWAYS);
        VBox.setVgrow(card, Priority.ALWAYS);
        return card;
    }

    private HBox buildBottomRow() {
        HBox row = new HBox(14, buildDetailsCard(), buildPeopleCard());
        row.setPrefHeight(300);
        row.setMinHeight(300);
        return row;
    }

    private VBox buildDetailsCard() {
        Label title = styled(new Label("Selected Event"), "card-title");

        detailTitle = styled(new Label("No event selected"), "detail-title");
        detailTitle.setWrapText(true);
        detailTitle.setMinHeight(Region.USE_PREF_SIZE);
        detailTitle.setMaxWidth(Double.MAX_VALUE);
        detailBadgeBox = new HBox();
        detailMeta = styled(new Label(""), "detail-meta");
        HBox metaRow = new HBox(10, detailBadgeBox, detailMeta);
        metaRow.setAlignment(Pos.CENTER_LEFT);

        detailBar = new ProgressBar(0);
        detailBar.setPrefWidth(120);
        detailSeats = styled(new Label("-"), "detail-value");
        HBox seatsRow = new HBox(10, detailBar, detailSeats);
        seatsRow.setAlignment(Pos.CENTER_LEFT);

        detailWaiting = styled(new Label("-"), "detail-value");

        Label rule = styled(new Label(
                "Strategy: a student must register before the event day, "
              + "staff may register up to and including the event day."), "detail-rule");
        rule.setWrapText(true);
        rule.setMinHeight(Region.USE_PREF_SIZE);

        VBox card = new VBox(8, title, detailTitle, metaRow, new Separator(),
                styled(new Label("SEATS"), "detail-key"), seatsRow,
                styled(new Label("WAITING LIST"), "detail-key"), detailWaiting, rule);
        card.getStyleClass().add("card");
        card.setPrefWidth(340);
        card.setMinWidth(320);
        card.setMaxWidth(380);
        return card;
    }

    @SuppressWarnings("unchecked")
    private VBox buildPeopleCard() {
        Label title = styled(new Label("Participants"), "card-title");
        Label hint = styled(new Label("Select a person to register or cancel"), "card-hint");
        VBox titles = new VBox(1, title, hint);

        peopleTable = new TableView<>(people);

        TableColumn<Participant, Integer> idCol = column("ID", 36, Participant::getId);
        TableColumn<Participant, String> nameCol = column("Name", 100, Participant::getName);
        TableColumn<Participant, String> typeCol = column("Type", 92, p -> p.getType().name());
        typeCol.setCellFactory(c -> new TableCell<Participant, String>() {
            @Override
            protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                setText(null);
                setGraphic(empty || s == null ? null : badge(s, "badge-" + s.toLowerCase()));
            }
        });
        TableColumn<Participant, String> emailCol = column("Email", 150, Participant::getEmail);
        TableColumn<Participant, Participant> seatCol = column("In event", 72, p -> p);
        seatCol.setCellFactory(c -> new TableCell<Participant, Participant>() {
            @Override
            protected void updateItem(Participant p, boolean empty) {
                super.updateItem(p, empty);
                setText(null);
                if (empty || p == null) {
                    setGraphic(null);
                    return;
                }
                Event e = eventTable == null ? null : eventTable.getSelectionModel().getSelectedItem();
                if (e != null && e.isAlreadyRegistered(p)) {
                    setGraphic(badge("SEATED", "badge-seated"));
                } else {
                    setGraphic(styled(new Label("-"), "muted"));
                }
            }
        });
        peopleTable.getColumns().addAll(idCol, nameCol, typeCol, emailCol, seatCol);
        share(peopleTable, idCol, 0.07);
        share(peopleTable, nameCol, 0.16);
        share(peopleTable, typeCol, 0.24);
        share(peopleTable, emailCol, 0.28);
        share(peopleTable, seatCol, 0.17);
        peopleTable.setPlaceholder(new Label("No participants yet."));

        VBox card = new VBox(10, titles, peopleTable);
        card.getStyleClass().add("card");
        VBox.setVgrow(peopleTable, Priority.ALWAYS);
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    // =====================================================================
    //  Right: activity panel
    // =====================================================================
    private VBox buildLogPanel() {
        Label title = styled(new Label("Activity & Notifications"), "card-title");
        Label hint = styled(new Label("Observer output, policy checks and View printouts"), "card-hint");

        HBox legend = new HBox(6,
                legendTag("Email", "#FBF1D9", "#A8761A"),
                legendTag("Audit log", "#F4DDE2", "#6D1A2F"),
                legendTag("Policy", "#EFE8DC", "#8E7A6B"));

        logList = new ListView<>(logItems);
        logList.getStyleClass().add("log-list");
        logList.setPlaceholder(new Label("Nothing yet. Register someone!"));
        logList.setCellFactory(lv -> new ListCell<String>() {
            {
                setWrapText(true);
                prefWidthProperty().bind(lv.widthProperty().subtract(26));
            }

            @Override
            protected void updateItem(String line, boolean empty) {
                super.updateItem(line, empty);
                getStyleClass().removeAll("log-header", "log-step", "log-audit", "log-mail", "log-policy", "log-result");
                if (empty || line == null) {
                    setText(null);
                    return;
                }
                setText(line);
                if (line.startsWith(">>>")) {
                    getStyleClass().add("log-step");
                } else if (line.startsWith("=====")) {
                    getStyleClass().add("log-header");
                } else if (line.startsWith("[LOG]")) {
                    getStyleClass().add("log-audit");
                } else if (line.startsWith("Email to")) {
                    getStyleClass().add("log-mail");
                } else if (line.startsWith("[Student Policy]") || line.startsWith("[Staff Policy]")) {
                    getStyleClass().add("log-policy");
                } else if (line.startsWith("   ->")) {
                    getStyleClass().add("log-result");
                }
            }
        });

        VBox card = new VBox(8, new VBox(1, title, hint), legend, logList);
        card.getStyleClass().add("card");
        card.setPrefWidth(340);
        card.setMinWidth(300);
        VBox.setVgrow(logList, Priority.ALWAYS);

        VBox wrap = new VBox(card);
        wrap.setPadding(new Insets(16, 16, 16, 8));
        VBox.setVgrow(card, Priority.ALWAYS);
        return wrap;
    }

    private Label legendTag(String text, String bg, String fg) {
        Label l = new Label(text);
        l.getStyleClass().add("legend");
        l.setStyle("-fx-background-color: " + bg + "; -fx-text-fill: " + fg + ";");
        return l;
    }

    // =====================================================================
    //  Status bar
    // =====================================================================
    private HBox buildStatusBar() {
        statusLabel = new Label("");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label foot = styled(new Label("CSE336s  |  Software Design Patterns  |  Fall 2026"), "status-foot");
        HBox bar = new HBox(statusLabel, spacer, foot);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().add("status-bar");
        return bar;
    }

    private void toast(String message, boolean good) {
        statusLabel.setText(message);
        statusLabel.getStyleClass().removeAll("status-good", "status-warn");
        statusLabel.getStyleClass().add(good ? "status-good" : "status-warn");
    }

    // =====================================================================
    //  Button actions (all go through the Controller)
    // =====================================================================
    private void onNewEvent() {
        int nextId = 1;
        for (Event e : events) {
            nextId = Math.max(nextId, e.getId() + 1);
        }
        TextField id = new TextField(String.valueOf(nextId));
        TextField title = new TextField();
        title.setPromptText("e.g. Spring Career Day");
        DatePicker date = new DatePicker(LocalDate.now().plusDays(7));
        TextField capacity = new TextField("30");

        GridPane form = form("Event ID", id, "Title", title, "Date", date, "Capacity", capacity);
        if (!confirm("New Event", "Create a campus event", form)) {
            return;
        }
        try {
            int idValue = Integer.parseInt(id.getText().trim());
            int cap = Integer.parseInt(capacity.getText().trim());
            addEvent(idValue, title.getText().trim(), date.getValue(), cap);
            refreshAll();
            selectEventById(idValue);
            toast("Event \"" + title.getText().trim() + "\" created. Observers attached.", true);
        } catch (NumberFormatException ex) {
            toast("Event ID and capacity must be whole numbers.", false);
        } catch (IllegalArgumentException ex) {
            toast("Could not create event: " + ex.getMessage(), false);
        }
    }

    private void onChangeDate() {
        withEvent(e -> {
            DatePicker picker = new DatePicker(e.getDate());
            GridPane form = form("New date", picker);
            if (!confirm("Change Date", e.getTitle(), form) || picker.getValue() == null) {
                return;
            }
            controller.updateEventDate(e.getId(), picker.getValue());
            refreshAll();
            toast("Date of \"" + e.getTitle() + "\" changed to " + picker.getValue() + ".", true);
        });
    }

    private void onClose() {
        withEvent(e -> {
            controller.closeEvent(e.getId());
            refreshAll();
            toast("Registration closed for \"" + e.getTitle() + "\". Cancellations are still allowed.", true);
        });
    }

    private void onReopen() {
        withEvent(e -> {
            controller.reopenEvent(e.getId());
            refreshAll();
            toast("Registration reopened for \"" + e.getTitle() + "\". Waiting list served first.", true);
        });
    }

    private void onRegister(boolean register) {
        Event e = eventTable.getSelectionModel().getSelectedItem();
        Participant p = peopleTable.getSelectionModel().getSelectedItem();
        if (e == null || p == null) {
            toast("Select an event AND a participant first.", false);
            return;
        }
        RegistrationResult result = register
                ? controller.register(p, e.getId())
                : controller.cancel(p, e.getId());
        appendLog("   -> " + p.getName() + " / " + e.getTitle() + ": " + result);
        refreshAll();
        toast(p.getName() + ": " + result + " - " + explain(result), isGood(result));
    }

    private void onAddParticipant() {
        int nextId = 1;
        for (Participant p : people) {
            nextId = Math.max(nextId, p.getId() + 1);
        }
        TextField id = new TextField(String.valueOf(nextId));
        TextField name = new TextField();
        TextField email = new TextField();
        ChoiceBox<ParticipantType> type = new ChoiceBox<>(FXCollections.observableArrayList(ParticipantType.values()));
        type.setValue(ParticipantType.STUDENT);

        GridPane form = form("Participant ID", id, "Name", name, "Email", email, "Type", type);
        if (!confirm("Add Participant", "Register a student or staff member", form)) {
            return;
        }
        try {
            int idValue = Integer.parseInt(id.getText().trim());
            for (Participant p : people) {
                if (p.getId() == idValue) {
                    toast("A participant with ID " + idValue + " already exists.", false);
                    return;
                }
            }
            if (name.getText().trim().isEmpty() || email.getText().trim().isEmpty()) {
                toast("Name and email are required.", false);
                return;
            }
            Participant created = new Participant(idValue, name.getText().trim(), email.getText().trim(), type.getValue());
            people.add(created);
            peopleTable.getSelectionModel().select(created);
            refreshAll();
            toast("Participant " + created.getName() + " added as " + created.getType() + ".", true);
        } catch (NumberFormatException ex) {
            toast("Participant ID must be a whole number.", false);
        }
    }

    private void withEvent(java.util.function.Consumer<Event> action) {
        Event e = eventTable.getSelectionModel().getSelectedItem();
        if (e == null) {
            toast("Select an event in the table first.", false);
            return;
        }
        action.accept(e);
    }

 
   

  



    // =====================================================================
    //  Refresh helpers
    // =====================================================================
    private void refreshAll() {
        Event selected = eventTable.getSelectionModel().getSelectedItem();
        Integer selectedId = selected == null ? null : selected.getId();

        events.setAll(facade.getAllEvents());
        if (selectedId != null) {
            selectEventById(selectedId);
        }
        eventTable.refresh();
        peopleTable.refresh();
        updateDetails(eventTable.getSelectionModel().getSelectedItem());
        updateChips();
    }

    private void selectEventById(int id) {
        for (Event e : filteredEvents) {
            if (e.getId() == id) {
                eventTable.getSelectionModel().select(e);
                eventTable.scrollTo(e);
                return;
            }
        }
    }

    private void updateDetails(Event e) {
        detailBadgeBox.getChildren().clear();
        detailBar.getStyleClass().remove("bar-full");
        if (e == null) {
            detailTitle.setText("No event selected");
            detailMeta.setText("");
            detailBar.setProgress(0);
            detailSeats.setText("-");
            detailWaiting.setText("-");
            return;
        }
        String status = statusOf(e);
        int cap = e.getCapacity();
        int taken = cap - e.getAvailableSeats();

        detailTitle.setText(e.getTitle());
        detailBadgeBox.getChildren().add(badge(status, "badge-" + status.toLowerCase()));
        detailMeta.setText("ID " + e.getId() + "   |   " + e.getDate());
        detailBar.setProgress(cap == 0 ? 1.0 : (double) taken / cap);
        if (e.getAvailableSeats() == 0) {
            detailBar.getStyleClass().add("bar-full");
        }
        detailSeats.setText(taken + " of " + cap + " taken");
        int waiting = e.getWaitingList().size();
        detailWaiting.setText(waiting == 0 ? "Nobody is waiting" : waiting + " waiting (first come, first served)");
    }

    private void updateChips() {
        int open = 0;
        int full = 0;
        int closed = 0;
        for (Event e : events) {
            switch (statusOf(e)) {
                case "OPEN":   open++;   break;
                case "FULL":   full++;   break;
                case "CLOSED": closed++; break;
                default: break;
            }
        }
        chipEvents.setText(String.valueOf(events.size()));
        chipOpen.setText(String.valueOf(open));
        chipFull.setText(String.valueOf(full));
        chipClosed.setText(String.valueOf(closed));
        chipPeople.setText(String.valueOf(people.size()));
    }

    // =====================================================================
    //  Small helpers
    // =====================================================================
    private static String statusOf(Event e) {
        return e.getState().getClass().getSimpleName().replace("State", "").toUpperCase();
    }

    private static boolean isGood(RegistrationResult r) {
        return r == RegistrationResult.REGISTERED
                || r == RegistrationResult.CANCELLED
                || r == RegistrationResult.ADDED_TO_WAITING_LIST;
    }

    private static String explain(RegistrationResult r) {
        switch (r) {
            case REGISTERED:            return "seat confirmed.";
            case ADDED_TO_WAITING_LIST: return "event is full, added to the waiting list.";
            case ALREADY_REGISTERED:    return "already has a seat.";
            case ALREADY_WAITING:       return "already on the waiting list.";
            case NOT_ELIGIBLE:          return "not allowed (policy, unknown event or date passed).";
            case EVENT_CLOSED:          return "registration is closed.";
            case CANCELLED:             return "registration cancelled.";
            case NOT_REGISTERED:        return "no confirmed registration to cancel.";
            default:                    return "";
        }
    }

    private static <S, T> TableColumn<S, T> column(String title, double width, Function<S, T> getter) {
        TableColumn<S, T> c = new TableColumn<>(title);
        c.setPrefWidth(width);
        c.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(getter.apply(d.getValue())));
        return c;
    }

    /** Makes a column take a fixed fraction of the table width, so text is not truncated. */
    private static void share(TableView<?> table, TableColumn<?, ?> col, double fraction) {
        col.prefWidthProperty().bind(table.widthProperty().multiply(fraction));
        col.setMinWidth(30);
    }

    private static Label badge(String text, String cssClass) {
        Label l = new Label(text);
        l.getStyleClass().addAll("badge", cssClass);
        return l;
    }

    private static <T extends javafx.scene.Node> T styled(T node, String cssClass) {
        node.getStyleClass().add(cssClass);
        return node;
    }

    /** Builds a two-column label/field form from alternating (label, node) arguments. */
    private static GridPane form(Object... pairs) {
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(18, 18, 8, 18));
        for (int i = 0; i < pairs.length; i += 2) {
            Label label = new Label((String) pairs[i]);
            label.setStyle("-fx-font-weight: bold;");
            javafx.scene.Node field = (javafx.scene.Node) pairs[i + 1];
            if (field instanceof Region) {
                ((Region) field).setPrefWidth(260);
            }
            grid.add(label, 0, i / 2);
            grid.add(field, 1, i / 2);
        }
        return grid;
    }

    private boolean confirm(String title, String header, GridPane content) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(header);
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.getDialogPane().getStylesheets().add(cssUrl);
        Optional<ButtonType> result = dialog.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }
}
