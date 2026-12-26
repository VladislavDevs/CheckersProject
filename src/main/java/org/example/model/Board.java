package org.example.model;

public class Board {

    private final Piece[][] cells;

    private Board(boolean empty) {
        this.cells = new Piece[8][8];
    }

    public Board() {
        this.cells = new Piece[8][8];
        setupInitial();
    }

    private void setupInitial() {
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 8; c++) {
                if ((r + c) % 2 == 1) cells[r][c] = new Man(Color.BLACK);
            }
        }
        for (int r = 5; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                if ((r + c) % 2 == 1) cells[r][c] = new Man(Color.WHITE);
            }
        }
    }

    public Piece get(Position p) {
        if (!p.isValid()) return null;
        return cells[p.row()][p.col()];
    }

    public Piece get(int row, int col) {       // перегрузка
        return get(new Position(row, col));
    }

    public void set(Position p, Piece piece) {
        if (p.isValid()) cells[p.row()][p.col()] = piece;
    }

    public Board copy() {
        Board copy = new Board(true);
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece p = cells[r][c];
                if (p != null) {
                    copy.cells[r][c] = p.isKing()
                            ? new King(p.getColor())
                            : new Man(p.getColor());
                }
            }
        }
        return copy;
    }

    public int countPieces(Color color) {
        int n = 0;
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece p = cells[r][c];
                if (p != null && p.getColor() == color) n++;
            }
        }
        return n;
    }

    public String render() {
        StringBuilder sb = new StringBuilder();
        sb.append("   a b c d e f g h\n");
        for (int r = 0; r < 8; r++) {
            sb.append(8 - r).append("  ");
            for (int c = 0; c < 8; c++) {
                if ((r + c) % 2 == 1) {
                    Piece p = cells[r][c];
                    sb.append(p == null ? "." : p.getSymbol()).append(" ");
                } else {
                    sb.append("  ");
                }
            }
            sb.append(" ").append(8 - r).append("\n");
        }
        sb.append("   a b c d e f g h\n");
        return sb.toString();
    }

    public void print() {
        System.out.print(render());
    }
}