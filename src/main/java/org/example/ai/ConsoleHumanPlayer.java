package org.example.ai;

import org.example.model.Board;
import org.example.model.Color;
import org.example.model.Move;
import org.example.model.Position;
import org.example.rules.GameRules;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Человеческий игрок через консоль.
 * Ввод: c3-d4 (простой ход), c3xe5 (одиночное взятие), c3xe5xg7 (цепочка).
 * Команда 'exit' — сдаться.
 */
public class ConsoleHumanPlayer extends AbstractHumanPlayer {

    private final Scanner scanner;

    public ConsoleHumanPlayer(Scanner scanner, String name) {
        super(name);
        this.scanner = scanner;
    }

    @Override
    public Move chooseMove(Board board, Color color) {
        List<Move> legal = GameRules.getLegalMoves(board, color);
        System.out.println("Доступные ходы: " + legal);

        while (true) {
            System.out.print("Введите ход (или 'exit'): ");
            String line = scanner.nextLine();
            if (line == null || line.isBlank()) continue;
            line = line.trim();

            if (line.equalsIgnoreCase("exit") || line.equalsIgnoreCase("quit")) {
                return null;
            }

            try {
                Move move = parseMove(line);
                if (GameRules.isValidMove(board, color, move)) {
                    return move;
                }
                System.out.println("Недопустимый ход. Попробуйте снова.");
            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка ввода: " + e.getMessage());
            }
        }
    }

    private Move parseMove(String input) {
        String lower = input.toLowerCase();
        boolean capture;
        String[] parts;

        if (lower.contains("x")) {
            capture = true;
            parts = lower.split("x");
        } else if (lower.contains("-")) {
            capture = false;
            parts = lower.split("-");
        } else {
            throw new IllegalArgumentException("Разделитель '-' или 'x' не найден");
        }

        if (parts.length < 2) {
            throw new IllegalArgumentException("Нужно минимум 2 позиции");
        }

        List<Position> path = new ArrayList<>();
        for (String p : parts) {
            path.add(Position.parse(p.trim()));
        }
        return new Move(path, capture);
    }
}