package com.cultivate.clearskies;

import java.nio.FloatBuffer;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

/**
 * Shared helper for the sky mixins.
 *
 * <p>Sets the current GL draw color to the active clear/fog color, so that the next sky list/quad is
 * drawn in that color. Because the GL fog color equals the screen clear color, recoloring the sky
 * planes to it makes the whole sky one continuous color with no horizon border (see
 * {@code com.cultivate.clearskies.mixins.MixinRenderGlobal} for the full explanation).</p>
 *
 * <p>All calls are plain {@code GL11} calls, identical to what the vanilla and mod sky renderers use,
 * so Angelica's GLSM redirector routes them through its state manager exactly as it does for those
 * renderers. Without Angelica they hit GL directly. {@code glGetFloat(GL_COLOR_CLEAR_VALUE)} is a
 * cached lookup under Angelica (no GPU stall) and a single harmless query per frame otherwise.</p>
 */
public final class SkyUnifier {

    /** Scratch buffer for reading GL_COLOR_CLEAR_VALUE. Render thread only, so one shared buffer is fine. */
    private static FloatBuffer colorBuffer;

    private SkyUnifier() {}

    /** Set the current GL color to the clear/fog color. */
    public static void applyHorizonColor() {
        FloatBuffer buf = colorBuffer;
        if (buf == null) {
            buf = colorBuffer = BufferUtils.createFloatBuffer(16);
        }
        buf.clear();
        GL11.glGetFloat(GL11.GL_COLOR_CLEAR_VALUE, buf);
        GL11.glColor3f(buf.get(0), buf.get(1), buf.get(2));
    }
}
