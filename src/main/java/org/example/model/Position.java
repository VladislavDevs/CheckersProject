package org.example.model;

public record Position(int row, int col) {

    public boolean isValid() {
        return row >= 0 && row < 8 && col >= 0 && col < 8;
    }

    public static Position parse(String s) {
        if (s == null || s.length() != 2) {
            throw new IllegalArgumentException("Некорректная позиция: " + s);
        }
        int c = s.charAt(0) - 'a';
        int r = 8 - Character.getNumericValue(s.charAt(1));
        Position p = new Position(r, c);
        if (!p.isValid()) {
            throw new IllegalArgumentException("Позиция вне доски: " + s);
        }
        return p;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Position(int row1, int col1))) return false;
        return row == row1 && col == col1;
    }

    @Override
    public String toString() {
        return "" + (char) ('a' + col) + (8 - row);
    }
}