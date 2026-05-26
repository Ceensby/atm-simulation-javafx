package com.atm;

/**
 * Plain Java entry point.
 * Separating this from App (which extends javafx.application.Application)
 * avoids classpath/module issues when running via Maven or a plain JAR.
 */
public class Launcher {
    public static void main(String[] args) {
        App.main(args);
    }
}
