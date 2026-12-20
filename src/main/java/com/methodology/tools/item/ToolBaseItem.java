package com.methodology.tools.item;

import com.methodology.tools.api.ToolType;
import java.util.function.Supplier;
import net.minecraft.world.item.Item;

/** Crafting component that determines the type of the assembled tool. */
public class ToolBaseItem extends Item {
    private final Supplier<ToolType> toolType;

    public ToolBaseItem(Supplier<ToolType> toolType, Properties properties) {
        super(properties);
        this.toolType = toolType;
    }

    public ToolType toolType() {
        return toolType.get();
    }
}
