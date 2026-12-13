package com.funnubunny.app.render.texthandlers;

import com.funnubunny.app.event.events.RelightedLighthouseEvent;

public class RelightedLighthouseEventTextHandler implements EventTextHandler<RelightedLighthouseEvent> {

    private final String TEXT = """
                The mechanism roared back to life.
                Far away, something answered.
                For a moment, the island felt safe again.
                Then the bells began to ring beneath the water.
                THE LIGHTHOUSE IS STILL ALIVE
                """;

    @Override
    public String getText(RelightedLighthouseEvent event) {
        return TEXT;
    }

    public String getText() {
        return TEXT;
    }

    @Override
    public float[] position() {
        return new float[]{350, 650};
    }

    @Override
    public float scale() {
        return 65.0f;
    }

    @Override
    public float duration() {
        return 10.0f;
    }
}
