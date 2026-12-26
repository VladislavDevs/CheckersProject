package org.example.rules;

import org.example.model.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Правила игры:
 *  - обязательное взятие;
 *  - многоходовое взятие (одна цепочка = один ход);
 *  - превращение шашки в дамку;
 *  - турецкий удар исключён (снятая фигура удалена с копии доски).
 */
public final class GameRules {

    private GameRules() {}

    public static List<Move> getLegalMoves(Board board, Color color) {
        List<Move> captures = new ArrayList<>();
        List<Move> simples  = new ArrayList<>();

        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Position p = new Position(r, c);
                Piece piece = board.get(p);
                if (piece == null || piece.getColor() != color) continue;

                MoveValidator v = piece.isKing() ? new KingValidator() : new ManValidator();
                for (Move m : v.generateMoves(board, p)) {
                    if (m.capture()) {
                        expandCaptures(board, m, captures);
                    } else {
                        simples.add(m);
                    }
                }
            }
        }
        return captures.isEmpty() ? simples : captures;
    }

    /**
     * Рекурсивно достраивает цепочку взятий до максимума.
     * Ведётся на копии доски, что автоматически исключает турецкий удар
     * (снятая фигура уже отсутствует).
     */
    private static void expandCaptures(Board board, Move partial, List<Move> result) {
        Board copy = board.copy();
        List<Position> path = partial.path();

        // при рекурсии "from" — это последняя точка, куда встала фигура,
        // а не клетка, с которой начиналась вся цепочка
        Position from = path.get(path.size() - 2);
        Position to   = path.getLast();

        Piece piece = copy.get(from);

        copy.set(from, null);
        removeCapturedBetween(copy, from, to);

        // превращение в дамку в процессе цепочки
        if (to.row() == piece.getColor().promotionRow() && !piece.isKing()) {
            piece = piece.promote();
        }
        copy.set(to, piece);

        MoveValidator v = piece.isKing() ? new KingValidator() : new ManValidator();
        boolean extended = false;

        for (Move next : v.generateMoves(copy, to)) {
            if (!next.capture()) continue;
            extended = true;
            List<Position> newPath = new ArrayList<>(path);
            newPath.add(next.getTo());
            expandCaptures(copy, new Move(newPath, true), result);
        }

        if (!extended) result.add(partial);
    }


    private static void removeCapturedBetween(Board board, Position a, Position b) {
        int dr = Integer.signum(b.row() - a.row());
        int dc = Integer.signum(b.col() - a.col());
        int r = a.row() + dr;
        int c = a.col() + dc;
        while (r != b.row() || c != b.col()) {
            Position p = new Position(r, c);
            if (board.get(p) != null) {
                board.set(p, null);
                return;
            }
            r += dr;
            c += dc;
        }
    }

    public static boolean isValidMove(Board board, Color color, Move move) {
        for (Move m : getLegalMoves(board, color)) {
            if (m.capture() == move.capture() && samePath(m, move)) return true;
        }
        return false;
    }

    private static boolean samePath(Move a, Move b) {
        if (a.path().size() != b.path().size()) return false;
        for (int i = 0; i < a.path().size(); i++) {
            if (!a.path().get(i).equals(b.path().get(i))) return false;
        }
        return true;
    }

    public static void applyMove(Board board, Move move) {
        Piece piece = board.get(move.getFrom());
        if (piece == null) {
            throw new IllegalStateException("На исходной клетке нет фигуры: " + move.getFrom());
        }
        board.set(move.getFrom(), null);

        if (move.capture()) {
            List<Position> path = move.path();
            for (int i = 0; i < path.size() - 1; i++) {
                Position a = path.get(i);
                Position b = path.get(i + 1);
                removeCapturedBetween(board, a, b);
                if (b.row() == piece.getColor().promotionRow() && !piece.isKing()) {
                    piece = piece.promote();
                }
            }
        }

        Position dest = move.getTo();
        if (dest.row() == piece.getColor().promotionRow() && !piece.isKing()) {
            piece = piece.promote();
        }
        board.set(dest, piece);
    }
}