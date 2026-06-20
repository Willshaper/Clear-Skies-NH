package com.cultivate.clearskies.mixins;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.cultivate.clearskies.SkyUnifier;
import com.cultivate.clearskies.config.ClearSkiesConfig;

import de.katzenpapst.amunra.world.SkyProviderDynamic;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;

/**
 * Unifies AmunRa's planet skies.
 *
 * <p>{@code SkyProviderDynamic.render} follows the vanilla pattern: the dome ({@code glCallList(glSkyList)},
 * ordinal 0) and, after {@code mc.thePlayer.getPosition}, the void/ground discs ({@code glCallList(glSkyList2)}).
 * The asteroid and star lists are drawn from separate methods, so within {@code render} the slice from
 * {@code getPosition} captures only the ground discs. {@code SkyProviderMothership} extends this class and
 * delegates its normal sky to {@code super.render(...)}, so it is covered too.</p>
 *
 * <p>Mod class → {@code remap = false}; the {@code getPosition} anchor is a Minecraft method so its
 * {@code @At} sets {@code remap = true}. {@code require = 0} for resilience to version differences.</p>
 */
@Mixin(value = SkyProviderDynamic.class, remap = false)
public abstract class MixinAmunRaSkyProviderDynamic {

    @Inject(
        method = "render(FLnet/minecraft/client/multiplayer/WorldClient;Lnet/minecraft/client/Minecraft;)V",
        at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glCallList(I)V", ordinal = 0),
        require = 0)
    private void clearskies$amunRaDome(float partialTicks, WorldClient world, Minecraft mc, CallbackInfo ci) {
        SkyUnifier.logHookOnce("AmunRa-Dome");
        if (ClearSkiesConfig.enabled && ClearSkiesConfig.amunRaSky) {
            SkyUnifier.applyHorizonColor();
        }
    }

    @Inject(
        method = "render(FLnet/minecraft/client/multiplayer/WorldClient;Lnet/minecraft/client/Minecraft;)V",
        at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glCallList(I)V"),
        slice = @Slice(
            from = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/EntityClientPlayerMP;getPosition(F)Lnet/minecraft/util/Vec3;", remap = true)),
        require = 0)
    private void clearskies$amunRaGround(float partialTicks, WorldClient world, Minecraft mc, CallbackInfo ci) {
        SkyUnifier.logHookOnce("AmunRa-Ground");
        if (ClearSkiesConfig.enabled && ClearSkiesConfig.amunRaSky) {
            SkyUnifier.applyHorizonColor();
        }
    }
}
