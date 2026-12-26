package org.example.model;

public enum Color {
    WHITE, BLACK;

    public Color opposite() {
        return this == WHITE ? BLACK : WHITE;
    }

    /** Направление движения простой шашки по строкам. */
    public int forwardDirection() {
        return this == WHITE ? -1 : 1;
    }

    /** Строка, на которой шашка превращается в дамку. */
    public int promotionRow() {
        return this == WHITE ? 0 : 7;
    }
}