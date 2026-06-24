package com.ticngo.ticngo;

import javafx.application.Application;

/**
 * Point d'entrée de l'application.
 * Séparé de TicNGoApp car JavaFX exige que le main ne soit pas dans
 * une classe qui étend Application quand on utilise Maven sans module-info.
 */
public class Main {
    public static void main(String[] args) {
        Application.launch(TicNGoApp.class, args);
    }
}
