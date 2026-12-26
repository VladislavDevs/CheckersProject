package org.example;

import org.example.ai.Player;
import org.example.model.Board;
import org.example.model.Color;
import org.example.model.Move;
import org.example.rules.GameRules;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Основной цикл игры. Использует:
 *  - паттерн Observer (список слушателей событий);
 *  - паттерн Command (объект Move описывает ход);
 *  - лямбда-выражения для слушателей.
 */
public class Game {

    private static final int MAX_TURNS = 200;

    private final Board board;
    private final Player white;
    private final Player black;
    private final List<Move> history = new ArrayList<>();
    private final List<Consumer<String>> listeners = new ArrayList<>();
    private Color currentTurn = Color.WHITE;

    public Game(Player white, Player black) {
        this.white = white;
        this.black = black;
        this.board = new Board();
    }

    public void addListener(Consumer<String> listener) {
        listeners.add(listener);
    }

    public Board getBoard() {
        return board;
    }

    private void emit(String event) {
        listeners.forEach(l -> l.accept(event));
    }

    public void play() {
        emit("Игра началась: " + LocalDateTime.now());
        int turn = 0;

        while (turn++ < MAX_TURNS) {
            board.print();

            List<Move> legal = GameRules.getLegalMoves(board, currentTurn);
            if (legal.isEmpty()) {
                announceWinner(currentTurn.opposite());
                return;
            }

            Player player = (currentTurn == Color.WHITE) ? white : black;
            System.out.println("Ход: " + currentTurn + " (" + player.getName() + ")");

            Move move = player.chooseMove(board, currentTurn);
            if (move == null) {
                emit(player.getName() + " сдался(ась). Победитель: " + player.getName());
                return;
            }

            GameRules.applyMove(board, move);
            history.add(move);
            emit("Ход " + history.size() + ": " + currentTurn + " " + move);

            currentTurn = currentTurn.opposite();
        }

        emit("Достигнут лимит ходов. Ничья.");
    }

    private void announceWinner(Color winner) {
        String msg = "Победитель: " + winner;
        emit(msg);
        System.out.println(msg);
    }

    public List<Move> getHistory() {
        return history;
    }
}