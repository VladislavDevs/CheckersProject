package org.example.ai;

import org.example.model.Board;
import org.example.model.Color;
import org.example.model.Move;

public interface Player {
    Move chooseMove(Board board, Color color);
    String getName();
}