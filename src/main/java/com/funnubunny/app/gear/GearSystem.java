package com.funnubunny.app.gear;

import com.funnubunny.app.command.CommandBus;
import com.funnubunny.app.command.commands.GameAnswer;
import com.funnubunny.app.command.commands.VoidAnswer;
import com.funnubunny.app.command.commands.collectgear.CollectGearCommand;
import com.funnubunny.app.command.commands.isenoughgears.IsEnoughGearsAnswer;
import com.funnubunny.app.command.commands.isenoughgears.IsEnoughGearsCommand;
import com.funnubunny.app.note.Note;
import com.funnubunny.app.state.WorldStateService;

public class GearSystem {
    private final WorldStateService worldStateService;

    public GearSystem(CommandBus commandBus, WorldStateService worldStateService) {
        this.worldStateService = worldStateService;
        commandBus.register(CollectGearCommand.class, this::collectGear);
        commandBus.register(IsEnoughGearsCommand.class, this::isEnoughGears);
    }

    private GameAnswer collectGear(CollectGearCommand command) {
        long gearId = command.getId();

        Gear gear = worldStateService.getGearById(gearId);

        if (gear.isCollected()) {
            return new VoidAnswer();
        }

        gear.collect();

        System.out.println("\n--- FOUND GEAR ---");
        System.out.println(gear.getText());
        System.out.println("------------------\n");

        return new VoidAnswer();
    }

    private IsEnoughGearsAnswer isEnoughGears(IsEnoughGearsCommand command) {
        boolean isEnoughGears = worldStateService.getGears().stream().filter(Gear::isCollected).count() >= 3;
        return new IsEnoughGearsAnswer(isEnoughGears);
    }

}
