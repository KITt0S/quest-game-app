package com.funnubunny.app.command.commands.collectgear;

import com.funnubunny.app.command.commands.GameCommand;

public class CollectGearCommand implements GameCommand {
    private final long id;

    public CollectGearCommand(long id) {
        this.id = id;
    }

    public long getId() {
        return id;
    }
}
