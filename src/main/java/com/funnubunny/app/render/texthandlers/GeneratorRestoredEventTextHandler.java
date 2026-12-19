package com.funnubunny.app.render.texthandlers;

import com.funnubunny.app.event.events.RestoredGeneratorEvent;

public class GeneratorRestoredEventTextHandler implements EventTextHandler<RestoredGeneratorEvent> {

    @Override
    public String getText(RestoredGeneratorEvent event) {
        return "The generator hums to life.";
    }
}