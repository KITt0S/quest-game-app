package com.funnubunny.app.state;

public enum QuestState {
    NOT_STARTED(0),
    TALKED_TO_KEEPER(1),
    FOUND_FIRST_NOTE(2),
    FOUND_ALL_NOTES(3),
    FOUND_FIRST_GEAR(4),
    FOUND_ALL_GEARS(5),
    RESTORED_GENERATOR(6),
    REACHED_LIGHTHOUSE(7),
    RELIGHT_ENDING(8),
    DESTROY_ENDING(8);


    private final int order;

    QuestState(int order) {
        this.order = order;
    }

    public int order() {
        return order;
    }
}
