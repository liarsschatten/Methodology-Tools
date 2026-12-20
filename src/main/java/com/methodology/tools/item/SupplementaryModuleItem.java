package com.methodology.tools.item;

import com.methodology.tools.api.SupplementaryModule;
import com.methodology.tools.client.ToolTooltips;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Item form of a {@link SupplementaryModule}. */
public class SupplementaryModuleItem extends Item {
    private final Supplier<SupplementaryModule> module;

    public SupplementaryModuleItem(Supplier<SupplementaryModule> module, Properties properties) {
        super(properties);
        this.module = module;
    }

    public SupplementaryModule module() {
        return module.get();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        ToolTooltips.appendModule(module(), tooltip::add);
    }
}
