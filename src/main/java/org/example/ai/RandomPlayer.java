package org.example.ai;

import org.example.model.Board;
import org.example.model.Color;
import org.example.model.Move;
import org.example.rules.GameRules;

import java.util.List;
import java.util.Random;

/** Стратегия: случайный выбор из легальных ходов. */
public class RandomPlayer extends AbstractAiPlayer {

    private final Random random = new Random();

    public RandomPlayer(String name) {
        super(name);
    }

    @Override
    public Move chooseMove(Board board, Color color) {
        List<Move> legal = GameRules.getLegalMoves(board, color);
        if (legal.isEmpty()) return null;
        return legal.get(random.nextInt(legal.size()));
    }
}