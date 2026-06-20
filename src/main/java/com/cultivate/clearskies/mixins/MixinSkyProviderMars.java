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
 * Unifies Galacticraft's Mars sky. Same structure and approach as {@link MixinSkyProviderMoon}:
 * recolor the sky dome ({@code glCallList} ordinal 0) and the ground disc(s) (after
 * {@code mc.thePlayer.getPosition}) to the clear/fog color. Both injects use {@code require = 0} and
 * log once so a version mismatch on one anchor can't disable the other.
 */
@Mixin(value = SkyProviderMars.class, remap = false)
public abstract class MixinSkyProviderMars {

    @Inject(
        method = "render(FLnet/minecraft/client/multiplayer/WorldClient;Lnet/minecraft/client/Minecraft;)V",
        at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glCallList(I)V", ordinal = 0),
        require = 0)
    private void clearskies$unifyMarsDome(float partialTicks, WorldClient world, Minecraft mc, CallbackInfo ci) {
        SkyUnifier.logHookOnce("GC-Mars-Dome");
        if (ClearSkiesConfig.enabled && ClearSkiesConfig.galacticraftSky) {
            SkyUnifier.applyHorizonColor();
        }
    }

    @Inject(
        method = "render(FLnet/minecraft/client/multiplayer/WorldClient;Lnet/minecraft/client/Minecraft;)V",
        at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glCallList(I)V"),
        slice = @Slice(
            from = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/EntityClientPlayerMP;getPosition(F)Lnet/minecraft/util/Vec3;", remap = true)),
        require = 0)
    private void clearskies$unifyMarsGround(float partialTicks, WorldClient world, Minecraft mc, CallbackInfo ci) {
        SkyUnifier.logHookOnce("GC-Mars-Ground");
        if (ClearSkiesConfig.enabled && ClearSkiesConfig.galacticraftSky) {
            SkyUnifier.applyHorizonColor();
        }
    }
}
