package com.funnubunny.app.command.commands.isenoughgears;

import com.funnubunny.app.command.commands.GameAnswer;

public class IsEnoughGearsAnswer implements GameAnswer {
    private final boolean enoughGears;

    public IsEnoughGearsAnswer(boolean enoughGears) {
        this.enoughGears = enoughGears;
    }

    public boolean isEnoughGears() {
        return enoughGears;
    }
}
