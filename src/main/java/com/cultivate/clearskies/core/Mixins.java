package com.cultivate.clearskies.core;

import com.gtnewhorizon.gtnhmixins.builders.IMixins;
import com.gtnewhorizon.gtnhmixins.builders.MixinBuilder;

/**
 * Declares the mixins shipped by Clear Skies, their side, and their phase.
 *
 * <p>The vanilla mixin targets a vanilla class, so it is EARLY. The Botania/Galacticraft mixins target
 * mod classes, so they are LATE and are each gated on the presence of the exact renderer class they
 * target (via {@link TargetMods}). All are CLIENT only — on a dedicated server this resolves to empty.</p>
 */
public enum Mixins implements IMixins {

    RENDER_GLOBAL_UNIFY_SKY(new MixinBuilder("Recolor the vanilla sky discs so there is no sky/ground border")
        .addClientMixins("MixinRenderGlobal")
        .setPhase(Phase.EARLY)),

    ENTITY_RENDERER_FOG(new MixinBuilder("Match the fog/clear color to the sky color in unify mode")
        .addClientMixins("MixinEntityRenderer")
        .setPhase(Phase.EARLY)),

    BOTANIA_SKYBLOCK_SKY(new MixinBuilder("Unify Botania's Garden of Glass (Skyblock) sky")
        .addClientMixins("MixinSkyblockSkyRenderer")
        .setPhase(Phase.LATE)
        .addRequiredMod(TargetMods.BOTANIA_SKYBLOCK)),

    GALACTICRAFT_MOON_SKY(new MixinBuilder("Unify Galacticraft's Moon sky")
        .addClientMixins("MixinSkyProviderMoon")
        .setPhase(Phase.LATE)
        .addRequiredMod(TargetMods.GALACTICRAFT_MOON)),

    GALACTICRAFT_MARS_SKY(new MixinBuilder("Unify Galacticraft's Mars sky")
        .addClientMixins("MixinSkyProviderMars")
        .setPhase(Phase.LATE)
        .addRequiredMod(TargetMods.GALACTICRAFT_MARS)),

    GALAXYSPACE_SKY(new MixinBuilder("Unify GalaxySpace's planet skies (also used by PersonalSpace)")
        .addClientMixins("MixinGSSkyProviderBase")
        .setPhase(Phase.LATE)
        .addRequiredMod(TargetMods.GALAXYSPACE)),

    GALAXYSPACE_MARS_SKY(new MixinBuilder("Unify GalaxySpace's Mars atmosphere (custom render path)")
        .addClientMixins("MixinGSSkyProviderMars")
        .setPhase(Phase.LATE)
        .addRequiredMod(TargetMods.GALAXYSPACE_MARS)),

    AMUNRA_SKY(new MixinBuilder("Unify AmunRa's planet skies")
        .addClientMixins("MixinAmunRaSkyProviderDynamic")
        .setPhase(Phase.LATE)
        .addRequiredMod(TargetMods.AMUNRA)),

    TWILIGHT_FOREST_SKY(new MixinBuilder("Unify the Twilight Forest sky")
        .addClientMixins("MixinTFSkyRenderer")
        .setPhase(Phase.LATE)
        .addRequiredMod(TargetMods.TWILIGHT_FOREST));

    private final MixinBuilder builder;

    Mixins(MixinBuilder builder) {
        this.builder = builder;
    }

    @Override
    public MixinBuilder getBuilder() {
        return this.builder;
    }
}
