package com.cultivate.clearskies.mixins;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.cultivate.clearskies.SkyUnifier;
import com.cultivate.clearskies.config.ClearSkiesConfig;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import twilightforest.client.renderer.TFSkyRenderer;

/**
 * Unifies the Twilight Forest sky.
 *
 * <p>{@code TFSkyRenderer.render} is a near-verbatim copy of vanilla {@code renderSky}: the dome
 * ({@code glColor3f(skyColor)} + {@code glCallList(glSkyList)}, ordinal 0) and, after
 * {@code mc.thePlayer.getPosition}, the void/ground discs ({@code glCallList(glSkyList2)}). The stars are
 * drawn before {@code getPosition}, so the slice safely captures only the ground discs. Same recolor
 * approach as the vanilla mixin.</p>
 *
 * <p>Mod class → {@code remap = false}; the {@code getPosition} anchor is a Minecraft method so its
 * {@code @At} sets {@code remap = true}. {@code require = 0} so a version mismatch on one anchor can't
 * disable the other.</p>
 */
@Mixin(value = TFSkyRenderer.class, remap = false)
public abstract class MixinTFSkyRenderer {

    @Inject(
        method = "render(FLnet/minecraft/client/multiplayer/WorldClient;Lnet/minecraft/client/Minecraft;)V",
        at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glCallList(I)V", ordinal = 0),
        require = 0)
    private void clearskies$tfDome(float partialTicks, WorldClient world, Minecraft mc, CallbackInfo ci) {
        SkyUnifier.logHookOnce("TwilightForest-Dome");
        if (ClearSkiesConfig.enabled && ClearSkiesConfig.twilightForestSky) {
            SkyUnifier.applyHorizonColor();
        }
    }

    @Inject(
        method = "render(FLnet/minecraft/client/multiplayer/WorldClient;Lnet/minecraft/client/Minecraft;)V",
        at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glCallList(I)V"),
        slice = @Slice(
            from = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/EntityClientPlayerMP;getPosition(F)Lnet/minecraft/util/Vec3;", remap = true)),
        require = 0)
    private void clearskies$tfGround(float partialTicks, WorldClient world, Minecraft mc, CallbackInfo ci) {
        SkyUnifier.logHookOnce("TwilightForest-Ground");
        if (ClearSkiesConfig.enabled && ClearSkiesConfig.twilightForestSky) {
            SkyUnifier.applyHorizonColor();
        }
    }
}
