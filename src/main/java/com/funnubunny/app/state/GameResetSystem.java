package com.funnubunny.app.state;

import com.funnubunny.app.audio.AudioManager;
import com.funnubunny.app.command.CommandBus;
import com.funnubunny.app.command.ResetGameCommand;
import com.funnubunny.app.command.commands.GameAnswer;
import com.funnubunny.app.command.commands.VoidAnswer;
import com.funnubunny.app.dialoguebox.DialogueBoxService;
import com.funnubunny.app.entity.Generator;
import com.funnubunny.app.sound.AmbientSoundSystem;

public class GameResetSystem {
    private final GameStateService gameStateService;
    private final WorldStateService worldStateService;
    private final WeatherStateService weatherStateService;
    private final AmbientSoundSystem ambientSoundSystem;
    private final DialogueBoxService dialogueBoxService;
    private final EventStateService eventStateService;
    private final AudioManager audioManager;

    public GameResetSystem(GameStateService gameStateService, WorldStateService worldStateService, WeatherStateService weatherStateService, DialogueBoxService dialogueBoxService, CommandBus commandBus, AmbientSoundSystem ambientSoundSystem, EventStateService eventStateService, AudioManager audioManager) {
        this.gameStateService = gameStateService;
        this.worldStateService = worldStateService;
        this.weatherStateService = weatherStateService;
        this.dialogueBoxService = dialogueBoxService;
        this.ambientSoundSystem = ambientSoundSystem;
        this.eventStateService = eventStateService;
        this.audioManager = audioManager;
        commandBus.register(ResetGameCommand.class, this::reset);
    }

    private GameAnswer reset(ResetGameCommand command) {
        gameStateService.setEngineState(EngineState.STARTING);
        gameStateService.setQuestState(QuestState.NOT_STARTED);
        worldStateService.getPlayer().getTransform().setPosition(0.0f, 0.0f);
        worldStateService.getNpc().getTransform().setPosition(0.0f, -150.0f);
        worldStateService.getNotes().forEach(note -> note.setCollected(false));
        worldStateService.getGears().forEach(gear -> gear.setCollected(false));
        worldStateService.getGenerator().setStatus(Generator.Status.OFF); // сверьте имена getGenerator()/setActive()
        eventStateService.clear();
        worldStateService.getLighthouse().setActive(false);
        worldStateService.setBellRinging(true);
        weatherStateService.setFogStatus(FogState.Status.HALF);
        weatherStateService.setFogDensity(0.5f);
        weatherStateService.setWind(true);
        ambientSoundSystem.init();
        dialogueBoxService.getDialogueBox().reset();
        audioManager.stop("restored_generator");
        return new VoidAnswer();
    }
}
