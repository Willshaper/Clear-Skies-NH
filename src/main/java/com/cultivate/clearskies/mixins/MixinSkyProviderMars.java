package com.cultivate.clearskies.mixins;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.cultivate.clearskies.SkyUnifier;
import com.cultivate.clearskies.config.ClearSkiesConfig;

import micdoodle8.mods.galacticraft.planets.mars.client.SkyProviderMars;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;

/**
 * Unifies Galacticraft's Mars sky.
 *
 * <p>{@code SkyProviderMars.render} mirrors vanilla {@code renderSky}: it draws the sky dome
 * ({@code glCallList(glSkyList)}, the first {@code glCallList}) with the (reddish) sky color + fog, and
 * a ground disc ({@code glCallList(glSkyList2)} after {@code mc.thePlayer.getPosition}) with a darkened
 * sky color. We recolor both to the clear/fog color so the horizon border disappears.</p>
 *
 * <p>Same structure and approach as {@link MixinSkyProviderMoon}.</p>
 */
@Mixin(value = SkyProviderMars.class, remap = false)
public abstract class MixinSkyProviderMars {

    @Inject(
        method = "render(FLnet/minecraft/client/multiplayer/WorldClient;Lnet/minecraft/client/Minecraft;)V",
        at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glCallList(I)V", ordinal = 0),
        require = 1)
    private void clearskies$unifyMarsDome(float partialTicks, WorldClient world, Minecraft mc, CallbackInfo ci) {
        if (ClearSkiesConfig.enabled && ClearSkiesConfig.galacticraftSky) {
            SkyUnifier.applyHorizonColor();
        }
    }

    @Inject(
        method = "render(FLnet/minecraft/client/multiplayer/WorldClient;Lnet/minecraft/client/Minecraft;)V",
        at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glCallList(I)V"),
        slice = @Slice(
            from = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/EntityClientPlayerMP;getPosition(F)Lnet/minecraft/util/Vec3;", remap = true)),
        require = 1)
    private void clearskies$unifyMarsGround(float partialTicks, WorldClient world, Minecraft mc, CallbackInfo ci) {
        if (ClearSkiesConfig.enabled && ClearSkiesConfig.galacticraftSky) {
            SkyUnifier.applyHorizonColor();
        }
    }
}
