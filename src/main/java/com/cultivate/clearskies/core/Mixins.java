package com.cultivate.clearskies.core;

import com.gtnewhorizon.gtnhmixins.builders.IMixins;
import com.gtnewhorizon.gtnhmixins.builders.MixinBuilder;

/**
 * Declares the mixins shipped by Clear Skies and which side they apply on.
 *
 * <p>{@code MixinRenderGlobal} targets a client-only class, so it is registered as a CLIENT, EARLY
 * mixin. On a dedicated server this list resolves to empty and nothing is applied.</p>
 */
public enum Mixins implements IMixins {

    RENDER_GLOBAL_UNIFY_SKY(new MixinBuilder("Recolor the sky discs so there is no sky/ground border")
        .addClientMixins("MixinRenderGlobal")
        .setPhase(Phase.EARLY));

    private final MixinBuilder builder;

    Mixins(MixinBuilder builder) {
        this.builder = builder;
    }

    @Override
    public MixinBuilder getBuilder() {
        return this.builder;
    }
}
