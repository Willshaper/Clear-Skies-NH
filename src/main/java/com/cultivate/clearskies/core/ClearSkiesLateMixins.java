package com.cultivate.clearskies.core;

import java.util.List;
import java.util.Set;

import com.gtnewhorizon.gtnhmixins.ILateMixinLoader;
import com.gtnewhorizon.gtnhmixins.LateMixin;
import com.gtnewhorizon.gtnhmixins.builders.IMixins;

/**
 * Loads the LATE mixins (those targeting other mods' sky renderers: Botania, Galacticraft).
 *
 * <p>Late mixins target mod classes, which only exist after mod discovery, so they can't go through
 * the early ({@link ClearSkiesCore}) path. The {@link LateMixin} annotation causes this class to be
 * constructed when mixins are ready; {@link IMixins#getLateMixins} returns only the {@code Phase.LATE}
 * entries from {@link Mixins} whose required mod/class is present.</p>
 */
@LateMixin
public class ClearSkiesLateMixins implements ILateMixinLoader {

    @Override
    public String getMixinConfig() {
        return "mixins.clearskies.late.json";
    }

    @Override
    public List<String> getMixins(Set<String> loadedMods) {
        return IMixins.getLateMixins(Mixins.class, loadedMods);
    }
}
