package org.example.gui;

import org.example.Game;
import org.example.ai.Player;
import org.example.ai.PlayerFactory;
import org.example.model.Board;
import org.example.model.Color;
import org.example.model.Move;
import org.example.model.Position;
import org.example.rules.GameRules;

import javax.swing.*;
import java.awt.BorderLayout;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public class CheckersGUI {

    /** Режимы игры. */
    public enum GameMode { DEMO, VS_AI, HOTSEAT }

    private static final DateTimeFormatter TIME_FMT =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    private final Game game;
    private final BoardPanel boardPanel;
    private final JFrame frame;
    private final JLabel statusLabel;
    private final JTextArea logArea;
    private final StringBuilder moveLog = new StringBuilder();

    private final GameMode gameMode;
    private Color currentTurn = Color.WHITE;

    /** Конструктор по умолчанию — play (человек vs компьютер). */
    public CheckersGUI() {
        this("play");
    }

    public CheckersGUI(String mode) {
        this.gameMode = parseMode(mode);

        Player white;
        Player black;
        switch (gameMode) {
            case DEMO -> {
                white = PlayerFactory.createAi("Белые AI");
                black = PlayerFactory.createAi("Чёрные AI");
            }
            case HOTSEAT -> {
                white = PlayerFactory.createHuman(new Scanner(System.in), "Игрок 1 (белые)");
                black = PlayerFactory.createHuman(new Scanner(System.in), "Игрок 2 (чёрные)");
            }
            default -> { // VS_AI
                white = PlayerFactory.createHuman(new Scanner(System.in), "Человек");
                black = PlayerFactory.createAi("Чёрные AI");
            }
        }

        this.game = new Game(white, black);

        this.boardPanel = new BoardPanel(game.getBoard(), this::handleBoardClick);
        boardPanel.setCurrentTurn(currentTurn);

        this.statusLabel = new JLabel("Ход: " + currentTurn);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        this.logArea = new JTextArea(6, 30);
        logArea.setEditable(false);
        logArea.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 12));
        JScrollPane logScroll = new JScrollPane(logArea);

        this.frame = new JFrame(buildTitle());
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());
        frame.add(boardPanel, BorderLayout.CENTER);
        frame.add(statusLabel, BorderLayout.NORTH);
        frame.add(logScroll, BorderLayout.SOUTH);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        appendLog("Партия начата. Режим: " + gameMode);

        // В demo-режиме сразу запускаем AI
        if (gameMode == GameMode.DEMO) {
            SwingUtilities.invokeLater(this::doAiTurn);
        }
    }

    private GameMode parseMode(String mode) {
        if (mode == null) return GameMode.VS_AI;
        return switch (mode.toLowerCase()) {
            case "demo"    -> GameMode.DEMO;
            case "hotseat" -> GameMode.HOTSEAT;
            default        -> GameMode.VS_AI;
        };
    }

    private String buildTitle() {
        return switch (gameMode) {
            case DEMO    -> "Шашки — AI vs AI";
            case HOTSEAT -> "Шашки — два игрока";
            default      -> "Шашки — человек vs компьютер";
        };
    }

    // ---------- Обработка клика ----------

    private void handleBoardClick(Position from, Position to) {
        // В demo клики игнорируем
        if (gameMode == GameMode.DEMO) return;

        // В VS_AI человек играет только белыми
        if (gameMode == GameMode.VS_AI && currentTurn != Color.WHITE) return;

        // В HOTSEAT клики принимаются для обоих цветов
        tryApplyMove(from, to);
    }

    private void tryApplyMove(Position from, Position to) {
        Board board = game.getBoard();
        List<Move> legal = GameRules.getLegalMoves(board, currentTurn);

        Move chosen = null;
        for (Move m : legal) {
            if (m.getFrom().equals(from) && m.getTo().equals(to)) {
                chosen = m;
                break;
            }
        }

        if (chosen == null) {
            if (gameMode != GameMode.DEMO) {
                JOptionPane.showMessageDialog(frame, "Недопустимый ход!");
            }
            return;
        }

        try {
            GameRules.applyMove(board, chosen);
        } catch (IllegalArgumentException | IllegalStateException e) {
            // Защита от неожиданных состояний правил
            JOptionPane.showMessageDialog(frame,
                    "Ошибка применения хода: " + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            appendLog("Ошибка хода: " + e.getMessage());
            return;
        } finally {
            boardPanel.updateBoard(board);
        }

        appendLog(formatMove(chosen));
        switchTurn();
    }

    // ---------- Ход AI ----------

    private void doAiTurn() {
        Board board = game.getBoard();
        List<Move> legal = GameRules.getLegalMoves(board, currentTurn);
        if (legal.isEmpty()) {
            finishGame();
            return;
        }

        Player ai = PlayerFactory.createAi("AI");
        Move move = ai.chooseMove(board, currentTurn);
        if (move == null) {
            finishGame();
            return;
        }

        GameRules.applyMove(board, move);
        boardPanel.updateBoard(board);
        appendLog(formatMove(move));
        switchTurn();
    }

    // ---------- Смена хода ----------

    private void switchTurn() {
        currentTurn = (currentTurn == Color.WHITE) ? Color.BLACK : Color.WHITE;
        boardPanel.setCurrentTurn(currentTurn);
        statusLabel.setText("Ход: " + currentTurn);

        // Проверка: есть ли у нового игрока ходы?
        List<Move> next = GameRules.getLegalMoves(game.getBoard(), currentTurn);
        if (next.isEmpty()) {
            finishGame();
            return;
        }

        boolean aiTurn = (gameMode == GameMode.DEMO)
                || (gameMode == GameMode.VS_AI && currentTurn == Color.BLACK);

        if (aiTurn) {
            Timer t = new Timer(500, e -> doAiTurn());
            t.setRepeats(false);
            t.start();
        }
    }

    private void finishGame() {
        Color winner = (currentTurn == Color.WHITE) ? Color.BLACK : Color.WHITE;
        statusLabel.setText("Игра окончена. Победитель: " + winner);
        appendLog("Победитель: " + winner);
        JOptionPane.showMessageDialog(
                frame,
                "Победитель: " + winner,
                "Игра окончена",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // ---------- Лог (StringBuilder + LocalDateTime) ----------

    private void appendLog(String message) {
        String time = LocalDateTime.now().format(TIME_FMT);
        moveLog.append('[').append(time).append("] ")
                .append(message).append(System.lineSeparator());
        logArea.setText(moveLog.toString());
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    private String formatMove(Move move) {
        return currentTurn + ": "
                + move.getFrom().row() + "," + move.getFrom().col()
                + " -> "
                + move.getTo().row() + "," + move.getTo().col()
                + (move.capture() ? " (взятие)" : "");
    }

    public static void main(String[] args) {
        String mode = args.length > 0 ? args[0] : "play";
        SwingUtilities.invokeLater(() -> new CheckersGUI(mode));
    }
}