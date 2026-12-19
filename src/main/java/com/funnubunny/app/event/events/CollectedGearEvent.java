package com.funnubunny.app.event.events;

public class CollectedGearEvent implements InteractionEvent {
    private final long gearId;
    private final String text;

    public CollectedGearEvent(long gearId, String text) {
        this.gearId = gearId;
        this.text = text;
    }

    public long getGearId() {
        return gearId;
    }

    public String getText() {
        return text;
    }
}
