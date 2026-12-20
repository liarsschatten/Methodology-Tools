# Methodology Tools

A NeoForge mod for Minecraft 1.21.1 that adds modular, unbreakable tools. It is the base tool mod of a larger series: later mods can add heads, modules and tool types, and replace the recipes.

## Module system

Every tool has three parts:

| Part | Decides | Required |
|---|---|---|
| **Tool Base** | tool type: what it mines, abilities, attack speed, number of slots and allowed modules | yes |
| **Head Module** | mining speed, attack damage, break level, enchantability, fire resistance | yes |
| **Supplementary Modules** | add-ons such as Mining Speed ×1.35 or Damage ×1.30 | no |

There is one head per tier, and it fits every tool type. All tool types with the same head deal the same damage unless a Damage Multiplier Module is installed.

| Tool type | Slots | Allowed modules |
|---|---|---|
| Pickaxe, Shovel, Hoe, Terrabreaker | 1 | Mining Speed |
| Axe | 2 | Mining Speed, Damage Multiplier |
| Dagger | 1 | Damage Multiplier |

### In the crafting grid

| Grid | Result |
|---|---|
| Tool Base + Ferric Head | a new tool |
| tool + another head | head swapped, old head returned |
| tool + module | module installed, if it is allowed, a slot is free and it isn't installed yet |
| tool alone | last installed module removed and returned |

Enchantments, name, modules and modes are kept.

### Controls

| Key | Action |
|---|---|
| `V` | toggle 3x3 mining (and tilling) |
| `B` | toggle the built-in Silk Touch |

The Dagger supports neither. The Terrabreaker strips logs and flattens paths on use, and tills on sneak + use.

### Good to know

- **Break levels follow vanilla.** Ferric equals iron, so it mines diamond ore but not obsidian.
- **Modes and parts are data components:** `methodology_tools:head`, `supplementary`, `mining_mode` and `silk_mode`.
- **The config is `config/methodology_tools-common.toml`.** Common configs are not synced, so clients and servers should use the same values. Otherwise tooltips and the block breaking animation are off.
- **Lowering a slot count keeps installed modules on the tool.** The surplus ones have no effect until removed.

## Development

```
./gradlew build               # jar in build/libs
./gradlew runData             # regenerates src/generated/resources
./gradlew runGameTestServer   # runs the GameTests
./gradlew runClient
./gradlew runServer           # type "stop" to shut it down
```

The textures in `src/main/resources/assets/methodology_tools/textures/item` are placeholders. Each `tool/<type>/` folder holds `base`, `head` (greyscale, tinted by tier) and `accent` (shown when a module is installed).

## Extending the mod

The API is in `com.methodology.tools.api`. The examples below belong to an addon with the mod ID `my_addon`. Call `register(modBus)` on every `DeferredRegister` in your mod constructor.

### (a) Register a new head tier

```java
static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("my_addon");
static final DeferredRegister<HeadTier> TIERS =
        DeferredRegister.create(MethodologyRegistries.HEAD_TIER_KEY, "my_addon");

// The lambda is needed because the item and the tier refer to each other.
static final DeferredItem<HeadModuleItem> QUANTUM_HEAD = ITEMS.registerItem("quantum_head",
        properties -> new HeadModuleItem(() -> MyAddon.QUANTUM.get(), properties.fireResistant()));

static final DeferredHolder<HeadTier, HeadTier> QUANTUM = TIERS.register("quantum", () -> HeadTier.builder()
        .speed(18.0)
        .attackDamageBonus(9.0)
        .incorrectBlocks(INCORRECT_FOR_QUANTUM_TOOL)
        .enchantmentValue(25)
        .fireResistant()
        .color(0x55FF99)
        .headItem(QUANTUM_HEAD)
        .build());
```

You also need:

- the translations `head_tier.my_addon.quantum` and `item.my_addon.quantum_head`;
- an item model for the head. To reuse the greyscale texture `methodology_tools:item/head_module`, register an item colour handler for your item;
- the block tag `INCORRECT_FOR_QUANTUM_TOOL`. If the tier introduces blocks that lower tiers can't mine, add those blocks to the `incorrect_for_*` tags of the lower tiers.

The head then fits every tool, and tools with it appear in the creative tab. Tools are tinted automatically.

To make blocks require an existing upper tier, add them to `methodology_tools:needs_voidbound_tool` or `methodology_tools:needs_singularity_tool`.

### (b) Register a new supplementary module and assign it to tool types

Override only the hooks you need. The defaults change nothing.

```java
static final DeferredRegister<SupplementaryModule> MODULES =
        DeferredRegister.create(MethodologyRegistries.SUPPLEMENTARY_MODULE_KEY, "my_addon");

static final DeferredItem<SupplementaryModuleItem> SWIFT_MODULE = ITEMS.registerItem("swift_module",
        properties -> new SupplementaryModuleItem(() -> MyAddon.SWIFT.get(), properties));

static final DeferredHolder<SupplementaryModule, SupplementaryModule> SWIFT = MODULES.register("swift",
        () -> new SupplementaryModule(SWIFT_MODULE) {
            @Override
            public float modifyAttackSpeed(ItemStack tool, float attacksPerSecond) {
                return attacksPerSecond * 1.2F;
            }
        });
```

Available hooks: `modifyMiningSpeed`, `modifyAttackDamage`, `modifyAttackSpeed`, `onBlockBroken`, `onHit` and `appendTooltip`. They run in installation order.

Then add the module's **item** to the `allowed_for` tag of each tool type that should accept it. For the Dagger, that is `data/methodology_tools/tags/item/supplementary/allowed_for/dagger.json`:

```json
{ "values": ["my_addon:swift_module"] }
```

In datagen, use `tag(MethodologyTags.allowedFor(toolTypeId))`. A datapack can do the same. Add the translations `supplementary_module.my_addon.swift` and `item.my_addon.swift_module`.

New tool types go into `MethodologyRegistries.TOOL_TYPE_KEY` with `ToolType.builder()`, plus a `ModularToolItem` for the tool. Their tag is `<namespace>:supplementary/allowed_for/<path>`. The addon supplies the model, tint and creative tab entries for its own tools.

### (c) Override the temporary vanilla recipes

All recipes have fixed IDs in the `methodology_tools` namespace:

| ID | Recipe |
|---|---|
| `component/tool_binding` | Tool Binding |
| `tool_base/<type>` | Tool Bases |
| `head/<tier>` | Head Modules |
| `module/mining_speed`, `module/damage_multiplier` | Supplementary Modules |
| `tool/<type>` | Tool Base + Ferric Head |
| `module_install` | installing, swapping and removing parts (keep this one) |

**Replace** a recipe by shipping a file with the same path, for example `data/methodology_tools/recipe/head/ferric.json`. Any recipe type works, including your own machine's.

**Remove** a recipe with a file at that path whose condition is never true:

```json
{
  "neoforge:conditions": [{ "type": "neoforge:false" }],
  "type": "minecraft:crafting_shapeless",
  "ingredients": [{ "item": "minecraft:barrier" }],
  "result": { "id": "minecraft:barrier" }
}
```

A mod that does this must load after this one, so declare the dependency in `neoforge.mods.toml`:

```toml
[[dependencies.my_addon]]
    modId="methodology_tools"
    type="required"
    versionRange="[1.0.0,)"
    ordering="AFTER"
    side="BOTH"
```

## License

MIT License.
