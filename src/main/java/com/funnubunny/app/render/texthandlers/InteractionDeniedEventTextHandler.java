package com.funnubunny.app.render.texthandlers;

import com.funnubunny.app.event.events.InteractionDeniedEvent;

public class InteractionDeniedEventTextHandler implements EventTextHandler<InteractionDeniedEvent> {
    @Override
    public String getText(InteractionDeniedEvent event) {
        return event.getReason();
    }

    @Override
    public float duration() {
        return 2.0f;
    }
}