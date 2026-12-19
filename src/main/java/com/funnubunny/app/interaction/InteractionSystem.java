package com.funnubunny.app.interaction;

import com.funnubunny.app.command.CommandBus;
import com.funnubunny.app.command.InteractWithNpcCommand;
import com.funnubunny.app.command.commands.GameAnswer;
import com.funnubunny.app.command.commands.VoidAnswer;
import com.funnubunny.app.command.commands.collectgear.CollectGearCommand;
import com.funnubunny.app.command.commands.collectnote.CollectNoteCommand;
import com.funnubunny.app.command.commands.destroylighthouse.DestroyLighthouseCommand;
import com.funnubunny.app.command.commands.fixgenerator.RestoreGeneratorCommand;
import com.funnubunny.app.command.commands.interaction.ChoiceInteractionCommand;
import com.funnubunny.app.command.commands.interaction.InteractionCommand;
import com.funnubunny.app.command.commands.relightlighthouse.RelightLighthouseCommand;
import com.funnubunny.app.event.EventBus;
import com.funnubunny.app.event.events.*;
import com.funnubunny.app.gear.Gear;
import com.funnubunny.app.note.Note;
import com.funnubunny.app.state.GameStateService;
import com.funnubunny.app.state.QuestState;
import com.funnubunny.app.state.WorldStateService;
import com.funnubunny.app.world.WorldExplorationService;

import java.util.Optional;

public class InteractionSystem {
    private final GameStateService gameStateService;
    private final WorldStateService worldStateService;
    private final InteractionPolicyService policyService;
    private final WorldExplorationService explorationService;
    private final CommandBus commandBus;
    private final EventBus eventBus;

    private long lastDeniedAt = 0;

    private static final float INTERACTION_DISTANCE = 80f;
    private static final long DENIED_COOLDOWN_NANOS = 2_500_000_000L;

    public InteractionSystem(
            GameStateService gameStateService,
            WorldStateService worldStateService,
            InteractionPolicyService interactionPolicyService,
            WorldExplorationService explorationService,
            CommandBus commandBus,
            EventBus eventBus) {
        this.gameStateService = gameStateService;
        this.worldStateService = worldStateService;
        this.policyService = interactionPolicyService;
        this.explorationService = explorationService;
        this.eventBus = eventBus;
        this.commandBus = commandBus;
        commandBus.register(InteractionCommand.class, this::handleInteraction);
        commandBus.register(ChoiceInteractionCommand.class, this::handleChoiceInteraction);
    }

    public GameAnswer handleInteraction(InteractionCommand command) {
        boolean acted = handleNpcInteraction()
                || handleNoteCollection()
                || handleGearCollection()
                || handleRestoreGenerator();

        if (!acted) {
            emitDeniedIfNeeded();
        }

        return new VoidAnswer();
    }

    private void emitDeniedIfNeeded() {
        QuestState state = gameStateService.getQuestState();

        boolean uncollectedNoteNearby = explorationService.getNearestNoteId()
                .map(id -> !worldStateService.getNoteById(id).isCollected()).orElse(false);
        if (uncollectedNoteNearby && state.order() == QuestState.NOT_STARTED.order()) {
            emitDenied("Maybe I should talk to the keeper first.");
            return;
        }

        boolean uncollectedGearNearby = explorationService.getNearestGearId()
                .map(id -> !worldStateService.getGearById(id).isCollected()).orElse(false);
        if (uncollectedGearNearby && state.order() < QuestState.FOUND_ALL_NOTES.order()) {
            emitDenied("I don't know what this is for yet.");
            return;
        }

        if (explorationService.isNearOfGenerator()
                && state.order() < QuestState.FOUND_ALL_GEARS.order()) {
            emitDenied("The generator is missing parts.");
        }
    }

    private void emitDenied(String reason) {
        long now = System.nanoTime();
        if (now - lastDeniedAt < DENIED_COOLDOWN_NANOS) {
            return;
        }
        lastDeniedAt = now;
        eventBus.emit(new InteractionDeniedEvent(reason));
    }

    private boolean handleNpcInteraction() {
        Optional<Long> optionalNpcId = explorationService.getNearestNpcId();
        if (optionalNpcId.isEmpty()) {
            return false;
        }

        long npcId = optionalNpcId.get();
        if (!policyService.canInteractWithNpc(npcId)) {
            return false;
        }

        commandBus.dispatch(new InteractWithNpcCommand(npcId));
        eventBus.emit(new InteractedWithNpcEvent(npcId));
        return true;
    }

    private boolean handleNoteCollection() {
        Optional<Long> optionalNoteId = explorationService.getNearestNoteId();
        if (optionalNoteId.isEmpty()) {
            return false;
        }

        long noteId = optionalNoteId.get();
        if (!policyService.canCollectNote(noteId)) {
            return false;
        }

        commandBus.dispatch(new CollectNoteCommand(noteId));
        Note note = worldStateService.getNoteById(noteId);
        eventBus.emit(new CollectedNoteEvent(noteId, note.getText()));
        return true;
    }

    private boolean handleGearCollection() {
        Optional<Long> optionalGearId = explorationService.getNearestGearId();
        if (optionalGearId.isEmpty()) {
            return false;
        }

        long gearId = optionalGearId.get();
        if (!policyService.canCollectGear(gearId)) {
            return false;
        }

        commandBus.dispatch(new CollectGearCommand(gearId));
        Gear gear = worldStateService.getGearById(gearId);
        eventBus.emit(new CollectedGearEvent(gearId, gear.getText()));
        return true;
    }

    private boolean handleRestoreGenerator() {
        if (!policyService.canInteractWithGenerator()) {
            return false;
        }
        if (!explorationService.isNearOfGenerator()) {
            return false;
        }

        commandBus.dispatch(new RestoreGeneratorCommand());
        eventBus.emit(new RestoredGeneratorEvent());
        return true;
    }

    private VoidAnswer handleChoiceInteraction(ChoiceInteractionCommand command) {
        handleInteractLighthouse(command.getOption());

        return new VoidAnswer();
    }

    private void handleInteractLighthouse(ChoiceInteractionCommand.Choice choice) {
        switch (choice) {
            case FIRST -> handleRelightLighthouse();
            case SECOND -> handleDestroyLighthouse();
        }
    }


    private void handleRelightLighthouse() {
        if (gameStateService.getQuestState() == QuestState.REACHED_LIGHTHOUSE) {
            commandBus.dispatch(new RelightLighthouseCommand());
            eventBus.emit(new RelightedLighthouseEvent());
        }
    }

    private void handleDestroyLighthouse() {
        if (gameStateService.getQuestState() == QuestState.REACHED_LIGHTHOUSE) {
            commandBus.dispatch(new DestroyLighthouseCommand());
            eventBus.emit(new DestroyedLighthouseEvent());
        }
    }
}
