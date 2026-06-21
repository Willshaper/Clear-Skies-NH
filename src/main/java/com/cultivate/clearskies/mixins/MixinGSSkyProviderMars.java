package com.cultivate.clearskies.mixins;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.cultivate.clearskies.SkyUnifier;
import com.cultivate.clearskies.config.ClearSkiesConfig;

import galaxyspace.BarnardsSystem.planets.barnardaC.dimension.sky.SkyProviderBarnardaC;
import galaxyspace.SolarSystem.planets.mars.dimension.sky.SkyProviderMars;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;

/**
 * Replaces GalaxySpace's Mars sky with the Barnarda C sky.
 *
 * <p>Mars's own {@code SkyProviderMars} overrides {@code render()} and paints a bespoke
 * atmosphere/ground as inline {@code Tessellator} geometry that doesn't fit the standard sky-disc model,
 * so it can't be cleanly unified by recoloring. {@code SkyProviderBarnardaC}, by contrast, inherits
 * {@code SkyProviderBase}'s standard {@code render()} (dome via {@code renderSkyList} + ground via
 * {@code renderSkyList2}, both handled by {@link MixinGSSkyProviderBase}) and casts nothing
 * dimension-specific, so it renders and unifies correctly in any dimension.</p>
 *
 * <p>So when the mod is enabled, we cancel Mars's own render and delegate to a cached Barnarda C sky
 * instead — it unifies via the normal path and inherits the clear/fog handling in
 * {@code MixinEntityRenderer}. The instance is created lazily on the render thread (its constructor
 * builds GL display lists) and reused.</p>
 */
@Mixin(value = SkyProviderMars.class, remap = false)
public abstract class MixinGSSkyProviderMars {

    @Unique
    private static SkyProviderBarnardaC clearskies$barnardaSky;

    @Inject(
        method = "render(FLnet/minecraft/client/multiplayer/WorldClient;Lnet/minecraft/client/Minecraft;)V",
        at = @At("HEAD"),
        cancellable = true,
        require = 0)
    private void clearskies$useBarnardaCSky(float partialTicks, WorldClient world, Minecraft mc, CallbackInfo ci) {
        SkyUnifier.logHookOnce("GalaxySpace-Mars-Replace");
        if (SkyUnifier.shouldUnify(ClearSkiesConfig.galacticraftSky)) {
            if (clearskies$barnardaSky == null) {
                clearskies$barnardaSky = new SkyProviderBarnardaC();
            }
            clearskies$barnardaSky.render(partialTicks, world, mc);
            ci.cancel();
        }
    }
}
