package com.cultivate.clearskies;

import java.nio.FloatBuffer;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import com.cultivate.clearskies.config.ClearSkiesConfig;

import net.minecraft.client.Minecraft;

/**
 * Shared logic for the sky mixins. Makes the whole sky one flat color — the <em>sky color</em> (e.g. the
 * blue), not the drab fog color:
 *
 * <ul>
 *   <li>The sky color is captured at the dome draw and the dome is flattened by disabling its fog
 *       ({@link #onDome()}).</li>
 *   <li>The ground/void discs are recolored to it ({@link #onGround()}).</li>
 *   <li>{@code MixinEntityRenderer} drives the framebuffer clear color <em>and</em> the terrain fog color
 *       to it (via {@link #fogColor()}), so the background and distant-terrain haze match too — no
 *       leftover band at the horizon even when a dimension's natural fog differs from its sky (e.g. Mars).</li>
 * </ul>
 *
 * <p>All GL calls are plain {@code GL11}, matching the vanilla/mod renderers, so Angelica's GLSM
 * redirector handles them consistently. Render thread only, so the shared buffers/fields are safe.</p>
 */
public final class SkyUnifier {

    private static FloatBuffer getBuf;
    private static FloatBuffer fogBuf;

    /** Sky color captured at the most recent dome draw. */
    private static final float[] sky = { 1f, 1f, 1f };
    /** Dimension whose sky color is currently captured (and is being unified). */
    private static int unifyDim = Integer.MIN_VALUE;

    private static final Set<String> LOGGED = ConcurrentHashMap.newKeySet();

    private SkyUnifier() {}

    /** One-shot diagnostic line per context+dimension: confirms a hook fired in a given dimension. */
    public static void logHookOnce(String context) {
        final String key = context + "@dim" + currentDimension();
        if (LOGGED.add(key)) {
            ClearSkies.LOG.info(
                "[Clear Skies] '{}' sky hook reached (dim {}). enabled={}, botaniaSky={}, galacticraftSky={}, amunRaSky={}, twilightForestSky={}",
                context, currentDimension(), ClearSkiesConfig.enabled, ClearSkiesConfig.botaniaSky,
                ClearSkiesConfig.galacticraftSky, ClearSkiesConfig.amunRaSky, ClearSkiesConfig.twilightForestSky);
        }
    }

    /** Call just before the sky dome ({@code glSkyList}) is drawn: capture the sky color, flatten the dome. */
    public static void onDome() {
        final FloatBuffer b = getBuffer();
        b.clear();
        GL11.glGetFloat(GL11.GL_CURRENT_COLOR, b);
        sky[0] = b.get(0);
        sky[1] = b.get(1);
        sky[2] = b.get(2);
        unifyDim = currentDimension();
        // The dome is drawn with fog enabled; without this it would fade to the (unchanged) fog color
        // near the horizon. Disabling fog leaves it a flat sky color. Renderers re-disable fog right
        // after the dome, so this is safe.
        GL11.glDisable(GL11.GL_FOG);
    }

    /** Call just before a ground/void disc ({@code glSkyList2}) is drawn: recolor it to the sky color. */
    public static void onGround() {
        GL11.glColor3f(sky[0], sky[1], sky[2]);
    }

    /** The sky color captured at the most recent dome draw (for recoloring custom atmosphere geometry). */
    public static float[] skyColor() {
        return sky;
    }

    /** @return true if custom sky geometry should be flattened to the sky color (mod enabled + toggle on). */
    public static boolean shouldUnify(boolean modToggle) {
        return ClearSkiesConfig.enabled && modToggle;
    }

    /**
     * @return the sky color to force the clear/fog color to, or {@code null} to leave them alone. Non-null
     *         only for the dimension whose dome was just captured, so unhandled dimensions keep their fog.
     */
    public static float[] fogColor() {
        if (ClearSkiesConfig.enabled && unifyDim == currentDimension()) {
            return sky;
        }
        return null;
    }

    /** A reusable {@code (r,g,b,1)} buffer for {@code glFog(GL_FOG_COLOR, ...)}. */
    public static FloatBuffer fogColorBuffer(float[] color) {
        if (fogBuf == null) {
            fogBuf = BufferUtils.createFloatBuffer(16);
        }
        fogBuf.clear();
        fogBuf.put(color[0]).put(color[1]).put(color[2]).put(1.0F);
        fogBuf.flip();
        return fogBuf;
    }

    private static int currentDimension() {
        final Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null || mc.theWorld.provider == null) {
            return Integer.MIN_VALUE;
        }
        return mc.theWorld.provider.dimensionId;
    }

    private static FloatBuffer getBuffer() {
        if (getBuf == null) {
            getBuf = BufferUtils.createFloatBuffer(16);
        }
        return getBuf;
    }
}
