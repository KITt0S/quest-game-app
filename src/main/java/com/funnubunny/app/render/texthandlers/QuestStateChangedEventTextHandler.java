package com.funnubunny.app.render.texthandlers;

import com.funnubunny.app.event.events.QuestStateChangedEvent;
import com.funnubunny.app.state.QuestState;

import java.util.Map;

public class QuestStateChangedEventTextHandler implements EventTextHandler<QuestStateChangedEvent> {

    private static final Map<QuestState, String> OBJECTIVES = Map.of(
            QuestState.TALKED_TO_KEEPER, "Find the notes scattered on the island",
            QuestState.FOUND_FIRST_NOTE, "Find the remaining notes",
            QuestState.FOUND_ALL_NOTES, "Find the generator gears",
            QuestState.FOUND_FIRST_GEAR, "Find the remaining gears",
            QuestState.FOUND_ALL_GEARS, "Restore the generator",
            QuestState.RESTORED_GENERATOR, "Go to the lighthouse",
            QuestState.REACHED_LIGHTHOUSE, "Make your choice");

    @Override
    public String getText(QuestStateChangedEvent event) {
        return OBJECTIVES.getOrDefault(event.getQuestState(), "");
    }

    @Override
    public float[] position() {
        return new float[] {1000, 680};
    }

    @Override
    public float scale() {
        return 75.0f;
    }
}