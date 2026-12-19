package com.funnubunny.app.render.texthandlers;

import com.funnubunny.app.event.events.CollectedGearEvent;

public class GearCollectedEventTextHandler implements EventTextHandler<CollectedGearEvent> {

    @Override
    public String getText(CollectedGearEvent event) {
        return event.getText();
    }
}