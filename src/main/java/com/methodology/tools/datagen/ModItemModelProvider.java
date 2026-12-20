package com.methodology.tools.datagen;

import com.methodology.tools.MethodologyTools;
import com.methodology.tools.client.ClientSetup;
import com.methodology.tools.registry.ModItems;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

final class ModItemModelProvider extends ItemModelProvider {
    ModItemModelProvider(PackOutput output, ExistingFileHelper files) {
        super(output, MethodologyTools.MOD_ID, files);
    }

    @Override
    protected void registerModels() {
        basicItem(ModItems.TOOL_BINDING.get());
        ModItems.MODULES.forEach(module -> basicItem(module.get()));
        ModItems.HEADS.forEach(head -> withExistingParent(head.getId().getPath(), "item/generated")
                .texture("layer0", modLoc("item/head_module")));
        ModItems.BASES.forEach(base -> {
            String name = base.getId().getPath();
            layers(name, name.substring(0, name.length() - "_base".length()), 1);
        });
        ModItems.TOOLS.forEach(tool -> tool(tool.getId().getPath()));
    }

    /** The plain model shows only the base. Overrides add the head, then the accent if a module is installed. */
    private void tool(String type) {
        ItemModelBuilder withHead = layers(type + "_with_head", type, 2);
        ItemModelBuilder withModules = layers(type + "_with_modules", type, 3);
        layers(type, type, 1)
                .override().predicate(ClientSetup.HEAD_PROPERTY, 1.0F).model(withHead).end()
                .override().predicate(ClientSetup.HEAD_PROPERTY, 1.0F).predicate(ClientSetup.MODULES_PROPERTY, 1.0F)
                .model(withModules).end();
    }

    private ItemModelBuilder layers(String name, String type, int count) {
        ResourceLocation[] textures = {
            modLoc("item/tool/" + type + "/base"), modLoc("item/tool/" + type + "/head"), modLoc("item/tool/" + type + "/accent")
        };
        ItemModelBuilder model = withExistingParent(name, "item/handheld");
        for (int layer = 0; layer < count; layer++) {
            model.texture("layer" + layer, textures[layer]);
        }
        return model;
    }
}
