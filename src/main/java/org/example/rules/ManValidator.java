package org.example.rules;

import org.example.model.*;

import java.util.ArrayList;
import java.util.List;

/** Правила для простой шашки. */
public class ManValidator extends AbstractMoveValidator {

    @Override
    public List<Move> generateMoves(Board board, Position from) {
        List<Move> result = new ArrayList<>();
        Piece piece = board.get(from);
        if (!(piece instanceof Man) || piece.isKing()) {
            return result;
        }

        int dir = ((Man) piece).getForwardDirection();

        // Простые ходы: 1 клетка по диагонали вперёд
        for (int dc : new int[]{-1, 1}) {
            Position target = new Position(from.row() + dir, from.col() + dc);
            if (target.isValid() && board.get(target) == null) {
                result.add(new Move(List.of(from, target), false));
            }
        }

        // Взятие: 2 клетки по диагонали (вперёд и назад)
        for (int dr : new int[]{dir, -dir}) {
            for (int dc : new int[]{-1, 1}) {
                Position mid = new Position(from.row() + dr, from.col() + dc);
                Position land = new Position(from.row() + 2 * dr, from.col() + 2 * dc);
                if (!land.isValid()) continue;
                Piece midPiece = board.get(mid);
                if (midPiece != null && midPiece.getColor() != piece.getColor()
                        && board.get(land) == null) {
                    result.add(new Move(List.of(from, land), true));
                }
            }
        }

        return result;
    }

    @Override
    public List<Move> generateAllMoves(Board board, Color color) {
        List<Move> all = new ArrayList<>();
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Position p = new Position(r, c);
                Piece piece = board.get(p);
                if (piece != null && piece.getColor() == color) {
                    MoveValidator v = piece.isKing() ? new KingValidator() : this;
                    all.addAll(v.generateMoves(board, p));
                }
            }
        }
        return all;
    }
}