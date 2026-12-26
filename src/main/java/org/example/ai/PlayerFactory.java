package org.example.ai;

import java.util.Scanner;

/** Фабрика игроков (паттерн Factory). */
public final class PlayerFactory {

    private PlayerFactory() {}

    public static Player createAi(String name) {
        return new RandomPlayer(name);
    }

    public static Player createHuman(Scanner scanner, String name) {
        return new ConsoleHumanPlayer(scanner, name);
    }
}