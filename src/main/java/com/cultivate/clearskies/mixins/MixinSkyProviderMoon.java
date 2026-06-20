package com.cultivate.clearskies.mixins;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.cultivate.clearskies.SkyUnifier;
import com.cultivate.clearskies.config.ClearSkiesConfig;

import micdoodle8.mods.galacticraft.core.client.SkyProviderMoon;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;

/**
 * Unifies Galacticraft's Moon sky.
 *
 * <p>{@code SkyProviderMoon.render} mirrors vanilla {@code renderSky}: it draws a black sky dome
 * ({@code glCallList(glSkyList)}, the first {@code glCallList}) and a dark-gray ground disc
 * ({@code glCallList(glSkyList2)} after {@code mc.thePlayer.getPosition}). The seam is the
 * black-sky / gray-ground line at the horizon. We recolor both the dome and the lower disc(s) to the
 * clear/fog color, exactly like the vanilla mixin.</p>
 *
 * <p>This is a mod class, so {@code remap = false} at the class level. The {@code getPosition} anchor is
 * a Minecraft method, so that {@code @At} sets {@code remap = true}; the LWJGL {@code glCallList} calls
 * stay unremapped. The dome is {@code glCallList} ordinal 0; the star list (ordinal 1) is left alone;
 * the lower disc(s) are matched by the slice that starts at {@code getPosition}.</p>
 */
@Mixin(value = SkyProviderMoon.class, remap = false)
public abstract class MixinSkyProviderMoon {

    @Inject(
        method = "render(FLnet/minecraft/client/multiplayer/WorldClient;Lnet/minecraft/client/Minecraft;)V",
        at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glCallList(I)V", ordinal = 0),
        require = 1)
    private void clearskies$unifyMoonDome(float partialTicks, WorldClient world, Minecraft mc, CallbackInfo ci) {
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
    private void clearskies$unifyMoonGround(float partialTicks, WorldClient world, Minecraft mc, CallbackInfo ci) {
        if (ClearSkiesConfig.enabled && ClearSkiesConfig.galacticraftSky) {
            SkyUnifier.applyHorizonColor();
        }
    }
}
