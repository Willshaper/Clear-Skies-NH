package com.cultivate.clearskies.mixins;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.cultivate.clearskies.SkyUnifier;

import net.minecraft.client.renderer.EntityRenderer;

/**
 * In unify mode, sets the framebuffer clear color to the captured sky color.
 *
 * <p>{@code updateFogColor} computes the fog color and calls {@code glClearColor} with it; the world is
 * cleared to that color just afterwards. By re-issuing {@code glClearColor} with the sky color at the
 * tail, the background that shows through at the horizon also becomes the sky color, so unify mode has
 * no leftover band there. (The sky dome itself is flattened separately by disabling its fog in
 * {@link SkyUnifier#onDome()}; terrain fog is intentionally left untouched.)</p>
 *
 * <p>Only fires for the dimension {@link SkyUnifier} just captured a sky color for (see
 * {@link SkyUnifier#fogOverride()}), so blended/unhandled dimensions keep their normal background. Uses a
 * plain {@code glClearColor} call only — no field shadows — to stay robust across mappings.</p>
 */
@Mixin(EntityRenderer.class)
public abstract class MixinEntityRenderer {

    @Inject(method = "updateFogColor(F)V", at = @At("TAIL"))
    private void clearskies$matchClearColorToSky(float partialTicks, CallbackInfo ci) {
        final float[] color = SkyUnifier.fogOverride();
        if (color != null) {
            GL11.glClearColor(color[0], color[1], color[2], 0.0F);
        }
    }
}
