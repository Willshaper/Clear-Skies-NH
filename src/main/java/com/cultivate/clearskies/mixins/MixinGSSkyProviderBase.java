package com.cultivate.clearskies.mixins;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.cultivate.clearskies.SkyUnifier;
import com.cultivate.clearskies.config.ClearSkiesConfig;

import galaxyspace.core.render.sky.SkyProviderBase;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;

/**
 * Unifies GalaxySpace's planet skies.
 *
 * <p>Every GalaxySpace planet sky (Barnarda C, etc.) extends {@code galaxyspace.core.render.sky.SkyProviderBase}
 * and inherits its {@code render -> renderDefault} path, which draws the sky dome in {@code renderSkyList()}
 * ({@code glColor3f(skyColor)} + {@code glCallList(glSkyList)}) and the void/ground discs in
 * {@code renderSkyList2(...)} ({@code glCallList(glSkyList2)}). Mixing the base class therefore covers all
 * GalaxySpace planets at once — including PersonalSpace dimensions that borrow a GalaxySpace sky (which
 * instantiate {@code SkyProviderBarnardaC}, a subclass).</p>
 *
 * <p>These are dedicated draw methods, so the {@code glCallList} targets are unambiguous. Mod class →
 * {@code remap = false}; {@code require = 0} so a version mismatch on one method can't disable the other.</p>
 */
@Mixin(value = SkyProviderBase.class, remap = false)
public abstract class MixinGSSkyProviderBase {

    @Inject(
        method = "renderSkyList()V",
        at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glCallList(I)V", ordinal = 0),
        require = 0)
    private void clearskies$gsDome(CallbackInfo ci) {
        SkyUnifier.logHookOnce("GalaxySpace-Dome");
        if (ClearSkiesConfig.enabled && ClearSkiesConfig.galacticraftSky) {
            SkyUnifier.applyHorizonColor();
        }
    }

    @Inject(
        method = "renderSkyList2(FLnet/minecraft/client/multiplayer/WorldClient;Lnet/minecraft/client/Minecraft;)V",
        at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glCallList(I)V"),
        require = 0)
    private void clearskies$gsGround(float partialTicks, WorldClient world, Minecraft mc, CallbackInfo ci) {
        SkyUnifier.logHookOnce("GalaxySpace-Ground");
        if (ClearSkiesConfig.enabled && ClearSkiesConfig.galacticraftSky) {
            SkyUnifier.applyHorizonColor();
        }
    }
}
