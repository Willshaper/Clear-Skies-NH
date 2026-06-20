package com.cultivate.clearskies.mixins;

import java.nio.FloatBuffer;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.cultivate.clearskies.config.ClearSkiesConfig;

import net.minecraft.client.renderer.RenderGlobal;

/**
 * Removes the visible border between the sky and the "ground"/void in {@link RenderGlobal#renderSky(float)}.
 *
 * <p><b>Why the border exists.</b> Vanilla draws the overworld sky as a few flat planes:</p>
 * <ul>
 *   <li>the upper sky dome ({@code glSkyList}) at y = +16, drawn with the sky color and GL fog;</li>
 *   <li>a black void plate ({@code glSkyList2}) below the player when under the horizon; and</li>
 *   <li>a "ground" plate ({@code glSkyList2}) below the horizon, drawn with a <em>darkened</em> sky
 *       color ({@code skyColor * 0.2 + 0.04} when {@code WorldProvider.isSkyColored()} is true).</li>
 * </ul>
 * The hard line the player sees is the seam between the brighter upper dome and that darkened lower
 * plate (and, when underground, the pure-black void plate).
 *
 * <p><b>The fix.</b> Both the upper dome and the lower plates are drawn via {@code GL11.glCallList},
 * and they pick up whatever color was last set with {@code glColor3f}. We simply set that color, just
 * before each list is drawn, to the <em>current clear/fog color</em> — the exact color the framebuffer
 * background and distant-terrain fog already fade to. Because the GL fog color equals the clear color,
 * the fogged upper dome fades color-to-itself (so it stays flat), the lower plates lose their darkening,
 * and the background already matches. The whole sky becomes one continuous color with no boundary.</p>
 *
 * <p>We read the color with {@code glGetFloat(GL_COLOR_CLEAR_VALUE)} rather than recomputing it, so we
 * always match whatever the game/biome/weather picked. Under Angelica this {@code glGetFloat} is
 * redirected to its GLStateManager and returns a cached value (no GPU stall); without Angelica it is a
 * single, harmless query per frame. All of our GL calls are plain {@code GL11} calls — identical to what
 * vanilla {@code renderSky} itself uses — so Angelica's GLSM redirector handles them the same way it
 * handles vanilla, keeping its state tracking consistent.</p>
 *
 * <p>Priority 900 (below the default 1000) makes this mixin apply before Angelica's, so our injection
 * points resolve against the original bytecode; we only add callbacks and never move or remove any of
 * the instructions Angelica targets afterwards.</p>
 */
@Mixin(value = RenderGlobal.class, priority = 900)
public abstract class MixinRenderGlobal {

    /** Scratch buffer for reading GL_COLOR_CLEAR_VALUE. Render thread only, so a single shared buffer is fine. */
    @Unique
    private static FloatBuffer clearskies$colorBuffer;

    /**
     * Upper sky dome: the single {@code glCallList} between {@code getSkyColor} and {@code getStarBrightness}.
     */
    @Inject(
        method = "renderSky(F)V",
        at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glCallList(I)V", remap = false),
        slice = @Slice(
            from = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/WorldClient;getSkyColor(Lnet/minecraft/entity/Entity;F)Lnet/minecraft/util/Vec3;"),
            to = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/WorldClient;getStarBrightness(F)F")),
        require = 1)
    private void clearskies$unifyUpperSky(float partialTicks, CallbackInfo ci) {
        if (ClearSkiesConfig.enabled && ClearSkiesConfig.unifyUpperSky) {
            clearskies$applyHorizonColor();
        }
    }

    /**
     * Lower sky: both {@code glCallList} calls after {@code getPosition} — the black void plate (only
     * reached below the horizon) and the darkened "ground" plate. The callback fires before each draw
     * that actually executes.
     */
    @Inject(
        method = "renderSky(F)V",
        at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glCallList(I)V", remap = false),
        slice = @Slice(
            from = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/EntityClientPlayerMP;getPosition(F)Lnet/minecraft/util/Vec3;")),
        require = 1)
    private void clearskies$unifyLowerSky(float partialTicks, CallbackInfo ci) {
        if (ClearSkiesConfig.enabled && ClearSkiesConfig.unifyLowerSky) {
            clearskies$applyHorizonColor();
        }
    }

    /** Set the current GL color to the clear/fog color, so the next sky list is drawn in that color. */
    @Unique
    private void clearskies$applyHorizonColor() {
        FloatBuffer buf = clearskies$colorBuffer;
        if (buf == null) {
            buf = clearskies$colorBuffer = BufferUtils.createFloatBuffer(16);
        }
        buf.clear();
        GL11.glGetFloat(GL11.GL_COLOR_CLEAR_VALUE, buf);
        GL11.glColor3f(buf.get(0), buf.get(1), buf.get(2));
    }
}
