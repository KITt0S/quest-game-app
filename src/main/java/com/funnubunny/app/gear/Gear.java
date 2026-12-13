package com.funnubunny.app.gear;

import com.funnubunny.app.entity.Entity;
import org.joml.Vector2f;

public class Gear extends Entity {
    private final String text;

    private boolean collected = false;

    public Gear(String text) {
        this.text = text;
        setSize(20, 20);
    }

    public boolean isCollected() {
        return collected;
    }

    public Vector2f getPosition() {
        return transform.getPosition();
    }

    public void collect() {
        collected = true;
    }

    public void setCollected(boolean collected) {
        this.collected = collected;
    }

    public String getText() {
        return text;
    }
}
