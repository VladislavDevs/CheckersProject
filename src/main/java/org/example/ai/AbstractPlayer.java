package org.example.ai;

public abstract class AbstractPlayer implements Player {

    protected final String name;

    protected AbstractPlayer(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }
}