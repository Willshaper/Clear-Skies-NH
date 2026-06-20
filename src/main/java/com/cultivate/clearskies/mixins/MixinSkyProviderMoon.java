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
 * <p>{@code SkyProviderMoon.render} mirrors vanilla {@code renderSky}: a black sky dome
 * ({@code glCallList(glSkyList)}, the first {@code glCallList}) and a dark-gray ground disc
 * ({@code glCallList(glSkyList2)} after {@code mc.thePlayer.getPosition}). We recolor both to the
 * clear/fog color so the black-sky / gray-ground horizon line disappears.</p>
 *
 * <p>This is a mod class, so {@code remap = false} at the class level; the {@code getPosition} anchor is
 * a Minecraft method so its {@code @At} sets {@code remap = true}. Both injects use {@code require = 0}
 * so that if one anchor doesn't match a given Galacticraft version it is skipped rather than aborting
 * the whole mixin (which would drop the dome recolor too). Each logs once via
 * {@link SkyUnifier#logHookOnce} so it is clear which injects actually applied.</p>
 */
@Mixin(value = SkyProviderMoon.class, remap = false)
public abstract class MixinSkyProviderMoon {

    @Inject(
        method = "render(FLnet/minecraft/client/multiplayer/WorldClient;Lnet/minecraft/client/Minecraft;)V",
        at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glCallList(I)V", ordinal = 0),
        require = 0)
    private void clearskies$unifyMoonDome(float partialTicks, WorldClient world, Minecraft mc, CallbackInfo ci) {
        SkyUnifier.logHookOnce("GC-Moon-Dome");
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
    private void clearskies$unifyMoonGround(float partialTicks, WorldClient world, Minecraft mc, CallbackInfo ci) {
        SkyUnifier.logHookOnce("GC-Moon-Ground");
        if (ClearSkiesConfig.enabled && ClearSkiesConfig.galacticraftSky) {
            SkyUnifier.applyHorizonColor();
        }
    }
}
