package org.example.rules;

import org.example.model.Board;
import org.example.model.Color;
import org.example.model.Move;
import org.example.model.Position;

import java.util.List;

public interface MoveValidator {
    List<Move> generateMoves(Board board, Position from);
    List<Move> generateAllMoves(Board board, Color color);
}