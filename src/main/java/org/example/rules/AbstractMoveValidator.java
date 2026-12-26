package org.example.rules;

import org.example.model.Board;
import org.example.model.Move;

import java.util.List;
import java.util.stream.Collectors;

/** Абстрактный базовый валидатор — общие фильтры ходов. */
public abstract class AbstractMoveValidator implements MoveValidator {

    protected List<Move> filterCaptures(List<Move> moves) {
        return moves.stream().filter(Move::capture).collect(Collectors.toList());
    }

    protected List<Move> filterSimple(List<Move> moves) {
        return moves.stream().filter(m -> !m.capture()).collect(Collectors.toList());
    }

    /** Шаблонный метод: есть ли вообще ходы. */
    public boolean hasAnyMove(Board board, org.example.model.Position from) {
        return !generateMoves(board, from).isEmpty();
    }
}