package com.funnubunny.app.render.renderers;

import com.funnubunny.app.gear.Gear;
import com.funnubunny.app.graphics.Mesh;
import com.funnubunny.app.graphics.ShaderProgram;
import com.funnubunny.app.render.RenderContext;
import com.funnubunny.app.state.EngineState;
import com.funnubunny.app.state.GameStateService;
import com.funnubunny.app.state.QuestState;
import com.funnubunny.app.state.WorldStateService;
import com.jogamp.opengl.GL3;

import java.util.List;

public class GearRenderer extends Renderer {
    private final ShaderProgram shader;

    public GearRenderer(GameStateService gameStateService, WorldStateService worldStateService, ShaderProgram shader) {
        super(gameStateService, worldStateService);
        this.shader = shader;
    }

    @Override
    public void render(RenderContext context) {
        if (gameStateService.getEngineState() != EngineState.PLAYING) {
            return;
        }

        if (gameStateService.getQuestState() != QuestState.FOUND_ALL_NOTES && gameStateService.getQuestState() != QuestState.FOUND_FIRST_GEAR) {
            return;
        }

        GL3 gl = context.getGl();

        List<Gear> gears = worldStateService.getGears();

        for (Gear gear : gears) {
            if (!gear.isCollected()) {
                shader.use(gl);
                shader.setUniformMatrix4f(gl, "uProjectionView", context.getCamera().getProjectionView());
                shader.setUniformVec2(gl, "uPosition", gear.getTransform().getPosition().x, gear.getTransform().getPosition().y);
                shader.setUniformVec2(gl, "uScale", gear.getWidth(), gear.getHeight());
                gl.glActiveTexture(GL3.GL_TEXTURE0);
                gl.glTexParameteri(GL3.GL_TEXTURE_2D, GL3.GL_TEXTURE_MIN_FILTER, GL3.GL_LINEAR);
                gl.glTexParameteri(GL3.GL_TEXTURE_2D, GL3.GL_TEXTURE_MAG_FILTER, GL3.GL_LINEAR);
                gear.getSprite().getTexture().bind(gl);
                shader.setUniformInt(gl, "uTexture", 0);
                Mesh.getSpriteMesh(gl).render(gl);
                shader.detach(gl);
            }
        }
    }

    @Override
    public int priority() {
        return 100;
    }
}
