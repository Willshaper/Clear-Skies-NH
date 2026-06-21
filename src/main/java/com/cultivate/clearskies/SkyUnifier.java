package com.cultivate.clearskies;

import java.nio.FloatBuffer;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import com.cultivate.clearskies.config.ClearSkiesConfig;

import net.minecraft.client.Minecraft;

/**
 * Shared logic for the sky mixins. Two modes (see {@link ClearSkiesConfig#blendMode}):
 *
 * <ul>
 *   <li><b>Unify</b> (default): the whole sky becomes the <em>sky color</em> (e.g. the blue). The sky
 *       color is captured from the dome draw, the dome is flattened by disabling its fog, and the ground
 *       disc is recolored to the sky color ({@link #onDome()}/{@link #onGround()}); {@code MixinEntityRenderer}
 *       also sets the framebuffer clear color to it (via {@link #fogOverride()}), so the background that
 *       shows at the horizon matches too — no residual band.</li>
 *   <li><b>Blend</b>: the dome keeps its natural sky-&gt;fog gradient; only the ground disc is recolored to
 *       the fog/clear color so it joins the gradient smoothly (no hard line).</li>
 * </ul>
 *
 * <p>All GL calls are plain {@code GL11}, matching the vanilla/mod renderers, so Angelica's GLSM
 * redirector handles them consistently. Render thread only, so the shared buffers/fields are safe.</p>
 */
public final class SkyUnifier {

    private static FloatBuffer buf;

    /** Sky color captured at the most recent dome draw. */
    private static final float[] sky = { 1f, 1f, 1f };
    /** Dimension whose sky color is currently captured, and which is being unified (not blended). */
    private static int unifyDim = Integer.MIN_VALUE;

    private static final Set<String> LOGGED = ConcurrentHashMap.newKeySet();

    private SkyUnifier() {}

    /** One-shot diagnostic line per context+dimension: confirms a hook fired in a given dimension. */
    public static void logHookOnce(String context) {
        final String key = context + "@dim" + currentDimension();
        if (LOGGED.add(key)) {
            ClearSkies.LOG.info(
                "[Clear Skies] '{}' sky hook reached (dim {}). enabled={}, blendMode={}, botaniaSky={}, galacticraftSky={}, amunRaSky={}, twilightForestSky={}",
                context, currentDimension(), ClearSkiesConfig.enabled, ClearSkiesConfig.blendMode,
                ClearSkiesConfig.botaniaSky, ClearSkiesConfig.galacticraftSky, ClearSkiesConfig.amunRaSky,
                ClearSkiesConfig.twilightForestSky);
        }
    }

    /** The sky color captured at the most recent dome draw (for recoloring custom atmosphere geometry). */
    public static float[] skyColor() {
        return sky;
    }

    /** @return true if custom sky geometry should be flattened to the sky color (unify mode, enabled). */
    public static boolean shouldUnify(boolean modToggle) {
        return ClearSkiesConfig.enabled && modToggle && !ClearSkiesConfig.blendMode;
    }

    /**
     * Call just before the sky dome ({@code glSkyList}) is drawn. Captures the sky color the renderer
     * just set, and (in unify mode) marks this dimension so the fog/clear color gets matched to it.
     */
    public static void onDome() {
        final FloatBuffer b = buffer();
        b.clear();
        GL11.glGetFloat(GL11.GL_CURRENT_COLOR, b);
        sky[0] = b.get(0);
        sky[1] = b.get(1);
        sky[2] = b.get(2);
        if (!ClearSkiesConfig.blendMode) {
            unifyDim = currentDimension();
            // Flatten the dome: drawn with fog enabled, it would otherwise fade to the (unchanged)
            // fog color near the horizon. Disabling fog leaves it a flat sky color. The renderers
            // disable fog again right after the dome, so this is safe.
            GL11.glDisable(GL11.GL_FOG);
        } else {
            unifyDim = Integer.MIN_VALUE;
        }
    }

    /**
     * Call just before a ground/void disc ({@code glSkyList2}) is drawn. Recolors it to the sky color
     * (unify) or the fog/clear color (blend).
     */
    public static void onGround() {
        if (ClearSkiesConfig.blendMode) {
            final FloatBuffer b = buffer();
            b.clear();
            GL11.glGetFloat(GL11.GL_COLOR_CLEAR_VALUE, b);
            GL11.glColor3f(b.get(0), b.get(1), b.get(2));
        } else {
            GL11.glColor3f(sky[0], sky[1], sky[2]);
        }
    }

    /**
     * @return the sky color to force the fog/clear color to, or {@code null} to leave it alone. Non-null
     *         only in unify mode and only for the dimension whose dome was just captured, so blended or
     *         unhandled dimensions keep their normal fog.
     */
    public static float[] fogOverride() {
        if (ClearSkiesConfig.enabled && !ClearSkiesConfig.blendMode && unifyDim == currentDimension()) {
            return sky;
        }
        return null;
    }

    private static int currentDimension() {
        final Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null || mc.theWorld.provider == null) {
            return Integer.MIN_VALUE;
        }
        return mc.theWorld.provider.dimensionId;
    }

    private static FloatBuffer buffer() {
        if (buf == null) {
            buf = BufferUtils.createFloatBuffer(16);
        }
        return buf;
    }
}
