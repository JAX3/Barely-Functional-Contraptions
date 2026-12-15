package com.jax3.barelyfunctionalcontraptions.client.harness;

import com.jax3.barelyfunctionalcontraptions.BarelyFunctionalContraptions;
import com.jax3.barelyfunctionalcontraptions.compat.McTest;
import com.jax3.barelyfunctionalcontraptions.compat.McClient;
import com.jax3.barelyfunctionalcontraptions.compat.Vanilla;
import com.jax3.barelyfunctionalcontraptions.blockentity.MechanicalSeparatorBlockEntity;
import com.jax3.barelyfunctionalcontraptions.blockentity.SeparatorInventory;
import com.jax3.barelyfunctionalcontraptions.block.MechanicalSeparatorBlock;
import com.jax3.barelyfunctionalcontraptions.entity.SheepInfusion;
import com.jax3.barelyfunctionalcontraptions.entity.SheepInfusionEvents;
import com.jax3.barelyfunctionalcontraptions.item.ResourceWoolItem;
import com.jax3.barelyfunctionalcontraptions.registry.ModBlocks;
import com.jax3.barelyfunctionalcontraptions.registry.ModItems;
import com.jax3.barelyfunctionalcontraptions.resource.SheepResourceRegistry;
import java.io.IOException;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.FileUtil;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import com.jax3.barelyfunctionalcontraptions.client.*;

import static com.jax3.barelyfunctionalcontraptions.client.harness.DevScreenshotHarness.*;
import static com.jax3.barelyfunctionalcontraptions.client.harness.HarnessActions.*;
import static com.jax3.barelyfunctionalcontraptions.client.harness.WorldScenes.*;
import static com.jax3.barelyfunctionalcontraptions.client.harness.SheepScenes.*;
import static com.jax3.barelyfunctionalcontraptions.client.harness.PowerScenes.*;
import static com.jax3.barelyfunctionalcontraptions.client.harness.UiScenes.*;

/** Harness scenes for the machines and their windows. Dev only, like {@link DevScreenshotHarness}. */
final class MachineScenes {
    private MachineScenes() {}


    static final String[] ATTRACTOR_MACHINES = {"blaze_furnace", "chiller", "static_generator", "thermal_reaction_chamber", "echo_chamber"};
    // The side shot is the first machine's; the Echo Chamber's is taken too, being the one with 27 blocks.

    /**
     * Places Sheep Attractors with real right-clicks (no sneaking) on the side and the top of each machine that calls
     * its sheep, and logs whether each was placed and whether a window opened instead: {@code -PharnessScene=attractor_sides}.
     */
    static void attractorSidesTick(Minecraft mc, MinecraftServer server) {
        int i = (tick - 60) / 40, step = (tick - 60) % 40;
        if (tick == 40) server.execute(() -> {
            ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
            ServerLevel level = player.level();
            origin = player.blockPosition();
            for (String c : new String[]{"time set noon", "gamemode creative @a"}) command(server, c);
            for (BlockPos p : BlockPos.betweenClosed(origin.offset(-4, 0, -30), origin.offset(30, 6, -4))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
            for (int k = 0; k < ATTRACTOR_MACHINES.length; k++) {
                var block = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(BarelyFunctionalContraptions.id(ATTRACTOR_MACHINES[k]));
                BlockPos at = origin.offset(k * 6, 0, -8);
                level.setBlock(at, block.defaultBlockState(), 3);
                if (block.defaultBlockState().getBlock() instanceof net.minecraft.world.level.block.EntityBlock) block.setPlacedBy(level, at, level.getBlockState(at), player, new ItemStack(block));
            }
        });
        if (tick < 60 || i >= ATTRACTOR_MACHINES.length * 2) {
            if (tick == 60 + ATTRACTOR_MACHINES.length * 2 * 40) mc.stop();
            return;
        }
        int k = i / 2;
        boolean side = i % 2 == 0;
        BlockPos machine = origin.offset(k * 6, 0, -8);
        Direction face = side ? Direction.SOUTH : Direction.UP;
        if (step == 0) {
            McClient.setScreen(mc, null);
            server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                player.closeContainer();
                player.getInventory().setItem(player.getInventory().getSelectedSlot(), new ItemStack(ModItems.SHEEP_ATTRACTOR.get(), 16));
            });
            // Stand back from the face being clicked (the Echo Chamber reaches two blocks further south than its origin).
            BlockPos outer = machine;
            while (server.overworld().getBlockState(outer.south()).is(server.overworld().getBlockState(machine).getBlock())) outer = outer.south();
            command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 %d", outer.getX() + 0.5, outer.getY(), outer.getZ() + 3.5, side ? 10 : 50));
        } else if (step == 10) {
            // The top of a tall machine is its highest block of the same kind.
            BlockPos target = machine;
            // The outer face: the last block of the machine that way (the Echo Chamber is 3x3x3).
            while (mc.level.getBlockState(target.relative(face)).is(mc.level.getBlockState(machine).getBlock())) target = target.relative(face);
            var centre = net.minecraft.world.phys.Vec3.atCenterOf(target).add(face.getStepX() * 0.5, face.getStepY() * 0.5, face.getStepZ() * 0.5);
            var hit = new net.minecraft.world.phys.BlockHitResult(centre, face, target, false);
            var result = mc.gameMode.useItemOn(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND, hit);
            BlockPos placedAt = target.relative(face);
            BarelyFunctionalContraptions.LOGGER.warn("ATTRACTOR {} {}: click {}", ATTRACTOR_MACHINES[k], side ? "side" : "top", result);
        } else if (step == 30) {
            BlockPos target = machine;
            // The outer face: the last block of the machine that way (the Echo Chamber is 3x3x3).
            while (mc.level.getBlockState(target.relative(face)).is(mc.level.getBlockState(machine).getBlock())) target = target.relative(face);
            BlockPos placedAt = target.relative(face);
            boolean placed = server.overworld().getBlockState(placedAt).getBlock() instanceof com.jax3.barelyfunctionalcontraptions.block.SheepAttractorBlock;
            BarelyFunctionalContraptions.LOGGER.warn("ATTRACTOR {} {}: placed {}, window open {}", ATTRACTOR_MACHINES[k], side ? "side" : "top", placed,
                    McClient.screen(mc) == null ? "no" : McClient.screen(mc).getClass().getSimpleName());
            if ((k == 0 || k == 4) && side) shot(mc, "attractor_side_" + ATTRACTOR_MACHINES[k]);
        }
    }

    /**
     * The Muffler card's recipe in a real crafting table: Upgrade Base, two different wools and Black Wool (shapeless,
     * so scattered over the grid), the result logged; then JEI's page for the card: {@code -PharnessScene=muffler_recipe}.
     */
    static void mufflerRecipeTick(Minecraft mc, MinecraftServer server) {
        switch (tick) {
            case 60 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                ServerLevel level = player.level();
                player.getInventory().clearContent();
                BlockPos table = player.blockPosition().above(2);
                level.setBlock(table, Blocks.CRAFTING_TABLE.defaultBlockState(), 3);
                player.openMenu(new net.minecraft.world.SimpleMenuProvider((id, inventory, p) -> new net.minecraft.world.inventory.CraftingMenu(
                        id, inventory, net.minecraft.world.inventory.ContainerLevelAccess.create(level, table)),
                        net.minecraft.network.chat.Component.translatable("container.crafting")));
                if (!(player.containerMenu instanceof net.minecraft.world.inventory.CraftingMenu menu)) return;
                menu.getSlot(1).set(new ItemStack(ModItems.UPGRADE_BASE.get()));
                menu.getSlot(3).set(new ItemStack(Vanilla.wool(net.minecraft.world.item.DyeColor.RED)));
                menu.getSlot(5).set(new ItemStack(Vanilla.wool(net.minecraft.world.item.DyeColor.LIGHT_BLUE)));
                menu.getSlot(8).set(new ItemStack(Vanilla.wool(net.minecraft.world.item.DyeColor.BLACK)));
                menu.slotsChanged(menu.getSlot(1).container);
            });
            case 70 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                if (player.containerMenu instanceof net.minecraft.world.inventory.CraftingMenu menu) {
                    BarelyFunctionalContraptions.LOGGER.warn("MUFFLER RECIPE result with base + red + light blue + black wool: {}", menu.getSlot(0).getItem());
                    // Without one of the wools it shouldn't match.
                    var held = menu.getSlot(5).getItem().copy();
                    menu.getSlot(5).set(ItemStack.EMPTY);
                    menu.slotsChanged(menu.getSlot(1).container);
                    BarelyFunctionalContraptions.LOGGER.warn("MUFFLER RECIPE result with only one plain wool: {}", menu.getSlot(0).getItem());
                    menu.getSlot(5).set(held);
                    menu.slotsChanged(menu.getSlot(1).container);
                }
            });
            case 90 -> { McClient.clearChat(mc); shot(mc, "muffler_recipe_crafting"); }
            case 92 -> {
                mc.player.closeContainer();
                if (net.neoforged.fml.ModList.get().isLoaded("jei")) {
                    com.jax3.barelyfunctionalcontraptions.compat.jei.JeiDevHook.show(new ItemStack(ModItems.MUFFLER_UPGRADE.get()), true);
                }
            }
            case 120 -> shot(mc, "muffler_recipe_jei");
            case 124 -> mc.stop();
            default -> {}
        }
    }


    /** A Snow Sheep Chiller with three Snow sheep round it, water in its tank, a hopper and chest under it, and its area shown. */
    static void chillerScene(MinecraftServer server) {
        ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
        ServerLevel level = player.level();
        origin = player.blockPosition();
        for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false"}) {
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
        }
        BlockPos at = origin.offset(0, 0, -4);
        for (BlockPos p : BlockPos.betweenClosed(origin.offset(-6, 0, -10), origin.offset(6, 4, 2))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        for (BlockPos p : BlockPos.betweenClosed(origin.offset(-6, -1, -10), origin.offset(6, -1, 2))) level.setBlock(p, Blocks.SNOW_BLOCK.defaultBlockState(), 2);
        level.setBlock(at, ModBlocks.CHILLER.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.block.ChillerBlock.FACING, net.minecraft.core.Direction.SOUTH), 3);
        level.setBlock(at.below(), Blocks.HOPPER.defaultBlockState(), 3);
        level.setBlock(at.below().south(), Blocks.CHEST.defaultBlockState(), 3);
        if (level.getBlockEntity(at) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.ChillerBlockEntity be) {
            for (int i = 0; i < 8; i++) be.fillFromBucket();
            be.setShowsArea(true);
        }
        var snow = com.jax3.barelyfunctionalcontraptions.resource.SheepResourceRegistry.server().byId(BarelyFunctionalContraptions.id("snow")).orElseThrow();
        double[][] spots = {{-1.5, -0.5}, {1.5, 0.5}, {0.5, -2.0}};
        for (double[] s : spots) {
            var sheep = Vanilla.SHEEP.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            sheep.snapTo(at.getX() + 0.5 + s[0], at.getY(), at.getZ() + 0.5 + s[1], 200, 0);
            sheep.setNoAi(true);
            level.addFreshEntity(sheep);
            com.jax3.barelyfunctionalcontraptions.entity.SheepInfusionEvents.setInfusion(sheep,
                    com.jax3.barelyfunctionalcontraptions.entity.SheepInfusion.NONE.withResource(snow.id(), snow.effectiveInfusionUses()));
        }
        label(server, at.above(), "Snow Sheep Chiller", "aqua");
    }

    /** A Snow Sheep Chiller with three Snow sheep, its area shown, and its window: {@code -PharnessScene=chiller}. */
    static void chillerTick(Minecraft mc, MinecraftServer server) {
        BlockPos chiller = origin == null ? null : origin.offset(0, 0, -4);
        switch (tick) {
            case 60 -> server.execute(() -> {
                chillerScene(server);
                server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "gamemode spectator @a");
            });
            case 70 -> setHudHidden(mc, true);
            case 80 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %.1f %.1f 180 28", origin.getX() + 0.5, origin.getY() + 1.0, origin.getZ() + 1.0));
            case 180 -> shot(mc, "100_chiller");
            case 182 -> {
                command(server, "gamemode creative @a");
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 30", origin.getX() + 0.5, origin.getY(), origin.getZ() - 1.5));
            }
            case 190 -> openAt(server, chiller);
            case 215 -> shot(mc, "100_chiller_gui");
            case 220 -> mc.stop();
            default -> {}
        }
    }

    /**
     * An Implosion Chamber loaded with Cobblestone in a grass pen with three Explosive sheep: the chamber, a sheep lit by
     * it, the blast with its porthole glowing, and later the Sand and Gravel it made: {@code -PharnessScene=implosion_chamber}.
     */
    static void implosionChamberTick(Minecraft mc, MinecraftServer server) {
        switch (tick) {
            case 60 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                ServerLevel level = player.level();
                origin = player.blockPosition();
                for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false", "gamemode spectator @a"}) {
                    server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
                }
                for (BlockPos p : BlockPos.betweenClosed(origin.offset(-7, 0, -10), origin.offset(7, 4, 2))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                for (BlockPos p : BlockPos.betweenClosed(origin.offset(-7, -1, -10), origin.offset(7, -1, 2))) level.setBlock(p, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
                BlockPos chamber = origin.offset(0, 0, -5);
                for (int i = -3; i <= 3; i++) {   // a fence round its 5x5 pen
                    for (BlockPos f : new BlockPos[]{chamber.offset(i, 0, -3), chamber.offset(i, 0, 3), chamber.offset(-3, 0, i), chamber.offset(3, 0, i)}) {
                        level.setBlock(f, Blocks.OAK_FENCE.defaultBlockState(), 3);
                    }
                }
                level.setBlock(chamber, ModBlocks.IMPLOSION_CHAMBER.get().defaultBlockState()
                        .setValue(com.jax3.barelyfunctionalcontraptions.block.ImplosionChamberBlock.FACING, Direction.SOUTH), 3);
                if (level.getBlockEntity(chamber) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.ImplosionChamberBlockEntity be) {
                    be.fillEnergy();
                    be.insertInput(new ItemStack(Items.COBBLESTONE, 64));
                }
                var explosive = BarelyFunctionalContraptions.id("explosive");
                int uses = com.jax3.barelyfunctionalcontraptions.resource.SheepResourceRegistry.server().byId(explosive).orElseThrow().effectiveInfusionUses();
                double[][] spots = {{-1.5, -1.0}, {2.0, 0.5}, {-1.0, 2.0}};
                for (double[] sp : spots) {
                    var sheep = Vanilla.SHEEP.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                    sheep.snapTo(chamber.getX() + 0.5 + sp[0], chamber.getY(), chamber.getZ() + 0.5 + sp[1], level.getRandom().nextFloat() * 360, 0);
                    sheep.setNoAi(true);
                    level.addFreshEntity(sheep);
                    com.jax3.barelyfunctionalcontraptions.entity.SheepInfusionEvents.setInfusion(sheep,
                            com.jax3.barelyfunctionalcontraptions.entity.SheepInfusion.NONE.withResource(explosive, uses));
                }
            });
            case 62 -> setHudHidden(mc, true);
            // Close in front of its door for the first blast (its porthole glows for a second), then from above.
            case 64 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 180 25", origin.getX() + 0.5, origin.getY() + 0.2, origin.getZ() - 2.6));
            case 80 -> shot(mc, "117_implosion_chamber_lit");
            case 93 -> shot(mc, "117_implosion_chamber_blast");
            case 97 -> shot(mc, "117_implosion_chamber_blast_late");
            case 101 -> shot(mc, "117_implosion_chamber_blast_101");
            case 105 -> shot(mc, "117_implosion_chamber_blast_105");
            case 108 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %.1f %.1f 180 35", origin.getX() + 0.5, origin.getY() + 3.6, origin.getZ() + 1.5));
            case 118 -> shot(mc, "117_implosion_chamber_after");
            case 112 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %.1f %.1f 180 20", origin.getX() + 0.5, origin.getY() + 1.2, origin.getZ() - 1.6));
            case 140 -> shot(mc, "117_implosion_chamber");
            // Jade on it, in creative with the HUD back and the chat cleared; then JEI and its chapter.
            case 142 -> {
                command(server, "gamemode creative @a");
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 180 30", origin.getX() + 0.5, origin.getY() + 0.0, origin.getZ() - 2.6));
            }
            case 146 -> { setHudHidden(mc, false); McClient.clearChat(mc); }
            case 166 -> shot(mc, "117_implosion_chamber_jade");
            case 168 -> { if (net.neoforged.fml.ModList.get().isLoaded("jei")) com.jax3.barelyfunctionalcontraptions.compat.jei.JeiDevHook.showImplosion(); }
            case 176 -> { McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4); McClient.clearChat(mc); }
            case 186 -> shot(mc, "117_implosion_chamber_jei");
            case 188 -> {
                McClient.setScreen(mc, null);
                if (net.neoforged.fml.ModList.get().isLoaded("jei")) com.jax3.barelyfunctionalcontraptions.compat.jei.JeiDevHook.showImplosionCrafting();
            }
            case 196 -> McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4);
            case 206 -> shot(mc, "117_implosion_chamber_jei_recipe");
            case 208 -> McClient.setScreen(mc, new GuideScreen());
            case 212 -> { if (McClient.screen(mc) instanceof GuideScreen guide) guide.openChapter("Implosion Chamber"); }
            case 216 -> McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4);
            case 226 -> shot(mc, "117_implosion_chamber_guide");
            // Its window.
            case 228 -> McClient.setScreen(mc, null);
            case 230 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                BlockPos chamber = origin.offset(0, 0, -5);
                if (player.level().getBlockEntity(chamber) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.ImplosionChamberBlockEntity be) {
                    player.openMenu(be, chamber);
                }
            });
            case 236 -> { McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4); McClient.clearChat(mc); }
            case 246 -> shot(mc, "117_implosion_chamber_gui");
            // The wrench in hand shows every machine's area, without toggling it.
            case 248 -> {
                McClient.setScreen(mc, null);
                server.execute(() -> server.getPlayerList().getPlayers().getFirst().setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,
                        new ItemStack(com.jax3.barelyfunctionalcontraptions.registry.ModItems.WRENCH.get())));
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %.1f %.1f 180 40", origin.getX() + 0.5, origin.getY() + 4.0, origin.getZ() + 2.5));
            }
            case 266 -> shot(mc, "117_wrench_shows_areas");
            case 270 -> mc.stop();
            default -> {}
        }
    }

    /**
     * A Grass Seeder in a fenced pen whose grass four sheared sheep have eaten into patches of dirt, loaded with Bone
     * Meal: the pen bare, then green again with short grass growing, a close-up, and its readout:
     * {@code -PharnessScene=grass_seeder}.
     */
    static void grassSeederTick(Minecraft mc, MinecraftServer server) {
        BlockPos at = origin == null ? null : origin.offset(0, 0, -4);
        switch (tick) {
            case 60 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                ServerLevel level = player.level();
                origin = player.blockPosition();
                for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false", "gamemode spectator @a"}) {
                    server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
                }
                BlockPos g = origin.offset(0, 0, -4);
                for (BlockPos p : BlockPos.betweenClosed(origin.offset(-6, 0, -10), origin.offset(6, 5, 3))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                var rnd = new java.util.Random(4);
                for (BlockPos p : BlockPos.betweenClosed(origin.offset(-6, -1, -10), origin.offset(6, -1, 3))) {
                    boolean inPen = Math.abs(p.getX() - g.getX()) <= 2 && Math.abs(p.getZ() - g.getZ()) <= 2;
                    level.setBlock(p, (inPen && rnd.nextInt(5) < 3 ? Blocks.DIRT : Blocks.GRASS_BLOCK).defaultBlockState(), 2);
                }
                var fence = Blocks.OAK_FENCE.defaultBlockState();
                for (int d = -3; d <= 3; d++) {
                    level.setBlock(g.offset(-3, 0, d), fence, 3);
                    level.setBlock(g.offset(3, 0, d), fence, 3);
                    level.setBlock(g.offset(d, 0, -3), fence, 3);
                    level.setBlock(g.offset(d, 0, 3), fence, 3);
                }
                level.setBlock(g, ModBlocks.GRASS_SEEDER.get().defaultBlockState(), 3);
                for (double[] p : new double[][]{{-1.5, -1.2}, {1.6, -0.9}, {-1.2, 1.7}, {1.4, 1.5}}) {
                    Sheep sheep = Vanilla.SHEEP.create(level, EntitySpawnReason.COMMAND);
                    sheep.snapTo(g.getX() + 0.5 + p[0], g.getY(), g.getZ() + 0.5 + p[1], (float) (p[0] * 60), 0);
                    sheep.setNoAi(true);
                    sheep.setSheared(true);
                    level.addFreshEntity(sheep);
                }
                if (level.getBlockEntity(g) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.GrassSeederBlockEntity be) {
                    be.setShowsArea(true);
                    be.insertBoneMeal(new ItemStack(Items.BONE_MEAL, 32));
                }
            });
            case 62 -> setHudHidden(mc, true);
            case 64 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 160 40", origin.getX() + 2.5, origin.getY() + 3.5, origin.getZ() + 1.5));
            case 90 -> shot(mc, "108_grass_seeder_bare");
            // Its window on the bare pen, with some power and water in as well as its Bone Meal.
            case 92 -> {
                command(server, "gamemode creative @a");
                server.execute(() -> {
                    if (server.overworld().getBlockEntity(at) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.GrassSeederBlockEntity be) {
                        be.fillEnergy();
                        be.getTank().fill(2_500);
                        be.work(server.overworld(), at);
                    }
                });
            }
            case 98 -> openSeederWindow(server, at);
            case 104 -> McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4);
            case 110 -> shot(mc, "108_grass_seeder_gui_bare");
            case 112 -> McClient.setScreen(mc, null);
            // Hurry it along: tend a block every few ticks (the sheep graze as they would).
            case 114 -> {
                command(server, "gamemode spectator @a");
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 160 40", origin.getX() + 2.5, origin.getY() + 3.5, origin.getZ() + 1.5));
                server.execute(() -> {
                    ServerLevel level = server.overworld();
                    if (level.getBlockEntity(at) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.GrassSeederBlockEntity be) {
                        for (int i = 0; i < 26; i++) be.work(level, at);
                    }
                });
            }
            case 140 -> shot(mc, "108_grass_seeder");
            case 142 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 160 30", origin.getX() + 1.0, origin.getY() + 0.9, origin.getZ() - 1.6));
            case 170 -> shot(mc, "108_grass_seeder_close");
            case 172 -> server.execute(() -> {
                ServerLevel level = server.overworld();
                if (level.getBlockEntity(at) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.GrassSeederBlockEntity be) {
                    BarelyFunctionalContraptions.LOGGER.warn("SEEDER {} grass {} dirt {} short {} tended {} bone {}+{} grazing {} sheared sheep left {}", be.status(), be.grass(), be.dirt(),
                            be.shortGrass(), be.tended(), be.boneMeal().getCount(), be.boneCharges(), be.grazing(),
                            level.getEntitiesOfClass(Sheep.class, new net.minecraft.world.phys.AABB(at).inflate(4), Sheep::isSheared).size());
                }
            });
            // Its window again, green, then Jade on it, then its JEI page and recipe.
            case 174 -> {
                command(server, "gamemode creative @a");
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 180 35", origin.getX() + 0.5, origin.getY() + 0.0, origin.getZ() - 1.5));
            }
            case 180 -> openSeederWindow(server, at);
            case 186 -> McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4);
            case 192 -> shot(mc, "108_grass_seeder_gui");
            case 194 -> { McClient.setScreen(mc, null); setHudHidden(mc, false); McClient.clearChat(mc); }
            case 210 -> shot(mc, "108_grass_seeder_jade");
            case 212 -> {
                if (net.neoforged.fml.ModList.get().isLoaded("jei")) com.jax3.barelyfunctionalcontraptions.compat.jei.JeiDevHook.showGrassSeeder();
            }
            case 220 -> McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4);
            case 230 -> shot(mc, "108_grass_seeder_jei");
            case 232 -> {
                if (net.neoforged.fml.ModList.get().isLoaded("jei")) {
                    com.jax3.barelyfunctionalcontraptions.compat.jei.JeiDevHook.show(new ItemStack(ModItems.GRASS_SEEDER.get()), true);
                }
            }
            case 240 -> McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4);
            case 250 -> shot(mc, "108_grass_seeder_jei_recipe");
            // Left with nothing to do and Trim off, it overgrows; past 100 blocks tended, the player nearby earns Keep Off the Grass.
            case 252 -> {
                McClient.setScreen(mc, null);
                server.execute(() -> {
                    ServerLevel level = server.overworld();
                    if (level.getBlockEntity(at) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.GrassSeederBlockEntity be) {
                        for (int i = 0; i < 160; i++) be.work(level, at);
                        BarelyFunctionalContraptions.LOGGER.warn("SEEDER overgrown: {} tall {} short {} tended {}", be.status(), be.tallGrass(), be.shortGrass(), be.tended());
                    }
                });
            }
            case 262 -> openSeederWindow(server, at);
            case 268 -> McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4);
            case 276 -> shot(mc, "108_grass_seeder_gui_overgrown");
            case 278 -> McClient.setScreen(mc, null);
            case 280 -> {
                setHudHidden(mc, true);
                command(server, "gamemode spectator @a");
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 160 40", origin.getX() + 2.5, origin.getY() + 3.5, origin.getZ() + 1.5));
            }
            case 300 -> shot(mc, "108_grass_seeder_overgrown");
            // Trim on, and some ground eaten bare again: it cuts the tall grass back and regrasses, past 100 blocks.
            case 302 -> {
                command(server, "gamemode creative @a");
                server.execute(() -> {
                    ServerLevel level = server.overworld();
                    if (level.getBlockEntity(at) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.GrassSeederBlockEntity be) {
                        be.setTrim(true);
                        int k = 0;
                        for (BlockPos p : com.jax3.barelyfunctionalcontraptions.blockentity.GrassSeederBlockEntity.ground(at)) {
                            if (k++ % 6 == 0) continue; // a few left overgrown, for Trim to cut back
                            level.setBlock(p.above(2), Blocks.AIR.defaultBlockState(), 2);
                            level.setBlock(p.above(), Blocks.AIR.defaultBlockState(), 2);
                            level.setBlock(p, Blocks.DIRT.defaultBlockState(), 2);
                        }
                        for (int i = 0; i < 60; i++) be.work(level, at);
                        // And a second time the sheep eat it bare.
                        for (BlockPos p : com.jax3.barelyfunctionalcontraptions.blockentity.GrassSeederBlockEntity.ground(at)) {
                            if (level.getBlockState(p.above()).is(Blocks.SHORT_GRASS)) level.setBlock(p.above(), Blocks.AIR.defaultBlockState(), 2);
                            level.setBlock(p, Blocks.DIRT.defaultBlockState(), 2);
                        }
                        for (int i = 0; i < 40; i++) be.work(level, at);
                        BarelyFunctionalContraptions.LOGGER.warn("SEEDER trimmed: {} tall {} short {} tended {}", be.status(), be.tallGrass(), be.shortGrass(), be.tended());
                    }
                });
            }
            case 320 -> shot(mc, "108_grass_seeder_trimmed");
            case 322 -> server.execute(() -> BarelyFunctionalContraptions.LOGGER.warn("SEEDER Keep Off the Grass: {}",
                    com.jax3.barelyfunctionalcontraptions.registry.ModAdvancements.isDone(server.getPlayerList().getPlayers().getFirst(),
                            com.jax3.barelyfunctionalcontraptions.registry.ModAdvancements.KEEP_OFF_THE_GRASS)));
            // Range cards to 9x9, then (a bigger radius as well) 17x17: its map at both sizes.
            case 326 -> server.execute(() -> {
                ServerLevel level = server.overworld();
                if (level.getBlockEntity(at) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.GrassSeederBlockEntity be) {
                    for (int slot = 0; slot < be.upgrades().getContainerSize() && be.reach() < 4; slot++) {
                        be.upgrades().setItem(slot, new ItemStack(ModItems.RANGE_UPGRADE.get()));
                    }
                    for (BlockPos p : BlockPos.betweenClosed(at.offset(-4, -1, -4), at.offset(4, -1, 4))) {
                        if ((p.getX() * 7 + p.getZ() * 3 & 7) == 0 && !p.equals(at.below())) level.setBlock(p, Blocks.DIRT.defaultBlockState(), 2);
                    }
                    be.work(level, at);
                    BarelyFunctionalContraptions.LOGGER.warn("SEEDER reach for the 9x9 shot: {}", be.reach());
                }
            });
            case 330 -> openSeederWindow(server, at);
            case 336 -> McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4);
            case 344 -> shot(mc, "108_grass_seeder_gui_9x9");
            case 346 -> {
                McClient.setScreen(mc, null);
                server.execute(() -> {
                    ServerLevel level = server.overworld();
                    if (level.getBlockEntity(at) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.GrassSeederBlockEntity be) {
                        com.jax3.barelyfunctionalcontraptions.config.ModConfigs.SERVER.seederRadius.set(8 - (be.reach() - com.jax3.barelyfunctionalcontraptions.blockentity.GrassSeederBlockEntity.radius()));
                        be.work(level, at);
                        BarelyFunctionalContraptions.LOGGER.warn("SEEDER reach for the big shot: {}", be.reach());
                    }
                });
            }
            case 350 -> openSeederWindow(server, at);
            case 356 -> McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4);
            case 364 -> shot(mc, "108_grass_seeder_gui_17x17");
            case 366 -> com.jax3.barelyfunctionalcontraptions.config.ModConfigs.SERVER.seederRadius.set(2);
            case 370 -> mc.stop();
            default -> {}
        }
    }

    /**
     * A Herd Counter on the west side of a fenced pen of mixed sheep, its screen facing them, wired through a comparator
     * to a lamp: the pen, its screen close up, then Ready and Full modes (the lamp lighting): {@code -PharnessScene=herd_counter}.
     */
    static void herdCounterTick(Minecraft mc, MinecraftServer server) {
        BlockPos at = origin == null ? null : origin.offset(-4, 0, -5);
        switch (tick) {
            case 60 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                ServerLevel level = player.level();
                origin = player.blockPosition();
                for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false", "gamemode spectator @a"}) {
                    server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
                }
                BlockPos c = origin.offset(-4, 0, -5);
                for (BlockPos p : BlockPos.betweenClosed(origin.offset(-8, 0, -11), origin.offset(6, 5, 3))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                for (BlockPos p : BlockPos.betweenClosed(origin.offset(-8, -1, -11), origin.offset(6, -1, 3))) level.setBlock(p, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
                level.setBlock(c, ModBlocks.HERD_COUNTER.get().defaultBlockState()
                        .setValue(com.jax3.barelyfunctionalcontraptions.block.HerdCounterBlock.FACING, Direction.EAST), 3);
                level.setBlock(c.west(), Blocks.COMPARATOR.defaultBlockState().setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING, Direction.EAST), 3);
                level.setBlock(c.west(2), Blocks.REDSTONE_LAMP.defaultBlockState(), 3);
                var fence = Blocks.OAK_FENCE.defaultBlockState();
                BlockPos pen = c.east(4);
                for (int d = -3; d <= 3; d++) {
                    level.setBlock(pen.offset(3, 0, d), fence, 3);
                    level.setBlock(pen.offset(d, 0, -3), fence, 3);
                    level.setBlock(pen.offset(d, 0, 3), fence, 3);
                    if (d != 0) level.setBlock(pen.offset(-3, 0, d), fence, 3);
                }
                String[] kinds = {"iron", "iron", "iron", "gold", "gold", "copper", "", ""};
                double[][] spots = {{-1.5, -1.5}, {0.5, -1.8}, {1.6, 0.2}, {-1.7, 0.6}, {-0.2, 1.6}, {1.5, 1.7}, {0.2, -0.1}, {-1.4, 2.2}};
                for (int i = 0; i < kinds.length; i++) {
                    Sheep sheep = Vanilla.SHEEP.create(level, EntitySpawnReason.COMMAND);
                    sheep.snapTo(pen.getX() + 0.5 + spots[i][0], pen.getY(), pen.getZ() + 0.5 + spots[i][1], i * 45, 0);
                    sheep.setNoAi(true);
                    if (!kinds[i].isEmpty()) {
                        var resource = com.jax3.barelyfunctionalcontraptions.resource.SheepResourceRegistry.server().byId(BarelyFunctionalContraptions.id(kinds[i])).orElseThrow();
                        SheepInfusionEvents.setInfusion(sheep, SheepInfusion.NONE.withResource(resource.id(), resource.effectiveInfusionUses()));
                    }
                    if (i == 4) sheep.setSheared(true);
                    if (i == 7) sheep.setAge(-24000);
                    level.addFreshEntity(sheep);
                }
                if (level.getBlockEntity(c) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.HerdCounterBlockEntity be) be.setShowsArea(true);
            });
            case 70 -> setHudHidden(mc, true);
            case 80 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 135 32", origin.getX() + 4.5, origin.getY() + 4.0, origin.getZ() + 2.5));
            case 140 -> shot(mc, "109_herd_counter");
            case 142 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 90 12", at.getX() + 2.1, at.getY() - 0.9, at.getZ() + 0.5));
            case 170 -> shot(mc, "109_herd_counter_close");
            case 172 -> server.execute(() -> {
                if (server.overworld().getBlockEntity(at) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.HerdCounterBlockEntity be) {
                    be.setMode(com.jax3.barelyfunctionalcontraptions.blockentity.HerdCounterBlockEntity.Mode.READY);
                    be.setFilter(com.jax3.barelyfunctionalcontraptions.item.ResourceWoolItem.create(BarelyFunctionalContraptions.id("iron"), 1));
                }
            });
            case 190 -> shot(mc, "109_herd_counter_ready");
            // Full at 7: the lamp behind it lights.
            case 192 -> {
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 150 22", at.getX() + 2.0, at.getY() + 0.6, at.getZ() + 3.0));
                server.execute(() -> {
                    if (server.overworld().getBlockEntity(at) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.HerdCounterBlockEntity be) {
                        be.setFilter(ItemStack.EMPTY);
                        be.setMode(com.jax3.barelyfunctionalcontraptions.blockentity.HerdCounterBlockEntity.Mode.FULL);
                        be.setTarget(7);
                    }
                });
            }
            case 220 -> shot(mc, "109_herd_counter_full");
            case 222 -> server.execute(() -> {
                ServerLevel level = server.overworld();
                if (level.getBlockEntity(at) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.HerdCounterBlockEntity be) {
                    BarelyFunctionalContraptions.LOGGER.warn("HERD total {} lambs {} ready {} sheared {} low {} by {} value {} signal {} lamp {}", be.total(), be.lambs(), be.ready(),
                            be.sheared(), be.lowInfusion(), be.byResource(), be.value(), be.comparatorSignal(),
                            level.getBlockState(at.west(2)).getValue(net.minecraft.world.level.block.RedstoneLampBlock.LIT));
                }
            });
            // Its window (Ready, filtered to Iron), then Jade on it, then its JEI page.
            case 224 -> {
                command(server, "gamemode creative @a");
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 90 28", at.getX() + 2.5, at.getY() + 0.0, at.getZ() + 0.5));
                server.execute(() -> {
                    if (server.overworld().getBlockEntity(at) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.HerdCounterBlockEntity be) {
                        be.setMode(com.jax3.barelyfunctionalcontraptions.blockentity.HerdCounterBlockEntity.Mode.READY);
                        be.setFilter(com.jax3.barelyfunctionalcontraptions.item.ResourceWoolItem.create(BarelyFunctionalContraptions.id("iron"), 1));
                    }
                });
            }
            case 232 -> server.execute(() -> {
                if (server.overworld().getBlockEntity(at) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.HerdCounterBlockEntity be) {
                    server.getPlayerList().getPlayers().getFirst().openMenu(be, at);
                }
            });
            case 238 -> McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4);
            case 246 -> shot(mc, "109_herd_counter_gui");
            case 248 -> { McClient.setScreen(mc, null); setHudHidden(mc, false); McClient.clearChat(mc); }
            case 264 -> shot(mc, "109_herd_counter_jade");
            case 266 -> {
                if (net.neoforged.fml.ModList.get().isLoaded("jei")) com.jax3.barelyfunctionalcontraptions.compat.jei.JeiDevHook.showHerdCounter();
            }
            case 274 -> McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4);
            case 284 -> shot(mc, "109_herd_counter_jei");
            case 290 -> mc.stop();
            default -> {}
        }
    }

    static String crateLine(ServerLevel level, BlockPos at) {
        return level.getBlockEntity(at) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.CrateBlockEntity be
                ? be.contents() + " " + level.getBlockState(at) : "no crate";
    }

    /**
     * A Crate Controller in a wall of five crates, and two crates across the room linked with real wrench clicks
     * (controller, crate, controller); then 200 wheat put in through it, which goes to the far empty crate:
     * {@code -PharnessScene=crate_controller}.
     */
    static void crateControllerTick(Minecraft mc, MinecraftServer server) {
        BlockPos wall = origin == null ? null : origin.offset(0, 0, -4);
        switch (tick) {
            case 60 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                ServerLevel level = player.level();
                origin = player.blockPosition();
                for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false", "gamemode survival @a"}) {
                    server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
                }
                BlockPos o = origin, w = o.offset(0, 0, -4);
                for (BlockPos p : BlockPos.betweenClosed(o.offset(-7, 0, -8), o.offset(7, 5, 3))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                for (BlockPos p : BlockPos.betweenClosed(o.offset(-7, -1, -8), o.offset(7, -1, 3))) level.setBlock(p, Blocks.SPRUCE_PLANKS.defaultBlockState(), 2);
                net.minecraft.world.item.Item[] items = {Items.COBBLESTONE, Items.REDSTONE, Items.IRON_INGOT, Items.COAL, Items.LAPIS_LAZULI};
                int[] counts = {1287, 2048, 412, 900, 64};
                int k = 0;
                for (int y = 0; y <= 1; y++) for (int x = -1; x <= 1; x++) {
                    BlockPos p = w.offset(x, y, 0);
                    if (x == 0 && y == 0) continue; // the controller
                    placeCrate(level, p, null, false, new com.jax3.barelyfunctionalcontraptions.blockentity.CrateContents(new ItemStack(items[k]), counts[k], false, 0));
                    k++;
                }
                level.setBlock(w, ModBlocks.CRATE_CONTROLLER.get().defaultBlockState()
                        .setValue(com.jax3.barelyfunctionalcontraptions.block.CrateControllerBlock.FACING, Direction.SOUTH), 3);
                // Across the room: two crates touching each other, not touching the wall.
                placeCrate(level, w.offset(-5, 0, 2), null, false, com.jax3.barelyfunctionalcontraptions.blockentity.CrateContents.EMPTY);
                placeCrate(level, w.offset(-5, 1, 2), null, false,
                        new com.jax3.barelyfunctionalcontraptions.blockentity.CrateContents(new ItemStack(Items.EMERALD), 37, true, 0));
                player.getInventory().setItem(0, new ItemStack(com.jax3.barelyfunctionalcontraptions.registry.ModItems.WRENCH.get()));
                player.getInventory().setSelectedSlot(0);
                server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                        String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 200 15", o.getX() + 0.5, o.getY(), o.getZ() + 0.5));
            });
            case 80 -> setHudHidden(mc, true);
            case 90, 100, 110 -> {
                // The wrench: the controller, the crate across the room, the controller again.
                BlockPos target = tick == 100 ? wall.offset(-5, 0, 2) : wall;
                Direction face = tick == 100 ? Direction.EAST : Direction.SOUTH;
                var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(target).add(face.getStepX() * 0.5, 0, face.getStepZ() * 0.5), face, target, false);
                BarelyFunctionalContraptions.LOGGER.warn("CONTROLLER wrench click {} on {}", mc.gameMode.useItemOn(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND, hit), target);
            }
            case 140 -> server.execute(() -> {
                ServerLevel level = server.getPlayerList().getPlayers().getFirst().level();
                if (level.getBlockEntity(wall) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.CrateControllerBlockEntity c) {
                    c.refresh(level);
                    BarelyFunctionalContraptions.LOGGER.warn("CONTROLLER {} crates, {} / {} ({}%), {} empty, {} could burst, links {}, report {}", c.crateCount(), c.stored(), c.capacity(),
                            c.percent(), c.empties(), c.risky(), c.links(), com.jax3.barelyfunctionalcontraptions.blockentity.MachineReports.report(c));
                    var handler = c.getItemHandler();
                    try (var tx = net.neoforged.neoforge.transfer.transaction.Transaction.openRoot()) {
                        int in = handler.insert(net.neoforged.neoforge.transfer.item.ItemResource.of(Items.WHEAT), 200, tx);
                        tx.commit();
                        BarelyFunctionalContraptions.LOGGER.warn("CONTROLLER took {} wheat; the far empty crate now {}", in,
                                level.getBlockEntity(wall.offset(-5, 0, 2)) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.CrateBlockEntity e ? e.contents() : null);
                    }
                }
            });
            case 150 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %d %.2f 180 12", wall.getX() + 0.5, wall.getY(), wall.getZ() + 3.6));
            case 190 -> shot(mc, "112_crate_controller");
            case 192 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.1f %.2f 180 6", wall.getX() + 0.5, wall.getY() - 0.4, wall.getZ() + 2.4));
            case 230 -> shot(mc, "112_crate_controller_close");
            case 232 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.1f %.2f 153 18", wall.getX() + 1.5, wall.getY() + 1.0, wall.getZ() + 8.5));
            case 270 -> shot(mc, "112_crate_controller_linked");
            case 272 -> {
                command(server, "gamemode creative @a");
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %d %.2f 180 38", wall.getX() + 0.5, wall.getY(), wall.getZ() + 2.4));
            }
            case 276 -> { setHudHidden(mc, false); McClient.clearChat(mc); }
            case 296 -> shot(mc, "112_crate_controller_jade");
            case 298 -> {
                if (net.neoforged.fml.ModList.get().isLoaded("jei")) com.jax3.barelyfunctionalcontraptions.compat.jei.JeiDevHook.showCrateController();
            }
            case 306 -> McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4);
            case 316 -> shot(mc, "112_crate_controller_jei");
            // Its window, opened as a player would: an empty hand on the controller. Then a crate's tooltip.
            case 318 -> {
                McClient.setScreen(mc, null);
                if (mc.player != null) mc.player.getInventory().setSelectedSlot(1);
            }
            case 322 -> {
                var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(wall).add(0, 0, 0.5), Direction.SOUTH, wall, false);
                mc.gameMode.useItemOn(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND, hit);
            }
            case 345 -> shot(mc, "112_crate_controller_window");
            case 347 -> hover(mc, 176, 162, 37, 50);
            case 362 -> shot(mc, "112_crate_controller_window_tooltip");
            case 366 -> mc.stop();
            default -> {}
        }
    }

    /**
     * Five Wool-Lined Crates in a row, each lined to match its item: cobblestone, redstone full to bursting (its lid bulging),
     * lime wool locked, a few swords, and an empty strapped one. Then real clicks: cobblestone in, a stack out, a
     * sneak-click lining one with blue wool; and the full one bursts: {@code -PharnessScene=crate}.
     */
    static void crateTick(Minecraft mc, MinecraftServer server) {
        BlockPos row = origin == null ? null : origin.offset(0, 0, -4);
        switch (tick) {
            case 60 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                ServerLevel level = player.level();
                origin = player.blockPosition();
                for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false", "gamemode survival @a"}) {
                    server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
                }
                BlockPos o = origin, r = o.offset(0, 0, -4);
                for (BlockPos p : BlockPos.betweenClosed(o.offset(-7, 0, -8), o.offset(7, 5, 3))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                for (BlockPos p : BlockPos.betweenClosed(o.offset(-7, -1, -8), o.offset(7, -1, 3))) level.setBlock(p, Blocks.SPRUCE_PLANKS.defaultBlockState(), 2);
                placeCrate(level, r.offset(-4, 0, 0), null, false,
                        new com.jax3.barelyfunctionalcontraptions.blockentity.CrateContents(new ItemStack(Items.COBBLESTONE), 1287, false, 0));
                placeCrate(level, r.offset(-2, 0, 0), null, false,
                        new com.jax3.barelyfunctionalcontraptions.blockentity.CrateContents(new ItemStack(Items.REDSTONE), 2048, false, 0));
                placeCrate(level, r, null, false,
                        new com.jax3.barelyfunctionalcontraptions.blockentity.CrateContents(new ItemStack(com.jax3.barelyfunctionalcontraptions.compat.Vanilla.wool(net.minecraft.world.item.DyeColor.LIME)), 900, true, 2));
                placeCrate(level, r.offset(2, 0, 0), null, false,
                        new com.jax3.barelyfunctionalcontraptions.blockentity.CrateContents(new ItemStack(Items.DIAMOND_SWORD), 12, false, 0));
                placeCrate(level, r.offset(4, 0, 0), net.minecraft.world.item.DyeColor.ORANGE, true,
                        com.jax3.barelyfunctionalcontraptions.blockentity.CrateContents.EMPTY);
                // A second row stacked on top, so a wall of them shows.
                placeCrate(level, r.offset(-3, 1, 0), null, false,
                        new com.jax3.barelyfunctionalcontraptions.blockentity.CrateContents(new ItemStack(Items.WHEAT), 340, false, 0));
                placeCrate(level, r.offset(3, 1, 0), null, false,
                        new com.jax3.barelyfunctionalcontraptions.blockentity.CrateContents(new ItemStack(Items.OAK_LOG), 12_480, false, 4));
                player.getInventory().setItem(0, new ItemStack(Items.COBBLESTONE, 64));
                player.getInventory().setItem(1, new ItemStack(com.jax3.barelyfunctionalcontraptions.compat.Vanilla.wool(net.minecraft.world.item.DyeColor.BLUE), 3));
                player.getInventory().setItem(2, new ItemStack(ModItems.CRATE.get()));
                server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                        String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 18", o.getX() + 0.5, o.getY(), o.getZ() + 0.5));
            });
            case 70 -> setHudHidden(mc, true);
            case 120 -> shot(mc, "111_crate");
            case 122 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %d %.2f 180 22", row.getX() - 3.5, row.getY(), row.getZ() + 2.3));
            case 150 -> shot(mc, "111_crate_close");
            case 155 -> {
                // Right-click the cobblestone crate's front with a stack of cobblestone.
                mc.player.getInventory().setSelectedSlot(0);
                BlockPos crate = row.offset(-4, 0, 0);
                var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(crate).add(0, 0, 0.5), Direction.SOUTH, crate, false);
                BarelyFunctionalContraptions.LOGGER.warn("CRATE store click {}", mc.gameMode.useItemOn(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND, hit));
            }
            case 165 -> {
                // Left-click it: a stack back.
                BlockPos crate = row.offset(-4, 0, 0);
                mc.gameMode.startDestroyBlock(crate, Direction.SOUTH);
            }
            case 170 -> mc.gameMode.stopDestroyBlock();
            case 175 -> {
                // Sneak-right-click the lime one with blue wool: relined.
                mc.player.getInventory().setSelectedSlot(1);
                mc.options.keyShift.setDown(true);
            }
            case 180 -> {
                BlockPos crate = row;
                var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(crate).add(0.5, 0, 0), Direction.EAST, crate, false);
                BarelyFunctionalContraptions.LOGGER.warn("CRATE sneak lining click {}", mc.gameMode.useItemOn(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND, hit));
            }
            case 185 -> mc.options.keyShift.setDown(false);
            case 195 -> server.execute(() -> {
                ServerLevel level = server.getPlayerList().getPlayers().getFirst().level();
                BarelyFunctionalContraptions.LOGGER.warn("CRATE cobblestone {} ; lime {} ; player slot0 {} slot1 {} slot3 {}", crateLine(level, row.offset(-4, 0, 0)),
                        crateLine(level, row), server.getPlayerList().getPlayers().getFirst().getInventory().getItem(0),
                        server.getPlayerList().getPlayers().getFirst().getInventory().getItem(1),
                        server.getPlayerList().getPlayers().getFirst().getInventory().getItem(3));
            });
            case 200 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %d %.2f 180 30", row.getX() - 1.5, row.getY() + 1, row.getZ() + 3.2));
            case 230 -> server.execute(() -> {
                ServerLevel level = server.getPlayerList().getPlayers().getFirst().level();
                if (level.getBlockEntity(row.offset(-2, 0, 0)) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.CrateBlockEntity be) be.burst(level);
            });
            case 233 -> shot(mc, "111_crate_burst");
            case 240 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                BarelyFunctionalContraptions.LOGGER.warn("CRATE burst: redstone {} ; Bursting at the Seams {}", crateLine(player.level(), row.offset(-2, 0, 0)),
                        com.jax3.barelyfunctionalcontraptions.registry.ModAdvancements.isDone(player,
                                com.jax3.barelyfunctionalcontraptions.registry.ModAdvancements.BURSTING_AT_THE_SEAMS));
            });
            case 245 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %d %.2f 180 22", row.getX() + 0.5, row.getY(), row.getZ() + 2.6));
            case 270 -> shot(mc, "111_crate_relined");
            case 272 -> {
                command(server, "gamemode creative @a");
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %d %.2f 180 25", row.getX() + 0.5, row.getY(), row.getZ() + 2.6));
            }
            case 276 -> { setHudHidden(mc, false); McClient.clearChat(mc); }
            case 296 -> shot(mc, "111_crate_jade");
            case 298 -> {
                if (net.neoforged.fml.ModList.get().isLoaded("jei")) com.jax3.barelyfunctionalcontraptions.compat.jei.JeiDevHook.showCrate();
            }
            case 306 -> McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4);
            case 316 -> shot(mc, "111_crate_jei");
            case 320 -> mc.stop();
            default -> {}
        }
    }

    static void statusPanelTick(Minecraft mc, MinecraftServer server) {
        BlockPos at = origin == null ? null : origin.offset(0, 0, -5);
        switch (tick) {
            case 60 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                ServerLevel level = player.level();
                origin = player.blockPosition();
                for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false", "gamemode spectator @a"}) {
                    server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
                }
                BlockPos o = origin;
                for (BlockPos p : BlockPos.betweenClosed(o.offset(-7, 0, -9), o.offset(7, 5, 3))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                for (BlockPos p : BlockPos.betweenClosed(o.offset(-7, -1, -9), o.offset(7, -1, 3))) level.setBlock(p, Blocks.POLISHED_ANDESITE.defaultBlockState(), 2);
                for (BlockPos p : BlockPos.betweenClosed(o.offset(-2, 0, -6), o.offset(2, 3, -6))) level.setBlock(p, Blocks.STONE_BRICKS.defaultBlockState(), 2);
                // A 3x3 screen of nine panels; the top-left one (as you look at it: west, top) holds the links.
                for (int x = -1; x <= 1; x++) for (int y = 0; y <= 2; y++) {
                    level.setBlock(o.offset(x, y, -5), ModBlocks.STATUS_PANEL.get().defaultBlockState()
                            .setValue(com.jax3.barelyfunctionalcontraptions.block.StatusPanelBlock.FACING, Direction.SOUTH), 3);
                }
                BlockPos panel = o.offset(0, 0, -5), topLeft = o.offset(-1, 2, -5);
                // Its alarm: a comparator reading it, to a lamp that's lit while anything has a problem.
                level.setBlock(panel.south(), Blocks.COMPARATOR.defaultBlockState()
                        .setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING, Direction.NORTH), 3);
                level.setBlock(panel.south(2), Blocks.REDSTONE_LAMP.defaultBlockState(), 3);
                // The machines.
                BlockPos furnace = o.offset(-4, 0, -3), seeder = o.offset(4, 0, -3), cube = o.offset(-4, 0, 0), counter = o.offset(4, 0, 0);
                level.setBlock(furnace, ModBlocks.WOOL_PACKER.get().defaultBlockState(), 3);
                level.setBlock(furnace.north(), ModBlocks.CREATIVE_GENERATOR.get().defaultBlockState(), 3);
                if (level.getBlockEntity(furnace) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.WoolPackerBlockEntity f) f.setItem(com.jax3.barelyfunctionalcontraptions.blockentity.WoolPackerBlockEntity.INPUT, ResourceWoolItem.create(BarelyFunctionalContraptions.id("iron"), 64));
                for (BlockPos p : BlockPos.betweenClosed(seeder.offset(-1, -1, -1), seeder.offset(1, -1, 1))) level.setBlock(p, Blocks.DIRT.defaultBlockState(), 2);
                level.setBlock(seeder, ModBlocks.GRASS_SEEDER.get().defaultBlockState(), 3);
                level.setBlock(cube, ModBlocks.HUME_ENERGY_CUBE.get().defaultBlockState(), 3);
                if (level.getBlockEntity(cube) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.EnergyCubeBlockEntity c) {
                    var handler = c.getEnergyHandler();
                    for (int k = 0; k < 400 && handler.getAmountAsLong() < handler.getCapacityAsLong() / 2; k++) {
                        try (var tx = net.neoforged.neoforge.transfer.transaction.Transaction.openRoot()) {
                            handler.insert((int) Math.min(Integer.MAX_VALUE, handler.getCapacityAsLong() / 2 - handler.getAmountAsLong()), tx);
                            tx.commit();
                        }
                    }
                }
                level.setBlock(counter, ModBlocks.HERD_COUNTER.get().defaultBlockState()
                        .setValue(com.jax3.barelyfunctionalcontraptions.block.HerdCounterBlock.FACING, Direction.EAST), 3);
                for (int i = 0; i < 3; i++) {
                    Sheep sheep = Vanilla.SHEEP.create(level, EntitySpawnReason.COMMAND);
                    sheep.snapTo(counter.getX() + 2.5 + i, counter.getY(), counter.getZ() + 0.5, 90, 0);
                    sheep.setNoAi(true);
                    level.addFreshEntity(sheep);
                }
                // More machines: a second furnace and Automatic Shears with no power, a Mechanical Separator, a Blaze Sheep Furnace,
                // more cubes and an Energy Meter.
                BlockPos[] more = {o.offset(-6, 0, -1), o.offset(-6, 0, 1), o.offset(6, 0, -1), o.offset(6, 0, 1), o.offset(-3, 0, 2), o.offset(3, 0, 2)};
                level.setBlock(more[0], ModBlocks.WOOL_PACKER.get().defaultBlockState(), 3);
                level.setBlock(more[1], ModBlocks.AUTOMATIC_SHEARS.get().defaultBlockState(), 3);
                level.setBlock(more[2], ModBlocks.MECHANICAL_SEPARATOR.get().defaultBlockState(), 3);
                level.setBlock(more[3], ModBlocks.BLAZE_FURNACE.get().defaultBlockState(), 3);
                level.setBlock(more[4], ModBlocks.HUME_ENERGY_CUBE.get().defaultBlockState(), 3);
                level.setBlock(more[5], ModBlocks.ENERGY_METER.get().defaultBlockState(), 3);
                if (level.getBlockEntity(topLeft) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.StatusPanelBlockEntity be) {
                    be.toggleLink(level, furnace);
                    be.toggleLink(level, seeder);
                    be.toggleLink(level, cube);
                    for (BlockPos m : more) be.toggleLink(level, m);
                }
                // The last one through the wrench, as a player does it: the panel, the machine, the panel.
                ItemStack wrench = new ItemStack(com.jax3.barelyfunctionalcontraptions.registry.ModItems.WRENCH.get());
                player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, wrench);
                for (BlockPos click : new BlockPos[]{panel, counter, panel}) {
                    var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(click), Direction.UP, click, false);
                    var result = wrench.getItem().onItemUseFirst(wrench, new net.minecraft.world.item.context.UseOnContext(player, net.minecraft.world.InteractionHand.MAIN_HAND, hit));
                    BarelyFunctionalContraptions.LOGGER.warn("PANEL wrench click on {}: {}", level.getBlockState(click).getBlock(), result);
                }
                player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            });
            case 70 -> setHudHidden(mc, true);
            case 80 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 180 15", origin.getX() + 0.5, origin.getY() + 2.0, origin.getZ() + 3.5));
            case 140 -> shot(mc, "110_status_panel");
            case 142 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 180 0", at.getX() + 0.5, at.getY() - 0.1, at.getZ() + 3.2));
            case 170 -> shot(mc, "110_status_panel_close");
            case 172 -> server.execute(() -> {
                ServerLevel level = server.overworld();
                if (level.getBlockEntity(at.offset(-1, 2, 0)) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.StatusPanelBlockEntity be) {
                    for (var row : be.rows()) BarelyFunctionalContraptions.LOGGER.warn("PANEL row {} {} {} {}", row.name(), row.report().status(), row.report().level(), row.report().number());
                    BarelyFunctionalContraptions.LOGGER.warn("PANEL signal {} lamp {}", be.comparatorSignal(), level.getBlockState(at.south(2)));
                    BarelyFunctionalContraptions.LOGGER.warn("PANEL Mission Control: {}", com.jax3.barelyfunctionalcontraptions.registry.ModAdvancements.isDone(
                            server.getPlayerList().getPlayers().getFirst(), com.jax3.barelyfunctionalcontraptions.registry.ModAdvancements.MISSION_CONTROL));
                }
            });
            // Its window, with a machine named and the green theme; then the screen in green, Jade, and its JEI page.
            case 174 -> {
                command(server, "gamemode creative @a");
                server.execute(() -> {
                    ServerLevel level = server.overworld();
                    if (level.getBlockEntity(at.offset(-1, 2, 0)) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.StatusPanelBlockEntity be) {
                        be.rename(level, 0, "Iron line furnace");
                        be.rename(level, 1, "Pen seeder");
                        be.cycleTheme(level);
                        server.getPlayerList().getPlayers().getFirst().openMenu(be, at.offset(-1, 2, 0));
                    }
                });
            }
            case 182 -> McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4);
            case 192 -> shot(mc, "110_status_panel_gui");
            case 194 -> McClient.setScreen(mc, null);
            case 196 -> command(server, "gamemode spectator @a");
            case 198 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 180 0", at.getX() + 0.5, at.getY() - 0.1, at.getZ() + 3.2));
            case 214 -> shot(mc, "110_status_panel_green");
            case 216 -> {
                command(server, "gamemode creative @a");
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 180 8", at.getX() + 0.5, at.getY() + 0.0, at.getZ() + 2.5));
            }
            case 220 -> { setHudHidden(mc, false); McClient.clearChat(mc); }
            case 236 -> shot(mc, "110_status_panel_jade");
            case 238 -> {
                if (net.neoforged.fml.ModList.get().isLoaded("jei")) com.jax3.barelyfunctionalcontraptions.compat.jei.JeiDevHook.showStatusPanel();
            }
            case 246 -> McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4);
            case 256 -> shot(mc, "110_status_panel_jei");
            case 262 -> mc.stop();
            default -> {}
        }
    }

    static void openSeederWindow(MinecraftServer server, BlockPos at) {
        server.execute(() -> {
            if (server.overworld().getBlockEntity(at) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.GrassSeederBlockEntity be) {
                server.getPlayerList().getPlayers().getFirst().openMenu(be, be.getBlockPos());
            }
        });
    }

    /** The Infusion Altar making a Wither sheep, and a bred sheep's stats: {@code -PharnessScene=altar}. */
    static void altarTick(Minecraft mc, MinecraftServer server) {
        BlockPos altar = origin == null ? null : origin.offset(0, 0, -3);
        switch (tick) {
            case 60 -> server.execute(() -> altarScene(server));
            case 70 -> setHudHidden(mc, true);
            // First only the star and the soul sand: the window shows the missing catalysts faded.
            case 80 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 30", origin.getX() + 0.5, origin.getY(), origin.getZ() - 0.5));
            case 86 -> openAt(server, altar);
            case 100 -> shot(mc, "92_altar_missing_catalysts");
            case 102 -> hover(mc, 176, 193, 100, 47); // an empty side slot: the full list, missing ones in red
            case 118 -> shot(mc, "92_altar_catalyst_tooltip");
            case 120 -> {
                com.jax3.barelyfunctionalcontraptions.compat.McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4);
                server.execute(() -> {
                    if (server.overworld().getBlockEntity(altar) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.InfusionAltarBlockEntity be) {
                        be.setItem(2, new ItemStack(Items.BONE_BLOCK, 2));
                        be.setItem(3, new ItemStack(Items.WITHER_ROSE, 1));
                    }
                });
            }
            // Show the area a sheep must stand in, with the window's spyglass button, as a player would.
            case 124 -> {
                if (mc.player != null && mc.gameMode != null) mc.gameMode.handleInventoryButtonClick(mc.player.containerMenu.containerId,
                        com.jax3.barelyfunctionalcontraptions.menu.InfusionAltarMenu.BUTTON_AREA);
            }
            case 150 -> shot(mc, "93_altar_infusing_gui");
            case 152 -> {
                if (mc.player != null) mc.player.closeContainer();
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 204 30", origin.getX() - 0.5, origin.getY() + 1, origin.getZ() + 1.5));
            }
            case 175 -> shot(mc, "94_altar_infusing");
            case 176, 260 -> server.execute(() -> {
                if (server.overworld().getBlockEntity(altar) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.InfusionAltarBlockEntity be) {
                    BarelyFunctionalContraptions.LOGGER.info("ALTAR status={} progress={}/{} energy={}", be.status(), be.progress(), be.maxProgress(), be.getEnergyHandler().getAmountAsInt());
                }
                for (var sheep : server.overworld().getEntitiesOfClass(net.minecraft.world.entity.animal.sheep.Sheep.class, new net.minecraft.world.phys.AABB(origin).inflate(12))) {
                    BarelyFunctionalContraptions.LOGGER.info("SHEEP {} infusion={} stats={}", sheep.getId(),
                            com.jax3.barelyfunctionalcontraptions.entity.SheepInfusionEvents.getInfusion(sheep),
                            com.jax3.barelyfunctionalcontraptions.entity.SheepInfusionEvents.getStats(sheep));
                }
            });
            // The bred sheep: look at it with the HUD on (Jade), and show the sneak-inspect line.
            case 262 -> {
                setHudHidden(mc, false);
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f -90 20", origin.getX() + 7.0, origin.getY(), origin.getZ() - 2.5));
            }
            case 272 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                for (var sheep : server.overworld().getEntitiesOfClass(net.minecraft.world.entity.animal.sheep.Sheep.class, new net.minecraft.world.phys.AABB(origin).inflate(12))) {
                    if (!com.jax3.barelyfunctionalcontraptions.entity.SheepInfusionEvents.getStats(sheep).isWild()) {
                        player.sendOverlayMessage(com.jax3.barelyfunctionalcontraptions.entity.SheepInfusionEvents.describe(sheep));
                    }
                }
            });
            case 285 -> shot(mc, "95_sheep_stats");
            case 287 -> McClient.setScreen(mc, new GuideScreen());
            case 297 -> { if (McClient.screen(mc) instanceof GuideScreen guide) guide.openChapter("Infusion Altar"); }
            case 310 -> shot(mc, "96_guide_altar");
            case 312 -> { if (McClient.screen(mc) instanceof GuideScreen guide) guide.openChapter("Breeding Sheep"); }
            case 325 -> shot(mc, "96_guide_breeding");
            // JEI: the Infusion Altar page, and what Soul Sand is used for.
            case 327 -> {
                McClient.setScreen(mc, null);
                if (net.neoforged.fml.ModList.get().isLoaded("jei")) {
                    BarelyFunctionalContraptions.LOGGER.info("JEI {}", com.jax3.barelyfunctionalcontraptions.compat.jei.JeiDevHook.showAltar());
                }
            }
            case 345 -> shot(mc, "98_jei_altar");
            case 347 -> {
                if (net.neoforged.fml.ModList.get().isLoaded("jei")) {
                    com.jax3.barelyfunctionalcontraptions.compat.jei.JeiDevHook.show(new ItemStack(Items.SOUL_SAND), false);
                }
            }
            case 365 -> shot(mc, "98_jei_soul_sand_uses");
            // The window's Show all infusions button: its tooltip, then what pressing it opens.
            case 367 -> {
                McClient.setScreen(mc, null);
                openAt(server, altar);
            }
            case 380 -> hover(mc, 176, 193, 144, 95);
            case 395 -> shot(mc, "99_altar_infusions_button");
            case 397 -> {
                if (McClient.screen(mc) != null) {
                    for (var child : McClient.screen(mc).children()) {
                        if (child instanceof IconButton button) button.onPress(new net.minecraft.client.input.KeyEvent(257, 0, 0));
                    }
                }
            }
            case 415 -> shot(mc, "99_jei_all_infusions");
            case 425 -> mc.stop();
            default -> {}
        }
    }

    static void altarScene(MinecraftServer server) {
        ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
        ServerLevel level = player.level();
        origin = player.blockPosition();
        for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false", "gamerule advance_time false", "gamerule advance_weather false"}) {
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
        }
        BlockPos o = origin;
        for (BlockPos p : BlockPos.betweenClosed(o.offset(-8, 0, -10), o.offset(10, 6, 6))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        for (BlockPos p : BlockPos.betweenClosed(o.offset(-8, -1, -10), o.offset(10, -1, 6))) level.setBlock(p, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
        BlockPos altar = o.offset(0, 0, -3);
        level.setBlock(altar, ModBlocks.INFUSION_ALTAR.get().defaultBlockState(), 3);
        level.setBlock(altar.north(), ModBlocks.CREATIVE_GENERATOR.get().defaultBlockState(), 3);
        if (level.getBlockEntity(altar) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.InfusionAltarBlockEntity be) {
            be.setItem(0, new ItemStack(Items.NETHER_STAR, 1));
            be.setItem(1, new ItemStack(Items.SOUL_SAND, 4));
        }
        var sheep = Vanilla.SHEEP.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        sheep.snapTo(altar.getX() + 1.5, altar.getY(), altar.getZ() + 0.5, 90, 0);
        sheep.setNoAi(true);
        level.addFreshEntity(sheep);
        // A well-bred sheep further along.
        var bred = Vanilla.SHEEP.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        bred.snapTo(o.getX() + 9.5, o.getY(), o.getZ() - 2.5, 90, 0);
        bred.setNoAi(true);
        level.addFreshEntity(bred);
        com.jax3.barelyfunctionalcontraptions.entity.SheepInfusionEvents.setStats(bred, new com.jax3.barelyfunctionalcontraptions.entity.SheepStats(7, 4, 9));
        int uses = com.jax3.barelyfunctionalcontraptions.entity.SheepInfusionEvents.infusionUses(bred,
                com.jax3.barelyfunctionalcontraptions.resource.SheepResourceRegistry.server().byId(BarelyFunctionalContraptions.id("gold")).orElseThrow());
        com.jax3.barelyfunctionalcontraptions.entity.SheepInfusionEvents.setInfusion(bred,
                com.jax3.barelyfunctionalcontraptions.entity.SheepInfusion.NONE.withResource(BarelyFunctionalContraptions.id("gold"), uses));
        label(server, altar.above(), "Infusion Altar", "light_purple");
    }

    /** Wool Packers fed by hoppers, a separator working a bale, and placed bales of every colour: {@code -PharnessScene=wool_packer}. */
    static void woolPackerTick(Minecraft mc, MinecraftServer server) {
        BlockPos packer = origin == null ? null : origin.offset(-3, 0, -4);
        switch (tick) {
            case 60 -> server.execute(() -> woolPackerScene(server));
            case 70 -> setHudHidden(mc, true);
            case 150 -> server.execute(() -> {
                ServerLevel level = server.overworld();
                if (level.getBlockEntity(packer) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.WoolPackerBlockEntity be) {
                    BarelyFunctionalContraptions.LOGGER.info("PACKER status={} progress={}/{} input={} output={} energy={} active={}", be.status(), be.progress(), be.maxProgress(),
                            be.input(), be.output(), be.getEnergyHandler().getAmountAsInt(),
                            be.getBlockState().getValue(com.jax3.barelyfunctionalcontraptions.block.WoolPackerBlock.ACTIVE));
                }
                if (level.getBlockEntity(origin.offset(3, 0, -4)) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.MechanicalSeparatorBlockEntity sep) {
                    BarelyFunctionalContraptions.LOGGER.info("SEPARATOR status={} progress={}/{} energyPerTick={} input={}", sep.getStatus(), sep.getProgress(), sep.getMaxProgress(),
                            sep.getEnergyPerTick(), sep.getInventory().getStack(0));
                }
                for (BlockPos p : BlockPos.betweenClosed(origin.offset(-8, 0, 1), origin.offset(8, 0, 3))) {
                    if (level.getBlockEntity(p) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.WoolBaleBlockEntity bale) {
                        BarelyFunctionalContraptions.LOGGER.info("BALE at {} resource={}", p.immutable(), bale.resource());
                    }
                }
            });
            case 160 -> shot(mc, "85_wool_packers");
            case 162 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 200 30", origin.getX() - 2.5, origin.getY() + 2, origin.getZ() + 6.5));
            case 190 -> {
                ClientLevelLog.bales(mc, origin);
                shot(mc, "86_wool_bales");
            }
            case 192 -> {
                setHudHidden(mc, false);
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 30", origin.getX() - 2.5, origin.getY(), origin.getZ() - 1.5));
            }
            case 196 -> openAt(server, packer);
            case 206 -> shot(mc, "87_wool_packer_gui");
            // Hover over the pips.
            case 208 -> hover(mc, 176, 193, 68, 60);
            case 222 -> shot(mc, "87_wool_packer_gui_pips");
            case 224 -> {
                com.jax3.barelyfunctionalcontraptions.compat.McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4);
                if (mc.player != null) mc.player.closeContainer();
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 30", origin.getX() + 3.5, origin.getY(), origin.getZ() - 1.5));
            }
            case 230 -> openAt(server, origin.offset(3, 0, -4));
            case 240 -> hover(mc, 176, 193, 52, 64); // the bale in the separator's input slot
            case 256 -> shot(mc, "88_separator_bale_gui");
            case 258 -> {
                com.jax3.barelyfunctionalcontraptions.compat.McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4);
                if (mc.player != null) mc.player.closeContainer();
                McClient.setScreen(mc, new GuideScreen());
            }
            case 268 -> { if (McClient.screen(mc) instanceof GuideScreen guide) guide.openChapter("Wool Packer"); }
            case 280 -> shot(mc, "89_guide_wool_packer");
            // Unpacking: a Diamond Wool Bale in the inventory's 2x2 crafting grid.
            case 282 -> {
                McClient.setScreen(mc, null);
                command(server, "gamemode survival @a"); // the survival inventory, with its crafting grid
                server.execute(() -> {
                    ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                    player.inventoryMenu.getSlot(1).set(com.jax3.barelyfunctionalcontraptions.item.WoolBaleItem.create(BarelyFunctionalContraptions.id("diamond"), 3));
                    player.inventoryMenu.slotsChanged(player.inventoryMenu.getCraftSlots());
                    player.inventoryMenu.broadcastChanges();
                });
            }
            case 288 -> { if (mc.player != null) McClient.setScreen(mc, new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)); }
            case 296 -> {
                if (mc.player != null) BarelyFunctionalContraptions.LOGGER.info("UNPACK result={}", mc.player.inventoryMenu.getSlot(0).getItem());
                com.jax3.barelyfunctionalcontraptions.compat.McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4); // no tooltip over the grid
            }
            case 310 -> shot(mc, "90_unpack_wool_bale");
            case 316 -> mc.stop();
            default -> {}
        }
    }

    /** Client-side check that placed bales got their wool (and so their colour). */
    static final class ClientLevelLog {
        static void bales(Minecraft mc, BlockPos origin) {
            if (mc.level == null) return;
            for (BlockPos p : BlockPos.betweenClosed(origin.offset(-8, 0, 1), origin.offset(8, 0, 3))) {
                if (mc.level.getBlockEntity(p) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.WoolBaleBlockEntity bale) {
                    BarelyFunctionalContraptions.LOGGER.info("CLIENT BALE at {} resource={}", p.immutable(), bale.resource());
                }
            }
        }
    }

    static void woolPackerScene(MinecraftServer server) {
        ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
        ServerLevel level = player.level();
        origin = player.blockPosition();
        for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false", "gamerule advance_time false", "gamerule advance_weather false"}) {
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
        }
        BlockPos o = origin;
        for (BlockPos p : BlockPos.betweenClosed(o.offset(-8, 0, -10), o.offset(8, 6, 6))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        for (BlockPos p : BlockPos.betweenClosed(o.offset(-8, -1, -10), o.offset(8, -1, 6))) level.setBlock(p, Blocks.POLISHED_ANDESITE.defaultBlockState(), 2);
        var south = Direction.SOUTH;
        // Two packers fed from chests through hoppers, powered by a creative generator behind each.
        net.minecraft.resources.Identifier[] wools = {BarelyFunctionalContraptions.id("iron"), BarelyFunctionalContraptions.id("gold")};
        for (int i = 0; i < 2; i++) {
            BlockPos at = o.offset(-3 - i * 3, 0, -4);
            level.setBlock(at, ModBlocks.WOOL_PACKER.get().defaultBlockState().setValue(com.jax3.barelyfunctionalcontraptions.block.WoolPackerBlock.FACING, south), 3);
            level.setBlock(at.north(), ModBlocks.CREATIVE_GENERATOR.get().defaultBlockState(), 3);
            level.setBlock(at.above(), Blocks.HOPPER.defaultBlockState(), 3);
            level.setBlock(at.above(2), Blocks.CHEST.defaultBlockState(), 3);
            if (level.getBlockEntity(at.above(2)) instanceof net.minecraft.world.Container chest) {
                for (int k = 0; k < 4; k++) chest.setItem(k, com.jax3.barelyfunctionalcontraptions.item.ResourceWoolItem.create(wools[i], 64));
            }
            if (level.getBlockEntity(at) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.WoolPackerBlockEntity be) {
                be.setItem(0, com.jax3.barelyfunctionalcontraptions.item.ResourceWoolItem.create(wools[i], 64));
                be.setItem(1, com.jax3.barelyfunctionalcontraptions.item.WoolBaleItem.create(wools[i], 5));
            }
        }
        label(server, o.offset(-3, 3, -4), "Wool Packer", "white");
        // A separator working an Iron Wool Bale.
        BlockPos sep = o.offset(3, 0, -4);
        level.setBlock(sep, ModBlocks.MECHANICAL_SEPARATOR.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.block.MechanicalSeparatorBlock.FACING, south), 3);
        level.setBlock(sep.east(), ModBlocks.CREATIVE_GENERATOR.get().defaultBlockState(), 3);
        if (level.getBlockEntity(sep) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.MechanicalSeparatorBlockEntity be) {
            be.getInventory().setStack(0, com.jax3.barelyfunctionalcontraptions.item.WoolBaleItem.create(BarelyFunctionalContraptions.id("iron"), 3));
        }
        label(server, sep.above(), "Separating a bale", "gold");
        // A row of placed bales, every built-in wool, some lying down.
        var ids = com.jax3.barelyfunctionalcontraptions.registry.ContraptionsCreativeTab.BUILT_IN_WOOL;
        for (int i = 0; i < ids.size(); i++) {
            BlockPos at = o.offset(-7 + i % 7 * 2 + i / 7, 0, 1 + i / 7 * 2);
            Direction.Axis axis = i % 3 == 1 ? Direction.Axis.X : i % 3 == 2 ? Direction.Axis.Z : Direction.Axis.Y;
            level.setBlock(at, ModBlocks.WOOL_BALE.get().defaultBlockState().setValue(com.jax3.barelyfunctionalcontraptions.block.WoolBaleBlock.AXIS, axis), 3);
            if (level.getBlockEntity(at) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.WoolBaleBlockEntity bale) {
                bale.setResource(BarelyFunctionalContraptions.id(ids.get(i)));
                level.sendBlockUpdated(at, bale.getBlockState(), bale.getBlockState(), 3);
            }
        }
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 24", o.getX() + 0.0, o.getY() + 4, o.getZ() + 6.5));
    }


    /** The Blaze Sheep Furnace with four Blaze sheep, and both machines' working areas shown: {@code -PharnessScene=blaze_furnace}. */
    static void blazeFurnaceTick(Minecraft mc, MinecraftServer server) {
        switch (tick) {
            case 60 -> server.execute(() -> blazeFurnaceScene(server));
            case 70 -> setHudHidden(mc, true);
            case 75 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 170 30", origin.getX() + 3.5, origin.getY() + 5, origin.getZ() + 5.5));
            case 130 -> server.execute(() -> {
                ServerLevel level = server.getPlayerList().getPlayers().getFirst().level();
                if (level.getBlockEntity(origin.offset(0, 0, -4)) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.BlazeFurnaceBlockEntity be) {
                    BarelyFunctionalContraptions.LOGGER.info("FURNACE generating={} heat={} heaters={} boost={}t x{} waiting={} lit={} message='{}'", be.generating(), be.heat(),
                            be.heaterCount(), be.boostTicks(), be.boostMultiplier(), be.boostItems(), be.getBlockState().getValue(com.jax3.barelyfunctionalcontraptions.block.BlazeFurnaceBlock.LIT),
                            com.jax3.barelyfunctionalcontraptions.block.BlazeFurnaceBlock.statusMessage(be).getString());
                }
            });
            case 140 -> shot(mc, "62_blaze_furnace");
            case 142 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 30", origin.getX() + 0.5, origin.getY() + 2, origin.getZ() - 1.2));
            case 170 -> shot(mc, "63_blaze_furnace_close");
            case 172 -> {
                command(server, "time set midnight");
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 170 30", origin.getX() + 3.5, origin.getY() + 5, origin.getZ() + 5.5));
            }
            case 230 -> shot(mc, "64_blaze_furnace_night");
            case 232 -> {
                setHudHidden(mc, false);
                command(server, "time set noon");
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 30", origin.getX() + 0.5, origin.getY(), origin.getZ() - 1.5));
            }
            case 236 -> openAt(server, origin.offset(0, 0, -4));
            case 250 -> shot(mc, "67_blaze_furnace_gui");
            // Real clicks on the furnace window's area button: off, then on again.
            case 252, 264 -> clickGui(mc, 154 + 8, 4 + 8);
            case 262, 274 -> logArea(server, origin.offset(0, 0, -4), "furnace window button");
            // Shear two of the sheep: the heat column drops to two marks.
            case 276 -> server.execute(() -> server.overworld().getEntitiesOfClass(Sheep.class,
                    com.jax3.barelyfunctionalcontraptions.blockentity.BlazeFurnaceBlockEntity.heatingArea(origin.offset(0, 0, -4)),
                    sh -> !sh.isSheared() && sh.getX() > origin.getX() + 0.6).forEach(sh -> sh.setSheared(true)));
            case 300 -> shot(mc, "68_blaze_furnace_gui_two_sheep");
            case 302 -> {
                if (mc.player != null) mc.player.closeContainer();
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 30", origin.getX() + 5.5, origin.getY(), origin.getZ() - 0.5));
            }
            case 306 -> openAt(server, origin.offset(5, 0, -4));
            case 320 -> shot(mc, "65_shears_area_button");
            // And on the shears' window button.
            case 322, 334 -> clickGui(mc, 136 + 8, 4 + 8);
            case 332, 344 -> logArea(server, origin.offset(5, 0, -4), "shears window button");
            // The redstone button beside it, with a real left click too.
            case 336 -> clickGui(mc, 154 + 8, 4 + 8);
            case 340 -> server.execute(() -> {
                if (server.overworld().getBlockEntity(origin.offset(5, 0, -4)) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.AutomaticShearsBlockEntity be) {
                    BarelyFunctionalContraptions.LOGGER.info("REDSTONE after a click on the shears' redstone button: {}", be.getRedstoneMode());
                }
            });
            // Hide the furnace's area with its window button, close the window and look: only the shears' box is left.
            case 346 -> {
                if (mc.player != null) mc.player.closeContainer();
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 30", origin.getX() + 0.5, origin.getY(), origin.getZ() - 1.5));
            }
            case 350 -> openAt(server, origin.offset(0, 0, -4));
            case 362 -> clickGui(mc, 154 + 8, 4 + 8);
            case 368 -> {
                logArea(server, origin.offset(0, 0, -4), "furnace window button (then closed)");
                if (mc.player != null) mc.player.closeContainer();
                setHudHidden(mc, true);
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 170 30", origin.getX() + 3.5, origin.getY() + 5, origin.getZ() + 5.5));
            }
            case 400 -> shot(mc, "69_furnace_area_hidden_by_button");
            case 402 -> {
                setHudHidden(mc, false);
                McClient.setScreen(mc, new GuideScreen());
            }
            case 412 -> { if (McClient.screen(mc) instanceof GuideScreen guide) guide.openChapter("Blaze Furnace"); }
            case 426 -> shot(mc, "66_guide_blaze_furnace");
            case 436 -> mc.stop();
            default -> {}
        }
    }

    /** A real left click at ({@code gx}, {@code gy}) inside a centred 176x193 container window, then the cursor parked. */
    static void clickGui(Minecraft mc, int gx, int gy) {
        var window = mc.getWindow();
        double scale = window.getGuiScale();
        int left = (window.getGuiScaledWidth() - 176) / 2, top = (window.getGuiScaledHeight() - 193) / 2;
        long handle = window.handle();
        com.jax3.barelyfunctionalcontraptions.compat.McClient.mouseMove(mc, handle, (left + gx) * scale, (top + gy) * scale);
        com.jax3.barelyfunctionalcontraptions.compat.McClient.mouseButton(mc, handle, new net.minecraft.client.input.MouseButtonInfo(com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT, 0), 1);
        com.jax3.barelyfunctionalcontraptions.compat.McClient.mouseButton(mc, handle, new net.minecraft.client.input.MouseButtonInfo(com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT, 0), 0);
        com.jax3.barelyfunctionalcontraptions.compat.McClient.mouseMove(mc, handle, 4, 4);
    }

    static void logArea(MinecraftServer server, BlockPos pos, String what) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.getBlockEntity(pos) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.AreaDisplay client) {
            BarelyFunctionalContraptions.LOGGER.info("AREA (client) after a click on the {}: shown={}", what, client.showsArea());
        }
        server.execute(() -> {
            if (server.overworld().getBlockEntity(pos) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.AreaDisplay area) {
                BarelyFunctionalContraptions.LOGGER.info("AREA after a click on the {}: shown={}", what, area.showsArea());
            }
        });
    }

    static void blazeFurnaceScene(MinecraftServer server) {
        ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
        ServerLevel level = player.level();
        origin = player.blockPosition();
        for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false", "gamerule advance_time false", "gamerule advance_weather false"}) {
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
        }
        BlockPos o = origin;
        for (BlockPos p : BlockPos.betweenClosed(o.offset(-8, 0, -10), o.offset(10, 6, 4))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        for (BlockPos p : BlockPos.betweenClosed(o.offset(-8, -1, -10), o.offset(10, -1, 8))) level.setBlock(p, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
        // The furnace, front to the camera, with a Hume Energy Cube under it and Blaze Rods loaded.
        BlockPos furnacePos = o.offset(0, 0, -4);
        level.setBlock(furnacePos, ModBlocks.BLAZE_FURNACE.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.block.BlazeFurnaceBlock.FACING, Direction.SOUTH), 3);
        level.setBlock(furnacePos.below(), ModBlocks.HUME_ENERGY_CUBE.get().defaultBlockState(), 3);
        if (level.getBlockEntity(furnacePos) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.BlazeFurnaceBlockEntity be) {
            be.insertBoost(new ItemStack(Items.BLAZE_ROD, 5), null);
            be.setShowsArea(true);
        }
        // Four Blaze sheep: one on top, one either side and one behind. A plain sheep in front doesn't count.
        double[][] spots = {{0.5, 1, -3.5, 160}, {-0.5, 0, -3.5, 120}, {1.5, 0, -3.5, -120}, {0.5, 0, -4.5, 0}, {-0.5, 0, -2.5, 200}};
        for (int i = 0; i < spots.length; i++) {
            double[] at = spots[i];
            Sheep sh = Vanilla.SHEEP.create(level, EntitySpawnReason.COMMAND);
            float yaw = (float) at[3];
            sh.snapTo(o.getX() + at[0], o.getY() + at[1], o.getZ() + at[2], yaw, 0);
            sh.setYHeadRot(yaw);
            sh.yHeadRotO = yaw;
            sh.setYBodyRot(yaw);
            sh.yBodyRotO = yaw;
            sh.setNoAi(true);
            if (i < 4) SheepInfusionEvents.setInfusion(sh, new SheepInfusion(Optional.of(BarelyFunctionalContraptions.id("blaze")), 9, 0));
            level.addFreshEntity(sh);
        }
        // Automatic Shears to the right, facing the camera, with their shearing area shown.
        BlockPos shearsPos = o.offset(5, 0, -4);
        level.setBlock(shearsPos, ModBlocks.AUTOMATIC_SHEARS.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.block.AutomaticShearsBlock.FACING, Direction.SOUTH), 3);
        if (level.getBlockEntity(shearsPos) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.AutomaticShearsBlockEntity be) be.setShowsArea(true);
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 165 32", o.getX() + 1.5, o.getY() + 3, o.getZ() + 2.5));
    }

    /**
     * A Fleece Trawler on a stone dock at the edge of a 7x7 pool, three Tide sheep swimming in it (one close up, to show
     * its fins and gills), Iron Wool on its lure; then its hauls, and shears cutting a tangle free:
     * {@code -PharnessScene=fleece_trawler}.
     */
    /**
     * Upgrade cards: a Mechanical Separator with a Speed card in, its window open (the upgrade panel on its right, JEI's
     * list beside it), the player holding the cards; then a card's tooltip, and the window of a furnace with none.
     * {@code -PharnessScene=upgrades}.
     */
    static void upgradesTick(Minecraft mc, MinecraftServer server) {
        BlockPos at = origin == null ? null : origin.offset(0, 0, -3);
        switch (tick) {
            case 60 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                ServerLevel level = player.level();
                origin = player.blockPosition();
                for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false", "gamemode creative @a"}) command(server, c);
                BlockPos o = origin, s = o.offset(0, 0, -3);
                for (BlockPos p : BlockPos.betweenClosed(o.offset(-4, 0, -6), o.offset(4, 4, 2))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                for (BlockPos p : BlockPos.betweenClosed(o.offset(-4, -1, -6), o.offset(4, -1, 2))) level.setBlock(p, Blocks.SMOOTH_STONE.defaultBlockState(), 2);
                level.setBlock(s, ModBlocks.MECHANICAL_SEPARATOR.get().defaultBlockState().setValue(MechanicalSeparatorBlock.FACING, Direction.SOUTH), 3);
                if (level.getBlockEntity(s) instanceof MechanicalSeparatorBlockEntity be) {
                    be.getInventory().setStack(SeparatorInventory.INPUT, ResourceWoolItem.create(BarelyFunctionalContraptions.id("iron"), 16));
                    be.upgrades().setItem(0, new ItemStack(ModItems.SPEED_UPGRADE.get()));
                }
                level.setBlock(s.north(), ModBlocks.CREATIVE_GENERATOR.get().defaultBlockState(), 3);
                level.setBlock(s.east(2), ModBlocks.WOOL_PACKER.get().defaultBlockState(), 3);
                player.getInventory().clearContent();
                player.getInventory().setItem(0, new ItemStack(ModItems.SPEED_UPGRADE.get(), 3));
                player.getInventory().setItem(1, new ItemStack(ModItems.EFFICIENCY_UPGRADE.get(), 2));
                player.getInventory().setItem(2, new ItemStack(ModItems.UPGRADE_BASE.get(), 4));
                player.getInventory().setItem(3, new ItemStack(ModItems.CAPACITY_UPGRADE.get(), 2));
                player.getInventory().setItem(4, new ItemStack(ModItems.RANGE_UPGRADE.get(), 2));
                player.getInventory().setItem(5, new ItemStack(ModItems.YIELD_UPGRADE.get(), 2));
                player.getInventory().setItem(6, new ItemStack(ModItems.MUFFLER_UPGRADE.get(), 2));
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 30", s.getX() + 0.5, s.getY(), s.getZ() + 2.5));
            });
            case 92 -> McClient.clearChat(mc);
            case 98 -> shot(mc, "116_upgrades_jade");
            case 100 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                if (player.level().getBlockEntity(at) instanceof MechanicalSeparatorBlockEntity be) player.openMenu(be, at);
            });
            case 105 -> server.execute(() -> {
                if (server.overworld().getBlockEntity(at) instanceof MechanicalSeparatorBlockEntity be) be.upgrades().setItem(1, new ItemStack(ModItems.MUFFLER_UPGRADE.get()));
                // Two Speed cards in the furnace: Maximum Overdrive for the player standing by.
                if (server.overworld().getBlockEntity(at.east(2)) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.WoolPackerBlockEntity f) {
                    f.upgrades().setItem(0, new ItemStack(ModItems.SPEED_UPGRADE.get()));
                    f.upgrades().setItem(1, new ItemStack(ModItems.SPEED_UPGRADE.get()));
                }
            });
            case 110 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                BarelyFunctionalContraptions.LOGGER.warn("UPGRADES advancements: Some Assembly Required {}, Maximum Overdrive {}",
                        com.jax3.barelyfunctionalcontraptions.registry.ModAdvancements.isDone(player, com.jax3.barelyfunctionalcontraptions.registry.ModAdvancements.SOME_ASSEMBLY_REQUIRED),
                        com.jax3.barelyfunctionalcontraptions.registry.ModAdvancements.isDone(player, com.jax3.barelyfunctionalcontraptions.registry.ModAdvancements.MAXIMUM_OVERDRIVE));
            });
            case 120 -> { McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4); McClient.clearChat(mc); } // (no player names in the shots)
            case 130 -> BarelyFunctionalContraptions.LOGGER.warn("UPGRADES client sees the separator muffled: {}",
                    mc.level.getBlockEntity(at) instanceof com.jax3.barelyfunctionalcontraptions.upgrade.Upgradeable u && u.muffled());
            case 135 -> shot(mc, "116_upgrades_gui");
            case 140 -> {
                // Hover the Speed card in the hotbar row of the window for its tooltip.
                if (McClient.screen(mc) instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> screen) {
                    var window = mc.getWindow();
                    double scale = window.getGuiScale();
                    int left = (window.getGuiScaledWidth() - 176) / 2, top = (window.getGuiScaledHeight() - 193) / 2; // the separator's window
                    for (var slot : screen.getMenu().slots) {
                        if (slot.container == mc.player.getInventory() && slot.getContainerSlot() == 0) {
                            McClient.mouseMove(mc, window.handle(), (left + slot.x + 8) * scale, (top + slot.y + 8) * scale);
                        }
                    }
                }
            }
            case 155 -> shot(mc, "116_upgrade_tooltip");
            case 160 -> {
                McClient.setScreen(mc, null);
                server.execute(() -> {
                    ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                    BlockPos f = at.east(2);
                    if (player.level().getBlockEntity(f) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.WoolPackerBlockEntity be) player.openMenu(be, f);
                });
            }
            case 175 -> { McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4); McClient.clearChat(mc); }
            case 190 -> shot(mc, "116_upgrades_packer");
            case 191 -> {
                McClient.setScreen(mc, null);
                if (net.neoforged.fml.ModList.get().isLoaded("jei")) com.jax3.barelyfunctionalcontraptions.compat.jei.JeiDevHook.show(new ItemStack(ModItems.SPEED_UPGRADE.get()), false);
            }
            case 194 -> { McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4); McClient.clearChat(mc); }
            case 199 -> shot(mc, "116_upgrades_jei");
            case 201 -> {
                McClient.setScreen(mc, null);
                server.execute(() -> {
                    // Two Automatic Shears, their areas shown: one plain, one with a Range card (bigger, and wobbling).
                    ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                    ServerLevel level = player.level();
                    BlockPos plain = at.offset(-6, 0, 6), ranged = at.offset(1, 0, 6);
                    for (BlockPos p : BlockPos.betweenClosed(at.offset(-9, -1, 4), at.offset(6, -1, 14))) level.setBlock(p, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
                    for (BlockPos p : new BlockPos[]{plain, ranged}) {
                        level.setBlock(p, ModBlocks.AUTOMATIC_SHEARS.get().defaultBlockState()
                                .setValue(com.jax3.barelyfunctionalcontraptions.block.AutomaticShearsBlock.FACING, Direction.SOUTH), 3);
                        if (level.getBlockEntity(p) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.AutomaticShearsBlockEntity sh) {
                            if (p == ranged) sh.upgrades().setItem(0, new ItemStack(ModItems.RANGE_UPGRADE.get()));
                            sh.setShowsArea(true);
                        }
                    }
                    level.setBlock(at.offset(5, 0, 3), ModBlocks.CHILLER.get().defaultBlockState(), 3);
                    command(server, "gamemode spectator @a"); // hover above them
                    command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 50", at.getX() - 1.5, at.getY() + 7, at.getZ() + 15.5));
                });
            }
            case 205 -> { setHudHidden(mc, true); McClient.clearChat(mc); }
            case 230 -> shot(mc, "116_range_upgrade_areas");
            case 240 -> shot(mc, "116_range_upgrade_areas_2");
            case 246 -> setHudHidden(mc, false);
            case 247 -> {
                command(server, "gamemode creative @a");
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 30", at.getX() + 5.5, at.getY(), at.getZ() + 5.5));
            }
            case 250 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                BlockPos c = at.offset(5, 0, 3);
                if (player.level().getBlockEntity(c) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.ChillerBlockEntity be) {
                    be.upgrades().setItem(0, new ItemStack(ModItems.RANGE_UPGRADE.get()));
                    player.openMenu(be, c);
                }
            });
            case 265 -> McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4);
            case 280 -> shot(mc, "116_upgrades_chiller");
            case 290 -> mc.stop();
            default -> {}
        }
    }

    /**
     * A Tidal Basin on a stone dock at the edge of a full 7x7 pool, four Tide sheep swimming in it, a Hume Energy Cube
     * beside it; at noon on a full moon (high tide, the biggest swing). Then Jade on it, its window (and its tide
     * chart's tooltip) and JEI's page: {@code -PharnessScene=tidal_basin}.
     */
    static void tidalBasinTick(Minecraft mc, MinecraftServer server) {
        BlockPos dock = origin == null ? null : origin.offset(0, 0, -3);
        switch (tick) {
            case 60 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                ServerLevel level = player.level();
                origin = player.blockPosition();
                for (String c : new String[]{"time set 6000", "weather clear", "gamerule send_command_feedback false", "gamemode spectator @a", "gamerule advance_time false"}) {
                    server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
                }
                BlockPos o = origin, d = o.offset(0, 0, -3);
                for (BlockPos p : BlockPos.betweenClosed(o.offset(-6, -5, -13), o.offset(6, 5, 3))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                for (BlockPos p : BlockPos.betweenClosed(o.offset(-6, -5, -13), o.offset(6, 0, 3))) level.setBlock(p, Blocks.SAND.defaultBlockState(), 2);
                // The pool: 7 wide, 7 out, 4 deep, its surface level with the basin, edged with prismarine bricks.
                for (BlockPos p : BlockPos.betweenClosed(d.offset(-4, 0, -8), d.offset(4, 0, 0))) level.setBlock(p, Blocks.PRISMARINE_BRICKS.defaultBlockState(), 2);
                for (BlockPos p : BlockPos.betweenClosed(d.offset(-3, -3, -7), d.offset(3, 0, -1))) level.setBlock(p, Blocks.WATER.defaultBlockState(), 2);
                for (BlockPos p : BlockPos.betweenClosed(d.offset(-4, 0, 1), d.offset(4, 0, 2))) level.setBlock(p, Blocks.STONE_BRICKS.defaultBlockState(), 2);
                level.setBlock(d, ModBlocks.TIDAL_BASIN.get().defaultBlockState()
                        .setValue(com.jax3.barelyfunctionalcontraptions.block.TidalBasinBlock.FACING, Direction.NORTH), 3);
                level.setBlock(d.east(), ModBlocks.HUME_ENERGY_CUBE.get().defaultBlockState(), 3);
                for (int i = 0; i < 4; i++) {
                    Sheep sh = Vanilla.SHEEP.create(level, EntitySpawnReason.COMMAND);
                    sh.snapTo(d.getX() - 1.5 + (i % 2) * 3, d.getY() - 0.4, d.getZ() - 2.5 - (i / 2) * 3, 90 * i, 0);
                    SheepInfusionEvents.setInfusion(sh, new SheepInfusion(Optional.of(BarelyFunctionalContraptions.id("tide")), 9, 0));
                    sh.setNoAi(true);
                    level.addFreshEntity(sh);
                }
            });
            case 70 -> setHudHidden(mc, true);
            case 80 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.1f %.2f 200 32", dock.getX() + 3.0, dock.getY() + 4.0, dock.getZ() + 4.0));
            case 140 -> shot(mc, "128_tidal_basin");
            case 142 -> server.execute(() -> {
                ServerLevel level = server.getPlayerList().getPlayers().getFirst().level();
                if (level.getBlockEntity(dock) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.TidalBasinBlockEntity b) {
                    BarelyFunctionalContraptions.LOGGER.warn("BASIN {}: pool {}, sheep {}, tide {}, moon {}, {} FE/t, buffer {}%, comparator {}", b.status(), b.pool(),
                            b.sheepCount(), b.tide(), b.moon(), b.generating(), b.bufferPercent(), b.comparatorSignal());
                }
            });
            case 144 -> {
                command(server, "gamemode creative @a");
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %d %.2f 180 40", dock.getX() + 0.5, dock.getY() + 1, dock.getZ() + 2.2));
            }
            case 148 -> { setHudHidden(mc, false); McClient.clearChat(mc); }
            case 168 -> shot(mc, "128_tidal_basin_jade");
            case 170 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                if (player.level().getBlockEntity(dock) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.TidalBasinBlockEntity b) {
                    player.openMenu(b, dock);
                }
            });
            case 178 -> McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4);
            case 186 -> shot(mc, "128_tidal_basin_gui");
            case 188 -> HarnessActions.hover(mc, 176, 134, 60, 40);
            case 196 -> shot(mc, "128_tidal_basin_gui_tide");
            case 198 -> {
                McClient.setScreen(mc, null);
                if (net.neoforged.fml.ModList.get().isLoaded("jei")) com.jax3.barelyfunctionalcontraptions.compat.jei.JeiDevHook.showTidalBasin();
            }
            case 206 -> McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4);
            case 216 -> shot(mc, "128_tidal_basin_jei");
            case 222 -> mc.stop();
            default -> {}
        }
    }

    /**
     * The I/O panel on a Mechanical Separator facing north, with a chest on top, a hopper on its left, a furnace on its
     * right and a barrel under it: its window with the panel open (a face's tooltip showing), a real click on its left
     * face, then the panel closed to its tab.
     */
    static void ioPanelTick(Minecraft mc, MinecraftServer server) {
        BlockPos at = origin == null ? null : origin.offset(0, 0, -3);
        switch (tick) {
            case 60 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                ServerLevel level = player.level();
                origin = player.blockPosition();
                for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false", "gamemode creative @a"}) {
                    server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
                }
                BlockPos d = origin.offset(0, 0, -3);
                for (BlockPos p : BlockPos.betweenClosed(d.offset(-3, 0, -3), d.offset(3, 4, 3))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                for (BlockPos p : BlockPos.betweenClosed(d.offset(-3, -2, -3), d.offset(3, -2, 3))) level.setBlock(p, Blocks.STONE_BRICKS.defaultBlockState(), 2);
                level.setBlock(d, ModBlocks.MECHANICAL_SEPARATOR.get().defaultBlockState()
                        .setValue(com.jax3.barelyfunctionalcontraptions.block.MechanicalSeparatorBlock.FACING, Direction.NORTH), 3);
                level.setBlock(d.above(), Blocks.CHEST.defaultBlockState(), 3);
                level.setBlock(d.east(), Blocks.HOPPER.defaultBlockState(), 3);
                level.setBlock(d.west(), Blocks.FURNACE.defaultBlockState(), 3);
                level.setBlock(d.below(), Blocks.BARREL.defaultBlockState(), 3);
                if (level.getBlockEntity(d) instanceof com.jax3.barelyfunctionalcontraptions.machine.MachineFrame frame && frame.sideConfig() != null) {
                    var sides = frame.sideConfig();
                    sides.set(com.jax3.barelyfunctionalcontraptions.blockentity.RelativeSide.TOP, com.jax3.barelyfunctionalcontraptions.machine.IoMode.INPUT);
                    sides.set(com.jax3.barelyfunctionalcontraptions.blockentity.RelativeSide.RIGHT, com.jax3.barelyfunctionalcontraptions.machine.IoMode.OFF);
                }
            });
            case 78 -> McClient.clearChat(mc);
            case 80 -> HarnessActions.openAt(server, at);
            case 84 -> com.jax3.barelyfunctionalcontraptions.client.MachineScreen.setIoOpen(true);
            case 90 -> HarnessActions.hover(mc, 176, 193, -34, 38);
            case 100 -> shot(mc, "131_io_panel");
            case 104 -> clickGui(mc, -54, 58);
            case 114 -> server.execute(() -> {
                if (server.getPlayerList().getPlayers().getFirst().level().getBlockEntity(at) instanceof com.jax3.barelyfunctionalcontraptions.machine.MachineFrame frame) {
                    BarelyFunctionalContraptions.LOGGER.warn("IO PANEL after a click on the left face: left {}, top {}, right {}, bottom {}, pipes on the right see {}",
                            frame.sideConfig().get(com.jax3.barelyfunctionalcontraptions.blockentity.RelativeSide.LEFT),
                            frame.sideConfig().get(com.jax3.barelyfunctionalcontraptions.blockentity.RelativeSide.TOP),
                            frame.sideConfig().get(com.jax3.barelyfunctionalcontraptions.blockentity.RelativeSide.RIGHT),
                            frame.sideConfig().get(com.jax3.barelyfunctionalcontraptions.blockentity.RelativeSide.BOTTOM),
                            frame.itemsFor(Direction.WEST));
                }
            });
            case 116 -> HarnessActions.hover(mc, 176, 193, -54, 58);
            case 126 -> shot(mc, "131_io_panel_clicked");
            case 128 -> com.jax3.barelyfunctionalcontraptions.client.MachineScreen.setIoOpen(false);
            case 130 -> HarnessActions.hover(mc, 176, 193, -11, 14);
            case 140 -> shot(mc, "131_io_tab");
            case 150 -> mc.stop();
            default -> {}
        }
    }

    /**
     * The I/O panel on two generators: a Blaze Sheep Furnace (the machine window's panel) with a hopper on top, and a
     * Mycelial Generator (its own window) with a chest on top and a real click on its top face.
     */
    static void ioPanelGeneratorsTick(Minecraft mc, MinecraftServer server) {
        BlockPos furnace = origin == null ? null : origin.offset(-2, 0, -3), mycelial = origin == null ? null : origin.offset(2, 0, -3);
        switch (tick) {
            case 60 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                ServerLevel level = player.level();
                origin = player.blockPosition();
                for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false", "gamemode creative @a"}) {
                    server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
                }
                BlockPos f = origin.offset(-2, 0, -3), m = origin.offset(2, 0, -3);
                for (BlockPos p : BlockPos.betweenClosed(origin.offset(-5, 0, -6), origin.offset(5, 4, 0))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                level.setBlock(f, ModBlocks.BLAZE_FURNACE.get().defaultBlockState(), 3);
                level.setBlock(f.above(), Blocks.HOPPER.defaultBlockState(), 3);
                level.setBlock(m, ModBlocks.MYCELIAL_GENERATOR.get().defaultBlockState(), 3);
                level.setBlock(m.above(), Blocks.CHEST.defaultBlockState(), 3);
                if (level.getBlockEntity(f) instanceof com.jax3.barelyfunctionalcontraptions.machine.MachineFrame frame) {
                    frame.sideConfig().set(com.jax3.barelyfunctionalcontraptions.blockentity.RelativeSide.TOP, com.jax3.barelyfunctionalcontraptions.machine.IoMode.INPUT);
                    frame.sideConfig().set(com.jax3.barelyfunctionalcontraptions.blockentity.RelativeSide.BOTTOM, com.jax3.barelyfunctionalcontraptions.machine.IoMode.OFF);
                }
            });
            case 78 -> McClient.clearChat(mc);
            case 80 -> HarnessActions.openAt(server, furnace);
            case 84 -> com.jax3.barelyfunctionalcontraptions.client.IoPanel.setOpen(true);
            case 90 -> HarnessActions.hover(mc, 176, 193, -34, 38);
            case 100 -> shot(mc, "132_io_panel_blaze_furnace");
            case 102 -> McClient.setScreen(mc, null);
            case 106 -> HarnessActions.openAt(server, mycelial);
            case 114 -> {
                // A real click on its top face.
                HarnessActions.hover(mc, 256, 232, -34, 38);
                long handle = mc.getWindow().handle();
                McClient.mouseButton(mc, handle, new net.minecraft.client.input.MouseButtonInfo(com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT, 0), 1);
                McClient.mouseButton(mc, handle, new net.minecraft.client.input.MouseButtonInfo(com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT, 0), 0);
            }
            case 124 -> server.execute(() -> {
                if (server.getPlayerList().getPlayers().getFirst().level().getBlockEntity(mycelial) instanceof com.jax3.barelyfunctionalcontraptions.machine.MachineFrame frame) {
                    BarelyFunctionalContraptions.LOGGER.warn("IO PANEL mycelial after a click on its top face: top {}, pipes on top see {}",
                            frame.sideConfig().get(com.jax3.barelyfunctionalcontraptions.blockentity.RelativeSide.TOP), frame.itemsFor(Direction.UP));
                }
            });
            case 126 -> HarnessActions.hover(mc, 256, 232, -34, 38);
            case 136 -> shot(mc, "132_io_panel_mycelial_generator");
            case 146 -> mc.stop();
            default -> {}
        }
    }

    static void fleeceTrawlerTick(Minecraft mc, MinecraftServer server) {
        BlockPos dock = origin == null ? null : origin.offset(0, 0, -3);
        switch (tick) {
            case 60 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                ServerLevel level = player.level();
                origin = player.blockPosition();
                for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false", "gamemode spectator @a", "gamerule advance_time false"}) {
                    server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
                }
                BlockPos o = origin, d = o.offset(0, 0, -3);
                for (BlockPos p : BlockPos.betweenClosed(o.offset(-6, -5, -13), o.offset(6, 5, 3))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                for (BlockPos p : BlockPos.betweenClosed(o.offset(-6, -5, -13), o.offset(6, -1, 3))) level.setBlock(p, Blocks.SAND.defaultBlockState(), 2);
                // The pool: 7 wide, 7 out from the dock, 4 deep, its surface a block below the trawler (level with the sand).
                for (BlockPos p : BlockPos.betweenClosed(d.offset(-3, -4, -7), d.offset(3, -1, -1))) level.setBlock(p, Blocks.WATER.defaultBlockState(), 2);
                for (BlockPos p : BlockPos.betweenClosed(d.offset(-4, -1, 0), d.offset(4, -1, 2))) level.setBlock(p, Blocks.STONE_BRICKS.defaultBlockState(), 2);
                level.setBlock(d, ModBlocks.FLEECE_TRAWLER.get().defaultBlockState()
                        .setValue(com.jax3.barelyfunctionalcontraptions.block.FleeceTrawlerBlock.FACING, Direction.NORTH), 3);
                if (level.getBlockEntity(d) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.FleeceTrawlerBlockEntity t) {
                    t.addLure(com.jax3.barelyfunctionalcontraptions.item.ResourceWoolItem.create(BarelyFunctionalContraptions.id("iron"), 4));
                }
                for (int i = 0; i < 3; i++) {
                    Sheep sh = Vanilla.SHEEP.create(level, EntitySpawnReason.COMMAND);
                    sh.snapTo(d.getX() - 1.5 + i * 2, d.getY() - 1.4, d.getZ() - 3.5 + (i == 1 ? -1.5 : 0), 90, 0);
                    SheepInfusionEvents.setInfusion(sh, new SheepInfusion(Optional.of(BarelyFunctionalContraptions.id("tide")), 9, 0));
                    if (i == 0) sh.setNoAi(true);
                    level.addFreshEntity(sh);
                }
                label(server, d.above(3), "Fleece Trawler", "aqua");
            });
            case 70 -> setHudHidden(mc, true);
            case 80 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.1f %.2f 200 32", dock.getX() + 2.5, dock.getY() + 3.5, dock.getZ() + 3.0));
            case 140 -> shot(mc, "115_fleece_trawler");
            case 142 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.1f %.2f -60 18", dock.getX() - 4.2, dock.getY() + 0.3, dock.getZ() - 5.0));
            case 180 -> shot(mc, "115_tide_sheep");
            case 182 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.1f %.2f 180 25", dock.getX() + 0.5, dock.getY() + 1.6, dock.getZ() + 2.3));
            case 220 -> shot(mc, "115_fleece_trawler_close");
            case 230 -> server.execute(() -> {
                ServerLevel level = server.getPlayerList().getPlayers().getFirst().level();
                if (level.getBlockEntity(dock) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.FleeceTrawlerBlockEntity t) {
                    t.look(level);
                    BarelyFunctionalContraptions.LOGGER.warn("TRAWLER {}: pool {}, sheep {}, {}%", t.status(), t.pool(), t.sheepCount(), t.progressPercent());
                    for (int i = 0; i < 6; i++) t.haul(level, level.getRandom(), false, false, i % 2 == 0);
                    StringBuilder caught = new StringBuilder();
                    for (int i = 1; i < t.getContainerSize(); i++) if (!t.getItem(i).isEmpty()) caught.append(' ').append(t.getItem(i));
                    BarelyFunctionalContraptions.LOGGER.warn("TRAWLER after 6 hauls ({} total): lure {}, caught{}; Reel Ewe In {}", t.hauls(), t.getItem(0), caught,
                            com.jax3.barelyfunctionalcontraptions.registry.ModAdvancements.isDone(server.getPlayerList().getPlayers().getFirst(),
                                    com.jax3.barelyfunctionalcontraptions.registry.ModAdvancements.REEL_EWE_IN));
                }
            });
            case 232 -> {
                command(server, "gamemode creative @a");
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %d %.2f 180 40", dock.getX() + 0.5, dock.getY(), dock.getZ() + 2.2));
            }
            case 236 -> { setHudHidden(mc, false); McClient.clearChat(mc); }
            case 256 -> shot(mc, "115_fleece_trawler_jade");
            case 258 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                if (player.level().getBlockEntity(dock) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.FleeceTrawlerBlockEntity t) {
                    player.openMenu(t, dock);
                }
            });
            case 266 -> McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4);
            case 274 -> shot(mc, "115_fleece_trawler_gui");
            case 276 -> {
                McClient.setScreen(mc, null);
                if (net.neoforged.fml.ModList.get().isLoaded("jei")) com.jax3.barelyfunctionalcontraptions.compat.jei.JeiDevHook.showFleeceTrawler();
            }
            case 284 -> McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4);
            case 294 -> shot(mc, "115_fleece_trawler_jei");
            case 300 -> mc.stop();
            default -> {}
        }
    }

    /** The attractor_recipe scene. */
    static void attractorRecipeTick(Minecraft mc, MinecraftServer server) {
        // The Sheep Attractor's recipe laid out in a crafting table (Magnet Wool either side), then JEI's page for it.
        switch (tick) {
            case 60 -> server.execute(() -> showRecipe(server, "sheep_attractor"));
            case 70 -> server.execute(() -> {
                if (server.getPlayerList().getPlayers().getFirst().containerMenu instanceof net.minecraft.world.inventory.CraftingMenu menu) {
                    BarelyFunctionalContraptions.LOGGER.warn("ATTRACTOR RECIPE result: {}", menu.getSlot(0).getItem());
                }
            });
            case 90 -> { McClient.clearChat(mc); shot(mc, "attractor_recipe_crafting"); }
            case 92 -> {
                mc.player.closeContainer();
                if (net.neoforged.fml.ModList.get().isLoaded("jei")) {
                    com.jax3.barelyfunctionalcontraptions.compat.jei.JeiDevHook.show(new ItemStack(ModItems.SHEEP_ATTRACTOR.get()), true);
                }
            }
            case 120 -> shot(mc, "attractor_recipe_jei");
            case 124 -> mc.stop();
            default -> {}
        }
    }
}
