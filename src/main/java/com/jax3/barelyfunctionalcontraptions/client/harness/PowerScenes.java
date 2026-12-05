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
import static com.jax3.barelyfunctionalcontraptions.client.harness.MachineScenes.*;
import static com.jax3.barelyfunctionalcontraptions.client.harness.UiScenes.*;

/** Harness scenes for the generators, cables, meters and other power blocks. Dev only, like {@link DevScreenshotHarness}. */
final class PowerScenes {
    private PowerScenes() {}


    /** Rows of common Energy Meter set-ups, each meter placed by a real floor click ({@code -PharnessScene=meter_setups}). */
    static final String[] METER_ROWS = {"generator > meter > separator", "generator > cable > meter > cable > separator",
            "cube > meter > separator", "glow panel > meter > cable > cube", "cable > meter > cable (creative generator > ... > cube)",
            "generator > meter > (nothing)"};

    static void meterSetupsTick(Minecraft mc, MinecraftServer server) {
        switch (tick) {
            case 60 -> server.execute(() -> meterSetupsScene(server));
            case 76, 86, 96, 106, 116, 126 -> {
                BlockPos spot = meterSpot((tick - 76) / 10);
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 60", spot.getX() + 0.5, spot.getY(), spot.getZ() + 1.8));
            }
            case 80, 90, 100, 110, 120, 130 -> {
                int row = (tick - 80) / 10;
                mc.player.getInventory().setSelectedSlot(0);
                BlockPos floor = meterSpot(row).below();
                var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(floor).add(0, 0.5, 0), Direction.UP, floor, false);
                mc.gameMode.useItemOn(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND, hit);
            }
            case 135 -> setHudHidden(mc, true);
            case 220 -> server.execute(() -> {
                var level = server.overworld();
                for (int row = 0; row < METER_ROWS.length; row++) {
                    BlockPos meter = meterSpot(row);
                    var state = level.getBlockState(meter);
                    String reading = level.getBlockEntity(meter) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.EnergyMeterBlockEntity be
                            ? be.rate() + " FE/t, total " + be.total() : "no meter";
                    BlockPos end = meterEnd(row);
                    var handler = level.getCapability(net.neoforged.neoforge.capabilities.Capabilities.Energy.BLOCK, end, null);
                    BarelyFunctionalContraptions.LOGGER.warn("METER row {} ({}): {} {} -> end block {} holds {}", row, METER_ROWS[row],
                            state.hasProperty(com.jax3.barelyfunctionalcontraptions.block.EnergyMeterBlock.FACING) ? state.getValue(com.jax3.barelyfunctionalcontraptions.block.EnergyMeterBlock.FACING) : "-",
                            reading, level.getBlockState(end).getBlock(), handler == null ? "?" : handler.getAmountAsLong());
                }
            });
            case 225 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 30", origin.getX() + 0.5, origin.getY(), origin.getZ() + 0.8));
            case 260 -> shot(mc, "67_meter_setups");
            case 262 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 80", origin.getX() + 0.5, origin.getY() + 2, origin.getZ() - 1.0));
            case 290 -> shot(mc, "68_meter_top");
            case 292 -> {
                BlockPos lone = meterSpot(5);
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 30", lone.getX() + 0.5, lone.getY(), lone.getZ() + 2.3));
            }
            case 320 -> shot(mc, "69_meter_no_output");
            case 330 -> mc.stop();
            default -> {}
        }
    }

    /** Where the meter of {@code row} goes (rows run west to east along z = -2 - 2*row). */
    static BlockPos meterSpot(int row) {
        return origin.offset(0, 0, -2 - 2 * row);
    }

    static BlockPos meterEnd(int row) {
        return switch (row) {
            case 1 -> meterSpot(row).east(2);
            case 3 -> meterSpot(row).east(2);
            case 4 -> meterSpot(row).east(3);
            default -> meterSpot(row).east();
        };
    }

    static void meterSetupsScene(MinecraftServer server) {
        ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
        ServerLevel level = player.level();
        origin = player.blockPosition();
        for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false", "gamerule advance_time false"}) {
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
        }
        BlockPos o = origin;
        for (BlockPos p : BlockPos.betweenClosed(o.offset(-6, 0, -16), o.offset(6, 4, 4))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        for (BlockPos p : BlockPos.betweenClosed(o.offset(-6, -1, -16), o.offset(6, -1, 4))) level.setBlock(p, Blocks.STONE.defaultBlockState(), 2);
        var genState = com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.MYCELIAL_GENERATOR.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.block.MycelialGeneratorBlock.FACING, Direction.SOUTH);
        // The separator faces south, so its west (left) side takes energy.
        var sepState = ModBlocks.MECHANICAL_SEPARATOR.get().defaultBlockState().setValue(MechanicalSeparatorBlock.FACING, Direction.SOUTH);
        var cable = ModBlocks.ENERGY_CABLE.get();
        java.util.function.Consumer<BlockPos> generator = pos -> {
            level.setBlock(pos, genState, 3);
            if (level.getBlockEntity(pos) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.MycelialGeneratorBlockEntity g) {
                g.getInventory().setStackInSlot(com.jax3.barelyfunctionalcontraptions.capability.GeneratorItemHandler.FUEL_SLOT, new ItemStack(Items.RED_MUSHROOM, 32));
                g.getTank().fillInternal(net.neoforged.neoforge.transfer.fluid.FluidResource.of(net.minecraft.world.level.material.Fluids.WATER), 8000);
            }
        };
        java.util.function.Consumer<BlockPos> separator = pos -> {
            level.setBlock(pos, sepState, 3);
            if (level.getBlockEntity(pos) instanceof MechanicalSeparatorBlockEntity be) {
                be.getInventory().setStack(SeparatorInventory.INPUT, ResourceWoolItem.create(BarelyFunctionalContraptions.id("iron"), 64));
            }
        };
        java.util.function.Consumer<BlockPos> cableAt = pos -> level.setBlock(pos, cable.withConnections(cable.defaultBlockState(), level, pos), 3);
        // Row 0: generator > meter > separator.
        BlockPos m = meterSpot(0);
        generator.accept(m.west());
        separator.accept(m.east());
        // Row 1: generator > cable > meter > cable > separator.
        m = meterSpot(1);
        generator.accept(m.west(2));
        separator.accept(m.east(2));
        cableAt.accept(m.west());
        cableAt.accept(m.east());
        // Row 2: charged cube > meter > separator.
        m = meterSpot(2);
        level.setBlock(m.west(), ModBlocks.HUME_ENERGY_CUBE.get().defaultBlockState(), 3);
        level.setBlock(m.west(2), ModBlocks.CREATIVE_GENERATOR.get().defaultBlockState(), 3);
        separator.accept(m.east());
        // Row 3: glow panel > meter > cable > cube.
        m = meterSpot(3);
        level.setBlock(m.west(), ModBlocks.GLOW_PANEL.get().defaultBlockState(), 3);
        cableAt.accept(m.east());
        level.setBlock(m.east(2), ModBlocks.HUME_ENERGY_CUBE.get().defaultBlockState(), 3);
        // Row 4: creative generator > cable > meter > cable > cable > cube.
        m = meterSpot(4);
        level.setBlock(m.west(2), ModBlocks.CREATIVE_GENERATOR.get().defaultBlockState(), 3);
        cableAt.accept(m.west());
        cableAt.accept(m.east());
        cableAt.accept(m.east(2));
        level.setBlock(m.east(3), ModBlocks.HUME_ENERGY_CUBE.get().defaultBlockState(), 3);
        // Row 5: a generator and nothing in front: the meter should say NO OUTPUT.
        generator.accept(meterSpot(5).west());
        for (BlockPos p : new BlockPos[]{meterSpot(1).west(), meterSpot(1).east(), meterSpot(3).east(), meterSpot(4).west(), meterSpot(4).east(), meterSpot(4).east(2)}) {
            level.setBlock(p, cable.withConnections(level.getBlockState(p), level, p), 3);
        }
        player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        player.getInventory().setItem(0, new ItemStack(ModItems.ENERGY_METER.get(), 16));
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 60", o.getX() + 0.5, o.getY() + 1, o.getZ() + 1.5));
    }

    /**
     * Opens a running Mycelial Generator's window the way a player does and checks it fills in from the server (its
     * numbers come in a packet of their own): {@code -PharnessScene=mycelial_window}.
     */
    static void mycelialWindowTick(Minecraft mc, MinecraftServer server) {
        switch (tick) {
            case 60 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                ServerLevel level = player.level();
                BlockPos at = player.blockPosition().north(2);
                level.setBlock(at, com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.MYCELIAL_GENERATOR.get().defaultBlockState(), 3);
                if (level.getBlockEntity(at) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.MycelialGeneratorBlockEntity generator) {
                    generator.getInventory().setStackInSlot(com.jax3.barelyfunctionalcontraptions.capability.GeneratorItemHandler.FUEL_SLOT,
                            new ItemStack(Items.RED_MUSHROOM, 32));
                    generator.getTank().fillInternal(net.neoforged.neoforge.transfer.fluid.FluidResource.of(net.minecraft.world.level.material.Fluids.WATER), 100_000);
                }
                origin = at;
            });
            case 100 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                if (player.level().getBlockEntity(origin) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.MycelialGeneratorBlockEntity generator) {
                    BlockPos at = origin;
                    player.openMenu(generator, buf -> buf.writeBlockPos(at));
                }
            });
            case 160 -> {
                var screen = McClient.screen(mc);
                String numbers = screen instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> c
                        && c.getMenu() instanceof com.jax3.barelyfunctionalcontraptions.menu.MycelialGeneratorMenu m
                        ? m.getStatus().toString() : "none";
                BarelyFunctionalContraptions.LOGGER.info("MYCELIAL WINDOW screen={} connected={} state={}",
                        screen == null ? "none" : screen.getClass().getSimpleName(), mc.getConnection() != null, numbers);
                shot(mc, "mycelial_window");
            }
            case 170 -> mc.stop();
            default -> {}
        }
    }

    /** Glow Panels, Glow Ink sheep on them, and Energy Meters: {@code -PharnessScene=power_blocks}. */
    static void powerBlocksTick(Minecraft mc, MinecraftServer server) {
        switch (tick) {
            case 60 -> server.execute(() -> powerBlocksScene(server));
            case 70 -> setHudHidden(mc, true);
            case 75 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 35", origin.getX() + 0.5, origin.getY() + 2, origin.getZ() + 1.5));
            case 140 -> shot(mc, "56_glow_panels");
            case 142 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 160 25", origin.getX() + 2.5, origin.getY() + 1, origin.getZ() - 0.5));
            case 170 -> shot(mc, "57_energy_meter");
            case 171 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 90", origin.getX() - 2.5, origin.getY() + 3, origin.getZ() - 0.5));
            case 200 -> shot(mc, "59_pipe_modes");
            case 202 -> {
                command(server, "time set midnight");
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 35", origin.getX() + 0.5, origin.getY() + 2, origin.getZ() + 1.5));
            }
            case 138, 258, 318 -> logPanels(server);
            case 260 -> shot(mc, "58_glow_panels_night");
            // Sunset: the open-sky panels make less, so their cells glow dimmer.
            case 262 -> command(server, "time set 12300");
            case 320 -> shot(mc, "58_glow_panels_dusk");
            case 322 -> McClient.setScreen(mc, new GuideScreen());
            case 335 -> shot(mc, "60_guide");
            case 337 -> { if (McClient.screen(mc) instanceof GuideScreen guide) guide.openChapter("Glow Panels"); }
            case 350 -> shot(mc, "61_guide_glow_panels");
            case 360 -> mc.stop();
            default -> {}
        }
    }

    /** Logs every Glow Panel near the scene: what it makes and how brightly its cells glow. */
    static void logPanels(MinecraftServer server) {
        server.execute(() -> {
            ServerLevel level = server.overworld();
            for (BlockPos p : BlockPos.betweenClosed(origin.offset(-10, -2, -10), origin.offset(10, 4, 10))) {
                if (level.getBlockEntity(p) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.GlowPanelBlockEntity panel) {
                    BarelyFunctionalContraptions.LOGGER.info("PANEL at {} generating={} source={} glow={}", p.immutable(),
                            panel.generating(), panel.source(), panel.getBlockState().getValue(com.jax3.barelyfunctionalcontraptions.block.GlowPanelBlock.GLOW));
                }
            }
        });
    }

    /**
     * A floor and ceiling pair of Zero Point Energy Modules three blocks apart, close up from the side, shot a few ticks
     * apart to show the emitters turning against the beam: {@code -PharnessScene=zero_point_spin}.
     */
    static void zeroPointSpinTick(Minecraft mc, MinecraftServer server) {
        switch (tick) {
            case 60 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                ServerLevel level = player.level();
                origin = player.blockPosition();
                for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false", "gamemode spectator @a"}) {
                    server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
                }
                BlockPos o = origin.offset(0, 0, -3);
                for (BlockPos p : BlockPos.betweenClosed(o.offset(-2, 0, -2), o.offset(2, 5, 2))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                var module = ModBlocks.ZERO_POINT_ENERGY_MODULE.get().defaultBlockState();
                var facing = com.jax3.barelyfunctionalcontraptions.block.ZeroPointEnergyModuleBlock.FACING;
                level.setBlock(o, module.setValue(facing, Direction.UP), 3);
                level.setBlock(o.above(4), module.setValue(facing, Direction.DOWN), 3);
            });
            case 70 -> setHudHidden(mc, true);
            case 80 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 180 28", origin.getX() + 0.5, origin.getY() + 1.6, origin.getZ() - 1.2));
            case 120 -> shot(mc, "zp_spin_0");
            case 124 -> shot(mc, "zp_spin_1");
            case 128 -> shot(mc, "zp_spin_2");
            case 130 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 180 -28", origin.getX() + 0.5, origin.getY() + 2.6, origin.getZ() - 1.2));
            case 160 -> shot(mc, "zp_spin_top_0");
            case 164 -> shot(mc, "zp_spin_top_1");
            case 170 -> mc.stop();
            default -> {}
        }
    }

    /**
     * Three Sheep Treadmills fed Hay Bales in a fenced pen, a sheep walking the left one and a sheared sheep the middle
     * one, the right one empty, and one turned east.
     */
    static void sheepTreadmillScene(MinecraftServer server) {
        ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
        ServerLevel level = player.level();
        origin = player.blockPosition();
        for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false"}) {
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
        }
        for (BlockPos p : BlockPos.betweenClosed(origin.offset(-6, 0, -8), origin.offset(6, 5, 3))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        for (BlockPos p : BlockPos.betweenClosed(origin.offset(-6, -1, -8), origin.offset(6, -1, 3))) level.setBlock(p, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
        var block = ModBlocks.SHEEP_TREADMILL.get();
        var facing = com.jax3.barelyfunctionalcontraptions.block.SheepTreadmillBlock.FACING;
        var part = com.jax3.barelyfunctionalcontraptions.block.SheepTreadmillBlock.PART;
        for (int i = -1; i <= 1; i++) {
            BlockPos back = origin.offset(i * 2, 0, -3);
            level.setBlock(back, block.defaultBlockState().setValue(facing, Direction.NORTH).setValue(part, 0), 3);
            level.setBlock(back.north(), block.defaultBlockState().setValue(facing, Direction.NORTH).setValue(part, 1), 3);
            if (level.getBlockEntity(back) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.SheepTreadmillBlockEntity be) {
                be.setItem(0, new ItemStack(Items.HAY_BLOCK, 16)); // over an hour of walking
            }
            if (i == 1) continue; // the right one waits for a sheep
            var sheep = Vanilla.SHEEP.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            sheep.snapTo(back.getX() + 0.5, back.getY() + 0.4, back.getZ() + 0.1, 180, 0);
            if (i == 0) sheep.setSheared(true);
            level.addFreshEntity(sheep);
        }
        // A fence round the pen, so tired sheep wandering off to rest stay on the platform.
        for (BlockPos p : BlockPos.betweenClosed(origin.offset(-6, 0, -8), origin.offset(6, 0, 3))) {
            if (p.getX() == origin.getX() - 6 || p.getX() == origin.getX() + 6 || p.getZ() == origin.getZ() - 8 || p.getZ() == origin.getZ() + 3) {
                level.setBlock(p, Blocks.OAK_FENCE.defaultBlockState(), 3);
            }
        }
        // One turned east, to show it faces the way it's placed.
        BlockPos turned = origin.offset(4, 0, -6);
        level.setBlock(turned, block.defaultBlockState().setValue(facing, Direction.EAST).setValue(part, 0), 3);
        level.setBlock(turned.east(), block.defaultBlockState().setValue(facing, Direction.EAST).setValue(part, 1), 3);
    }

    /**
     * Three Sheep Treadmills with wheat, a sheep walking the left one and a sheared sheep the middle one, the right one
     * empty, and one turned east; then the middle one's window: {@code -PharnessScene=sheep_treadmill}.
     */
    static void sheepTreadmillTick(Minecraft mc, MinecraftServer server) {
        switch (tick) {
            case 60 -> server.execute(() -> {
                sheepTreadmillScene(server);
                server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "gamemode spectator @a");
            });
            case 70 -> setHudHidden(mc, true);
            case 80 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 205 28", origin.getX() - 1.5, origin.getY() + 1.2, origin.getZ() + 1.5));
            case 120 -> shot(mc, "103_sheep_treadmill");
            case 122 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 270 20", origin.getX() - 4.2, origin.getY() + 0.4, origin.getZ() - 3.5));
            case 150 -> shot(mc, "103_sheep_treadmill_side");
            case 153 -> shot(mc, "103_sheep_treadmill_side_b"); // a moment later: the legs and belt have moved
            case 156 -> {
                setHudHidden(mc, false);
                command(server, "gamemode creative @a");
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 30", origin.getX() + 0.5, origin.getY(), origin.getZ() - 0.5));
            }
            case 165 -> openAt(server, origin.offset(0, 0, -3));
            case 190 -> shot(mc, "103_sheep_treadmill_gui");
            case 192 -> {
                mc.execute(() -> McClient.setScreen(mc, null));
                // A loose sheep a few blocks from the empty treadmill: it should be called over and hop on.
                server.execute(() -> {
                    ServerLevel level = server.getPlayerList().getPlayers().getFirst().level();
                    var sheep = Vanilla.SHEEP.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                    sheep.snapTo(origin.getX() + 5.5, origin.getY(), origin.getZ() + 1.5, 90, 0);
                    sheep.setColor(net.minecraft.world.item.DyeColor.PINK);
                    level.addFreshEntity(sheep);
                });
                setHudHidden(mc, true);
                // Creative, not spectator, so the player nearby earns "Running Ewe Ragged" when the sheep starts walking.
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 205 28", origin.getX() - 1.5, origin.getY() + 1.2, origin.getZ() + 1.5));
            }
            case 205 -> shot(mc, "103_sheep_treadmill_called_0");
            case 400 -> {
                shot(mc, "103_sheep_treadmill_called_1");
                server.execute(() -> {
                    var level = server.getPlayerList().getPlayers().getFirst().level();
                    var be = level.getBlockEntity(origin.offset(2, 0, -3));
                    BarelyFunctionalContraptions.LOGGER.warn("CALLED state {}, advancement {}", be instanceof com.jax3.barelyfunctionalcontraptions.blockentity.SheepTreadmillBlockEntity t ? t.state() : null,
                            com.jax3.barelyfunctionalcontraptions.registry.ModAdvancements.isDone(server.getPlayerList().getPlayers().getFirst(),
                                    com.jax3.barelyfunctionalcontraptions.registry.ModAdvancements.SHEEP_TREADMILL));
                });
            }
            case 405 -> mc.stop();
            default -> {}
        }
    }

    /** The chambers of the Thermal Reaction Chamber scene, kept topped up with water: balanced, running cold, running hot. */
    static final java.util.List<BlockPos> THERMAL_CHAMBERS = new java.util.ArrayList<>();

    /**
     * Three Thermal Reaction Chambers facing the camera on a stone floor, Blaze sheep in the pen on each one's hot (left)
     * side and Snow sheep on its cold (right) side, a Fluid Reservoir behind each: the middle one balanced with three
     * pairs and both boosts, its pens outlined; the right one with a Snow sheep too many (it freezes); the left one with a
     * Blaze sheep too many (it runs hot).
     */
    static void thermalScene(MinecraftServer server) {
        ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
        ServerLevel level = player.level();
        origin = player.blockPosition();
        for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false"}) {
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
        }
        for (BlockPos p : BlockPos.betweenClosed(origin.offset(-22, 0, -12), origin.offset(22, 6, 4))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        for (BlockPos p : BlockPos.betweenClosed(origin.offset(-22, -1, -12), origin.offset(22, -1, 4))) {
            level.setBlock(p, Math.floorMod(p.getX() + p.getZ(), 2) == 0 ? Blocks.SMOOTH_STONE.defaultBlockState() : Blocks.POLISHED_ANDESITE.defaultBlockState(), 2);
        }
        THERMAL_CHAMBERS.clear();
        int[][] herds = {{3, 3}, {1, 2}, {2, 1}}; // middle, right, left
        int[] offsets = {0, 15, -15};
        for (int c = 0; c < 3; c++) {
            BlockPos at = origin.offset(offsets[c], 0, -5);
            level.setBlock(at, ModBlocks.THERMAL_REACTION_CHAMBER.get().defaultBlockState()
                    .setValue(com.jax3.barelyfunctionalcontraptions.block.ThermalReactionChamberBlock.FACING, Direction.SOUTH), 3);
            level.setBlock(at.north(), ModBlocks.FLUID_RESERVOIR.get().defaultBlockState(), 3);
            THERMAL_CHAMBERS.add(at);
            if (level.getBlockEntity(at) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.ThermalReactionChamberBlockEntity be) {
                if (c == 0) {
                    be.setItem(0, new ItemStack(Items.BLAZE_ROD, 16));
                    be.setItem(1, new ItemStack(Items.BLUE_ICE, 16));
                    be.setShowsArea(true);
                }
            }
            // Facing south, the hot side is west (the camera's left) and the cold side east.
            for (int side = 0; side < 2; side++) {
                int dir = side == 0 ? -1 : 1;
                // A low fence round the pen, on its outside edge.
                for (BlockPos p : BlockPos.betweenClosed(at.offset(dir > 0 ? 1 : -6, 0, -3), at.offset(dir > 0 ? 6 : -1, 0, 3))) {
                    boolean edge = p.getX() == at.getX() + dir * 6 || p.getZ() == at.getZ() - 3 || p.getZ() == at.getZ() + 3;
                    if (edge) level.setBlock(p, (side == 0 ? Blocks.NETHER_BRICK_FENCE : Blocks.SPRUCE_FENCE).defaultBlockState(), 3);
                }
                for (int i = 0; i < herds[c][side]; i++) {
                    Sheep sheep = Vanilla.SHEEP.create(level, EntitySpawnReason.COMMAND);
                    sheep.snapTo(at.getX() + 0.5 + dir * (1.6 + (i % 2) * 2.2), at.getY(), at.getZ() + 0.5 + (i - 1) * 1.6, dir > 0 ? 90 : 270, 0);
                    sheep.setNoAi(true);
                    SheepInfusionEvents.setInfusion(sheep, new SheepInfusion(Optional.of(BarelyFunctionalContraptions.id(side == 0 ? "blaze" : "snow")), 9, 0));
                    level.addFreshEntity(sheep);
                }
            }
        }
    }

    /** Tops up each chamber's water, as the reservoir behind it would. */
    static void waterThermalChambers(MinecraftServer server) {
        server.execute(() -> {
            ServerLevel level = server.getPlayerList().getPlayers().getFirst().level();
            for (BlockPos at : THERMAL_CHAMBERS) {
                var handler = level.getCapability(net.neoforged.neoforge.capabilities.Capabilities.Fluid.BLOCK, at, Direction.NORTH);
                if (handler == null) continue;
                try (Transaction tx = Transaction.openRoot()) {
                    handler.insert(com.jax3.barelyfunctionalcontraptions.blockentity.ThermalReactionChamberBlockEntity.WATER, 1000, tx);
                    tx.commit();
                }
                // And something using its power, so its buffer never fills and it keeps reacting.
                var energy = level.getCapability(net.neoforged.neoforge.capabilities.Capabilities.Energy.BLOCK, at, Direction.UP);
                if (energy != null) {
                    try (Transaction tx = Transaction.openRoot()) {
                        energy.extract(Integer.MAX_VALUE, tx);
                        tx.commit();
                    }
                }
            }
        });
    }

    /**
     * The Thermal Reaction Chamber: three chambers reacting, a close-up, the middle one's window, the left one running
     * hot and the right one frozen solid: {@code -PharnessScene=thermal_reaction_chamber}.
     */
    static void thermalTick(Minecraft mc, MinecraftServer server) {
        if (tick > 60 && !THERMAL_CHAMBERS.isEmpty()) waterThermalChambers(server);
        switch (tick) {
            case 60 -> server.execute(() -> {
                thermalScene(server);
                server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "gamemode spectator @a");
            });
            case 70 -> setHudHidden(mc, true);
            case 80 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 180 32", origin.getX() + 0.5, origin.getY() + 6.5, origin.getZ() + 5.5));
            case 130 -> shot(mc, "105_thermal_reaction_chamber");
            case 132 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 205 22", origin.getX() - 1.2, origin.getY() + 1.6, origin.getZ() - 2.0));
            case 160 -> shot(mc, "105_thermal_reaction_chamber_close");
            case 162 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 150 22", origin.getX() + 2.2, origin.getY() + 1.6, origin.getZ() - 2.0));
            case 190 -> shot(mc, "105_thermal_reaction_chamber_cold_side");
            case 192 -> {
                setHudHidden(mc, false);
                command(server, "gamemode creative @a");
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 30", origin.getX() + 0.5, origin.getY(), origin.getZ() - 2.5));
            }
            case 200 -> openAt(server, origin.offset(0, 0, -5));
            case 230 -> shot(mc, "105_thermal_reaction_chamber_gui");
            case 232 -> mc.execute(() -> McClient.setScreen(mc, null));
            case 236 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 30", origin.getX() - 14.5, origin.getY(), origin.getZ() - 2.5));
            case 250 -> openAt(server, origin.offset(-15, 0, -5));
            case 300 -> shot(mc, "105_thermal_reaction_chamber_gui_hot");
            case 302 -> {
                mc.execute(() -> McClient.setScreen(mc, null));
                command(server, "gamemode spectator @a");
                setHudHidden(mc, true);
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 180 25", origin.getX() - 14.5, origin.getY() + 2.4, origin.getZ() - 1.5));
            }
            case 340 -> shot(mc, "105_thermal_reaction_chamber_running_hot");
            case 342 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 180 25", origin.getX() + 15.5, origin.getY() + 2.4, origin.getZ() - 1.5));
            case 760 -> shot(mc, "105_thermal_reaction_chamber_frozen");
            case 762 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 180 32", origin.getX() - 14.5, origin.getY() + 6.5, origin.getZ() + 5.5));
            case 790 -> shot(mc, "105_thermal_reaction_chamber_meltdown");
            // Jade on a Blaze sheep (its fleece wear) and on the balanced chamber, then the JEI pages.
            case 792 -> {
                setHudHidden(mc, false);
                command(server, "gamemode creative @a");
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %d %.2f 180 40", origin.getX() - 1.1, origin.getY(), origin.getZ() - 2.6));
            }
            case 815 -> shot(mc, "105_thermal_jade_sheep");
            case 817 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %d %.2f 180 35", origin.getX() + 0.5, origin.getY(), origin.getZ() - 2.6));
            case 840 -> shot(mc, "105_thermal_jade_chamber");
            case 842 -> {
                if (net.neoforged.fml.ModList.get().isLoaded("jei")) {
                    com.jax3.barelyfunctionalcontraptions.compat.jei.JeiDevHook.showThermal();
                }
            }
            case 865 -> shot(mc, "105_thermal_jei");
            case 867 -> {
                if (net.neoforged.fml.ModList.get().isLoaded("jei")) {
                    com.jax3.barelyfunctionalcontraptions.compat.jei.JeiDevHook.showThermalInfo();
                }
            }
            case 890 -> shot(mc, "105_thermal_jei_info");
            case 895 -> mc.stop();
            default -> {}
        }
    }

    /** The work-in-progress Hume Field Generator model, from the front and from above: {@code -PharnessScene=hume_field}. */
    static void humeFieldTick(Minecraft mc, MinecraftServer server) {
        switch (tick) {
            case 60 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                ServerLevel level = player.level();
                origin = player.blockPosition();
                for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false", "gamemode spectator @a"}) {
                    server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
                }
                for (BlockPos p : BlockPos.betweenClosed(origin.offset(-4, 0, -6), origin.offset(4, 5, 2))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                for (BlockPos p : BlockPos.betweenClosed(origin.offset(-4, -1, -6), origin.offset(4, -1, 2))) level.setBlock(p, Blocks.POLISHED_DEEPSLATE.defaultBlockState(), 2);
                // The 2x2 machine: corner 0 at the north-west, the other three corners east and south of it.
                BlockPos at = origin.offset(-1, 0, -4);
                var block = ModBlocks.HUME_FIELD_GENERATOR.get();
                for (int part = 0; part < 4; part++) {
                    for (int layer = 0; layer < 3; layer++) {
                        level.setBlock(at.offset(part & 1, layer, part >> 1), block.defaultBlockState()
                                .setValue(com.jax3.barelyfunctionalcontraptions.block.HumeFieldGeneratorBlock.PART, part)
                                .setValue(com.jax3.barelyfunctionalcontraptions.block.HumeFieldGeneratorBlock.LAYER, layer), 3);
                    }
                }
                level.setBlock(origin.offset(2, 0, -3), ModBlocks.HUME_ENERGY_CUBE.get().defaultBlockState(), 3);
                // A cube against its east side, in its middle layer, so it delivers its power.
                level.setBlock(origin.offset(1, 1, -3), ModBlocks.HUME_ENERGY_CUBE.get().defaultBlockState(), 3);
            });
            case 70 -> setHudHidden(mc, true);
            // Eye height is 1.62 above these, so the camera sits about level with the cap.
            case 80 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 180 15", origin.getX() + 0.5, origin.getY() + 0.4, origin.getZ() + 1.8));
            case 110 -> shot(mc, "wip_hume_field_front");
            case 112 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 145 38", origin.getX() + 2.5, origin.getY() + 1.4, origin.getZ() + 0.5));
            case 140 -> shot(mc, "wip_hume_field_above");
            case 142 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 180 2", origin.getX() + 0.0, origin.getY() - 0.4, origin.getZ() - 0.2));
            case 170 -> shot(mc, "wip_hume_field_close");
            // Jade on it, from in front, in creative with the HUD back and the chat cleared.
            case 172 -> {
                command(server, "gamemode creative @a");
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 180 20", origin.getX() + 0.0, origin.getY() + 0.0, origin.getZ() - 0.6));
            }
            case 176 -> { setHudHidden(mc, false); McClient.clearChat(mc); }
            case 196 -> shot(mc, "hume_field_jade");
            case 198 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                BlockPos core = origin.offset(-1, 0, -4);
                if (player.level().getBlockEntity(core) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.HumeFieldGeneratorBlockEntity be) {
                    BarelyFunctionalContraptions.LOGGER.warn("HUME {}: made {}, taken {} by {} blocks, average {}", be.status(), be.generated(), be.delivered(), be.receivers(), be.average());
                    player.openMenu(be, core);
                }
            });
            case 206 -> { McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4); McClient.clearChat(mc); }
            case 226 -> shot(mc, "hume_field_gui");
            case 228 -> {
                McClient.setScreen(mc, null);
                if (net.neoforged.fml.ModList.get().isLoaded("jei")) com.jax3.barelyfunctionalcontraptions.compat.jei.JeiDevHook.showHumeField();
            }
            case 236 -> McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4);
            case 246 -> shot(mc, "hume_field_jei");
            case 248 -> {
                McClient.setScreen(mc, null);
                if (net.neoforged.fml.ModList.get().isLoaded("jei")) com.jax3.barelyfunctionalcontraptions.compat.jei.JeiDevHook.showHumeFieldCrafting();
            }
            case 256 -> McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4);
            case 266 -> shot(mc, "hume_field_jei_recipe");
            // Its chapter in the Contraptions Manual, in the Power tab now.
            case 268 -> McClient.setScreen(mc, new GuideScreen());
            case 272 -> { if (McClient.screen(mc) instanceof GuideScreen guide) guide.openChapter("Hume Field Generator"); }
            case 276 -> McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4);
            case 286 -> shot(mc, "hume_field_guide");
            // A pulse, from a few blocks back in survival: its burst of sparks, and no Nausea.
            case 288 -> {
                McClient.setScreen(mc, null);
                command(server, "gamemode survival @a");
                command(server, "effect clear @a");
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 160 12", origin.getX() + 1.2, origin.getY() + 0.0, origin.getZ() + 1.5));
            }
            case 292 -> { setHudHidden(mc, true); McClient.clearChat(mc); }
            case 300 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                BlockPos core = origin.offset(-1, 0, -4);
                if (player.level().getBlockEntity(core) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.HumeFieldGeneratorBlockEntity be) {
                    be.pulse(player.level(), core);
                    BarelyFunctionalContraptions.LOGGER.warn("HUME pulsed; the player's nausea: {}", player.getEffect(net.minecraft.world.effect.MobEffects.NAUSEA));
                }
            });
            case 304 -> shot(mc, "hume_field_pulse");
            // A one-panel Machine Status Panel showing it: its long name and status fit on the screen and in the window.
            case 330 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                ServerLevel level = player.level();
                BlockPos at = origin.offset(3, 0, -1);
                level.setBlock(at.below(), Blocks.STONE_BRICKS.defaultBlockState(), 3);
                level.setBlock(at, ModBlocks.STATUS_PANEL.get().defaultBlockState()
                        .setValue(com.jax3.barelyfunctionalcontraptions.block.StatusPanelBlock.FACING, Direction.SOUTH), 3);
                if (level.getBlockEntity(at) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.StatusPanelBlockEntity panel) {
                    panel.toggleLink(level, origin.offset(-1, 0, -4));
                    panel.refresh(level, at, level.getBlockState(at));
                }
                command(server, "gamemode spectator @a");
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 180 8", at.getX() + 0.5, at.getY() - 1.1, at.getZ() + 1.9));
            });
            case 360 -> shot(mc, "hume_field_on_panel");
            case 362 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                BlockPos at = origin.offset(3, 0, -1);
                command(server, "gamemode creative @a");
                if (player.level().getBlockEntity(at) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.StatusPanelBlockEntity panel) {
                    player.openMenu(panel, at);
                }
            });
            case 370 -> { setHudHidden(mc, false); McClient.clearChat(mc); McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4); }
            case 384 -> shot(mc, "hume_field_on_panel_gui");
            case 396 -> mc.stop();
            default -> {}
        }
    }

    /**
     * The work-in-progress 3x3x3 Echo Chamber model on a sculk floor with a Warden sheep beside it, from the front, from
     * above at an angle, from the back and close up on the back, then running, listening to a note block, and
     * shrieking: {@code -PharnessScene=echo_chamber}.
     */
    static void echoChamberTick(Minecraft mc, MinecraftServer server) {
        // Keep the chat empty all through: commands and advancements would otherwise print the player's name in it,
        // and it shows in the window, Jade and JEI shots.
        McClient.clearChat(mc);
        switch (tick) {
            case 60 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                ServerLevel level = player.level();
                origin = player.blockPosition();
                for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false", "gamemode spectator @a"}) {
                    server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
                }
                for (BlockPos p : BlockPos.betweenClosed(origin.offset(-7, 0, -13), origin.offset(7, 7, 4))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                for (BlockPos p : BlockPos.betweenClosed(origin.offset(-7, -1, -13), origin.offset(7, -1, 4))) {
                    level.setBlock(p, (p.getX() + p.getZ()) % 3 == 0 ? Blocks.DEEPSLATE_TILES.defaultBlockState() : Blocks.SCULK.defaultBlockState(), 2);
                }
                // The 3x3x3 chamber faces the camera (south): its front middle block here, the rest behind and above.
                BlockPos at = origin.offset(0, 0, -4);
                com.jax3.barelyfunctionalcontraptions.block.EchoChamberBlock.fill(level, at, ModBlocks.ECHO_CHAMBER.get().defaultBlockState()
                        .setValue(com.jax3.barelyfunctionalcontraptions.block.EchoChamberBlock.FACING, Direction.SOUTH));
                level.setBlock(at.offset(-3, 0, -1), Blocks.SCULK_SENSOR.defaultBlockState(), 3);
                level.setBlock(at.offset(3, 0, -2), Blocks.SCULK_SHRIEKER.defaultBlockState(), 3);
                level.setBlock(at.offset(-3, 0, 1), Blocks.SCULK_CATALYST.defaultBlockState(), 3);
                // The noise: a note block, struck by a redstone block beside it going on and off (see below).
                level.setBlock(at.offset(-3, 0, 2), Blocks.NOTE_BLOCK.defaultBlockState(), 3);
                // Two more Warden sheep, in the listening pen in front of the dish.
                for (double[] p : new double[][]{{-1.0, 2.5}, {0.6, 3.6}}) {
                    Sheep listener = Vanilla.SHEEP.create(level, EntitySpawnReason.COMMAND);
                    listener.snapTo(at.getX() + 0.5 + p[0], at.getY(), at.getZ() + p[1], 180, 0);
                    listener.setNoAi(true);
                    SheepInfusionEvents.setInfusion(listener, new SheepInfusion(Optional.of(BarelyFunctionalContraptions.id("warden")), 9, 0));
                    level.addFreshEntity(listener);
                }
                Sheep sheep = Vanilla.SHEEP.create(level, EntitySpawnReason.COMMAND);
                sheep.snapTo(at.getX() + 2.9, at.getY(), at.getZ() + 1.0, 150, 0);
                sheep.setYHeadRot(150);
                sheep.setYBodyRot(150);
                sheep.setNoAi(true);
                SheepInfusionEvents.setInfusion(sheep, new SheepInfusion(Optional.of(BarelyFunctionalContraptions.id("warden")), 9, 0));
                level.addFreshEntity(sheep);
            });
            case 70 -> setHudHidden(mc, true);
            case 80 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 180 8", origin.getX() + 0.5, origin.getY() + 0.8, origin.getZ() + 1.0));
            case 110 -> shot(mc, "wip_echo_chamber_front");
            case 112 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 147 29", origin.getX() + 5.0, origin.getY() + 4.5, origin.getZ() + 2.0));
            case 140 -> shot(mc, "wip_echo_chamber_above");
            case 142 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f -33 17", origin.getX() - 4.0, origin.getY() + 2.5, origin.getZ() - 12.0));
            case 170 -> shot(mc, "wip_echo_chamber_back");
            case 172 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 0 5", origin.getX() + 0.5, origin.getY() - 0.2, origin.getZ() - 9.0));
            case 200 -> shot(mc, "wip_echo_chamber_back_close");
            // Then it runs: a note block beside the pen, struck once a second by a redstone block going on and off.
            case 210 -> {
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 150 30", origin.getX() + 4.5, origin.getY() + 2.5, origin.getZ() + 3.5));
                server.execute(() -> {
                    var be = echoChamber(server);
                    if (be != null) be.setShowsArea(true);
                });
            }
            case 215 -> setHudHidden(mc, false);
            // Nothing takes its power here, so its buffer is long full: empty it to see it listening.
            case 460 -> server.execute(() -> {
                var be = echoChamber(server);
                if (be != null) be.emptyBuffer();
            });
            case 450 -> command(server, "gamemode creative @a"); // spectators can't open machine windows
            case 464 -> shot(mc, "wip_echo_chamber_listening");
            case 466 -> openEchoWindow(server);
            case 474 -> McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4); // park the cursor in a corner
            case 478 -> shot(mc, "wip_echo_chamber_gui");
            case 481 -> McClient.setScreen(mc, null);
            // Then far too loud for too long: it shrieks, and the player (in survival, so it counts) gets Darkness.
            case 484 -> command(server, "gamemode survival @a");
            case 488 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 155 12", origin.getX() + 3.5, origin.getY() + 0.0, origin.getZ() + 2.5));
            case 490 -> server.execute(() -> {
                var be = echoChamber(server);
                if (be != null) {
                    be.hearSteadily(7);
                    be.setMeters(0, com.jax3.barelyfunctionalcontraptions.config.ModConfigs.getInt(
                            com.jax3.barelyfunctionalcontraptions.config.ModConfigs.SERVER.echoShriekTicks) - 2);
                }
            });
            case 530 -> McClient.clearChat(mc);
            case 546 -> shot(mc, "wip_echo_chamber_shriek");
            case 548 -> openEchoWindow(server);
            case 554 -> McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4);
            case 560 -> shot(mc, "wip_echo_chamber_gui_shriek");
            // Jade on its dish once the Darkness has worn off, then its JEI page and its recipe.
            case 562 -> McClient.setScreen(mc, null);
            case 570 -> command(server, "gamemode creative @a");
            case 575 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 180 -4", origin.getX() + 0.5, origin.getY() + 0.0, origin.getZ() - 1.0));
            case 720 -> shot(mc, "wip_echo_chamber_jade");
            case 722 -> {
                if (net.neoforged.fml.ModList.get().isLoaded("jei")) com.jax3.barelyfunctionalcontraptions.compat.jei.JeiDevHook.showEcho();
            }
            case 730 -> McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4);
            case 745 -> shot(mc, "wip_echo_chamber_jei");
            case 747 -> {
                if (net.neoforged.fml.ModList.get().isLoaded("jei")) {
                    com.jax3.barelyfunctionalcontraptions.compat.jei.JeiDevHook.show(new ItemStack(ModItems.ECHO_CHAMBER.get()), true);
                }
            }
            case 755 -> McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4);
            case 770 -> shot(mc, "wip_echo_chamber_jei_recipe");
            // Its chapter in the Contraptions Manual (Power, Late Game), and the WIP tab without it.
            case 772 -> McClient.setScreen(mc, new GuideScreen());
            case 776 -> { if (McClient.screen(mc) instanceof GuideScreen guide) guide.openChapter("Echo Chamber"); }
            case 780 -> McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4);
            case 790 -> shot(mc, "106_guide_echo_chamber");
            case 792 -> { if (McClient.screen(mc) instanceof GuideScreen guide) guide.openChapter("Work in Progress"); }
            case 804 -> shot(mc, "106_guide_wip");
            case 810 -> mc.stop();
            default -> {}
        }
        if (tick >= 80 && tick < 480 && tick % 10 == 0) {
            server.execute(() -> {
                ServerLevel level = server.overworld();
                BlockPos switchAt = origin.offset(-4, 0, -2);
                boolean on = level.getBlockState(switchAt).is(Blocks.REDSTONE_BLOCK);
                level.setBlockAndUpdate(switchAt, on ? Blocks.AIR.defaultBlockState() : Blocks.REDSTONE_BLOCK.defaultBlockState());
            });
        }
    }

    /**
     * A Static Generator on grass with four Copper Combs round it (fresh, exposed, weathered and waxed, oxidised) and five
     * sheep at them, two of them Copper sheep: from the front at an angle, its dome close up, its window charging, and
     * then overcharged (its buffer full and its dome sparking): {@code -PharnessScene=static_generator}.
     */
    static void staticGeneratorTick(Minecraft mc, MinecraftServer server) {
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
                for (BlockPos p : BlockPos.betweenClosed(origin.offset(-6, -1, -10), origin.offset(6, -1, 3))) level.setBlock(p, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
                var gen = ModBlocks.STATIC_GENERATOR.get().defaultBlockState().setValue(com.jax3.barelyfunctionalcontraptions.block.StaticGeneratorBlock.FACING, Direction.SOUTH);
                level.setBlock(g, gen, 3);
                level.setBlock(g.above(), gen.setValue(com.jax3.barelyfunctionalcontraptions.block.StaticGeneratorBlock.HALF,
                        net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER), 3);
                var comb = ModBlocks.COPPER_COMB.get().defaultBlockState();
                var age = com.jax3.barelyfunctionalcontraptions.block.CopperCombBlock.AGE;
                level.setBlock(g.offset(-2, 0, 1), comb, 3);
                level.setBlock(g.offset(2, 0, 1), comb.setValue(age, 1), 3);
                level.setBlock(g.offset(-2, 0, -1), comb.setValue(age, 2).setValue(com.jax3.barelyfunctionalcontraptions.block.CopperCombBlock.WAXED, true), 3);
                level.setBlock(g.offset(2, 0, -1), comb.setValue(age, 3), 3);
                String[] kinds = {"copper", "iron", "copper", "iron", "redstone"};
                double[][] spots = {{-1.2, 1.9}, {1.2, 1.9}, {-1.3, -0.4}, {1.3, -0.4}, {-1.7, 2.4}};
                for (int i = 0; i < kinds.length; i++) {
                    Sheep sheep = Vanilla.SHEEP.create(level, EntitySpawnReason.COMMAND);
                    sheep.snapTo(g.getX() + 0.5 + spots[i][0], g.getY(), g.getZ() + 0.5 + spots[i][1], i % 2 == 0 ? 90 : 270, 0);
                    sheep.setNoAi(true);
                    SheepInfusionEvents.setInfusion(sheep, new SheepInfusion(Optional.of(BarelyFunctionalContraptions.id(kinds[i])), 9, 0));
                    level.addFreshEntity(sheep);
                }
                if (level.getBlockEntity(g) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.StaticGeneratorBlockEntity be) be.setShowsArea(true);
            });
            case 70 -> setHudHidden(mc, true);
            case 80 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 150 30", origin.getX() + 3.5, origin.getY() + 2.4, origin.getZ() + 0.5));
            case 140 -> shot(mc, "107_static_generator");
            case 142 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 180 10", origin.getX() + 0.5, origin.getY() + 0.6, origin.getZ() - 1.6));
            case 170 -> shot(mc, "107_static_generator_close");
            case 172 -> command(server, "gamemode creative @a"); // spectators can't open machine windows
            case 182 -> openStaticWindow(server, at);
            case 190 -> McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4);
            case 196 -> shot(mc, "107_static_generator_gui");
            case 198 -> McClient.setScreen(mc, null);
            // Overcharged: its buffer full and its dome brimming, so it sparks and would shock anyone stepping in.
            case 200 -> server.execute(() -> {
                if (server.overworld().getBlockEntity(at) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.StaticGeneratorBlockEntity be) {
                    be.fillBuffer();
                    be.setCharge(com.jax3.barelyfunctionalcontraptions.blockentity.StaticGeneratorBlockEntity.domeCapacity());
                }
            });
            case 201 -> command(server, "gamemode spectator @a");
            case 202 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 150 30", origin.getX() + 3.5, origin.getY() + 2.4, origin.getZ() + 0.5));
            case 228 -> command(server, "gamemode creative @a");
            case 226 -> shot(mc, "107_static_generator_overcharged");
            case 232 -> openStaticWindow(server, at);
            case 240 -> McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4);
            case 246 -> shot(mc, "107_static_generator_gui_overcharged");
            // Its chapter in the Contraptions Manual (Power, Mid Game).
            case 248 -> McClient.setScreen(mc, null);
            case 250 -> McClient.setScreen(mc, new GuideScreen());
            case 254 -> { if (McClient.screen(mc) instanceof GuideScreen guide) guide.openChapter("Static Generator"); }
            case 258 -> McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4);
            case 266 -> shot(mc, "107_guide_static_generator");
            // Jade on its dome from just outside the pen, its JEI page and recipe, then a shock for the advancement.
            case 268 -> { McClient.setScreen(mc, null); setHudHidden(mc, false); }
            case 270 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 180 8", origin.getX() + 0.5, origin.getY() + 0.0, origin.getZ() - 0.4));
            case 290 -> shot(mc, "107_static_generator_jade");
            case 292 -> {
                if (net.neoforged.fml.ModList.get().isLoaded("jei")) com.jax3.barelyfunctionalcontraptions.compat.jei.JeiDevHook.showStatic();
            }
            case 300 -> McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4);
            case 312 -> shot(mc, "107_static_generator_jei");
            case 314 -> {
                if (net.neoforged.fml.ModList.get().isLoaded("jei")) {
                    com.jax3.barelyfunctionalcontraptions.compat.jei.JeiDevHook.show(new ItemStack(ModItems.STATIC_GENERATOR.get()), true);
                }
            }
            case 322 -> McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4);
            case 332 -> shot(mc, "107_static_generator_jei_recipe");
            case 334 -> McClient.setScreen(mc, null);
            case 336 -> command(server, "gamemode survival @a");
            // Into the overcharged pen: the next arc throws the player back out, which earns "Shocking!".
            case 340 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 180 0", origin.getX() + 0.5, origin.getY() + 0.0, origin.getZ() - 2.5));
            case 410 -> shot(mc, "107_static_generator_shock");
            case 412 -> server.execute(() -> BarelyFunctionalContraptions.LOGGER.warn("SHOCK player at {}, Shocking! {}", server.getPlayerList().getPlayers().getFirst().position(),
                    com.jax3.barelyfunctionalcontraptions.registry.ModAdvancements.isDone(server.getPlayerList().getPlayers().getFirst(),
                            com.jax3.barelyfunctionalcontraptions.registry.ModAdvancements.STATIC_SHOCK)));
            case 418 -> mc.stop();
            default -> {}
        }
    }

    static void openStaticWindow(MinecraftServer server, BlockPos at) {
        server.execute(() -> {
            if (server.overworld().getBlockEntity(at) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.StaticGeneratorBlockEntity be) {
                server.getPlayerList().getPlayers().getFirst().openMenu(be, be.getBlockPos());
            }
        });
    }

    /** Opens the scene's Echo Chamber's window for the player, as a right-click does. */
    static void openEchoWindow(MinecraftServer server) {
        server.execute(() -> {
            var be = echoChamber(server);
            if (be != null) server.getPlayerList().getPlayers().getFirst().openMenu(be, be.getBlockPos());
        });
    }

    /** The Echo Chamber the scene built: its middle block is one behind the front, which faces south. */
    static com.jax3.barelyfunctionalcontraptions.blockentity.@org.jspecify.annotations.Nullable EchoChamberBlockEntity echoChamber(MinecraftServer server) {
        return server.overworld().getBlockEntity(origin.offset(0, 0, -5)) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.EchoChamberBlockEntity be ? be : null;
    }

    static void powerBlocksScene(MinecraftServer server) {
        ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
        ServerLevel level = player.level();
        origin = player.blockPosition();
        for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false", "gamerule advance_time false", "gamerule advance_weather false"}) {
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
        }
        BlockPos o = origin;
        for (BlockPos p : BlockPos.betweenClosed(o.offset(-8, 0, -10), o.offset(8, 6, 4))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        for (BlockPos p : BlockPos.betweenClosed(o.offset(-8, -1, -10), o.offset(8, -1, 4))) level.setBlock(p, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
        var panel = ModBlocks.GLOW_PANEL.get().defaultBlockState();
        // Left: a 3x2 field of panels in the open. Right: three panels in a stone shelter, lit by a Glow Ink sheep on the middle one.
        for (int x = -6; x <= -4; x++) for (int z = -6; z <= -5; z++) level.setBlock(o.offset(x, 0, z), panel, 3);
        for (int x = 3; x <= 5; x++) {
            level.setBlock(o.offset(x, 0, -6), panel, 3);
            level.setBlock(o.offset(x, 3, -6), Blocks.STONE_BRICK_SLAB.defaultBlockState(), 3);
        }
        infusedWorldSheep(level, o.offset(4, 1, -6), "glow_ink", 0, true);
        // Middle: Glow Panel -> Energy Meter -> Hume Energy Cube, and a Creative Generator -> meter -> cube for a big number.
        level.setBlock(o.offset(-1, 0, -3), panel, 3);
        level.setBlock(o.offset(0, 0, -3), ModBlocks.ENERGY_METER.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.block.EnergyMeterBlock.FACING, Direction.EAST)
                .setValue(com.jax3.barelyfunctionalcontraptions.block.EnergyMeterBlock.SCREEN, Direction.SOUTH), 3);
        level.setBlock(o.offset(1, 0, -3), ModBlocks.HUME_ENERGY_CUBE.get().defaultBlockState(), 3);
        level.setBlock(o.offset(-1, 0, -5), ModBlocks.CREATIVE_GENERATOR.get().defaultBlockState(), 3);
        level.setBlock(o.offset(0, 0, -5), ModBlocks.ENERGY_METER.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.block.EnergyMeterBlock.FACING, Direction.EAST)
                .setValue(com.jax3.barelyfunctionalcontraptions.block.EnergyMeterBlock.SCREEN, Direction.SOUTH), 3);
        level.setBlock(o.offset(1, 0, -5), ModBlocks.HUME_ENERGY_CUBE.get().defaultBlockState(), 3);
        level.setBlock(o.offset(2, 0, -5), ModBlocks.HUME_ENERGY_CUBE.get().defaultBlockState(), 3);
        // Front left: a chest -> Item Pipes -> a chest, the first side set to Pull (orange plug), the last to Push (green).
        level.setBlock(o.offset(-5, 0, -1), Blocks.CHEST.defaultBlockState(), 3);
        if (level.getBlockEntity(o.offset(-5, 0, -1)) instanceof net.minecraft.world.Container chest) chest.setItem(0, new ItemStack(Items.IRON_INGOT, 64));
        level.setBlock(o.offset(-1, 0, -1), Blocks.CHEST.defaultBlockState(), 3);
        var pipeBlock = ModBlocks.ITEM_PIPE.get();
        for (int x = -4; x <= -2; x++) {
            level.setBlock(o.offset(x, 0, -1), pipeBlock.withConnections(pipeBlock.defaultBlockState(), level, o.offset(x, 0, -1)), 3);
        }
        setSide(level, o.offset(-4, 0, -1), Direction.WEST, com.jax3.barelyfunctionalcontraptions.blockentity.PipeSide.Mode.PULL);
        setSide(level, o.offset(-2, 0, -1), Direction.EAST, com.jax3.barelyfunctionalcontraptions.blockentity.PipeSide.Mode.PUSH);
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 30", o.getX() + 0.5, o.getY() + 2, o.getZ() + 3.5));
    }

    /**
     * The Mycelial Generator (idle and running) beside the Creative Generator, after their new fronts in 1.5.30.
     * Ticks are frozen so the running one keeps its lit model without fuel; the textures still animate. Then the
     * machine row of the main scene (14_machine_fronts), with ticks running again so its fuelled machines start.
     */
    static void generatorFrontsTick(Minecraft mc, MinecraftServer server) {
        switch (tick) {
            case 60 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                ServerLevel level = player.level();
                origin = player.blockPosition();
                for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false", "gamerule advance_time false", "gamemode spectator @a", "tick freeze"}) {
                    server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
                }
                BlockPos o = origin;
                for (BlockPos p : BlockPos.betweenClosed(o.offset(-8, 0, -8), o.offset(8, 5, 4))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                for (BlockPos p : BlockPos.betweenClosed(o.offset(-8, -1, -8), o.offset(8, -1, 4))) level.setBlock(p, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
                var gen = com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.MYCELIAL_GENERATOR.get().defaultBlockState()
                        .setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING, net.minecraft.core.Direction.SOUTH);
                level.setBlock(o.offset(-2, 0, -3), gen, 2);
                level.setBlock(o.offset(0, 0, -3), gen.setValue(com.jax3.barelyfunctionalcontraptions.block.MycelialGeneratorBlock.ACTIVE, true), 2);
                level.setBlock(o.offset(2, 0, -3), ModBlocks.CREATIVE_GENERATOR.get().defaultBlockState(), 2);
            });
            case 70 -> setHudHidden(mc, true);
            case 80 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %.1f %.1f 180 25", origin.getX() + 0.5, origin.getY() + 0.9, origin.getZ() + 1.2));
            case 130 -> shot(mc, "125_generator_fronts");
            case 190 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                command(server, "gamemode survival @a");
                var inv = player.getInventory();
                inv.clearContent();
                inv.setItem(0, new net.minecraft.world.item.ItemStack(com.jax3.barelyfunctionalcontraptions.registry.ModItems.MYCELIAL_GENERATOR.get()));
                inv.setItem(1, new net.minecraft.world.item.ItemStack(ModBlocks.CREATIVE_GENERATOR.get()));
                inv.setSelectedSlot(4);
            });
            case 200 -> mc.execute(() -> McClient.setScreen(mc, new InventoryScreen(mc.player)));
            case 210 -> McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4);
            case 225 -> shot(mc, "125_generator_fronts_inventory");
            // Then the generator, separator and shears, idle and running, for the reference's "Machine fronts".
            case 235 -> {
                McClient.setScreen(mc, null);
                setHudHidden(mc, true);
                command(server, "gamemode spectator @a");
                command(server, "tick unfreeze");
                server.execute(() -> machineRow(server));
            }
            case 300 -> shot(mc, "14_machine_fronts");
            case 310 -> mc.stop();
            default -> {}
        }
    }
}
