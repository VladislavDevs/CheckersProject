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
import java.util.List;
import java.util.Scanner;

public class CheckersGUI {

    private final Game game;
    private final BoardPanel boardPanel;
    private final JFrame frame;
    private final JLabel statusLabel;

    /** Цвет, за который играет человек. null — режим AI vs AI. */
    private final Color humanColor;

    private Color currentTurn = Color.WHITE;

    /** Конструктор по умолчанию — play (человек vs компьютер). */
    public CheckersGUI() {
        this("play");
    }

    public CheckersGUI(String mode) {
        boolean demo = "demo".equalsIgnoreCase(mode);

        Player white = demo
                ? PlayerFactory.createAi("Белые AI")
                : PlayerFactory.createHuman(new Scanner(System.in), "Человек");
        Player black = PlayerFactory.createAi("Чёрные AI");

        this.game = new Game(white, black);
        this.humanColor = demo ? null : Color.WHITE;

        this.boardPanel = new BoardPanel(game.getBoard(), this::handleBoardClick);
        boardPanel.setCurrentTurn(currentTurn);

        this.statusLabel = new JLabel("Ход: " + currentTurn);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        this.frame = new JFrame("Шашки" + (demo ? " — AI vs AI" : ""));
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new java.awt.BorderLayout());
        frame.add(boardPanel, java.awt.BorderLayout.CENTER);
        frame.add(statusLabel, java.awt.BorderLayout.SOUTH);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        // В demo-режиме сразу запускаем AI
        if (demo) {
            SwingUtilities.invokeLater(this::doAiTurn);
        }
    }

    // ---------- Обработка клика ----------

    private void handleBoardClick(Position from, Position to) {
        // Клики принимаем только если сейчас ход человека
        if (humanColor == null || currentTurn != humanColor) return;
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
            if (humanColor != null) {
                JOptionPane.showMessageDialog(frame, "Недопустимый ход!");
            }
            return;
        }

        GameRules.applyMove(board, chosen);
        boardPanel.updateBoard(board);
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

        // Если ход должен делать AI — запускаем с задержкой, чтобы было видно
        if (humanColor == null || currentTurn != humanColor) {
            Timer t = new Timer(500, e -> doAiTurn());
            t.setRepeats(false);
            t.start();
        }
    }

    private void finishGame() {
        Color winner = (currentTurn == Color.WHITE) ? Color.BLACK : Color.WHITE;
        statusLabel.setText("Игра окончена. Победитель: " + winner);
        JOptionPane.showMessageDialog(
                frame,
                "Победитель: " + winner,
                "Игра окончена",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    public static void main(String[] args) {
        String mode = args.length > 0 ? args[0] : "play";
        SwingUtilities.invokeLater(() -> new CheckersGUI(mode));
    }
}