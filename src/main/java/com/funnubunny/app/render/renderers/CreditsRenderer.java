package com.funnubunny.app.render.renderers;

import com.funnubunny.app.core.Time;
import com.funnubunny.app.graphics.text.TextRenderer;
import com.funnubunny.app.render.RenderContext;
import com.funnubunny.app.state.EngineState;
import com.funnubunny.app.state.GameStateService;

public class CreditsRenderer implements Renderable {
    private static final String[] LINES = {
            "THE LAST LIGHTHOUSE",
            "",
            "Developer",
            "FUNNUBUNNY",
            "",
            "Sound Effects Manager and Features Inspirer",
            "DENYS BOTSELIA",
            "",
            "In memory of my father...",
            "Thank you for playing"
    };

    private static final float SCROLL_SPEED = 60.0f;   // пикселей в секунду
    private static final float LINE_HEIGHT = 70.0f;
    private static final float SCALE = 70.0f;
    private static final float CHAR_WIDTH_RATIO = 0.2f; // подберите по виду шрифта
    private static final float SCREEN_WIDTH = 1280.0f;
    private static final float START_Y = -40.0f;

    private final GameStateService gameStateService;
    private final TextRenderer textRenderer;

    private float elapsed = 0.0f;

    public CreditsRenderer(GameStateService gameStateService, TextRenderer textRenderer) {
        this.gameStateService = gameStateService;
        this.textRenderer = textRenderer;
    }

    @Override
    public void render(RenderContext context) {
        if (gameStateService.getEngineState() != EngineState.CREDITS) {
            elapsed = 0.0f;
            return;
        }

        elapsed += Time.getDeltaTime();

        float baseY = START_Y + elapsed * SCROLL_SPEED;
        float lastLineY = baseY + (LINES.length - 1) * -LINE_HEIGHT;

        for (int i = 0; i < LINES.length; i++) {
            String line = LINES[i];
            float y = baseY - i * LINE_HEIGHT;

            if (line.isEmpty() || y < -LINE_HEIGHT || y > 720 + LINE_HEIGHT) {
                continue;
            }

            float x = (SCREEN_WIDTH - line.length() * SCALE * CHAR_WIDTH_RATIO) / 2.0f;
            textRenderer.renderText(context.getGl(), line, x, y, SCALE);
        }

        if (lastLineY > 360.0f) {
            textRenderer.renderText(context.getGl(), "Press <ENTER> To Return", 400, 60, 70);
        }
    }

    @Override
    public int priority() {
        return 0;
    }
}