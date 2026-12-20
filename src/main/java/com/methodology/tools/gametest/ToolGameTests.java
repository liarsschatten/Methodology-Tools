package com.methodology.tools.gametest;

import com.methodology.tools.MethodologyTools;
import com.methodology.tools.api.HeadTier;
import com.methodology.tools.api.MethodologyRegistries;
import com.methodology.tools.api.MethodologyTags;
import com.methodology.tools.config.ToolsConfig;
import com.methodology.tools.item.MiningMode;
import com.methodology.tools.item.ModularToolItem;
import com.methodology.tools.logic.ModuleSlotHelper;
import com.methodology.tools.logic.ToolStatsCalculator;
import com.methodology.tools.network.ModNetworking;
import com.methodology.tools.registry.ModDataComponents;
import com.methodology.tools.registry.ModItems;
import com.methodology.tools.registry.ModRegistries;
import com.mojang.authlib.GameProfile;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Covers the acceptance criteria that can be checked without a client. */
@GameTestHolder(MethodologyTools.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ToolGameTests {
    private static final String EMPTY = "empty";
    private static final BlockPos CENTER = new BlockPos(4, 4, 4);

    private ToolGameTests() {}

    // Break levels

    @GameTest(template = EMPTY)
    public static void headDecidesBreakLevel(GameTestHelper helper) {
        ItemStack ferric = tool(ModItems.PICKAXE.get(), ModRegistries.FERRIC.get());
        ItemStack crystalline = tool(ModItems.PICKAXE.get(), ModRegistries.CRYSTALLINE.get());
        assertDrops(helper, ferric, Blocks.IRON_ORE, Items.RAW_IRON, 1);
        // Same as vanilla iron, whose incorrect_for_iron_tool tag only excludes blocks that need diamond.
        assertDrops(helper, ferric, Blocks.DIAMOND_ORE, Items.DIAMOND, 1);
        assertDrops(helper, ferric, Blocks.OBSIDIAN, Items.OBSIDIAN, 0);
        assertDrops(helper, crystalline, Blocks.OBSIDIAN, Items.OBSIDIAN, 1);
        assertDrops(helper, new ItemStack(ModItems.PICKAXE.get()), Blocks.STONE, Items.COBBLESTONE, 0);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void terrabreakerMinesEverything(GameTestHelper helper) {
        ItemStack stack = tool(ModItems.TERRABREAKER.get(), ModRegistries.FERRIC.get());
        for (Block block : List.of(Blocks.STONE, Blocks.OAK_LOG, Blocks.DIRT, Blocks.OAK_LEAVES)) {
            helper.assertValueEqual(stack.getDestroySpeed(block.defaultBlockState()), 6.0F, "speed on " + block);
        }
        helper.assertValueEqual(stack.getDestroySpeed(Blocks.GLASS.defaultBlockState()), 1.0F, "speed on glass");
        ItemStack dagger = tool(ModItems.DAGGER.get(), ModRegistries.FERRIC.get());
        helper.assertValueEqual(dagger.getDestroySpeed(Blocks.COBWEB.defaultBlockState()), 15.0F, "dagger speed on cobweb");
        assertDrops(helper, dagger, Blocks.COBWEB, Items.STRING, 1);
        helper.succeed();
    }

    // Damage

    @GameTest(template = EMPTY)
    public static void allToolTypesDealEqualDamage(GameTestHelper helper) {
        for (HeadTier tier : MethodologyRegistries.HEAD_TIERS) {
            for (var item : ModItems.TOOLS) {
                ItemStack stack = tool(item.get(), tier);
                double attribute = stack.getAttributeModifiers().modifiers().stream()
                        .filter(entry -> entry.attribute().is(Attributes.ATTACK_DAMAGE))
                        .mapToDouble(entry -> entry.modifier().amount()).sum();
                helper.assertValueEqual(ToolStatsCalculator.attackDamage(stack), 1.0F + tier.getAttackDamageBonus(), "shown damage");
                helper.assertValueEqual((float) attribute, tier.getAttackDamageBonus(), "damage attribute of " + item.getId());
            }
        }
        ItemStack headless = new ItemStack(ModItems.DAGGER.get());
        helper.assertValueEqual(ToolStatsCalculator.attackDamage(headless), 1.0F, "headless damage");
        ItemStack boosted = ModuleSlotHelper.withModule(tool(ModItems.DAGGER.get(), ModRegistries.FERRIC.get()),
                ModRegistries.DAMAGE_MULTIPLIER.get());
        helper.assertTrue(Math.abs(ToolStatsCalculator.attackDamage(boosted) - 3.9F) < 1.0E-4F, "boosted damage should be 3.9");
        ItemStack fast = ModuleSlotHelper.withModule(tool(ModItems.PICKAXE.get(), ModRegistries.FERRIC.get()),
                ModRegistries.MINING_SPEED.get());
        helper.assertTrue(Math.abs(fast.getDestroySpeed(Blocks.STONE.defaultBlockState()) - 8.1F) < 1.0E-4F, "boosted speed should be 8.1");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void daggerBackstabs(GameTestHelper helper) {
        float front = damageDealt(helper, ModItems.DAGGER.get(), Direction.NORTH);
        float behind = damageDealt(helper, ModItems.DAGGER.get(), Direction.SOUTH);
        float pickaxeBehind = damageDealt(helper, ModItems.PICKAXE.get(), Direction.SOUTH);
        helper.assertValueEqual(front, 4.0F, "damage from the front");
        helper.assertValueEqual(behind, 5.0F, "damage from behind");
        helper.assertValueEqual(pickaxeBehind, 4.0F, "pickaxe damage from behind");
        helper.succeed();
    }

    /** Hits a cow for 4 damage. The attacker stands north of it, so a cow facing south is hit from behind. */
    private static float damageDealt(GameTestHelper helper, ModularToolItem item, Direction cowFacing) {
        Cow cow = helper.spawnWithNoFreeWill(EntityType.COW, CENTER);
        cow.setYHeadRot(cowFacing.toYRot());
        FakePlayer player = player(helper, tool(item, ModRegistries.FERRIC.get()));
        player.setPos(cow.position().add(0.0, 0.0, -2.0));
        float before = cow.getHealth();
        cow.hurt(helper.getLevel().damageSources().playerAttack(player), 4.0F);
        float dealt = before - cow.getHealth();
        cow.discard();
        return dealt;
    }

    // Recipes

    @GameTest(template = EMPTY)
    public static void everyHeadFitsEveryTool(GameTestHelper helper) {
        for (var item : ModItems.TOOLS) {
            for (var head : ModItems.HEADS) {
                ItemStack stack = tool(item.get(), head == ModItems.FERRIC_HEAD ? ModRegistries.INFERNAL.get() : ModRegistries.FERRIC.get());
                ItemStack result = craft(helper, stack, new ItemStack(head.get()));
                helper.assertTrue(result.is(item.get()), head.getId() + " should fit " + item.getId());
                helper.assertValueEqual(ModuleSlotHelper.head(result).orElseThrow(), head.get().tier(), "installed head");
                helper.assertValueEqual(result.has(DataComponents.FIRE_RESISTANT), head.get().tier().isFireResistant(), "fire resistance");
            }
        }
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void modulesAreLimitedByToolType(GameTestHelper helper) {
        ItemStack speed = new ItemStack(ModItems.MINING_SPEED_MODULE.get());
        ItemStack damage = new ItemStack(ModItems.DAMAGE_MULTIPLIER_MODULE.get());
        HeadTier ferric = ModRegistries.FERRIC.get();

        helper.assertFalse(craft(helper, tool(ModItems.DAGGER.get(), ferric), damage).isEmpty(), "Dagger should accept damage");
        helper.assertTrue(craft(helper, tool(ModItems.DAGGER.get(), ferric), speed).isEmpty(), "Dagger should reject speed");
        for (var item : List.of(ModItems.PICKAXE, ModItems.SHOVEL, ModItems.HOE, ModItems.TERRABREAKER)) {
            helper.assertFalse(craft(helper, tool(item.get(), ferric), speed).isEmpty(), item.getId() + " should accept speed");
            helper.assertTrue(craft(helper, tool(item.get(), ferric), damage).isEmpty(), item.getId() + " should reject damage");
        }

        ItemStack one = craft(helper, tool(ModItems.AXE.get(), ferric), speed);
        helper.assertTrue(craft(helper, one, speed).isEmpty(), "Axe should reject a duplicate");
        ItemStack two = craft(helper, one, damage);
        helper.assertValueEqual(ModuleSlotHelper.installedIds(two),
                List.of(ModRegistries.MINING_SPEED.getId(), ModRegistries.DAMAGE_MULTIPLIER.getId()), "Axe modules");
        helper.assertTrue(craft(helper, two, speed).isEmpty() && craft(helper, two, damage).isEmpty(), "Axe should reject a third module");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void removingModulesReturnsTheLastOne(GameTestHelper helper) {
        ItemStack axe = tool(ModItems.AXE.get(), ModRegistries.FERRIC.get());
        helper.assertTrue(craft(helper, axe).isEmpty(), "A tool without modules should have no output");
        ItemStack full = craft(helper, craft(helper, axe, new ItemStack(ModItems.MINING_SPEED_MODULE.get())),
                new ItemStack(ModItems.DAMAGE_MULTIPLIER_MODULE.get()));

        helper.assertTrue(remaining(helper, full).is(ModItems.DAMAGE_MULTIPLIER_MODULE.get()), "Damage module should come back first");
        ItemStack one = craft(helper, full);
        helper.assertTrue(remaining(helper, one).is(ModItems.MINING_SPEED_MODULE.get()), "Speed module should come back second");
        helper.assertTrue(ItemStack.isSameItemSameComponents(craft(helper, one), axe), "The axe should be back to its original state");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void swappingHeadsKeepsEverythingElse(GameTestHelper helper) {
        ItemStack stack = ModuleSlotHelper.withModule(tool(ModItems.PICKAXE.get(), ModRegistries.FERRIC.get()), ModRegistries.MINING_SPEED.get());
        stack.enchant(enchantment(helper, Enchantments.FORTUNE), 3);
        stack.set(DataComponents.CUSTOM_NAME, Component.literal("Digger"));
        stack.set(ModDataComponents.MINING_MODE, MiningMode.AREA);
        stack.set(ModDataComponents.SILK_MODE, true);

        ItemStack head = new ItemStack(ModItems.CRYSTALLINE_HEAD.get());
        ItemStack expected = stack.copy();
        ModuleSlotHelper.setHead(expected, ModRegistries.CRYSTALLINE.get());
        ItemStack result = craft(helper, stack, head);
        helper.assertTrue(ItemStack.isSameItemSameComponents(result, expected), "Only the head should change");
        helper.assertTrue(remaining(helper, stack, head).is(ModItems.FERRIC_HEAD.get()), "The old head should be returned");
        helper.assertTrue(craft(helper, result, head).isEmpty(), "The same head should not be installable twice");

        var ops = helper.getLevel().registryAccess().createSerializationContext(NbtOps.INSTANCE);
        ItemStack loaded = ItemStack.CODEC.parse(ops, ItemStack.CODEC.encodeStart(ops, result).getOrThrow()).getOrThrow();
        helper.assertTrue(ItemStack.matches(result, loaded), "The tool should survive saving and loading");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void everyItemHasARecipe(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        Set<Item> craftable = new HashSet<>();
        for (RecipeHolder<?> holder : helper.getLevel().getRecipeManager().getRecipes()) {
            ItemStack result = holder.value().getResultItem(registries);
            craftable.add(result.getItem());
            if (result.getItem() instanceof ModularToolItem) {
                helper.assertValueEqual(ModuleSlotHelper.head(result), Optional.of(ModRegistries.FERRIC.get()), "head of " + holder.id());
            }
        }
        for (var item : ModItems.ITEMS.getEntries()) {
            helper.assertTrue(craftable.contains(item.get()), "No recipe for " + item.getId());
        }
        helper.succeed();
    }

    // 3x3 mining and silk mode

    @GameTest(template = EMPTY)
    public static void areaModeBreaksOnePlaneOnEveryFace(GameTestHelper helper) {
        for (Direction face : Direction.values()) {
            BlockPos.betweenClosed(2, 2, 2, 6, 6, 6).forEach(pos -> helper.setBlock(pos, Blocks.STONE));
            BlockPos target = CENTER.relative(face, 2);
            Direction side = face.getAxis() == Direction.Axis.Y ? Direction.NORTH : Direction.UP;
            BlockPos bedrock = target.relative(side);
            BlockPos obsidian = target.relative(side.getOpposite());
            helper.setBlock(bedrock, Blocks.BEDROCK);
            helper.setBlock(obsidian, Blocks.OBSIDIAN);

            ItemStack stack = tool(ModItems.PICKAXE.get(), ModRegistries.CRYSTALLINE.get());
            stack.set(ModDataComponents.MINING_MODE, MiningMode.AREA);
            mine(helper, player(helper, stack), target, face);

            int broken = 0;
            for (BlockPos pos : BlockPos.betweenClosed(2, 2, 2, 6, 6, 6)) {
                if (helper.getBlockState(pos).isAir()) {
                    broken++;
                    BlockPos offset = pos.subtract(target);
                    helper.assertTrue(offset.get(face.getAxis()) == 0 && target.closerThan(pos, 1.5),
                            "Broke a block outside the plane on face " + face + " at " + offset);
                }
            }
            helper.assertValueEqual(broken, 7, "blocks broken on face " + face);
            helper.assertBlockPresent(Blocks.BEDROCK, bedrock);
            helper.assertBlockPresent(Blocks.OBSIDIAN, obsidian);
        }
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void silkModeCombinesWithAreaMode(GameTestHelper helper) {
        ItemStack stack = tool(ModItems.PICKAXE.get(), ModRegistries.CRYSTALLINE.get());
        stack.set(ModDataComponents.MINING_MODE, MiningMode.AREA);
        stack.set(ModDataComponents.SILK_MODE, true);
        BlockPos.betweenClosed(3, 4, 3, 5, 4, 5).forEach(pos -> helper.setBlock(pos, Blocks.STONE));
        mine(helper, player(helper, stack), CENTER, Direction.UP);
        helper.assertValueEqual(count(helper, Items.STONE), 9, "stone dropped");
        helper.assertValueEqual(count(helper, Items.COBBLESTONE), 0, "cobblestone dropped");
        helper.assertFalse(stack.isEnchanted(), "Silk mode must not enchant the tool");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void silkModeOverridesFortune(GameTestHelper helper) {
        ItemStack stack = tool(ModItems.PICKAXE.get(), ModRegistries.CRYSTALLINE.get());
        stack.enchant(enchantment(helper, Enchantments.FORTUNE), 3);
        int rolls = 200;
        int coal = 0;
        for (int i = 0; i < rolls; i++) {
            coal += Block.getDrops(Blocks.COAL_ORE.defaultBlockState(), helper.getLevel(), helper.absolutePos(CENTER), null, null, stack)
                    .stream().filter(drop -> drop.is(Items.COAL)).mapToInt(ItemStack::getCount).sum();
        }
        helper.assertTrue(coal > rolls * 3 / 2, "Fortune should raise drops, got " + coal + " coal from " + rolls + " ores");

        stack.set(ModDataComponents.SILK_MODE, true);
        assertDrops(helper, stack, Blocks.COAL_ORE, Items.COAL_ORE, 1);
        helper.assertEntityNotPresent(EntityType.EXPERIENCE_ORB);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void creativeAreaMiningDropsNothing(GameTestHelper helper) {
        ItemStack stack = tool(ModItems.PICKAXE.get(), ModRegistries.CRYSTALLINE.get());
        stack.set(ModDataComponents.MINING_MODE, MiningMode.AREA);
        BlockPos.betweenClosed(3, 4, 3, 5, 4, 5).forEach(pos -> helper.setBlock(pos, Blocks.STONE));
        FakePlayer player = player(helper, stack);
        player.setGameMode(GameType.CREATIVE);
        mine(helper, player, CENTER, Direction.UP);
        BlockPos.betweenClosed(3, 4, 3, 5, 4, 5).forEach(pos -> helper.assertBlockPresent(Blocks.AIR, pos));
        helper.assertEntityNotPresent(EntityType.ITEM);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void keybindsToggleOnlySupportedTools(GameTestHelper helper) {
        for (var item : ModItems.TOOLS) {
            boolean supported = item != ModItems.DAGGER;
            ItemStack stack = tool(item.get(), ModRegistries.FERRIC.get());
            FakePlayer player = player(helper, stack);
            ItemStack before = stack.copy();
            ModNetworking.toggleMiningMode(player);
            ModNetworking.toggleSilkMode(player);
            helper.assertValueEqual(stack.get(ModDataComponents.MINING_MODE), supported ? MiningMode.AREA : MiningMode.SINGLE, "mining mode");
            helper.assertValueEqual(stack.get(ModDataComponents.SILK_MODE), supported, "silk mode");
            ModNetworking.toggleMiningMode(player);
            ModNetworking.toggleSilkMode(player);
            helper.assertTrue(ItemStack.matches(before, stack), "Toggling twice should restore " + item.getId());
        }
        helper.succeed();
    }

    // Right-click actions

    @GameTest(template = EMPTY)
    public static void terrabreakerActsByContext(GameTestHelper helper) {
        ItemStack stack = tool(ModItems.TERRABREAKER.get(), ModRegistries.FERRIC.get());
        FakePlayer player = player(helper, stack);

        helper.setBlock(CENTER, Blocks.OAK_LOG);
        use(helper, player, CENTER);
        helper.assertBlockPresent(Blocks.STRIPPED_OAK_LOG, CENTER);

        helper.setBlock(CENTER, Blocks.GRASS_BLOCK);
        use(helper, player, CENTER);
        helper.assertBlockPresent(Blocks.DIRT_PATH, CENTER);

        helper.setBlock(CENTER, Blocks.GRASS_BLOCK);
        player.setShiftKeyDown(true);
        use(helper, player, CENTER);
        helper.assertBlockPresent(Blocks.FARMLAND, CENTER);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void hoeTillsAreaOnValidBlocksOnly(GameTestHelper helper) {
        ItemStack stack = tool(ModItems.HOE.get(), ModRegistries.FERRIC.get());
        stack.set(ModDataComponents.MINING_MODE, MiningMode.AREA);
        BlockPos.betweenClosed(2, 4, 2, 6, 4, 6).forEach(pos -> helper.setBlock(pos, Blocks.DIRT));
        BlockPos stone = CENTER.north();
        BlockPos covered = CENTER.south();
        helper.setBlock(stone, Blocks.STONE);
        helper.setBlock(covered.above(), Blocks.STONE);
        use(helper, player(helper, stack), CENTER);

        int farmland = 0;
        for (BlockPos pos : BlockPos.betweenClosed(2, 4, 2, 6, 4, 6)) {
            farmland += helper.getBlockState(pos).is(Blocks.FARMLAND) ? 1 : 0;
        }
        helper.assertValueEqual(farmland, 7, "tilled blocks");
        helper.assertBlockPresent(Blocks.STONE, stone);
        helper.assertBlockPresent(Blocks.DIRT, covered);
        helper.succeed();
    }

    // Unbreakable and enchanting

    @GameTest(template = EMPTY)
    public static void toolsAreUnbreakableButEnchantable(GameTestHelper helper) {
        for (var item : ModItems.TOOLS) {
            ItemStack stack = tool(item.get(), ModRegistries.FERRIC.get());
            stack.hurtAndBreak(100, player(helper, stack), EquipmentSlot.MAINHAND);
            helper.assertFalse(stack.isDamageableItem() || stack.isDamaged() || stack.isBarVisible()
                    || stack.has(DataComponents.MAX_DAMAGE), item.getId() + " should have no durability");
            for (var blocked : List.of(Enchantments.UNBREAKING, Enchantments.MENDING, Enchantments.SWEEPING_EDGE)) {
                helper.assertFalse(stack.supportsEnchantment(enchantment(helper, blocked)), item.getId() + " should reject " + blocked);
                helper.assertFalse(stack.isPrimaryItemFor(enchantment(helper, blocked)), item.getId() + " should not roll " + blocked);
            }
            helper.assertTrue(stack.isEnchantable(), item.getId() + " should work in the enchanting table");
            boolean dagger = item == ModItems.DAGGER;
            helper.assertValueEqual(stack.supportsEnchantment(enchantment(helper, Enchantments.EFFICIENCY)), !dagger, "Efficiency");
            helper.assertValueEqual(stack.supportsEnchantment(enchantment(helper, Enchantments.FORTUNE)), !dagger, "Fortune");
            helper.assertValueEqual(stack.supportsEnchantment(enchantment(helper, Enchantments.LOOTING)), dagger, "Looting");
        }
        helper.assertTrue(tool(ModItems.DAGGER.get(), ModRegistries.FERRIC.get())
                .supportsEnchantment(enchantment(helper, Enchantments.SHARPNESS)), "Dagger should accept Sharpness");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void defaultsMatchTheDesign(GameTestHelper helper) {
        helper.assertValueEqual(ModRegistries.AXE.get().slots(), 2, "axe slots");
        helper.assertTrue(ToolsConfig.backstabEnabled(), "Backstab should be on by default");
        helper.assertValueEqual(ModRegistries.AXE.get().allowedModules(), MethodologyTags.allowedFor(MethodologyTools.id("axe")), "axe tag");
        helper.assertValueEqual(tool(ModItems.TERRABREAKER.get(), ModRegistries.CRYSTALLINE.get()).getHoverName().getString(),
                "Crystalline Terrabreaker", "display name");
        helper.succeed();
    }

    // Helpers

    private static ItemStack tool(ModularToolItem item, HeadTier tier) {
        return item.withHead(tier);
    }

    private static Holder<Enchantment> enchantment(GameTestHelper helper, ResourceKey<Enchantment> key) {
        return helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key);
    }

    private static FakePlayer player(GameTestHelper helper, ItemStack held) {
        FakePlayer player = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "tool-test"));
        player.setGameMode(GameType.SURVIVAL);
        player.setPos(helper.absoluteVec(new Vec3(4.5, 6.0, 4.5)));
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        return player;
    }

    /** Breaks a block like a survival player who looks straight at the given face. */
    private static void mine(GameTestHelper helper, FakePlayer player, BlockPos pos, Direction face) {
        BlockPos target = helper.absolutePos(pos);
        Vec3 eye = Vec3.atCenterOf(target).add(Vec3.atLowerCornerOf(face.getNormal()).scale(2.0));
        player.setPos(eye.x, eye.y - player.getEyeHeight(), eye.z);
        player.lookAt(EntityAnchorArgument.Anchor.EYES, Vec3.atCenterOf(target));
        player.gameMode.destroyBlock(target);
    }

    private static void use(GameTestHelper helper, Player player, BlockPos pos) {
        BlockPos target = helper.absolutePos(pos);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(target).add(0.0, 0.5, 0.0), Direction.UP, target, false);
        player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
    }

    private static void assertDrops(GameTestHelper helper, ItemStack stack, Block block, ItemLike drop, int expected) {
        helper.setBlock(CENTER, block);
        mine(helper, player(helper, stack), CENTER, Direction.UP);
        helper.assertBlockPresent(Blocks.AIR, CENTER);
        helper.assertValueEqual(count(helper, drop.asItem()), expected, drop.asItem() + " dropped by " + block);
        helper.killAllEntitiesOfClass(ItemEntity.class);
    }

    private static int count(GameTestHelper helper, Item item) {
        return helper.getEntities(EntityType.ITEM).stream().map(ItemEntity::getItem)
                .filter(stack -> stack.is(item)).mapToInt(ItemStack::getCount).sum();
    }

    private static ItemStack craft(GameTestHelper helper, ItemStack... grid) {
        CraftingInput input = CraftingInput.of(grid.length, 1, List.of(grid));
        return recipe(helper, input).map(recipe -> recipe.value().assemble(input, helper.getLevel().registryAccess())).orElse(ItemStack.EMPTY);
    }

    /** The single item left in the grid after crafting. */
    private static ItemStack remaining(GameTestHelper helper, ItemStack... grid) {
        CraftingInput input = CraftingInput.of(grid.length, 1, List.of(grid));
        List<ItemStack> left = recipe(helper, input).orElseThrow().value().getRemainingItems(input).stream()
                .filter(stack -> !stack.isEmpty()).toList();
        helper.assertValueEqual(left.size(), 1, "remaining items");
        return left.getFirst();
    }

    private static Optional<RecipeHolder<CraftingRecipe>> recipe(GameTestHelper helper, CraftingInput input) {
        return helper.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, helper.getLevel());
    }
}
