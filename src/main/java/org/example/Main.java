package org.example;

import org.example.ai.Player;
import org.example.ai.PlayerFactory;

import java.util.Scanner;

/**
 * Точка входа. Принимает режим через аргументы командной строки:
 *   demo — AI vs AI (случайный компьютер)
 *   ai — человек против компьютера
 *   pvp — два пользователя
 */
public class Main {

    private static final String MODE_DEMO = "demo";
    private static final String MODE_AI   = "ai";
    private static final String MODE_PVP  = "pvp";

    public static void main(String[] args) {
        String mode = args.length > 0 ? args[0] : MODE_DEMO;

        try (Scanner scanner = new Scanner(System.in)) {
            switch (mode.toLowerCase()) {
                case MODE_DEMO:
                    runDemo();
                    break;
                case MODE_AI:
                    runHumanVsComputer(scanner);
                    break;
                case MODE_PVP:
                    runPlayerVsPlayer(scanner);
                    break;
                default:
                    System.err.println("Неизвестный режим: " + mode);
                    printUsage();
                    System.exit(2);
            }
        } catch (Exception e) {
            System.err.println("Ошибка: " + e.getMessage());
            e.printStackTrace();
        } finally {
            System.out.println("Сессия игры завершена.");
        }
    }

    private static void printUsage() {
        System.out.println("Использование: java checkers.Main [demo|ai|pvp]");
    }

    private static void runDemo() {
        Player white = PlayerFactory.createAi("Белый-ИИ");
        Player black = PlayerFactory.createAi("Чёрный-ИИ");
        new Game(white, black).play();
    }

    private static void runHumanVsComputer(Scanner scanner) {
        Player white = PlayerFactory.createHuman(scanner, "Человек");
        Player black = PlayerFactory.createAi("Компьютер");
        new Game(white, black).play();
    }

    private static void runPlayerVsPlayer(Scanner scanner) {
        Player white = PlayerFactory.createHuman(scanner, "Игрок-1 (Белые)");
        Player black = PlayerFactory.createHuman(scanner, "Игрок-2 (Чёрные)");
        new Game(white, black).play();
    }
}