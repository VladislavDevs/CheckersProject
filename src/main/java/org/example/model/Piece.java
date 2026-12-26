package org.example.model;

/** Абстрактный базовый класс для всех фигур. */
public abstract class Piece {

    private final Color color;

    protected Piece(Color color) {
        this.color = color;
    }

    public Color getColor() {
        return color;
    }

    public abstract Piece promote();

    public abstract String getSymbol();

    public abstract boolean isKing();
}