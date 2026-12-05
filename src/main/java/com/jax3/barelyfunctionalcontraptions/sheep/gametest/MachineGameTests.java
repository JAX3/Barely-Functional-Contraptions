package com.jax3.barelyfunctionalcontraptions.sheep.gametest;

import com.jax3.barelyfunctionalcontraptions.BarelyFunctionalContraptions;
import com.jax3.barelyfunctionalcontraptions.compat.McTest;
import com.jax3.barelyfunctionalcontraptions.compat.Vanilla;
import com.google.gson.JsonParser;
import com.jax3.barelyfunctionalcontraptions.sheep.blockentity.RedstoneMode;
import com.jax3.barelyfunctionalcontraptions.sheep.blockentity.MachineStatus;
import com.jax3.barelyfunctionalcontraptions.sheep.blockentity.MechanicalSeparatorBlockEntity;
import com.jax3.barelyfunctionalcontraptions.sheep.blockentity.SeparatorInventory;
import com.jax3.barelyfunctionalcontraptions.config.ModConfigs;
import com.jax3.barelyfunctionalcontraptions.sheep.entity.SheepInfusion;
import com.jax3.barelyfunctionalcontraptions.sheep.entity.SheepInfusionEvents;
import com.jax3.barelyfunctionalcontraptions.sheep.items.ResourceWoolItem;
import com.jax3.barelyfunctionalcontraptions.sheep.recipe.SeparationLookup;
import com.jax3.barelyfunctionalcontraptions.registry.ModBlocks;
import com.jax3.barelyfunctionalcontraptions.registry.ModItems;
import com.jax3.barelyfunctionalcontraptions.sheep.resource.SheepResource;
import com.jax3.barelyfunctionalcontraptions.sheep.resource.SheepResourceRegistry;
import com.jax3.barelyfunctionalcontraptions.sheep.resource.Separation;
import com.mojang.serialization.JsonOps;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.IShearable;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import com.jax3.barelyfunctionalcontraptions.sheep.resource.SheepAppearance.Feature;

import static com.jax3.barelyfunctionalcontraptions.sheep.gametest.ModGameTests.*;

/** GameTests: Chiller, Blaze Sheep Furnace, Wool Packer, Infusion Altar, Sheep Attractor, the machine frame and the wrench. Registered in {@link ModGameTests}. */
final class MachineGameTests {
    private MachineGameTests() {}

    /**
     * A Nether Star can't be fed by hand any more (tier 2); at a powered altar with its catalysts the sheep beside it
     * becomes a Wither sheep, and the star, the catalysts and exactly 200,000 FE are used.
     */
    static void altarWither(GameTestHelper h) {
        Identifier wither = BarelyFunctionalContraptions.id("wither");
        Sheep byHand = sheepAt(h, new BlockPos(6, 1, 6), null);
        Player player = playerHolding(h, new ItemStack(Items.NETHER_STAR));
        feed(player, byHand);
        h.assertFalse(SheepInfusionEvents.getInfusion(byHand).isInfused(), "a Nether Star can't be fed by hand");
        h.assertTrue(player.getMainHandItem().is(Items.NETHER_STAR), "and the star isn't used");

        BlockPos pos = new BlockPos(2, 1, 2);
        var be = altar(h, pos, true, new ItemStack(Items.NETHER_STAR, 2), new ItemStack(Items.SOUL_SAND, 5),
                new ItemStack(Items.BONE_BLOCK, 2), new ItemStack(Items.WITHER_ROSE, 1));
        Sheep sheep = sheepAt(h, new BlockPos(3, 1, 2), null);
        Player watcher = playerHolding(h, ItemStack.EMPTY);
        int start = be.getEnergyHandler().getAmountAsInt();
        h.runAfterDelay(20, () -> {
            h.assertTrue(be.status() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.AltarStatus.INFUSING, "it infuses, was " + be.status());
            var slow = sheep.getEffect(net.minecraft.world.effect.MobEffects.SLOWNESS);
            h.assertTrue(slow != null && slow.getAmplifier() == 4, "the sheep is slowed while it's infused, has " + slow);
            h.assertTrue(watcher.getEffect(net.minecraft.world.effect.MobEffects.SLOWNESS) == null, "only the sheep is slowed");
        });
        h.succeedWhen(() -> {
            h.assertTrue(SheepInfusionEvents.getInfusion(sheep).resource().map(wither::equals).orElse(false), "the sheep beside it becomes a Wither sheep");
            h.assertTrue(sheep.getEffect(net.minecraft.world.effect.MobEffects.SLOWNESS) == null, "the Slowness is taken off when it's done");
            h.assertTrue(be.getItem(0).getCount() == 1, "one Nether Star used, left " + be.getItem(0));
            h.assertTrue(be.getItem(1).getCount() == 1 && be.getItem(2).isEmpty() && be.getItem(3).isEmpty(), "4 soul sand, 2 bone blocks and the rose used");
            h.assertTrue(start - be.getEnergyHandler().getAmountAsInt() == 200_000, "200,000 FE used, used " + (start - be.getEnergyHandler().getAmountAsInt()));
        });
    }

    /**
     * The altar's quirk: with fizzling certain, the ritual fizzles. One catalyst is used up, the Nether Stars stay,
     * the sheep isn't infused, progress falls to half and the altar reads Fizzled.
     */
    static void altarFizzles(GameTestHelper h) {
        BlockPos pos = new BlockPos(2, 1, 2);
        var be = altar(h, pos, true, new ItemStack(Items.NETHER_STAR, 2), new ItemStack(Items.SOUL_SAND, 5),
                new ItemStack(Items.BONE_BLOCK, 2), new ItemStack(Items.WITHER_ROSE, 1));
        be.setFizzleChanceOverride(1.0);
        Sheep sheep = sheepAt(h, new BlockPos(3, 1, 2), null);
        h.succeedWhen(() -> {
            h.assertTrue(be.status() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.AltarStatus.FIZZLED, "it fizzles, was " + be.status());
            h.assertFalse(SheepInfusionEvents.getInfusion(sheep).isInfused(), "the sheep isn't infused");
            h.assertTrue(be.getItem(0).getCount() == 2, "the Nether Stars stay, left " + be.getItem(0));
            int used = (5 - be.getItem(1).getCount() == 4 ? 1 : 0) + (be.getItem(2).isEmpty() ? 1 : 0) + (be.getItem(3).isEmpty() ? 1 : 0);
            h.assertTrue(used == 1, "exactly one catalyst is used up: " + be.getItem(1) + ", " + be.getItem(2) + ", " + be.getItem(3));
            h.assertTrue(be.progress() == be.maxProgress() / 2 && be.fizzleTicks() > 0, "progress falls to half and it smokes: " + be.progress());
        });
    }

    /** The packer's quirk: with loose bales certain, each bale takes one more wool, which is lost as fluff. */
    static void woolPackerLoose(GameTestHelper h) {
        var be = packer(h, new BlockPos(1, 1, 1), ResourceWoolItem.create(IRON, 19), true);
        be.setLooseChanceOverride(1.0);
        h.runAfterDelay(30, () -> {
            h.assertTrue(isBaleOf(be.output(), IRON, 1), "one bale, got " + be.output());
            h.assertTrue(be.input().getCount() == 9 && be.fluffLost() == 1, "10 wool went in, one lost to fluff: left " + be.input() + ", lost " + be.fluffLost());
        });
        h.runAfterDelay(60, () -> {
            h.assertTrue(isBaleOf(be.output(), IRON, 2) && be.input().isEmpty(), "the last 9 make a bale too, left " + be.input());
            h.assertTrue(be.fluffLost() == 1, "with 9 wool left it can't pack loose: lost " + be.fluffLost());
            h.succeed();
        });
    }

    /**
     * The machine frame: a machine saves its modules under the keys it always used (so old worlds load), loads them back
     * the same, and offers cables, pipes and hoppers only what its modules provide: the packer power and items but no
     * fluid, the chiller water and items but no power.
     */
    static void machineFrame(GameTestHelper h) {
        var furnace = cardMachine(h, new BlockPos(1, 1, 1), true, ResourceWoolItem.create(IRON, 5));
        furnace.inventory().set(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.WoolPackerBlockEntity.OUTPUT, new ItemStack(Items.IRON_INGOT, 3));
        furnace.upgrades().setItem(0, new ItemStack(com.jax3.barelyfunctionalcontraptions.registry.ModItems.SPEED_UPGRADE.get()));
        int energy = furnace.getEnergyHandler().getAmountAsInt();
        var saved = net.minecraft.world.level.storage.TagValueOutput.createWithContext(net.minecraft.util.ProblemReporter.DISCARDING, h.getLevel().registryAccess());
        furnace.saveWithoutMetadata(saved);
        var tag = saved.buildResult();
        for (String key : List.of("energy", "input", "output", "upgrades", "progress")) h.assertTrue(tag.contains(key), "it saves " + key + " as before: " + tag);
        h.setBlock(new BlockPos(1, 1, 1), Blocks.AIR);
        var copy = cardMachine(h, new BlockPos(1, 1, 1), false, ItemStack.EMPTY);
        copy.loadWithComponents(net.minecraft.world.level.storage.TagValueInput.create(net.minecraft.util.ProblemReporter.DISCARDING, h.getLevel().registryAccess(), tag));
        h.assertTrue(IRON.equals(ResourceWoolItem.getResourceId(copy.input())) && copy.input().getCount() == 5 && copy.output().getCount() == 3, "its items load back");
        h.assertTrue(copy.getEnergyHandler().getAmountAsInt() == energy, "its energy loads back");
        h.assertTrue(copy.upgrades().getItem(0).is(com.jax3.barelyfunctionalcontraptions.registry.ModItems.SPEED_UPGRADE.get()), "its card loads back");
        var level = h.getLevel();
        BlockPos at = h.absolutePos(new BlockPos(1, 1, 1));
        h.assertTrue(level.getCapability(net.neoforged.neoforge.capabilities.Capabilities.Energy.BLOCK, at, Direction.UP) != null
                && level.getCapability(net.neoforged.neoforge.capabilities.Capabilities.Item.BLOCK, at, Direction.UP) != null
                && level.getCapability(net.neoforged.neoforge.capabilities.Capabilities.Fluid.BLOCK, at, Direction.UP) == null,
                "the packer offers power and items, no fluid");
        h.setBlock(new BlockPos(4, 1, 1), ModBlocks.CHILLER.get());
        BlockPos chiller = h.absolutePos(new BlockPos(4, 1, 1));
        h.assertTrue(level.getCapability(net.neoforged.neoforge.capabilities.Capabilities.Fluid.BLOCK, chiller, Direction.UP) != null
                && level.getCapability(net.neoforged.neoforge.capabilities.Capabilities.Item.BLOCK, chiller, Direction.UP) != null
                && level.getCapability(net.neoforged.neoforge.capabilities.Capabilities.Energy.BLOCK, chiller, Direction.UP) == null,
                "the chiller offers water and items, no power");
        var modules = h.getBlockEntity(new BlockPos(4, 1, 1), com.jax3.barelyfunctionalcontraptions.sheep.machine.MachineFrame.class).modules();
        h.assertTrue(modules.size() == 3, "the chiller has three modules switched on (fluid, upgrades, inventory): " + modules);
        // The shears take power on every side but their front (an energy module limited to some sides).
        h.setBlock(new BlockPos(1, 1, 1), Blocks.AIR);
        h.setBlock(new BlockPos(1, 1, 1), ModBlocks.AUTOMATIC_SHEARS.get());
        Direction front = level.getBlockState(at).getValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.AutomaticShearsBlock.FACING);
        h.assertTrue(level.getCapability(net.neoforged.neoforge.capabilities.Capabilities.Energy.BLOCK, at, front) == null
                && level.getCapability(net.neoforged.neoforge.capabilities.Capabilities.Energy.BLOCK, at, front.getOpposite()) != null,
                "the shears take no power through their front");
        // A renamed machine (the name module) shows its name and keeps it when broken.
        h.setBlock(new BlockPos(4, 1, 1), ModBlocks.FLUID_RESERVOIR.get());
        var reservoir = h.getBlockEntity(new BlockPos(4, 1, 1), com.jax3.barelyfunctionalcontraptions.sheep.blockentity.FluidReservoirBlockEntity.class);
        ItemStack named = new ItemStack(ModItems.FLUID_RESERVOIR.get());
        named.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, net.minecraft.network.chat.Component.literal("Well"));
        reservoir.applyComponentsFromItemStack(named);
        h.assertTrue(reservoir.getDisplayName().getString().equals("Well"), "its window is titled with its name");
        var drops = net.minecraft.world.level.block.Block.getDrops(reservoir.getBlockState(), level, chiller, reservoir);
        h.assertTrue(drops.size() == 1 && drops.getFirst().getHoverName().getString().equals("Well"), "broken, it keeps its name: " + drops);
        h.succeed();
    }

    /** The generators on the frame still save under their old keys and offer what they did, and nothing more. */
    static void generatorFrames(GameTestHelper h) {
        var level = h.getLevel();
        var caps = new Object() {
            boolean has(BlockPos rel, net.neoforged.neoforge.capabilities.BlockCapability<?, Direction> cap) {
                return level.getCapability(cap, h.absolutePos(rel), Direction.UP) != null;
            }

            net.minecraft.nbt.CompoundTag saved(BlockPos rel) {
                var out = net.minecraft.world.level.storage.TagValueOutput.createWithContext(net.minecraft.util.ProblemReporter.DISCARDING, level.registryAccess());
                h.getBlockEntity(rel, net.minecraft.world.level.block.entity.BlockEntity.class).saveWithoutMetadata(out);
                return out.buildResult();
            }
        };
        var energyCap = net.neoforged.neoforge.capabilities.Capabilities.Energy.BLOCK;
        var itemCap = net.neoforged.neoforge.capabilities.Capabilities.Item.BLOCK;
        var fluidCap = net.neoforged.neoforge.capabilities.Capabilities.Fluid.BLOCK;
        BlockPos panel = new BlockPos(0, 1, 0), thermal = new BlockPos(4, 1, 0), mycelial = new BlockPos(0, 1, 2);
        h.setBlock(panel, ModBlocks.GLOW_PANEL.get());
        h.assertTrue(caps.has(panel, energyCap) && !caps.has(panel, itemCap) && !caps.has(panel, fluidCap), "the Glow Panel offers power only");
        h.assertTrue(caps.saved(panel).contains("energy"), "and saves its energy as before");

        h.setBlock(thermal, ModBlocks.THERMAL_REACTION_CHAMBER.get());
        var chamber = h.getBlockEntity(thermal, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ThermalReactionChamberBlockEntity.class);
        chamber.inventory().set(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ThermalReactionChamberBlockEntity.HOT_SLOT, new ItemStack(Items.BLAZE_ROD));
        h.assertFalse(chamber.canPlaceItem(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ThermalReactionChamberBlockEntity.HOT_SLOT, new ItemStack(Items.BLUE_ICE)), "Blue Ice doesn't go in the hot slot");
        h.assertTrue(caps.has(thermal, energyCap) && caps.has(thermal, itemCap) && caps.has(thermal, fluidCap), "the chamber offers power, boosts and water");
        var thermalTag = caps.saved(thermal);
        for (String key : List.of("tank", "energy", "hot_boost")) h.assertTrue(thermalTag.contains(key), "it saves " + key + " as before: " + thermalTag);

        h.setBlock(mycelial, com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.MYCELIAL_GENERATOR.get());
        h.assertTrue(caps.has(mycelial, energyCap) && caps.has(mycelial, itemCap) && caps.has(mycelial, fluidCap), "the Mycelial Generator offers power, items and water");
        var mycelialTag = caps.saved(mycelial);
        for (String key : List.of("Inventory", "Tank", "Energy")) h.assertTrue(mycelialTag.contains(key), "it saves " + key + " in its own format: " + mycelialTag);
        h.succeed();
    }

    /**
     * Hitting a machine with the wrench breaks it at once and puts it, with what spills out of it, in the player's
     * inventory; other blocks aren't sped up, and without the wrench a machine breaks normally.
     */
    static void wrenchDismantles(GameTestHelper h) {
        var player = McTest.mockServerPlayer(h, GameType.SURVIVAL);
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(com.jax3.barelyfunctionalcontraptions.registry.ModItems.WRENCH.get()));
        BlockPos burnerPos = new BlockPos(2, 1, 2);
        var burner = packer(h, burnerPos, ResourceWoolItem.create(IRON, 5), false);
        var state = h.getBlockState(burnerPos);
        h.assertTrue(player.getDestroySpeed(state, h.absolutePos(burnerPos)) >= state.getDestroySpeed(h.getLevel(), h.absolutePos(burnerPos)) * 30, "the wrench breaks it in one hit");
        h.assertTrue(player.getDestroySpeed(Blocks.STONE.defaultBlockState(), null) <= 1.0F, "but doesn't speed up breaking stone");
        h.assertTrue(player.gameMode.destroyBlock(h.absolutePos(burnerPos)), "it breaks");
        h.assertTrue(h.getBlockState(burnerPos).isAir(), "the Wool Packer is gone");
        h.assertTrue(player.getInventory().contains(new ItemStack(ModItems.WOOL_PACKER.get())), "and in the player's inventory");
        h.assertTrue(countIn(player.getInventory(), st -> IRON.equals(ResourceWoolItem.getResourceId(st))) == 5, "with the wool that was in it");
        var around = new net.minecraft.world.phys.AABB(h.absolutePos(burnerPos)).inflate(2);
        h.assertTrue(h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, around).isEmpty(), "nothing is left on the ground");
        h.succeed();
    }

    /** The wrench is in c:tools, c:tools/wrench (so other mods treat it as a wrench) and c:storable_item. */
    static void wrenchTags(GameTestHelper h) {
        ItemStack wrench = new ItemStack(com.jax3.barelyfunctionalcontraptions.registry.ModItems.WRENCH.get());
        for (String tag : new String[]{"tools", "tools/wrench", "storable_item"}) {
            var key = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.fromNamespaceAndPath("c", tag));
            h.assertTrue(wrench.is(key), "the wrench is in #c:" + tag);
        }
        h.succeed();
    }

    /**
     * Attraction is the Sheep Attractor's: a chiller without one leaves a stray Snow sheep where it is. One fitted to
     * the upper half of a Static Generator counts for the whole machine; one on stone fits nothing; one facing away
     * from a machine (fitted to the block beside it) doesn't count for it.
     */
    static void sheepAttractor(GameTestHelper h) {
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 0, 0), new BlockPos(7, 0, 7))) h.setBlock(p, Blocks.STONE);
        BlockPos pos = new BlockPos(1, 1, 1);
        h.setBlock(pos, ModBlocks.CHILLER.get());
        var chiller = h.getBlockEntity(pos, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ChillerBlockEntity.class);
        Sheep stray = sheepAt(h, new BlockPos(5, 1, 5), BarelyFunctionalContraptions.id("snow"));
        stray.setNoAi(false);
        stray.goalSelector.removeAllGoals(goal -> true);
        h.assertFalse(chiller.attractsSheep(), "without an attractor it doesn't call sheep");
        // An attractor beside the chiller but fitted to the stone under it (facing up) isn't on the chiller.
        h.setBlock(pos.east().below(), Blocks.STONE);
        fitAttractor(h, pos.east().below(), Direction.UP);
        h.assertFalse(chiller.attractsSheep(), "one fitted to the next block doesn't count");
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.SheepAttractorBlock.machine(h.getLevel(), h.absolutePos(pos.east())) == null,
                "and it knows it isn't on a sheep machine");
        // A Static Generator, with one fitted to the side of its upper half.
        BlockPos gen = new BlockPos(5, 1, 1);
        h.setBlock(gen, ModBlocks.STATIC_GENERATOR.get().defaultBlockState());
        h.setBlock(gen.above(), ModBlocks.STATIC_GENERATOR.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.StaticGeneratorBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER));
        var generator = h.getBlockEntity(gen, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.StaticGeneratorBlockEntity.class);
        h.assertFalse(generator.attractsSheep(), "nor does the generator yet");
        fitAttractor(h, gen.above(), Direction.EAST);
        h.assertTrue(generator.attractsSheep(), "one on its upper half counts for the whole machine");
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.SheepAttractorBlock.machine(h.getLevel(), h.absolutePos(gen.above().east())) == generator,
                "and knows which machine it's on");
        h.runAfterDelay(60, () -> {
            h.assertTrue(chiller.coldSourceCount() == 0, "the stray was left where it was");
            h.succeed();
        });
    }

    /** The Sheep Attractor's recipe takes Magnet Wool either side of the Blue Steel, and no other wool. */
    static void sheepAttractorRecipe(GameTestHelper h) {
        var key = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.RECIPE, BarelyFunctionalContraptions.id("sheep_attractor"));
        var holder = h.getLevel().getServer().getRecipeManager().byKey(key).orElse(null);
        h.assertTrue(holder != null && holder.value() instanceof net.minecraft.world.item.crafting.ShapedRecipe, "the attractor recipe is loaded and shaped");
        var recipe = (net.minecraft.world.item.crafting.ShapedRecipe) holder.value();
        var ingredients = recipe.getIngredients();
        int w = recipe.getWidth();
        for (int col : new int[]{0, 2}) {
            var wool = ingredients.get(w + col).orElseThrow();
            h.assertTrue(wool.test(com.jax3.barelyfunctionalcontraptions.sheep.items.ResourceWoolItem.create(MAGNET, 1)), "Magnet Wool fits beside the Blue Steel");
            h.assertFalse(wool.test(com.jax3.barelyfunctionalcontraptions.sheep.items.ResourceWoolItem.create(BarelyFunctionalContraptions.id("iron"), 1)), "Iron Wool doesn't");
            h.assertFalse(wool.test(new ItemStack(Vanilla.wool(net.minecraft.world.item.DyeColor.WHITE))), "nor does plain wool");
        }
        h.assertTrue(recipe.assemble(net.minecraft.world.item.crafting.CraftingInput.of(3, 2, java.util.List.of(
                ItemStack.EMPTY, new ItemStack(Items.HAY_BLOCK), ItemStack.EMPTY,
                com.jax3.barelyfunctionalcontraptions.sheep.items.ResourceWoolItem.create(MAGNET, 1), new ItemStack(ModItems.BLUE_STEEL.get()),
                com.jax3.barelyfunctionalcontraptions.sheep.items.ResourceWoolItem.create(MAGNET, 1)))).getCount() == 2, "and makes two");
        h.succeed();
    }

    /**
     * Right-clicking a machine that takes an attractor, with one in hand, fits it (top or side) rather than opening the
     * machine's window; with anything else in hand, or on a block that isn't such a machine, the click is left alone.
     */
    static void sheepAttractorClick(GameTestHelper h) {
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 0, 0), new BlockPos(7, 0, 7))) h.setBlock(p, Blocks.STONE);
        BlockPos furnace = new BlockPos(1, 1, 1);
        h.setBlock(furnace, ModBlocks.BLAZE_FURNACE.get());
        BlockPos gen = new BlockPos(5, 1, 1);
        h.setBlock(gen, ModBlocks.STATIC_GENERATOR.get().defaultBlockState());
        h.setBlock(gen.above(), ModBlocks.STATIC_GENERATOR.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.StaticGeneratorBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER));
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        java.util.function.BiFunction<BlockPos, Direction, net.minecraft.util.TriState> click = (at, face) -> {
            BlockPos abs = h.absolutePos(at);
            var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(abs), face, abs, false);
            var event = new net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock(player, InteractionHand.MAIN_HAND, abs, hit);
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(event);
            return event.getUseBlock();
        };
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.SHEEP_ATTRACTOR.get()));
        h.assertTrue(click.apply(furnace, Direction.EAST) == net.minecraft.util.TriState.FALSE, "on a furnace's side it places, not opens the window");
        h.assertTrue(click.apply(furnace, Direction.UP) == net.minecraft.util.TriState.FALSE, "and on its top");
        h.assertTrue(click.apply(gen.above(), Direction.WEST) == net.minecraft.util.TriState.FALSE, "and on the side of a Static Generator's upper half");
        h.assertTrue(click.apply(new BlockPos(3, 0, 3), Direction.UP) == net.minecraft.util.TriState.DEFAULT, "plain stone is left alone");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK));
        h.assertTrue(click.apply(furnace, Direction.EAST) == net.minecraft.util.TriState.DEFAULT, "with something else in hand the furnace still opens");
        h.succeed();
    }

    /** With a Sheep Attractor fitted, a Snow sheep a few blocks outside a chiller's area walks back into it and is counted. */
    static void chillerAttracts(GameTestHelper h) {
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 0, 0), new BlockPos(6, 0, 6))) h.setBlock(p, Blocks.STONE);
        BlockPos pos = new BlockPos(1, 1, 1);
        h.setBlock(pos, ModBlocks.CHILLER.get());
        var be = h.getBlockEntity(pos, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ChillerBlockEntity.class);
        fitAttractor(h, pos, Direction.WEST);
        Sheep stray = sheepAt(h, new BlockPos(5, 1, 5), BarelyFunctionalContraptions.id("snow"));
        stray.setNoAi(false);
        stray.goalSelector.removeAllGoals(goal -> true); // no wandering off the platform: only the chiller moves it
        var area = com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ChillerBlockEntity.chillingArea(h.absolutePos(pos));
        h.assertFalse(area.contains(stray.position()), "the sheep starts outside the area");
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.SheepAttraction.reach(area).contains(stray.position()), "but within the attraction area");
        h.succeedWhen(() -> h.assertTrue(be.coldSourceCount() == 1, "it walks back in and is counted, got " + be.coldSourceCount()));
    }

    /**
     * The Snow Sheep Chiller freezes water into Ice with the Snow sheep around it: two of them make Ice from its water,
     * a bucket each; one with only a sheared one stays idle; pipes fill it with water and can't empty it.
     */
    /**
     * A chiller left full with its Snow sheep chilling it frosts over (after 1 s here) and stops; once there's room for
     * Ice, a Blaze sheep in its area thaws it at once and it freezes again.
     */
    static void chillerFrosts(GameTestHelper h) {
        BlockPos pos = new BlockPos(2, 1, 2);
        h.setBlock(pos, ModBlocks.CHILLER.get());
        var be = h.getBlockEntity(pos, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ChillerBlockEntity.class);
        be.setFrostSecondsOverride(1);
        for (int i = 0; i < 3; i++) be.fillFromBucket();
        sheepAt(h, new BlockPos(1, 1, 2), BarelyFunctionalContraptions.id("snow"));
        be.inventory().set(0, new ItemStack(Items.ICE, 64));
        h.runAfterDelay(40, () -> {
            h.assertTrue(be.isFrosted() && be.status() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.MachineStatus.FROSTED,
                    "left full, it frosts over: " + be.status());
            be.inventory().set(0, ItemStack.EMPTY);
        });
        h.runAfterDelay(60, () -> {
            h.assertTrue(be.isFrosted() && be.output().isEmpty(), "emptied, it still has to thaw");
            sheepAt(h, new BlockPos(3, 1, 2), BarelyFunctionalContraptions.id("blaze"));
        });
        h.runAfterDelay(80, () -> {
            h.assertTrue(!be.isFrosted(), "a Blaze sheep thaws it at once");
        });
        h.runAfterDelay(200, () -> {
            h.assertTrue(be.output().is(Items.ICE), "and it freezes again: " + be.output());
            h.succeed();
        });
    }

    static void chiller(GameTestHelper h) {
        Identifier snowId = BarelyFunctionalContraptions.id("snow");
        var chillerBlock = ModBlocks.CHILLER.get();
        // A chiller with two Snow sheep and three buckets of water.
        BlockPos pos = new BlockPos(2, 1, 2);
        h.setBlock(pos, chillerBlock);
        var be = h.getBlockEntity(pos, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ChillerBlockEntity.class);
        for (int i = 0; i < 3; i++) h.assertTrue(be.fillFromBucket(), "a bucket goes in");
        sheepAt(h, new BlockPos(1, 1, 2), snowId);
        sheepAt(h, new BlockPos(3, 1, 2), snowId);
        // One with only a sheared Snow sheep and water: too warm.
        BlockPos warm = new BlockPos(6, 1, 6);
        h.setBlock(warm, chillerBlock);
        var warmBe = h.getBlockEntity(warm, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ChillerBlockEntity.class);
        warmBe.fillFromBucket();
        Sheep sheared = sheepAt(h, new BlockPos(6, 1, 5), snowId);
        sheared.setSheared(true);
        // Pipes and a Fluid Reservoir fill it through its fluid capability: water goes in, nothing comes out, lava doesn't fit.
        BlockPos fed = new BlockPos(6, 1, 1);
        h.setBlock(fed, chillerBlock);
        var handler = h.getLevel().getCapability(net.neoforged.neoforge.capabilities.Capabilities.Fluid.BLOCK, h.absolutePos(fed), net.minecraft.core.Direction.UP);
        h.assertTrue(handler != null, "it has a fluid handler");
        try (var tx = net.neoforged.neoforge.transfer.transaction.Transaction.openRoot()) {
            h.assertTrue(handler.insert(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ChillerBlockEntity.WATER, 2000, tx) == 2000, "water goes in");
            h.assertTrue(handler.insert(net.neoforged.neoforge.transfer.fluid.FluidResource.of(net.minecraft.world.level.material.Fluids.LAVA), 1000, tx) == 0, "lava doesn't");
            h.assertTrue(handler.extract(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ChillerBlockEntity.WATER, 1000, tx) == 0, "and water doesn't come out");
            tx.commit();
        }
        var fedBe = h.getBlockEntity(fed, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ChillerBlockEntity.class);
        h.runAfterDelay(260, () -> {
            int ice = be.output().is(Items.ICE) ? be.output().getCount() : 0;
            h.assertTrue(ice >= 2, "two Snow sheep freeze Ice, got " + be.output());
            h.assertTrue(be.getTank().getAmount() == 3000 - ice * 1000, "a bucket of water each, left " + be.getTank().getAmount());
            h.assertTrue(be.coldSourceCount() == 2, "it counts the two Snow sheep, got " + be.coldSourceCount());
            h.assertTrue(warmBe.output().isEmpty() && warmBe.status() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.MachineStatus.IDLE,
                    "a sheared Snow sheep gives no cold, status " + warmBe.status());
            h.assertTrue(fedBe.getTank().getAmount() == 2000, "the piped water stays, with no sheep to freeze it: " + fedBe.getTank().getAmount());
            h.assertTrue(be.comparatorSignal() > 0, "a comparator reads the Ice");
            h.succeed();
        });
    }

    /**
     * The altar gives one redstone-tick pulse (2 game ticks) when its items become complete: nothing while a catalyst
     * is missing, one pulse when the last one goes in, and no more while it stays complete.
     */
    static void altarPulse(GameTestHelper h) {
        BlockPos pos = new BlockPos(2, 1, 2);
        var be = altar(h, pos, false, new ItemStack(Items.IRON_INGOT), new ItemStack(Items.IRON_BLOCK, 2));
        int[] poweredTicks = {0};
        boolean[] lampLit = {false};
        h.setBlock(pos.east(), Blocks.REDSTONE_LAMP);
        h.onEachTick(() -> {
            if (h.getBlockState(pos).getValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.InfusionAltarBlock.POWERED)) {
                poweredTicks[0]++;
                if (h.getLevel().hasNeighborSignal(h.absolutePos(pos.east()))) lampLit[0] = true;
            }
        });
        h.runAfterDelay(10, () -> {
            h.assertTrue(poweredTicks[0] == 0, "no pulse while the Golden Carrot is missing, got " + poweredTicks[0]);
            be.setItem(2, new ItemStack(Items.GOLDEN_CARROT));
        });
        h.runAfterDelay(40, () -> {
            h.assertTrue(poweredTicks[0] == 2, "one redstone tick (2 game ticks) of power once it's complete, got " + poweredTicks[0]);
            h.assertTrue(lampLit[0], "the pulse reaches the block beside it");
            h.assertFalse(h.getBlockState(pos).getValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.InfusionAltarBlock.POWERED), "and then it's off");
            h.succeed();
        });
    }

    /**
     * It waits for catalysts, a sheep, power and enough items; tier 1 Iron takes 2 Blocks of Iron and a Golden Carrot
     * round the ingot; Endurance still counts. By default no sheep can be fed by hand, Iron included.
     */
    static void altarWaits(GameTestHelper h) {
        // Missing a catalyst.
        var noRose = altar(h, new BlockPos(1, 1, 1), true, new ItemStack(Items.NETHER_STAR), new ItemStack(Items.SOUL_SAND, 4), new ItemStack(Items.BONE_BLOCK, 2));
        sheepAt(h, new BlockPos(1, 1, 2), null);
        // No sheep.
        var alone = altar(h, new BlockPos(5, 1, 1), true, new ItemStack(Items.IRON_INGOT), new ItemStack(Items.IRON_BLOCK, 2), new ItemStack(Items.GOLDEN_CARROT));
        // No power.
        var unpowered = altar(h, new BlockPos(1, 1, 5), false, new ItemStack(Items.IRON_INGOT), new ItemStack(Items.IRON_BLOCK, 2), new ItemStack(Items.GOLDEN_CARROT));
        sheepAt(h, new BlockPos(1, 1, 6), null);
        // Tier 1 Iron at a powered altar, an already-Gold sheep next to it is skipped for a plain Endurance-10 one.
        var iron = altar(h, new BlockPos(5, 1, 5), true, new ItemStack(Items.IRON_INGOT, 3), new ItemStack(Items.IRON_BLOCK, 2), new ItemStack(Items.GOLDEN_CARROT));
        // Without its catalysts, Iron waits too.
        var noBlocks = altar(h, new BlockPos(3, 1, 3), true, new ItemStack(Items.IRON_INGOT), new ItemStack(Items.GOLDEN_CARROT));
        // And it can't be fed by hand any more.
        // (Out of reach of every altar that could infuse it: by the one missing a catalyst and the unpowered one.)
        Sheep handFed = sheepAt(h, new BlockPos(0, 1, 3), null);
        Player feeder = playerHolding(h, new ItemStack(Items.IRON_INGOT));
        feeder.interactOn(handFed, InteractionHand.MAIN_HAND, handFed.position());
        h.assertFalse(SheepInfusionEvents.getInfusion(handFed).isInfused(), "an Iron Ingot can't be fed by hand");
        h.assertTrue(feeder.getMainHandItem().getCount() == 1, "and isn't used");
        sheepAt(h, new BlockPos(5, 1, 6), BarelyFunctionalContraptions.id("gold"));
        Sheep tough = sheepAt(h, new BlockPos(6, 1, 5), null);
        SheepInfusionEvents.setStats(tough, new com.jax3.barelyfunctionalcontraptions.sheep.entity.SheepStats(1, 1, 10));
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.InfusionAltarBlockEntity.isCatalyst(h.getLevel(), new ItemStack(Items.SOUL_SAND)), "soul sand is a catalyst");
        // Its area outline: off at first, toggled like the shears' and furnace's, and the 5x5x3 box the sheep search uses.
        h.assertFalse(iron.showsArea(), "the area outline starts hidden");
        h.assertTrue(iron.toggleArea() && iron.showsArea(), "and toggles on");
        var box = iron.displayedArea();
        h.assertTrue(box.getXsize() == 5 && box.getZsize() == 5 && box.getYsize() == 3 && box.contains(net.minecraft.world.phys.Vec3.atCenterOf(h.absolutePos(new BlockPos(6, 1, 5)))),
                "it covers 5x5 columns, 3 high, round the altar, was " + box);
        h.assertFalse(iron.canPlaceItem(0, new ItemStack(Items.DIRT)), "dirt isn't a feeding item");
        h.runAfterDelay(130, () -> {
            h.assertTrue(noRose.status() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.AltarStatus.MISSING_CATALYSTS, "waits for the Wither Rose, was " + noRose.status());
            h.assertTrue(alone.status() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.AltarStatus.NO_SHEEP, "waits for a sheep, was " + alone.status());
            h.assertTrue(unpowered.status() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.AltarStatus.NO_ENERGY, "waits for power, was " + unpowered.status());
            h.assertTrue(noRose.getItem(0).getCount() == 1 && noRose.getItem(1).getCount() == 4, "nothing is used while it waits");
            h.assertTrue(SheepInfusionEvents.getInfusion(tough).resource().map(IRON::equals).orElse(false), "tier 1 Iron is infused with its catalysts");
            h.assertTrue(iron.getItem(1).isEmpty() && iron.getItem(2).isEmpty(), "the 2 Blocks of Iron and the Golden Carrot are used");
            h.assertTrue(noBlocks.status() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.AltarStatus.MISSING_CATALYSTS, "Iron waits for its blocks, was " + noBlocks.status());
            int base = SheepResourceRegistry.server().byId(IRON).orElseThrow().effectiveInfusionUses();
            h.assertTrue(SheepInfusionEvents.getInfusion(tough).usesRemaining() == Math.round(base * 1.9), "its Endurance still counts");
            h.assertTrue(iron.getItem(0).getCount() == 2, "one ingot used, then it waits: no other sheep can take Iron");
            h.succeed();
        });
    }

    /** Every block in the mod places, breaks and steps with the vanilla Iron Block's sounds, except the wool bale and the crate. */
    static void ironSounds(GameTestHelper h) {
        var ironPlace = net.minecraft.world.level.block.Blocks.IRON_BLOCK.defaultBlockState().getSoundType(h.getLevel(), h.absolutePos(BlockPos.ZERO), null).getPlaceSound();
        int checked = 0;
        for (var block : net.minecraft.core.registries.BuiltInRegistries.BLOCK) {
            var id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(block);
            if (!id.getNamespace().equals(BarelyFunctionalContraptions.MOD_ID)) continue;
            if (block == com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.SHEEP_GLOW.get()) continue; // invisible light, never placed by hand
            if (block == com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.WOOL_BALE.get()) continue; // wool, so it sounds like wool
            if (block == com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.CRATE.get() || block == com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.CRATE_CONTROLLER.get()) continue; // wooden crates, so they sound like wood
            var sound = block.defaultBlockState().getSoundType(h.getLevel(), h.absolutePos(BlockPos.ZERO), null);
            h.assertTrue(sound == net.minecraft.world.level.block.SoundType.IRON && sound.getPlaceSound() == ironPlace,
                    id + " should use the iron block sound type");
            checked++;
        }
        h.assertTrue(checked >= 7, "expected all 7 blocks, checked " + checked);
        h.succeed();
    }

    static void machineBlockRecipes(GameTestHelper h) {
        var recipes = h.getLevel().getServer().getRecipeManager();
        var casing = com.jax3.barelyfunctionalcontraptions.registry.ModItems.FUNCTIONAL_MACHINE_BLOCK.get();
        var own = recipes.byKey(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.RECIPE,
                BarelyFunctionalContraptions.id("functional_machine_block"))).orElse(null);
        h.assertTrue(own != null && own.value() instanceof net.minecraft.world.item.crafting.ShapedRecipe,
                "the Functional Machine Block has a shaped recipe");
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.FUNCTIONAL_MACHINE_BLOCK.get().defaultBlockState()
                .is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE), "mined with a pickaxe");
        for (String machine : List.of("mycelial_generator", "mechanical_separator", "automatic_shears", "fluid_reservoir", "hume_energy_cube", "fluid_tank", "zero_point_energy_module", "blaze_furnace", "wool_packer", "infusion_altar")) {
            var holder = recipes.byKey(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.RECIPE,
                    BarelyFunctionalContraptions.id(machine))).orElse(null);
            h.assertTrue(holder != null && holder.value() instanceof net.minecraft.world.item.crafting.ShapedRecipe, "missing recipe " + machine);
            var shaped = (net.minecraft.world.item.crafting.ShapedRecipe) holder.value();
            long uses = shaped.getIngredients().stream()
                    .filter(i -> i.isPresent() && com.jax3.barelyfunctionalcontraptions.util.IngredientItems.of(i.get()).anyMatch(it -> it.value() == casing)).count();
            h.assertTrue(uses == 1, machine + " should take exactly one Functional Machine Block, takes " + uses);
        }
        h.succeed();
    }

    /**
     * With its fire odds at 1, sparks from a heated Blaze Sheep Furnace light a fire beside the planks near it; stone
     * round another furnace never catches.
     */
    static void blazeFurnaceFires(GameTestHelper h) {
        var furnace = furnace(h);
        furnace.setFireChanceOverride(1.0);
        sheepAt(h, new BlockPos(2, 1, 3), BarelyFunctionalContraptions.id("blaze"));
        for (int z = 1; z <= 5; z++) h.setBlock(new BlockPos(0, 1, z), Blocks.OAK_PLANKS);
        h.succeedWhen(() -> {
            h.assertTrue(furnace.fires() > 0, "it lit a fire");
            boolean found = false;
            for (BlockPos p : BlockPos.betweenClosed(h.absolutePos(new BlockPos(-1, 0, 0)), h.absolutePos(new BlockPos(6, 4, 6)))) {
                if (h.getLevel().getBlockState(p).is(net.minecraft.tags.BlockTags.FIRE)) found = true;
            }
            h.assertTrue(found || furnace.fires() > 0, "there's a fire beside the planks");
        });
    }

    static void blazeFurnaceHeat(GameTestHelper h) {
        var furnace = furnace(h);
        var cube = cube(h, FURNACE_POS.below());
        Identifier blaze = BarelyFunctionalContraptions.id("blaze");
        sheepAt(h, new BlockPos(2, 1, 3), blaze);
        Sheep plain = sheepAt(h, new BlockPos(4, 1, 3), null);
        h.runAfterDelay(25, () -> {
            h.assertTrue(furnace.generating() == 80, "one Blaze sheep beside it gives 80 FE/t, got " + furnace.generating());
            h.assertTrue(furnace.heaterCount() == 1, "the plain sheep beside it doesn't count, counted " + furnace.heaterCount());
            h.assertTrue(h.getBlockState(FURNACE_POS).getValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.BlazeFurnaceBlock.LIT), "it lights up");
            h.assertTrue(furnace.comparatorSignal() == 4, "a comparator reads one level per 20 FE/t, got " + furnace.comparatorSignal());
            h.assertTrue(cube.getEnergyHandler().getAmountAsLong() > 0, "it charges the cube under it");
            // Three more around it and one standing on top: only the hottest four count, each adding less.
            Sheep onTop = sheepAt(h, FURNACE_POS.above(), blaze);
            Sheep east = sheepAt(h, new BlockPos(4, 1, 2), blaze);
            sheepAt(h, new BlockPos(2, 1, 4), blaze);
            sheepAt(h, new BlockPos(4, 1, 4), blaze);
            sheepAt(h, new BlockPos(3, 1, 6), blaze); // two blocks past the 3x3: out of range
            Sheep lamb = sheepAt(h, new BlockPos(2, 1, 2), blaze);
            lamb.setBaby(true);
            h.runAfterDelay(25, () -> {
                h.assertTrue(furnace.heaterCount() == 4, "it counts four of the five in range, counted " + furnace.heaterCount());
                h.assertTrue(furnace.generating() == 260, "four Blaze sheep give 80 + 70 + 60 + 50 = 260 FE/t, got " + furnace.generating());
                // Sheared sheep have no flames: down to three.
                onTop.setSheared(true);
                east.setSheared(true);
                plain.discard();
                h.runAfterDelay(25, () -> {
                    h.assertTrue(furnace.generating() == 210, "three Blaze sheep give 210 FE/t, got " + furnace.generating());
                    h.succeed();
                });
            });
        });
    }

    static void blazeFurnaceBoost(GameTestHelper h) {
        var furnace = furnace(h);
        var state = h.getBlockState(FURNACE_POS);
        // Right-click with Blaze Rods loads them; anything else doesn't go in.
        Player player = playerHolding(h, new ItemStack(Items.BLAZE_ROD, 3));
        state.useItemOn(player.getMainHandItem(), h.getLevel(), player, InteractionHand.MAIN_HAND, hitTop(h, FURNACE_POS));
        h.assertTrue(furnace.boostItems().is(Items.BLAZE_ROD) && furnace.boostItems().getCount() == 3, "three Blaze Rods go in, got " + furnace.boostItems());
        h.assertTrue(player.getMainHandItem().isEmpty(), "and leave the player's hand");
        Player cobble = playerHolding(h, new ItemStack(Items.COBBLESTONE, 5));
        var result = state.useItemOn(cobble.getMainHandItem(), h.getLevel(), cobble, InteractionHand.MAIN_HAND, hitTop(h, FURNACE_POS));
        h.assertTrue(result instanceof net.minecraft.world.InteractionResult.TryEmptyHandInteraction && cobble.getMainHandItem().getCount() == 5,
                "cobblestone isn't a boost item");
        // A hopper pointing into it adds rods and keeps everything else; a hopper below can't take them out.
        h.setBlock(new BlockPos(3, 1, 2), Blocks.HOPPER.defaultBlockState().setValue(net.minecraft.world.level.block.HopperBlock.FACING, Direction.SOUTH));
        var feeder = h.getBlockEntity(new BlockPos(3, 1, 2), net.minecraft.world.level.block.entity.HopperBlockEntity.class);
        feeder.setItem(0, new ItemStack(Items.BLAZE_ROD, 2));
        feeder.setItem(1, new ItemStack(Items.DIRT, 1));
        h.setBlock(FURNACE_POS.below(), Blocks.HOPPER);
        h.runAfterDelay(30, () -> {
            h.assertTrue(furnace.boostItems().getCount() == 5, "the hopper adds its two rods and none are burnt without heat, got " + furnace.boostItems());
            h.assertTrue(furnace.boostTicks() == 0, "nothing burns while there's no heat to boost");
            h.assertTrue(feeder.getItem(1).is(Items.DIRT), "dirt stays in the hopper");
            sheepAt(h, new BlockPos(2, 1, 3), BarelyFunctionalContraptions.id("blaze"));
            h.runAfterDelay(25, () -> {
                h.assertTrue(furnace.boostTicks() > 0 && furnace.boostItems().getCount() == 4, "a sheep's heat burns one rod, left " + furnace.boostItems());
                h.assertTrue(furnace.generating() == 160, "a Blaze Rod doubles 80 FE/t to 160, got " + furnace.generating());
                h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.BlazeFurnaceBlock.statusMessage(furnace).getString().contains("x2"),
                        "right-click says it's boosted: " + com.jax3.barelyfunctionalcontraptions.sheep.blocks.BlazeFurnaceBlock.statusMessage(furnace).getString());
                h.assertTrue(h.getBlockEntity(FURNACE_POS.below(), net.minecraft.world.level.block.entity.HopperBlockEntity.class).isEmpty(),
                        "the hopper under it can't pull rods out");
                h.succeed();
            });
        });
    }

    static void blazeFurnaceData(GameTestHelper h) {
        h.getLevel().resetWeatherCycle();
        var sources = com.jax3.barelyfunctionalcontraptions.sheep.furnace.FurnaceHeatManager.sources();
        h.assertTrue(sources.stream().anyMatch(e -> e.getKey().equals(BarelyFunctionalContraptions.id("blaze_sheep")))
                && sources.stream().anyMatch(e -> e.getKey().equals(BarelyFunctionalContraptions.id("fiery_sheep"))), "the built-in heat sources load: " + sources);
        var ops = net.minecraft.resources.RegistryOps.create(com.mojang.serialization.JsonOps.INSTANCE, h.getLevel().registryAccess());
        var codec = com.jax3.barelyfunctionalcontraptions.sheep.furnace.FurnaceHeat.CODEC;
        java.util.function.Function<String, com.mojang.serialization.DataResult<com.jax3.barelyfunctionalcontraptions.sheep.furnace.FurnaceHeat>> parse =
                json -> codec.parse(ops, com.google.gson.JsonParser.parseString(json));
        var cowHeat = parse.apply("{\"entity\": \"minecraft:cow\", \"power\": 30}").getOrThrow();
        h.assertTrue(parse.apply("{\"entity\": \"#minecraft:skeletons\", \"power\": 5}").isSuccess(), "an entity tag parses");
        h.assertTrue(parse.apply("{\"sheep\": \"a:b\", \"feature\": \"on_fire\", \"power\": 5}").isError(), "two kinds at once is an error");
        h.assertTrue(parse.apply("{\"power\": 5}").isError(), "no kind is an error");
        var glowing = parse.apply("{\"feature\": \"glowing\", \"power\": 10}").getOrThrow();
        var cow = h.spawn(Vanilla.COW, new BlockPos(1, 1, 1));
        cow.setNoAi(true);
        Sheep blaze = sheepAt(h, new BlockPos(3, 1, 3), BarelyFunctionalContraptions.id("blaze"));
        Sheep glowInk = sheepAt(h, new BlockPos(5, 1, 1), BarelyFunctionalContraptions.id("glow_ink"));
        h.assertTrue(cowHeat.matches(cow) && !cowHeat.matches(blaze), "an entity source matches that entity only");
        h.assertTrue(glowing.matches(glowInk) && !glowing.matches(blaze), "a feature source matches sheep showing that look");
        var heat = com.jax3.barelyfunctionalcontraptions.sheep.furnace.FurnaceHeatManager.heatOf(blaze).orElseThrow();
        h.assertTrue(heat.power() == 80 && heat.sheep().isPresent(), "the Blaze sheep's own source (80) wins over the on_fire one (60), got " + heat);
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.furnace.FurnaceHeatManager.heatOf(cow).isEmpty(), "a cow isn't a heat source by default");
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.BlazeFurnaceBlockEntity.combine(List.of(80.0, 80.0, 80.0, 80.0, 80.0), 4, 0.125) == 260,
                "four of five count, with falloff");
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.BlazeFurnaceBlockEntity.combine(List.of(10.0, 30.0), 4, 0.0) == 40, "no falloff just adds");
        // Standing in water: half its heat.
        Sheep wet = sheepAt(h, new BlockPos(5, 1, 5), BarelyFunctionalContraptions.id("blaze"));
        h.setBlock(new BlockPos(5, 1, 5), Blocks.WATER);
        h.runAfterDelay(3, () -> {
            h.assertTrue(heat.powerFor(wet) == 40 && heat.powerFor(blaze) == 80, "in water it gives half: " + heat.powerFor(wet));
            h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.furnace.FurnaceBoostDataMap.of(new ItemStack(Items.BLAZE_ROD)) != null
                    && com.jax3.barelyfunctionalcontraptions.sheep.furnace.FurnaceBoostDataMap.of(new ItemStack(Items.BLAZE_ROD)).duration() == 600,
                    "the Blaze Rod boost comes from the data map");
            h.succeed();
        });
    }

    static void machineAreaToggle(GameTestHelper h) {
        var shears = autoShears(h);
        var furnace = furnace(h);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        h.assertFalse(shears.showsArea() || furnace.showsArea(), "areas start hidden");
        // Sneak-right-click with an empty hand toggles it.
        player.setShiftKeyDown(true);
        h.getBlockState(FURNACE_POS).useWithoutItem(h.getLevel(), player, hitTop(h, FURNACE_POS));
        h.getBlockState(SHEARS_POS).useWithoutItem(h.getLevel(), player, hitTop(h, SHEARS_POS));
        h.assertTrue(furnace.showsArea() && shears.showsArea(), "sneak-clicking shows the areas");
        h.assertTrue(furnace.displayedArea().equals(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.BlazeFurnaceBlockEntity.heatingArea(h.absolutePos(FURNACE_POS))),
                "the furnace shows its heating area");
        // The area follows [blaze_furnace] radius: 1 is 3x3, 2 (the default) is 5x5, always two blocks tall.
        BlockPos abs = h.absolutePos(FURNACE_POS);
        h.assertTrue(furnace.displayedArea().equals(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.BlazeFurnaceBlockEntity.heatingArea(abs,
                com.jax3.barelyfunctionalcontraptions.config.ModConfigs.getInt(com.jax3.barelyfunctionalcontraptions.config.ModConfigs.SERVER.blazeFurnaceRadius))),
                "the area uses the configured radius");
        var r1 = com.jax3.barelyfunctionalcontraptions.sheep.blockentity.BlazeFurnaceBlockEntity.heatingArea(abs, 1);
        var r2 = com.jax3.barelyfunctionalcontraptions.sheep.blockentity.BlazeFurnaceBlockEntity.heatingArea(abs, 2);
        var r0 = com.jax3.barelyfunctionalcontraptions.sheep.blockentity.BlazeFurnaceBlockEntity.heatingArea(abs, 0);
        h.assertTrue(r1.getXsize() == 3 && r1.getZsize() == 3 && r1.getYsize() == 2 && r1.minY == abs.getY(), "radius 1 is 3x3, two tall: " + r1);
        h.assertTrue(r2.getXsize() == 5 && r2.getZsize() == 5 && r2.getYsize() == 2 && r2.contains(net.minecraft.world.phys.Vec3.atBottomCenterOf(abs.offset(2, 0, -2))),
                "radius 2 is 5x5 and reaches two blocks out: " + r2);
        h.assertTrue(r0.getXsize() == 1 && r0.contains(net.minecraft.world.phys.Vec3.atBottomCenterOf(abs.above())), "radius 0 is only the furnace's column: " + r0);
        h.assertTrue(shears.displayedArea().equals(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.AutomaticShearsBlockEntity.shearingArea(h.absolutePos(SHEARS_POS), Direction.SOUTH)),
                "the shears show their shearing area");
        h.assertTrue(furnace.getUpdateTag(h.getLevel().registryAccess()).getBooleanOr("show_area", false)
                && shears.getUpdateTag(h.getLevel().registryAccess()).getBooleanOr("show_area", false), "and tell clients");
        // The shears' window button toggles it too, and shows it in the menu.
        var menu = new com.jax3.barelyfunctionalcontraptions.sheep.menu.AutomaticShearsMenu(0, player.getInventory(), shears,
                new net.minecraft.world.inventory.SimpleContainerData(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.AutomaticShearsBlockEntity.DATA_COUNT) {
                    @Override
                    public int get(int index) {
                        return index == 11 ? (shears.showsArea() ? 1 : 0) : 0;
                    }
                });
        menu.clickMenuButton(player, com.jax3.barelyfunctionalcontraptions.sheep.menu.AutomaticShearsMenu.BUTTON_AREA);
        h.assertFalse(shears.showsArea() || menu.isShowingArea(), "the window button hides it");
        // Without sneaking, a click opens the furnace's window and the setting stays.
        player.setShiftKeyDown(false);
        h.getBlockState(FURNACE_POS).useWithoutItem(h.getLevel(), player, hitTop(h, FURNACE_POS));
        h.assertTrue(furnace.showsArea(), "a plain click doesn't change it");
        // The furnace's window: its area button toggles it, and its slot only takes boost items.
        var furnaceMenu = (com.jax3.barelyfunctionalcontraptions.sheep.menu.BlazeFurnaceMenu) furnace.createMenu(1, player.getInventory(), player);
        furnaceMenu.clickMenuButton(player, com.jax3.barelyfunctionalcontraptions.sheep.menu.BlazeFurnaceMenu.BUTTON_AREA);
        h.assertFalse(furnace.showsArea() || furnaceMenu.isShowingArea(), "the furnace window's button hides it");
        furnaceMenu.clickMenuButton(player, com.jax3.barelyfunctionalcontraptions.sheep.menu.BlazeFurnaceMenu.BUTTON_AREA);
        h.assertTrue(furnace.showsArea() && furnaceMenu.isShowingArea(), "and shows it again");
        h.assertTrue(furnaceMenu.getSlot(0).mayPlace(new ItemStack(Items.BLAZE_ROD)) && !furnaceMenu.getSlot(0).mayPlace(new ItemStack(Items.COBBLESTONE)),
                "the boost slot takes Blaze Rods only");
        h.assertTrue(furnaceMenu.getMaxHeat() == 260 && furnaceMenu.getBestPower() == 80 && furnaceMenu.getMaxHeaters() == 4,
                "the heat column tops out at four Blaze sheep: " + furnaceMenu.getMaxHeat());
        player.getInventory().setItem(0, new ItemStack(Items.BLAZE_ROD, 3));
        furnaceMenu.quickMoveStack(player, 1 + 27); // hotbar slot 0
        h.assertTrue(furnace.boostItems().getCount() == 3, "shift-clicking Blaze Rods puts them in the furnace, got " + furnace.boostItems());
        h.succeed();
    }

    /** 20 Iron Wool: two bales, 1,000 FE each over 20 ticks, and 2 wool left waiting. */
    static void woolPackerPresses(GameTestHelper h) {
        var be = packer(h, new BlockPos(1, 1, 1), ResourceWoolItem.create(IRON, 20), true);
        var gold = packer(h, new BlockPos(4, 1, 1), ResourceWoolItem.create(BarelyFunctionalContraptions.id("gold"), 8), true);
        h.assertFalse(be.canPlaceItem(0, new ItemStack(Vanilla.wool(DyeColor.WHITE))), "plain wool can't be baled");
        h.assertTrue(be.canPlaceItem(0, ResourceWoolItem.create(IRON, 1)), "resource wool can");
        h.assertFalse(be.canPlaceItem(1, com.jax3.barelyfunctionalcontraptions.sheep.items.WoolBaleItem.create(IRON, 1)), "nothing goes into the bale slot");
        h.runAfterDelay(5, () -> h.assertTrue(h.getBlockState(new BlockPos(1, 1, 1)).getValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.WoolPackerBlock.ACTIVE),
                "the press runs"));
        h.runAfterDelay(30, () -> {
            h.assertTrue(isBaleOf(be.output(), IRON, 1) && be.input().getCount() == 11, "one bale after 20 ticks, got " + be.output() + " / " + be.input());
        });
        h.runAfterDelay(100, () -> {
            h.assertTrue(isBaleOf(be.output(), IRON, 2) && be.input().getCount() == 2, "two bales, 2 wool left, got " + be.output() + " / " + be.input());
            h.assertTrue(be.status() == MachineStatus.IDLE, "waits for more wool, was " + be.status());
            h.assertTrue(be.getEnergyHandler().getAmountAsInt() == 18_000, "1,000 FE a bale, have " + be.getEnergyHandler().getAmountAsInt());
            h.assertTrue(gold.output().isEmpty() && gold.input().getCount() == 8, "8 wool isn't a bale");
            h.assertFalse(h.getBlockState(new BlockPos(1, 1, 1)).getValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.WoolPackerBlock.ACTIVE), "the press stops");
            h.succeed();
        });
    }

    /** No power pauses it, a full bale slot stops it, hoppers feed wool in and take only bales out. */
    static void woolPackerPausesAndHoppers(GameTestHelper h) {
        var unpowered = packer(h, new BlockPos(1, 1, 1), ResourceWoolItem.create(IRON, 9), false);
        var full = packer(h, new BlockPos(3, 1, 1), ResourceWoolItem.create(IRON, 9), true);
        full.setItem(1, com.jax3.barelyfunctionalcontraptions.sheep.items.WoolBaleItem.create(IRON, 64));
        var mixed = packer(h, new BlockPos(5, 1, 1), ResourceWoolItem.create(IRON, 9), true);
        mixed.setItem(1, com.jax3.barelyfunctionalcontraptions.sheep.items.WoolBaleItem.create(BarelyFunctionalContraptions.id("gold"), 1));
        // Hopper above with 12 Iron Wool and a dirt; hopper below pulls.
        BlockPos fedPos = new BlockPos(3, 2, 4);
        var fed = packer(h, fedPos, ItemStack.EMPTY, true);
        h.setBlock(fedPos.above(), Blocks.HOPPER);
        var top = h.getBlockEntity(fedPos.above(), net.minecraft.world.level.block.entity.HopperBlockEntity.class);
        top.setItem(0, ResourceWoolItem.create(IRON, 12));
        top.setItem(1, new ItemStack(Items.DIRT));
        h.setBlock(fedPos.below(), Blocks.HOPPER);
        var bottom = h.getBlockEntity(fedPos.below(), net.minecraft.world.level.block.entity.HopperBlockEntity.class);
        h.runAfterDelay(60, () -> {
            h.assertTrue(unpowered.status() == MachineStatus.NO_ENERGY && unpowered.output().isEmpty(), "no power, no bale: " + unpowered.status());
            h.assertTrue(full.status() == MachineStatus.OUTPUT_FULL && full.input().getCount() == 9, "a full bale slot stops it: " + full.status());
            h.assertTrue(mixed.status() == MachineStatus.OUTPUT_FULL && mixed.input().getCount() == 9, "a different bale in the slot stops it");
        });
        h.succeedWhen(() -> {
            h.assertTrue(top.getItem(1).is(Items.DIRT), "the hopper keeps the dirt");
            int bales = 0, wool = 0;
            for (int i = 0; i < bottom.getContainerSize(); i++) {
                ItemStack st = bottom.getItem(i);
                if (st.is(com.jax3.barelyfunctionalcontraptions.registry.ModItems.WOOL_BALE.get())) bales += st.getCount();
                if (st.getItem() instanceof ResourceWoolItem) wool += st.getCount();
            }
            h.assertTrue(wool == 0, "the hopper below never takes the wool");
            h.assertTrue(bales == 1, "the hopper below takes the bale, has " + bales);
            h.assertTrue(fed.input().getCount() == 3 && top.getItem(0).isEmpty(), "the 3 left over wait in the packer, has " + fed.input());
        });
    }
}
