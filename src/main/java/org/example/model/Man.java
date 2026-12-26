package org.example.model;

public class Man extends Piece {

    public Man(Color color) {
        super(color);
    }

    @Override
    public Piece promote() {
        return new King(getColor());
    }

    @Override
    public String getSymbol() {
        return getColor() == Color.WHITE ? "w" : "b";
    }

    @Override
    public boolean isKing() {
        return false;
    }

    public int getForwardDirection() {
        return getColor().forwardDirection();
    }
}