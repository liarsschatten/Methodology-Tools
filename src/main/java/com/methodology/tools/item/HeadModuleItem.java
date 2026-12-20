package com.methodology.tools.item;

import com.methodology.tools.api.HeadTier;
import java.util.function.Supplier;
import net.minecraft.world.item.Item;

/** The head module of one tier. It fits every tool type. */
public class HeadModuleItem extends Item {
    private final Supplier<HeadTier> tier;

    public HeadModuleItem(Supplier<HeadTier> tier, Properties properties) {
        super(properties);
        this.tier = tier;
    }

    public HeadTier tier() {
        return tier.get();
    }
}
