package com.cultivate.clearskies.core;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.gtnewhorizon.gtnhmixins.IEarlyMixinLoader;
import com.gtnewhorizon.gtnhmixins.builders.IMixins;

import cpw.mods.fml.relauncher.IFMLLoadingPlugin;

/**
 * Early-mixin loader for Clear Skies.
 *
 * <p>Our mixin targets {@code net.minecraft.client.renderer.RenderGlobal}, a vanilla class, so it has
 * to be applied as an <em>early</em> mixin. The GTNH mixin system requires both {@link IFMLLoadingPlugin}
 * (so FML loads us early) and {@link IEarlyMixinLoader} (so UniMixins picks up our config + class list).</p>
 */
@IFMLLoadingPlugin.MCVersion("1.7.10")
public class ClearSkiesCore implements IFMLLoadingPlugin, IEarlyMixinLoader {

    @Override
    public String getMixinConfig() {
        return "mixins.clearskies.early.json";
    }

    @Override
    public List<String> getMixins(Set<String> loadedCoreMods) {
        return IMixins.getEarlyMixins(Mixins.class, loadedCoreMods);
    }

    @Override
    public String[] getASMTransformerClass() {
        return new String[0];
    }

    @Override
    public String getModContainerClass() {
        return null;
    }

    @Override
    public String getSetupClass() {
        return null;
    }

    @Override
    public void injectData(Map<String, Object> data) {
        // no-op
    }

    @Override
    public String getAccessTransformerClass() {
        return null;
    }

    @Override
    public String toString() {
        // The early-mixin loader uses toString() to identify coremods.
        return "Clear Skies Core";
    }
}
