package com.funnubunny.app.quest;

import com.funnubunny.app.command.commands.changequeststate.ChangeQuestStateCommand;
import com.funnubunny.app.command.CommandBus;
import com.funnubunny.app.event.*;
import com.funnubunny.app.event.events.*;
import com.funnubunny.app.gear.Gear;
import com.funnubunny.app.note.Note;
import com.funnubunny.app.state.GameStateService;
import com.funnubunny.app.state.QuestState;
import com.funnubunny.app.state.WorldStateService;

public class QuestSystem {
    private final GameStateService gameStateService;
    private final WorldStateService worldStateService;
    private final CommandBus commandBus;
    private final EventBus eventBus;

    public QuestSystem(GameStateService gameStateService, WorldStateService worldStateService, CommandBus commandBus, EventBus eventBus) {
        this.gameStateService = gameStateService;
        this.worldStateService = worldStateService;
        this.commandBus = commandBus;
        this.eventBus = eventBus;
        eventBus.register(InteractedWithNpcEvent.class, this::onInteractedWithNpc);
        eventBus.register(CollectedNoteEvent.class, this::onCollectedNote);
        eventBus.register(CollectedGearEvent.class, this::onCollectedGear);
        eventBus.register(FirstNoteCollectedGameEvent.class, this::onFirstNoteCollected);
        eventBus.register(RestoredGeneratorEvent.class, this::onRestoredGenerator);
        eventBus.register(ReachedLighthouseEvent.class, this::onReachedLighthouse);
        eventBus.register(RelightedLighthouseEvent.class, this::onRelightedLighthouse);
        eventBus.register(DestroyedLighthouseEvent.class, this::onDestroyedLightouse);
    }

    private void onCollectedNote(CollectedNoteEvent event) {
        boolean firstNoteCollected = worldStateService.getNotes().stream().filter(Note::isCollected).count() == 1;

        if (firstNoteCollected) {
            commandBus.dispatch(new ChangeQuestStateCommand(QuestState.FOUND_FIRST_NOTE));
            return;
        }

        boolean allNotesCollected = worldStateService.getNotes().stream().allMatch(Note::isCollected);

        if (allNotesCollected) {
            commandBus.dispatch(new ChangeQuestStateCommand(QuestState.FOUND_ALL_NOTES));
        }
    }

    private void onCollectedGear(CollectedGearEvent event) {
        boolean firstGearCollected = worldStateService.getGears().stream().filter(Gear::isCollected).count() == 1;

        if (firstGearCollected) {
            commandBus.dispatch(new ChangeQuestStateCommand(QuestState.FOUND_FIRST_GEAR));
            return;
        }

        boolean allGearsCollected = worldStateService.getGears().stream().allMatch(Gear::isCollected);

        if (allGearsCollected) {
            commandBus.dispatch(new ChangeQuestStateCommand(QuestState.FOUND_ALL_GEARS));
            eventBus.emit(new AllGearsCollectedGameEvent());
        }
    }

    private void onRestoredGenerator(RestoredGeneratorEvent event) {
        commandBus.dispatch(new ChangeQuestStateCommand(QuestState.RESTORED_GENERATOR));
    }

    public void onInteractedWithNpc(InteractedWithNpcEvent event) {
        if(event.getNpcId() != worldStateService.getNpc().getId()) {
            return;
        }

        if (gameStateService.getQuestState() != QuestState.NOT_STARTED) {
            return;
        }

        commandBus.dispatch(new ChangeQuestStateCommand(QuestState.TALKED_TO_KEEPER));
    }

    public void onFirstNoteCollected(FirstNoteCollectedGameEvent event) {
        commandBus.dispatch(new ChangeQuestStateCommand(QuestState.FOUND_FIRST_NOTE));
    }

//    public void onAllNotesFound(AllNotesFoundGameEvent event) {
//        commandBus.dispatch(new ChangeQuestStateCommand(QuestState.FOUND_ALL_NOTES));
//    }

    public void onReachedLighthouse(ReachedLighthouseEvent event) {
        commandBus.dispatch(new ChangeQuestStateCommand(QuestState.REACHED_LIGHTHOUSE));
    }

    private void onRelightedLighthouse(RelightedLighthouseEvent event) {
        commandBus.dispatch(new ChangeQuestStateCommand(QuestState.RELIGHT_ENDING));
    }

    private void onDestroyedLightouse(DestroyedLighthouseEvent event) {
        commandBus.dispatch(new ChangeQuestStateCommand(QuestState.DESTROY_ENDING));
    }
}
