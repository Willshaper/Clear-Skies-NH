package com.cultivate.clearskies.mixins;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.cultivate.clearskies.SkyUnifier;

import net.minecraft.client.renderer.EntityRenderer;

/**
 * Drives the framebuffer clear color and the terrain fog color to the captured sky color, so the sky is
 * uniform with no leftover band even when a dimension's natural fog color differs from its sky color.
 *
 * <ul>
 *   <li>{@code updateFogColor} computes the fog color and calls {@code glClearColor}; re-issuing it with
 *       the sky color makes the background that shows at the horizon match the sky.</li>
 *   <li>{@code setupFog} pushes the fog color into GL ({@code glFog(GL_FOG_COLOR, ...)}) for terrain;
 *       re-issuing it with the sky color makes distant terrain haze to the sky color instead of the
 *       dimension's own fog (this is what fixes e.g. the orange band at the Mars horizon).</li>
 * </ul>
 *
 * <p>Both only fire for the dimension {@link SkyUnifier} just captured a sky color for, so unhandled
 * dimensions keep their normal fog. Plain GL calls only — no field shadows — to stay robust across
 * mappings. The sky dome itself is flattened separately by disabling its fog in {@link SkyUnifier#onDome()}.</p>
 */
@Mixin(EntityRenderer.class)
public abstract class MixinEntityRenderer {

    @Inject(method = "updateFogColor(F)V", at = @At("TAIL"))
    private void clearskies$matchClearColorToSky(float partialTicks, CallbackInfo ci) {
        final float[] color = SkyUnifier.fogColor();
        if (color != null) {
            GL11.glClearColor(color[0], color[1], color[2], 0.0F);
        }
    }

    @Inject(method = "setupFog(IF)V", at = @At("TAIL"))
    private void clearskies$matchFogToSky(int fogMode, float partialTicks, CallbackInfo ci) {
        final float[] color = SkyUnifier.fogColor();
        if (color != null) {
            GL11.glFog(GL11.GL_FOG_COLOR, SkyUnifier.fogColorBuffer(color));
        }
    }
}
