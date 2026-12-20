package com.funnubunny.app.sound;

import com.funnubunny.app.audio.AudioManager;
import com.funnubunny.app.event.EventBus;
import com.funnubunny.app.event.events.*;

public class SoundEffectSystem {

    private final AudioManager audioManager;

    public SoundEffectSystem(AudioManager audioManager, EventBus eventBus) {
        this.audioManager = audioManager;
        eventBus.register(CollectedNoteEvent.class, this::onNoteCollected);
        eventBus.register(CollectedGearEvent.class, this::onGearCollected);
        eventBus.register(InteractedWithNpcEvent.class, this::onTalkedWithNpc);
        eventBus.register(AllGearsCollectedGameEvent.class, this::onAllGearsCollected);
        eventBus.register(RestoredGeneratorEvent.class, this::onRestoredGenerator);
        eventBus.register(DestroyedLighthouseEvent.class, this::onDestroyedLighthouse);
    }

    private void onNoteCollected(CollectedNoteEvent event) {
        audioManager.play("note");
    }

    private void onGearCollected(CollectedGearEvent event) {
        audioManager.play("gear");
    }

    private void onTalkedWithNpc(InteractedWithNpcEvent event) {
        audioManager.play("lightkeeper");
    }

    private void onAllGearsCollected(AllGearsCollectedGameEvent allGearsCollectedGameEvent) {
        audioManager.loop("starter");
    }

    private void onRestoredGenerator(RestoredGeneratorEvent event) {
        audioManager.stop("starter");
        audioManager.loop("restored_generator");
    }

    private void onDestroyedLighthouse(DestroyedLighthouseEvent event) {
        audioManager.stop("restored_generator");
    }
}