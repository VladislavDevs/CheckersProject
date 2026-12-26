package org.example.rules;

import org.example.model.*;

import java.util.ArrayList;
import java.util.List;

/** Правила для дамки — наследует ManValidator (глубина иерархии валидаторов ≥ 3). */
public class KingValidator extends ManValidator {

    @Override
    public List<Move> generateMoves(Board board, Position from) {
        List<Move> result = new ArrayList<>();
        Piece piece = board.get(from);
        if (piece == null) return result;

        // Простые ходы дамки — на любое расстояние по диагонали
        for (int dr : new int[]{-1, 1}) {
            for (int dc : new int[]{-1, 1}) {
                for (int step = 1; step < 8; step++) {
                    Position p = new Position(from.row() + dr * step,
                            from.col() + dc * step);
                    if (!p.isValid()) break;
                    if (board.get(p) == null) {
                        result.add(new Move(List.of(from, p), false));
                    } else {
                        break;
                    }
                }
            }
        }

        // Взятие дамкой: перепрыгивает врага на любое расстояние за ним
        for (int dr : new int[]{-1, 1}) {
            for (int dc : new int[]{-1, 1}) {
                Position enemy = findFirstPiece(board, from, dr, dc);
                if (enemy == null) continue;
                Piece enemyPiece = board.get(enemy);
                if (enemyPiece.getColor() == piece.getColor()) continue;

                // Свободные клетки за врагом — варианты посадки
                int r = enemy.row() + dr;
                int c = enemy.col() + dc;
                while (new Position(r, c).isValid()) {
                    Position land = new Position(r, c);
                    if (board.get(land) != null) break;
                    result.add(new Move(List.of(from, land), true));
                    r += dr;
                    c += dc;
                }
            }
        }

        return result;
    }

    private Position findFirstPiece(Board board, Position from, int dr, int dc) {
        int r = from.row() + dr;
        int c = from.col() + dc;
        while (new Position(r, c).isValid()) {
            Position p = new Position(r, c);
            if (board.get(p) != null) return p;
            r += dr;
            c += dc;
        }
        return null;
    }
}