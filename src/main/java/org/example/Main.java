package org.example;

import org.example.ai.Player;
import org.example.ai.PlayerFactory;
import org.example.gui.CheckersGUI;

import javax.swing.SwingUtilities;
import java.util.InputMismatchException;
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

        String choice = readLine(scanner);
        return switch (choice) {
            case "1", "console" -> "console";
            case "2", "gui"     -> "gui";
            default -> failChoice(choice);
        };
    }

    private static String askMode(Scanner scanner) {
        System.out.println();
        System.out.println("Выберите режим:");
        System.out.println("  1) demo     — компьютер против компьютера");
        System.out.println("  2) play     — человек против компьютера");
        System.out.println("  3) hotseat  — два игрока за одним компьютером");
        System.out.print("Ваш выбор [1-3]: ");

        String choice = readLine(scanner);
        return switch (choice) {
            case "1", "demo"    -> "demo";
            case "2", "play"    -> "play";
            case "3", "hotseat" -> "hotseat";
            default -> failChoice(choice);
        };
    }

    // ---------- Чтение строки из консоли с обработкой исключений ----------

    private static String readLine(Scanner scanner) {
        try {
            return scanner.nextLine().trim();
        } catch (IllegalStateException e) {
            // Scanner закрыт или поток недоступен
            System.err.println("Не удалось прочитать ввод: " + e.getMessage());
            System.exit(1);
            return null;
        } catch (InputMismatchException e) {
            // На случай, если scanner переключён в другой режим
            System.err.println("Неожиданный формат ввода: " + e.getMessage());
            scanner.nextLine(); // сброс буфера
            return "";
        } finally {
            System.out.flush();
        }
    }

    private static String failChoice(String choice) {
        System.err.println("Неверный выбор: " + choice);
        System.exit(1);
        return null;
    }

    // ---------- Запуск консольной версии ----------

    private static void runConsole(Scanner scanner, String mode) {
        Player white;
        Player black;

        switch (mode.toLowerCase()) {
            case "demo" -> {
                white = PlayerFactory.createAi("Белые AI");
                black = PlayerFactory.createAi("Чёрные AI");
            }
            case "hotseat" -> {
                white = PlayerFactory.createHuman(scanner, "Игрок 1 (белые)");
                black = PlayerFactory.createHuman(scanner, "Игрок 2 (чёрные)");
            }
            default -> {
                white = PlayerFactory.createHuman(scanner, "Человек");
                black = PlayerFactory.createAi("Компьютер");
            }
        }

        Game game = new Game(white, black);
        game.play();
    }

    // ---------- Запуск графической версии ----------

    private static void runGui(String mode) {
        SwingUtilities.invokeLater(() -> new CheckersGUI(mode));
    }
}