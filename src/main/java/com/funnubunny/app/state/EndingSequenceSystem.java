package com.funnubunny.app.state;

import com.funnubunny.app.command.CommandBus;
import com.funnubunny.app.command.commands.GameAnswer;
import com.funnubunny.app.command.commands.GameOverCommand;
import com.funnubunny.app.command.commands.VoidAnswer;
import com.funnubunny.app.core.Time;
import com.funnubunny.app.dialoguebox.DialogueBoxService;

import java.util.List;

public class EndingSequenceSystem {
    private final GameStateService gameStateService;
    private final DialogueBoxService dialogueBoxService;

    public EndingSequenceSystem(GameStateService gameStateService, DialogueBoxService dialogueBoxService) {
        this.gameStateService = gameStateService;
        this.dialogueBoxService = dialogueBoxService;
    }

    public void update() {
        QuestState quest = gameStateService.getQuestState();
        boolean ending = quest == QuestState.RELIGHT_ENDING || quest == QuestState.DESTROY_ENDING;

        if (!ending || gameStateService.getEngineState() != EngineState.PLAYING) {
            return;
        }

        if (dialogueBoxService.getDialogueBox().isActive()) {
            return;
        }

        gameStateService.setEngineState(EngineState.CREDITS); // имя состояния сверьте с вашим enum
    }
}
