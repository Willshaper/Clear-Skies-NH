package com.cultivate.clearskies.mixins;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

import com.cultivate.clearskies.SkyUnifier;
import com.cultivate.clearskies.config.ClearSkiesConfig;

import galaxyspace.SolarSystem.planets.mars.dimension.sky.SkyProviderMars;

/**
 * Unifies GalaxySpace's Mars sky.
 *
 * <p>Unlike most GalaxySpace planets (which inherit {@code SkyProviderBase}'s {@code render} and are
 * covered by {@link MixinGSSkyProviderBase}), {@code SkyProviderMars} overrides {@code render}: it draws
 * the dome via the base {@code renderSkyList()} (so the dome is already handled) but paints the brown
 * atmosphere/ground as custom {@code Tessellator} geometry — a gradient built from
 * {@code setColorRGBA_F} calls — instead of the standard ground disc. So in unify mode we recolor every
 * one of those atmosphere vertices to the captured sky color (keeping their alpha), which flattens the
 * brown band into the sky color. In blend mode we leave GalaxySpace's natural atmosphere gradient alone.</p>
 *
 * <p>Mod class → {@code remap = false}; the {@code Tessellator} target is a Minecraft method so its
 * {@code @At} sets {@code remap = true}.</p>
 */
@Mixin(value = SkyProviderMars.class, remap = false)
public abstract class MixinGSSkyProviderMars {

    @ModifyArgs(
        method = "render(FLnet/minecraft/client/multiplayer/WorldClient;Lnet/minecraft/client/Minecraft;)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/Tessellator;setColorRGBA_F(FFFF)V", remap = true),
        require = 0)
    private void clearskies$marsAtmosphere(Args args) {
        SkyUnifier.logHookOnce("GalaxySpace-Mars-Atmosphere");
        if (SkyUnifier.shouldUnify(ClearSkiesConfig.galacticraftSky)) {
            final float[] s = SkyUnifier.skyColor();
            args.set(0, s[0]);
            args.set(1, s[1]);
            args.set(2, s[2]);
        }
    }
}
