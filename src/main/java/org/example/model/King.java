package org.example.model;

/** Дамка — наследник Man, глубина иерархии 3 (Object → Piece → Man → King). */
public class King extends Man {

    public King(Color color) {
        super(color);
    }

    @Override
    public Piece promote() {
        return this;
    }

    @Override
    public String getSymbol() {
        return getColor() == Color.WHITE ? "W" : "B";
    }

    @Override
    public boolean isKing() {
        return true;
    }
}