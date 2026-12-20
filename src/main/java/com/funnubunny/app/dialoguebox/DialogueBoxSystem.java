package com.funnubunny.app.dialoguebox;

import com.funnubunny.app.command.*;
import com.funnubunny.app.command.commands.*;
import com.funnubunny.app.command.commands.nextdialogue.NextDialogueCommand;
import com.funnubunny.app.event.EventBus;
import com.funnubunny.app.event.events.DestroyedLighthouseEvent;
import com.funnubunny.app.event.events.RelightedLighthouseEvent;
import com.funnubunny.app.render.texthandlers.EventTextHandler;
import com.funnubunny.app.render.texthandlers.EventTextHandlerFactory;
import com.funnubunny.app.state.WorldStateService;

import java.util.Arrays;

public class DialogueBoxSystem {
    private final DialogueBox dialogueBox;
    private final WorldStateService worldStateService;

    public DialogueBoxSystem(DialogueBox dialogueBox, WorldStateService worldStateService, CommandBus commandBus, EventBus eventBus) {
        this.dialogueBox = dialogueBox;
        this.worldStateService = worldStateService;
        commandBus.register(InteractWithNpcCommand.class, this::interactWithNpc);
        commandBus.register(NextDialogueCommand.class, this::next);
        eventBus.register(RelightedLighthouseEvent.class, this::onRelightedLighthouse);
        eventBus.register(DestroyedLighthouseEvent.class, this::onDestroyedLighthouse);
    }

    private GameAnswer interactWithNpc(InteractWithNpcCommand command) {
        dialogueBox.setLines(worldStateService.getNpc().getDialogue());

        return new VoidAnswer();
    }

    private void onRelightedLighthouse(RelightedLighthouseEvent event) {
        EventTextHandler<RelightedLighthouseEvent> handler = EventTextHandlerFactory.getHandler(RelightedLighthouseEvent.class);
        dialogueBox.setLines(Arrays.stream(handler.getText().split("\n")).toList());
    }

    private void onDestroyedLighthouse(DestroyedLighthouseEvent event) {
        EventTextHandler<DestroyedLighthouseEvent> handler = EventTextHandlerFactory.getHandler(DestroyedLighthouseEvent.class);
        dialogueBox.setLines(Arrays.stream(handler.getText().split("\n")).toList());
    }

    private VoidAnswer next(NextDialogueCommand command) {
        if (!dialogueBox.isActive()) {
            return new VoidAnswer();
        }

        dialogueBox.next();

        return new VoidAnswer();
    }
}
