package com.cultivate.clearskies.mixins;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.cultivate.clearskies.SkyUnifier;
import com.cultivate.clearskies.config.ClearSkiesConfig;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import vazkii.botania.client.render.world.SkyblockSkyRenderer;

/**
 * Unifies Botania's Garden of Glass (Skyblock) sky.
 *
 * <p>{@code SkyblockSkyRenderer.render} is a custom {@code IRenderHandler} used for the Skyblock world
 * type, so the vanilla {@link MixinRenderGlobal} never runs there. It draws the same upper sky dome
 * ({@code glCallList(glSkyList)}, the first {@code glCallList}) with the sky color + fog, but no lower
 * ground disc — so we only need to recolor that dome to the clear/fog color to remove the seam.</p>
 *
 * <p>This is a mod class, so {@code remap = false} at the class level (its {@code render} method is not
 * obfuscated). {@code ordinal = 0} is the dome; the later {@code glCallList}s are the animated star
 * layers, which we leave alone. The mixin is only queued when the class is present (see
 * {@code TargetMods}).</p>
 */
@Mixin(value = SkyblockSkyRenderer.class, remap = false)
public abstract class MixinSkyblockSkyRenderer {

    @Inject(
        method = "render(FLnet/minecraft/client/multiplayer/WorldClient;Lnet/minecraft/client/Minecraft;)V",
        at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glCallList(I)V", ordinal = 0),
        require = 1)
    private void clearskies$unifyBotaniaSky(float partialTicks, WorldClient world, Minecraft mc, CallbackInfo ci) {
        SkyUnifier.logHookOnce("Botania");
        if (ClearSkiesConfig.enabled && ClearSkiesConfig.botaniaSky) {
            SkyUnifier.applyHorizonColor();
        }
    }
}
