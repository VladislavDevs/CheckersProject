package org.example;

import org.example.ai.Player;
import org.example.ai.PlayerFactory;
import org.example.gui.CheckersGUI;

import javax.swing.SwingUtilities;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        // Если переданы аргументы — меню пропускаем
        String graphics = args.length >= 1 ? args[0] : null;
        String mode     = args.length >= 2 ? args[1] : null;

        Scanner scanner = new Scanner(System.in);

        if (graphics == null) {
            graphics = askGraphics(scanner);
        }
        if (mode == null) {
            mode = askMode(scanner);
        }

        switch (graphics.toLowerCase()) {
            case "console" -> runConsole(scanner, mode);
            case "gui"     -> runGui(mode);
            default -> {
                System.err.println("Неизвестная графика: " + graphics);
                System.err.println("Ожидается: console | gui");
                System.exit(1);
            }
        }
    }

    // ---------- Консольное меню ----------

    private static String askGraphics(Scanner scanner) {
        System.out.println("=== Шашки ===");
        System.out.println("Выберите графику:");
        System.out.println("  1) Консоль");
        System.out.println("  2) Графика (Swing)");
        System.out.print("Ваш выбор [1-2]: ");

        String choice = scanner.nextLine().trim();
        return switch (choice) {
            case "1", "console" -> "console";
            case "2", "gui"     -> "gui";
            default -> {
                System.err.println("Неверный выбор: " + choice);
                System.exit(1);
                yield null;
            }
        };
    }

    private static String askMode(Scanner scanner) {
        System.out.println();
        System.out.println("Выберите режим:");
        System.out.println("  1) demo — компьютер против компьютера");
        System.out.println("  2) play — человек против компьютера");
        System.out.print("Ваш выбор [1-2]: ");

        String choice = scanner.nextLine().trim();
        return switch (choice) {
            case "1", "demo" -> "demo";
            case "2", "play" -> "play";
            default -> {
                System.err.println("Неверный выбор: " + choice);
                System.exit(1);
                yield null;
            }
        };
    }

    // ---------- Запуск консольной версии ----------

    private static void runConsole(Scanner scanner, String mode) {
        Player white;
        Player black;

        if ("demo".equalsIgnoreCase(mode)) {
            white = PlayerFactory.createAi("Белые AI");
            black = PlayerFactory.createAi("Чёрные AI");
        } else {
            white = PlayerFactory.createHuman(scanner, "Человек");
            black = PlayerFactory.createAi("Компьютер");
        }

        Game game = new Game(white, black);
        game.play();
    }

    // ---------- Запуск графической версии ----------

    private static void runGui(String mode) {
        // Swing нужно запускать в EDT
        SwingUtilities.invokeLater(() -> new CheckersGUI(mode));
    }
}