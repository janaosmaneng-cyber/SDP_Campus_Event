package com.mycompany.campusevent;

/**
 * Launcher for the JavaFX window. It is a separate class that does NOT extend
 * Application, which avoids the "JavaFX runtime components are missing" error
 * when the project is started from an IDE with JavaFX on the classpath.
 */
public class GuiLauncher {

    public static void main(String[] args) {
        CampusEventApp.main(args);
    }
}
