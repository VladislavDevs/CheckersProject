package org.example.model;

import java.util.List;

/**
 * Ход-команда (паттерн Command). path:
 * - [from, to]              для простого хода или одиночного взятия;
 * - [from, mid1, ..., to]   для многоходового взятия.
 */
public record Move(List<Position> path, boolean capture) {

    public Move(Position from, Position to, boolean capture) {
        this(List.of(from, to), capture);
    }

    public Move(List<Position> path, boolean capture) {
        if (path == null || path.size() < 2) {
            throw new IllegalArgumentException("Путь хода должен содержать минимум 2 позиции");
        }
        this.path = List.copyOf(path);
        this.capture = capture;
    }

    public Position getFrom() {
        return path.getFirst();
    }

    public Position getTo() {
        return path.getLast();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < path.size(); i++) {
            if (i > 0) sb.append(capture ? "x" : "-");
            sb.append(path.get(i));
        }
        return sb.toString();
    }
}