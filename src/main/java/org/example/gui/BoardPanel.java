package org.example.gui;

import org.example.model.Board;
import org.example.model.Color;
import org.example.model.Piece;
import org.example.model.Position;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class BoardPanel extends JPanel {
    private static final int CELL_SIZE = 80;

    private Board board;
    private Position selected;
    private Color currentTurn = Color.WHITE;
    private final MoveListener moveListener;

    public interface MoveListener {
        void onMoveSelected(Position from, Position to);
    }

    public BoardPanel(Board board, MoveListener listener) {
        this.board = board;
        this.moveListener = listener;
        setPreferredSize(new Dimension(8 * CELL_SIZE, 8 * CELL_SIZE));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int col = e.getX() / CELL_SIZE;
                int row = e.getY() / CELL_SIZE;
                if (row < 0 || row >= 8 || col < 0 || col >= 8) return;

                Position clicked = new Position(row, col);

                if (selected == null) {
                    Piece p = board.get(clicked);
                    if (p != null && p.getColor() == currentTurn) {
                        selected = clicked;
                        repaint();
                    }
                } else {
                    Position from = selected;
                    selected = null;
                    repaint();
                    moveListener.onMoveSelected(from, clicked);
                }
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        // Клетки
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                int x = c * CELL_SIZE;
                int y = r * CELL_SIZE;
                boolean dark = (r + c) % 2 == 1;
                g2.setColor(dark ? new java.awt.Color(139, 69, 19)
                        : new java.awt.Color(245, 222, 179));
                g2.fillRect(x, y, CELL_SIZE, CELL_SIZE);
            }
        }

        // Фигуры
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece p = board.get(r, c);
                if (p == null) continue;

                int cx = c * CELL_SIZE + CELL_SIZE / 2;
                int cy = r * CELL_SIZE + CELL_SIZE / 2;
                int radius = CELL_SIZE / 2 - 10;

                g2.setColor(p.getColor() == Color.WHITE
                        ? java.awt.Color.WHITE
                        : java.awt.Color.BLACK);
                g2.fillOval(cx - radius, cy - radius, radius * 2, radius * 2);

                g2.setColor(p.getColor() == Color.WHITE
                        ? java.awt.Color.BLACK
                        : java.awt.Color.WHITE);
                g2.drawOval(cx - radius, cy - radius, radius * 2, radius * 2);

                if (p.isKing()) {
                    g2.drawString("♔", cx - 8, cy + 6);
                }
            }
        }

        // Подсветка выбранной клетки
        if (selected != null) {
            g2.setColor(new java.awt.Color(255, 255, 0, 120));
            g2.fillRect(selected.col() * CELL_SIZE,
                    selected.row() * CELL_SIZE,
                    CELL_SIZE, CELL_SIZE);
        }
    }

    public void updateBoard(Board newBoard) {
        this.board = newBoard;
        repaint();
    }

    public void setCurrentTurn(Color color) {
        this.currentTurn = color;
    }
}