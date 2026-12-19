package com.funnubunny.app.event.events;

public class InteractionDeniedEvent implements InteractionEvent {
    private final String reason;

    public InteractionDeniedEvent(String reason) {
        this.reason = reason;
    }

    public String getReason() {
        return reason;
    }
}