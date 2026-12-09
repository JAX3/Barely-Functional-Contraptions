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
import static com.jax3.barelyfunctionalcontraptions.client.harness.SheepScenes.*;
import static com.jax3.barelyfunctionalcontraptions.client.harness.PowerScenes.*;
import static com.jax3.barelyfunctionalcontraptions.client.harness.MachineScenes.*;
import static com.jax3.barelyfunctionalcontraptions.client.harness.UiScenes.*;

/** Harness scenes that build, extend, survey and tour the test world. Dev only, like {@link DevScreenshotHarness}. */
final class WorldScenes {
    private WorldScenes() {}


    /**
     * Adds new scenes to the test world, each in a free cell of its square platform (see {@link #SQUARE_SCENES}; name,
     * column, row), then puts the player back where they were, drains the generators that should be saved empty, and
     * saves: {@code -PharnessScene=extend_world -PharnessWorld="BFC Test World"}. With no scenes listed it only drains.
     */
    static final Object[][] EXTRA_SCENES = {
            // Rows 0 to 5 are full: up to (1, 5) by the moved scenes, (2, 5) by the Grass Seeder, (3, 5) by the Herd
            // Counter and (4, 5) by the Machine Status Panel. Row 6, added by extendPlatform: (0, 6) the Wool-Lined Crates
            // (built by an earlier run, as "crates"), (1, 6) the Fleece Trawler (as "fleece trawler"), (2, 6) the upgrade
            // cards (as "upgrades"), (3, 6) the Hume Field Generator (as "hume field"). An earlier run also cabled the old
            // wireless-power scene ("cable the wireless scene") and put the Hume Field Generators on the Machine Status
            // Panel ("hume field on the panel"), and built (4, 6), the Implosion Chamber ("implosion chamber"), and an
            // Energy sheep beside the Hume Field Generator's cubes in (3, 6) ("energy sheep"), the platform being full.
            // Each of those runs also laid the seventh row's floor again (extendPlatform didn't check it was done),
            // wiping what its scenes had set into the floor; it checks now. Then the whole seventh row was rebuilt
            // ("crates", "fleece trawler", "upgrades", "hume field", "implosion chamber", "energy sheep"). Now: the
            // Explosive Wool left lying round the Implosion Chamber from before it caught its own, swept up.
            // Then sheep for the two generators that had none: Dragon sheep in the Zero Point beams of (4, 0) and (3, 1),
            // and Sculk sheep steadying the first Hume Field Generator in (3, 6).
            {"zero point dragons", 4, 0},
            {"zero point dragons", 3, 1},
            {"hume field sculk", 3, 6},
            // Then the Glow Lamp was removed (Glow Ink sheep light the panels instead): a Glow Ink sheep went where each
            // lamp lit a panel. Then the Wool Burner, Powered Furnace and three of the four Woollen Armour pieces were
            // cut: the two cells that showed the machines were cleared, the armour stands relabelled, the missing
            // machines taken off the status panel, and the Hume Field cell rebuilt (its Wool Packer stands in for the
            // furnace) with its Energy sheep (its packer too) and Sculk sheep. (The one-off steps that patched the saved
            // world after each removal are gone from here; the saved world has them, and git history has the code.)
            {"hume field", 3, 6},
            {"energy sheep", 3, 6},
            {"hume field sculk", 3, 6},
            // Then attraction moved into the Sheep Attractor: fit one to every machine that used to call its sheep.
            {"fit sheep attractors", 2, 3},
            // Then the Magnet sheep: one beside the two Explosive sheep lit by hand in the Implosion Chamber's cell, to
            // sweep up the wool they pop off (run on its own with -PharnessExtendOnly="magnet sheep").
            {"magnet sheep", 4, 6},
            // Then the Woollen Boots were cut (and the Muffled effect with them): the armour stands' cell was cleared.
            // Then the Tidal Basin went into (0, 3), the Wool Burners' old cell (run on its own with
            // -PharnessExtendOnly="tidal basin").
            {"tidal basin", 0, 3},
    };

    /**
     * The scenes extend_world runs: all of {@link #EXTRA_SCENES}, or with {@code -PharnessExtendOnly=<name>} only the
     * ones of that name (so a new scene can be added without building the older ones again).
     */
    static Object[][] extraScenes() {
        String only = System.getProperty("barelyfunctionalcontraptions.screenshotHarness.extendOnly");
        if (only == null || only.isBlank()) return EXTRA_SCENES;
        return java.util.Arrays.stream(EXTRA_SCENES).filter(scene -> only.equals(scene[0])).toArray(Object[][]::new);
    }
    /** Rows of cells on the platform now: the seventh was added south of the first six, for the crates. */
    static final int PLATFORM_ROWS = 7;

    /**
     * Grows the square platform south by a row of cells (from {@link #SQUARE_SIDE} deep to {@link #PLATFORM_ROWS} rows):
     * the old south rim becomes floor, the cell lines carry on, a new rim goes round, and the spawn moves to the new south
     * edge. Run again it changes nothing.
     */
    static void extendPlatform(MinecraftServer server) {
        ServerLevel level = server.overworld();
        int south = SQUARE_Z + GRID_Z + PLATFORM_ROWS * CELL_D + 3; // the new rim: three blocks past the last cell line, as before
        // Already extended (its new rim is there): leave the floor alone. Laying it again would wipe out everything the
        // seventh row's scenes set into the floor (chests, hoppers, the Implosion Chamber's grass...).
        boolean done = level.getBlockState(new BlockPos(SQUARE_X + SQUARE_SIDE / 2, 34, south)).is(Blocks.POLISHED_DEEPSLATE);
        for (int x = SQUARE_X; x < SQUARE_X + SQUARE_SIDE && !done; x++) {
            for (int z = SQUARE_Z + SQUARE_SIDE - 4; z <= south; z++) {
                boolean rim = x == SQUARE_X || x == SQUARE_X + SQUARE_SIDE - 1 || z == south;
                int gx = x - SQUARE_X - GRID_X, gz = z - SQUARE_Z - GRID_Z;
                boolean line = (gx >= 0 && gx <= 5 * CELL_W && gx % CELL_W == 0 && gz >= 0 && gz <= PLATFORM_ROWS * CELL_D)
                        || (gz >= 0 && gz <= PLATFORM_ROWS * CELL_D && gz % CELL_D == 0 && gx >= 0 && gx <= 5 * CELL_W);
                level.setBlock(new BlockPos(x, 34, z), (rim ? Blocks.POLISHED_DEEPSLATE : line ? Blocks.STONE_BRICKS : Blocks.SMOOTH_STONE).defaultBlockState(), 2);
            }
        }
        int sx = SQUARE_X + SQUARE_SIDE / 2;
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), String.format(java.util.Locale.ROOT, "setworldspawn %d 35 %d", sx, south - 2));
        extendReturn = new net.minecraft.world.phys.Vec3(sx + 0.5, 35, south - 1.5);
        extendYaw = 180;
        extendPitch = 10;
        BarelyFunctionalContraptions.LOGGER.info("EXTEND platform to z {}; spawn {} 35 {}", south, sx, south - 2);
    }

    /**
     * The Wool-Lined Crates' cell (0, 6): a storeroom wall of fourteen crates in two rows, each lined its own colour
     * (cobblestone grey, wood brown, wheat yellow, iron locked, two packed with bales, one bulging); in front, a chest
     * and hopper overfilling a full crate of redstone, so it bursts now and then, beside one strapped shut that never does.
     * The Machine Status Panel (cell 4, 5) is linked to the overfilled one.
     */
    static void crateWorldScene(MinecraftServer server) {
        ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
        ServerLevel level = player.level();
        origin = player.blockPosition();
        for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false"}) {
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
        }
        BlockPos o = origin, g = o.offset(0, 0, -3);
        for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, new net.minecraft.world.phys.AABB(g).inflate(10, 6, 9),
                e -> e instanceof net.minecraft.world.entity.Display.TextDisplay || e instanceof net.minecraft.world.entity.item.ItemEntity)) e.discard();
        for (BlockPos p : BlockPos.betweenClosed(g.offset(-9, 0, -7), g.offset(9, 6, 6))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        // (An earlier build's chests and hoppers spill what they held as they go.)
        for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, new net.minecraft.world.phys.AABB(g).inflate(12, 8, 12),
                e -> e instanceof net.minecraft.world.entity.item.ItemEntity)) e.discard();
        // A spruce floor for the storeroom.
        for (BlockPos p : BlockPos.betweenClosed(g.offset(-6, -1, -5), g.offset(6, -1, 3))) level.setBlock(p, Blocks.SPRUCE_PLANKS.defaultBlockState(), 2);
        Object[][] wall = {
                {Items.COBBLESTONE, "GRAY", 1287, false, 0}, {Items.OAK_LOG, "BROWN", 1950, false, 0}, {Items.WHEAT, "YELLOW", 640, false, 0},
                {Items.IRON_INGOT, "WHITE", 412, true, 0}, {Items.REDSTONE, "RED", 3000, false, 2}, {Items.LAPIS_LAZULI, "BLUE", 255, false, 0},
                {Items.EMERALD, "LIME", 37, true, 0},
                {Items.COAL, "BLACK", 1024, false, 0}, {Items.COPPER_INGOT, "ORANGE", 733, false, 0}, {Items.GOLD_INGOT, "YELLOW", 96, true, 0},
                {Items.DIAMOND, "CYAN", 18, true, 0}, {Items.STRING, "WHITE", 5120, false, 4}, {Items.BONE_MEAL, "LIGHT_GRAY", 820, false, 0},
                {Items.GLASS, "LIGHT_BLUE", 300, false, 0},
        };
        for (int i = 0; i < wall.length; i++) {
            BlockPos at = g.offset(-3 + i % 7, i / 7, -4);
            placeCrate(level, at, null, false,
                    new com.jax3.barelyfunctionalcontraptions.blockentity.CrateContents(new ItemStack((net.minecraft.world.item.Item) wall[i][0]),
                            (Integer) wall[i][2], (Boolean) wall[i][3], (Integer) wall[i][4]));
        }
        // In front: a chest and hopper pushing redstone at a full crate (it bursts now and then), and the same at a
        // strapped crate of cobblestone (it never does).
        BlockPos burst = g.offset(-4, 0, 1), strapped = g.offset(4, 0, 1);
        placeCrate(level, burst, null, false,
                new com.jax3.barelyfunctionalcontraptions.blockentity.CrateContents(new ItemStack(Items.REDSTONE), 2048, false, 0));
        placeCrate(level, strapped, null, true,
                new com.jax3.barelyfunctionalcontraptions.blockentity.CrateContents(new ItemStack(Items.COBBLESTONE), 2048, true, 0));
        for (BlockPos crate : new BlockPos[]{burst, strapped}) {
            net.minecraft.world.item.Item fill = crate == burst ? Items.REDSTONE : Items.COBBLESTONE;
            level.setBlock(crate.above(), Blocks.HOPPER.defaultBlockState().setValue(net.minecraft.world.level.block.HopperBlock.FACING, Direction.DOWN), 3);
            level.setBlock(crate.above(2), Blocks.CHEST.defaultBlockState(), 3);
            if (level.getBlockEntity(crate.above(2)) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity chest) {
                for (int s = 0; s < chest.getContainerSize(); s++) chest.setItem(s, new ItemStack(fill, 64));
            }
        }
        // On top of the wall: a Crate Controller (the wall's crates join it by touch) beside an empty crate, fed by a
        // hopper under a chest of things that go in the wall's crates (and bread, which goes in the empty one).
        BlockPos controller = g.offset(0, 2, -4);
        level.setBlock(controller, ModBlocks.CRATE_CONTROLLER.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.block.CrateControllerBlock.FACING, Direction.SOUTH), 3);
        placeCrate(level, controller.east(), null, false, com.jax3.barelyfunctionalcontraptions.blockentity.CrateContents.EMPTY);
        level.setBlock(controller.above(), Blocks.HOPPER.defaultBlockState().setValue(net.minecraft.world.level.block.HopperBlock.FACING, Direction.DOWN), 3);
        level.setBlock(controller.above(2), Blocks.CHEST.defaultBlockState(), 3);
        if (level.getBlockEntity(controller.above(2)) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity feed) {
            net.minecraft.world.item.Item[] fill = {Items.COBBLESTONE, Items.BREAD, Items.COAL, Items.WHEAT, Items.BREAD, Items.COBBLESTONE, Items.COAL,
                    Items.WHEAT, Items.GLASS, Items.COBBLESTONE};
            for (int s = 0; s < fill.length; s++) feed.setItem(s, new ItemStack(fill[s], s == 0 ? 16 : 64));
        }
        if (level.getBlockEntity(controller) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.CrateControllerBlockEntity c) {
            c.refresh(level);
            BarelyFunctionalContraptions.LOGGER.info("EXTEND crates: the controller has {} crates", c.crateCount());
        }
        label(server, g.above(6).relative(Direction.NORTH, 4), "Wool-Lined Crates and a Crate Controller", "gold");
        label(server, burst.above(3), "Overfilled: bursts", "red");
        label(server, strapped.above(3), "Strapped: never bursts", "gray");
        // The status panel shows the overfilled one.
        BlockPos panelMaster = new BlockPos(128, 37, 152);
        if (level.getBlockEntity(panelMaster) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.StatusPanelBlockEntity panel) {
            var result = panel.links().contains(burst) ? null : panel.toggleLink(level, burst);
            var store = panel.links().contains(controller) ? null : panel.toggleLink(level, controller);
            BarelyFunctionalContraptions.LOGGER.info("EXTEND crates: linked the overfilled crate to the status panel: {}, and the controller: {}", result, store);
        }
        BarelyFunctionalContraptions.LOGGER.info("EXTEND crates built round {}", g);
    }
    /**
     * The Tidal Basin's cell (0, 3): a full pool (7 by 7, 4 deep, its surface level with the platform) sunk through the
     * platform in a prismarine-brick basin, fenced so its four Tide sheep stay in; the basin on the pool's south rim
     * facing it, an Energy Meter beside it into two Hume Energy Cubes. The Machine Status Panel (cell 4, 5) is linked to it.
     */
    static void tidalBasinWorldScene(MinecraftServer server) {
        ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
        ServerLevel level = player.level();
        origin = player.blockPosition();
        for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false"}) {
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
        }
        BlockPos g = origin.offset(0, 0, -3); // the basin
        for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, new net.minecraft.world.phys.AABB(g).inflate(10, 8, 10),
                e -> e instanceof net.minecraft.world.entity.Display.TextDisplay || e instanceof net.minecraft.world.entity.item.ItemEntity || e instanceof Sheep)) e.discard();
        for (BlockPos p : BlockPos.betweenClosed(g.offset(-8, 0, -10), g.offset(8, 6, 4))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        for (BlockPos p : BlockPos.betweenClosed(g.offset(-8, -1, -10), g.offset(8, -1, 4))) level.setBlock(p, Blocks.SMOOTH_STONE.defaultBlockState(), 2);
        for (BlockPos p : BlockPos.betweenClosed(g.offset(-4, -4, -8), g.offset(4, 0, 0))) {
            boolean inside = p.getX() > g.getX() - 4 && p.getX() < g.getX() + 4 && p.getZ() > g.getZ() - 8 && p.getZ() < g.getZ() && p.getY() > g.getY() - 4;
            level.setBlock(p, (inside ? Blocks.WATER : Blocks.PRISMARINE_BRICKS).defaultBlockState(), 2);
        }
        level.setBlock(g, ModBlocks.TIDAL_BASIN.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.block.TidalBasinBlock.FACING, Direction.NORTH), 3);
        // Beside it, on the platform: an Energy Meter from its east face into two cubes.
        level.setBlock(g.east(), ModBlocks.ENERGY_METER.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.block.EnergyMeterBlock.SCREEN, Direction.SOUTH), 3);
        level.setBlock(g.east(2), ModBlocks.HUME_ENERGY_CUBE.get().defaultBlockState(), 3);
        level.setBlock(g.east(3), ModBlocks.HUME_ENERGY_CUBE.get().defaultBlockState(), 3);
        // A fence round the rim (not over the basin and its meter), so the sheep can't climb out.
        for (BlockPos p : BlockPos.betweenClosed(g.offset(-4, 1, -8), g.offset(4, 1, -1))) {
            if (p.getX() == g.getX() - 4 || p.getX() == g.getX() + 4 || p.getZ() == g.getZ() - 8 || p.getZ() == g.getZ() - 1) {
                level.setBlock(p, Blocks.PRISMARINE_WALL.defaultBlockState(), 2);
            }
        }
        for (BlockPos p : BlockPos.betweenClosed(g.offset(-4, 1, -8), g.offset(4, 1, -1))) {
            net.minecraft.world.level.block.state.BlockState wall = level.getBlockState(p);
            if (wall.is(Blocks.PRISMARINE_WALL)) level.setBlock(p, net.minecraft.world.level.block.Block.updateFromNeighbourShapes(wall, level, p), 2);
        }
        for (int i = 0; i < 4; i++) {
            Sheep sh = Vanilla.SHEEP.create(level, EntitySpawnReason.COMMAND);
            sh.snapTo(g.getX() - 1.5 + (i % 2) * 3, g.getY() - 1.5, g.getZ() - 2.5 - (i / 2) * 3, 90, 0);
            SheepInfusionEvents.setInfusion(sh, new SheepInfusion(Optional.of(BarelyFunctionalContraptions.id("tide")), 9, 0));
            sh.setPersistenceRequired();
            level.addFreshEntity(sh);
        }
        label(server, g.above(4).relative(Direction.NORTH, 4), "Tidal Basin and four Tide sheep", "aqua");
        BlockPos panelMaster = new BlockPos(128, 37, 152);
        if (level.getBlockEntity(panelMaster) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.StatusPanelBlockEntity panel) {
            var result = panel.links().contains(g) ? null : panel.toggleLink(level, g);
            BarelyFunctionalContraptions.LOGGER.info("EXTEND tidal basin: linked to the status panel: {}", result);
        }
        BarelyFunctionalContraptions.LOGGER.info("EXTEND tidal basin built at {}", g);
    }

    /**
     * The Fleece Trawler's cell (1, 6): a full pool (7 by 7, 4 deep, its surface level with the platform) sunk through
     * the platform in a dark prismarine basin, fenced so its three Tide sheep stay in; the trawler on the basin's south
     * rim facing it, with a stack of Iron Wool as its lure, and a hopper under it emptying the catch into a chest set in
     * the floor. The Machine Status Panel (cell 4, 5) is linked to it.
     */
    static void trawlerWorldScene(MinecraftServer server) {
        ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
        ServerLevel level = player.level();
        origin = player.blockPosition();
        for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false"}) {
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
        }
        BlockPos g = origin.offset(0, 0, -3); // the trawler
        for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, new net.minecraft.world.phys.AABB(g).inflate(10, 8, 10),
                e -> e instanceof net.minecraft.world.entity.Display.TextDisplay || e instanceof net.minecraft.world.entity.item.ItemEntity || e instanceof Sheep)) e.discard();
        for (BlockPos p : BlockPos.betweenClosed(g.offset(-8, 0, -10), g.offset(8, 6, 4))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        for (BlockPos p : BlockPos.betweenClosed(g.offset(-8, -1, -10), g.offset(8, -1, 4))) level.setBlock(p, Blocks.SMOOTH_STONE.defaultBlockState(), 2);
        // The basin: dark prismarine from a block under the platform up to its top, round a pool four deep.
        for (BlockPos p : BlockPos.betweenClosed(g.offset(-4, -4, -8), g.offset(4, 0, 0))) {
            boolean inside = p.getX() > g.getX() - 4 && p.getX() < g.getX() + 4 && p.getZ() > g.getZ() - 8 && p.getZ() < g.getZ() && p.getY() > g.getY() - 4;
            level.setBlock(p, (inside ? Blocks.WATER : Blocks.DARK_PRISMARINE).defaultBlockState(), 2);
        }
        level.setBlock(g, ModBlocks.FLEECE_TRAWLER.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.block.FleeceTrawlerBlock.FACING, Direction.NORTH), 3);
        if (level.getBlockEntity(g) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.FleeceTrawlerBlockEntity t) {
            t.addLure(com.jax3.barelyfunctionalcontraptions.item.ResourceWoolItem.create(BarelyFunctionalContraptions.id("iron"), 16));
        }
        // Under it, a hopper into a chest in the floor.
        level.setBlock(g.below(), Blocks.HOPPER.defaultBlockState().setValue(net.minecraft.world.level.block.HopperBlock.FACING, Direction.SOUTH), 3);
        level.setBlock(g.below().south(), Blocks.CHEST.defaultBlockState().setValue(net.minecraft.world.level.block.ChestBlock.FACING, Direction.SOUTH), 3);
        // A fence round the rim (over the trawler too), so the sheep can't climb out.
        for (BlockPos p : BlockPos.betweenClosed(g.offset(-4, 1, -8), g.offset(4, 1, 0))) {
            if (p.getX() == g.getX() - 4 || p.getX() == g.getX() + 4 || p.getZ() == g.getZ() - 8 || p.getZ() == g.getZ()) {
                level.setBlock(p, Blocks.SPRUCE_FENCE.defaultBlockState(), 2);
            }
        }
        for (BlockPos p : BlockPos.betweenClosed(g.offset(-4, 1, -8), g.offset(4, 1, 0))) {
            net.minecraft.world.level.block.state.BlockState fence = level.getBlockState(p);
            if (fence.is(Blocks.SPRUCE_FENCE)) level.setBlock(p, net.minecraft.world.level.block.Block.updateFromNeighbourShapes(fence, level, p), 2);
        }
        for (int i = 0; i < 3; i++) {
            Sheep sh = Vanilla.SHEEP.create(level, EntitySpawnReason.COMMAND);
            sh.snapTo(g.getX() - 1.5 + i * 2, g.getY() - 1.5, g.getZ() - 3.5 - (i == 1 ? 2 : 0), 90, 0);
            SheepInfusionEvents.setInfusion(sh, new SheepInfusion(Optional.of(BarelyFunctionalContraptions.id("tide")), 9, 0));
            sh.setPersistenceRequired();
            level.addFreshEntity(sh);
        }
        label(server, g.above(4).relative(Direction.NORTH, 4), "Fleece Trawler and three Tide sheep", "aqua");
        label(server, g.below().south().above(2), "Its catch", "gray");
        BlockPos panelMaster = new BlockPos(128, 37, 152);
        if (level.getBlockEntity(panelMaster) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.StatusPanelBlockEntity panel) {
            var result = panel.links().contains(g) ? null : panel.toggleLink(level, g);
            BarelyFunctionalContraptions.LOGGER.info("EXTEND trawler: linked to the status panel: {}", result);
        }
        BarelyFunctionalContraptions.LOGGER.info("EXTEND trawler built at {}", g);
    }

    /**
     * The upgrade cards' cell (2, 6): three Mechanical Separators side by side, facing the spawn, each with a Creative
     * Generator behind it, a chest of Iron Wool feeding it through a hopper and a chest set in the floor under it taking
     * its outputs: one plain, one with a Speed card, one with an Efficiency card. The Speed one gets through its wool
     * first, the Efficiency one last (but on less power).
     */
    static void upgradeWorldScene(MinecraftServer server) {
        ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
        ServerLevel level = player.level();
        origin = player.blockPosition();
        BlockPos g = origin.offset(0, 0, -3);
        for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, new net.minecraft.world.phys.AABB(g).inflate(10, 8, 10),
                e -> e instanceof net.minecraft.world.entity.Display.TextDisplay || e instanceof net.minecraft.world.entity.item.ItemEntity)) e.discard();
        for (BlockPos p : BlockPos.betweenClosed(g.offset(-8, 0, -6), g.offset(8, 6, 5))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        for (BlockPos p : BlockPos.betweenClosed(g.offset(-8, -1, -6), g.offset(8, -1, 5))) level.setBlock(p, Blocks.SMOOTH_STONE.defaultBlockState(), 2);
        for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, new net.minecraft.world.phys.AABB(g).inflate(12, 8, 12),
                e -> e instanceof net.minecraft.world.entity.item.ItemEntity)) e.discard();
        Object[][] row = {{-4, null, "No cards"}, {0, ModItems.SPEED_UPGRADE.get(), "Speed Upgrade"}, {4, ModItems.EFFICIENCY_UPGRADE.get(), "Efficiency Upgrade"}};
        for (Object[] r : row) {
            BlockPos at = g.offset((Integer) r[0], 0, 0);
            level.setBlock(at, ModBlocks.MECHANICAL_SEPARATOR.get().defaultBlockState().setValue(MechanicalSeparatorBlock.FACING, Direction.SOUTH), 3);
            level.setBlock(at.north(), ModBlocks.CREATIVE_GENERATOR.get().defaultBlockState(), 3);
            level.setBlock(at.above(), Blocks.HOPPER.defaultBlockState().setValue(net.minecraft.world.level.block.HopperBlock.FACING, Direction.DOWN), 3);
            level.setBlock(at.above(2), Blocks.CHEST.defaultBlockState(), 3);
            level.setBlock(at.below(), Blocks.CHEST.defaultBlockState().setValue(net.minecraft.world.level.block.ChestBlock.FACING, Direction.SOUTH), 3);
            if (level.getBlockEntity(at.above(2)) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity feed) {
                for (int i = 0; i < 9; i++) feed.setItem(i, ResourceWoolItem.create(BarelyFunctionalContraptions.id("iron"), 64));
            }
            if (r[1] != null && level.getBlockEntity(at) instanceof MechanicalSeparatorBlockEntity be) {
                be.upgrades().setItem(0, new ItemStack((net.minecraft.world.item.Item) r[1]));
            }
            label(server, at.above(4), (String) r[2], r[1] == null ? "gray" : "aqua");
        }
        label(server, g.above(6).north(2), "Upgrade cards: the same Iron Wool, three ways", "gold");
        BarelyFunctionalContraptions.LOGGER.info("EXTEND upgrades built round {}", g);
    }

    /** The test world's offsets of its three Hume Field Generators' cores from the cell's middle (see {@link #humeFieldWorldScene}). */
    static final int[] HUME_WORLD_X = {-6, -1, 5};

    /**
     * Three Hume Field Generators showing their three states: one with two Hume Energy Cubes against it (delivering all
     * it makes), one with only a Wool Packer against it (wasting what the furnace can't take, and everything once
     * it's full), and one on its own (all of it lost).
     */
    static void humeFieldWorldScene(MinecraftServer server) {
        ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
        ServerLevel level = player.level();
        origin = player.blockPosition();
        BlockPos g = origin.offset(0, 0, -3);
        for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, new net.minecraft.world.phys.AABB(g).inflate(12, 8, 12),
                e -> e instanceof net.minecraft.world.entity.Display.TextDisplay || e instanceof net.minecraft.world.entity.item.ItemEntity)) e.discard();
        for (BlockPos p : BlockPos.betweenClosed(g.offset(-9, 0, -6), g.offset(9, 6, 5))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        for (BlockPos p : BlockPos.betweenClosed(g.offset(-9, -1, -6), g.offset(9, -1, 5))) level.setBlock(p, Blocks.SMOOTH_STONE.defaultBlockState(), 2);
        // A rebuild empties the old chests and furnace onto the floor: clear that away too.
        for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, new net.minecraft.world.phys.AABB(g).inflate(12, 8, 12),
                e -> e instanceof net.minecraft.world.entity.item.ItemEntity)) e.discard();
        var block = ModBlocks.HUME_FIELD_GENERATOR.get();
        String[][] labels = {{"Delivering: cubes catch it all", "green"}, {"Wasting: the furnace uses a little", "gold"},
                {"Alone: all of it lost", "red"}};
        for (int k = 0; k < HUME_WORLD_X.length; k++) {
            BlockPos core = g.offset(HUME_WORLD_X[k], 0, -1);
            for (int part = 0; part < 4; part++) {
                for (int layer = 0; layer < 3; layer++) {
                    level.setBlock(core.offset(part & 1, layer, part >> 1), block.defaultBlockState()
                            .setValue(com.jax3.barelyfunctionalcontraptions.block.HumeFieldGeneratorBlock.PART, part)
                            .setValue(com.jax3.barelyfunctionalcontraptions.block.HumeFieldGeneratorBlock.LAYER, layer), 3);
                }
            }
            label(server, core.offset(1, k == 1 ? 4 : 3, 2), labels[k][0], labels[k][1]); // the middle one higher, clear of its neighbours
        }
        // Delivering: two Hume Energy Cubes, joined, against the first one's west side.
        BlockPos first = g.offset(HUME_WORLD_X[0], 0, -1);
        level.setBlock(first.west(), ModBlocks.HUME_ENERGY_CUBE.get().defaultBlockState(), 3);
        level.setBlock(first.west().above(), ModBlocks.HUME_ENERGY_CUBE.get().defaultBlockState(), 3);
        // Wasting: a Wool Packer against the second one's east side, packing Iron Wool from a chest above into bales in a
        // chest under the floor. It takes only the little it uses each tick; the rest is lost.
        BlockPos furnace = g.offset(HUME_WORLD_X[1], 0, -1).east(2);
        level.setBlock(furnace, ModBlocks.WOOL_PACKER.get().defaultBlockState(), 3);
        level.setBlock(furnace.above(), Blocks.HOPPER.defaultBlockState().setValue(net.minecraft.world.level.block.HopperBlock.FACING, Direction.DOWN), 3);
        level.setBlock(furnace.above(2), Blocks.CHEST.defaultBlockState(), 3);
        level.setBlock(furnace.below(), Blocks.HOPPER.defaultBlockState().setValue(net.minecraft.world.level.block.HopperBlock.FACING, Direction.DOWN), 3);
        level.setBlock(furnace.below(2), Blocks.CHEST.defaultBlockState(), 3);
        if (level.getBlockEntity(furnace.above(2)) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity feed) {
            for (int i = 0; i < feed.getContainerSize(); i++) feed.setItem(i, ResourceWoolItem.create(BarelyFunctionalContraptions.id("iron"), 64));
        }
        label(server, g.above(7).north(3), "Hume Field Generator: random power, no buffer", "light_purple");
        label(server, g.above(6).north(3), "A new amount every second", "yellow");
        linkHumeFieldToPanel(server);
        BarelyFunctionalContraptions.LOGGER.info("EXTEND hume field built round {}", g);
    }

    /**
     * The Implosion Chamber in a fenced 5x5 grass pen with three Explosive sheep, cracking Cobblestone from a chest above
     * it (through a hopper) into Sand in a chest under the floor (through a hopper below it), powered by a Creative
     * Generator beside it; on the Machine Status Panel. And two Explosive sheep on their own outside it, to light by hand.
     */
    static void implosionWorldScene(MinecraftServer server) {
        ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
        ServerLevel level = player.level();
        origin = player.blockPosition();
        BlockPos g = origin.offset(0, 0, -3);
        for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, new net.minecraft.world.phys.AABB(g).inflate(12, 8, 12),
                e -> e instanceof net.minecraft.world.entity.Display.TextDisplay || e instanceof net.minecraft.world.entity.item.ItemEntity
                        || e instanceof net.minecraft.world.entity.animal.sheep.Sheep)) e.discard();
        for (BlockPos p : BlockPos.betweenClosed(g.offset(-9, 0, -6), g.offset(9, 6, 5))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        for (BlockPos p : BlockPos.betweenClosed(g.offset(-9, -1, -6), g.offset(9, -1, 5))) level.setBlock(p, Blocks.SMOOTH_STONE.defaultBlockState(), 2);
        // A rebuild empties the old chests (and drops the old item frame) onto the floor: clear that away too.
        for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, new net.minecraft.world.phys.AABB(g).inflate(12, 8, 12),
                e -> e instanceof net.minecraft.world.entity.item.ItemEntity || e instanceof net.minecraft.world.entity.decoration.ItemFrame)) e.discard();
        BlockPos chamber = g.offset(-3, 0, -1);
        // Its pen: grass, fenced at 3 out, so the 5x5 inside is exactly its pen.
        for (BlockPos p : BlockPos.betweenClosed(chamber.offset(-3, -1, -3), chamber.offset(3, -1, 3))) level.setBlock(p, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
        for (int i = -3; i <= 3; i++) {
            for (BlockPos f : new BlockPos[]{chamber.offset(i, 0, -3), chamber.offset(i, 0, 3), chamber.offset(-3, 0, i), chamber.offset(3, 0, i)}) {
                level.setBlock(f, Blocks.OAK_FENCE.defaultBlockState(), 3);
            }
        }
        level.setBlock(chamber, ModBlocks.IMPLOSION_CHAMBER.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.block.ImplosionChamberBlock.FACING, Direction.SOUTH), 3);
        level.setBlock(chamber.east(), ModBlocks.CREATIVE_GENERATOR.get().defaultBlockState(), 3);
        // Cobblestone in from a chest above; Sand out through a hopper below into a chest under the floor.
        level.setBlock(chamber.above(), Blocks.HOPPER.defaultBlockState().setValue(net.minecraft.world.level.block.HopperBlock.FACING, Direction.DOWN), 3);
        level.setBlock(chamber.above(2), Blocks.CHEST.defaultBlockState(), 3);
        level.setBlock(chamber.below(), Blocks.HOPPER.defaultBlockState().setValue(net.minecraft.world.level.block.HopperBlock.FACING, Direction.DOWN), 3);
        level.setBlock(chamber.below(2), Blocks.CHEST.defaultBlockState(), 3);
        if (level.getBlockEntity(chamber.above(2)) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity feed) {
            for (int i = 0; i < feed.getContainerSize(); i++) feed.setItem(i, new ItemStack(Items.COBBLESTONE, 64));
        }
        var explosive = BarelyFunctionalContraptions.id("explosive");
        int uses = com.jax3.barelyfunctionalcontraptions.resource.SheepResourceRegistry.server().byId(explosive).orElseThrow().effectiveInfusionUses();
        double[][] spots = {{-2.0, -1.5}, {1.5, 1.5}, {-1.5, 2.0}, {7.5, 0.5}, {9.5, 0.5}};
        for (double[] sp : spots) {
            var sheep = Vanilla.SHEEP.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            sheep.snapTo(chamber.getX() + 0.5 + sp[0], chamber.getY(), chamber.getZ() + 0.5 + sp[1], level.getRandom().nextFloat() * 360, 0);
            sheep.setPersistenceRequired();
            if (sp[0] > 5) sheep.setNoAi(true); // the two outside the pen stand still, to be lit by hand
            level.addFreshEntity(sheep);
            com.jax3.barelyfunctionalcontraptions.entity.SheepInfusionEvents.setInfusion(sheep,
                    com.jax3.barelyfunctionalcontraptions.entity.SheepInfusion.NONE.withResource(explosive, uses));
        }
        // A flint and steel on a pedestal for lighting the two outside by hand.
        BlockPos pedestal = chamber.offset(8, 0, 3);
        level.setBlock(pedestal, Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), 3);
        var frame = new net.minecraft.world.entity.decoration.ItemFrame(level, pedestal.above(), Direction.UP);
        frame.setItem(new ItemStack(Items.FLINT_AND_STEEL));
        level.addFreshEntity(frame);
        label(server, chamber.above(4), "Implosion Chamber: Cobblestone to Gravel to Sand", "gold");
        label(server, chamber.above(3), "Its Explosive sheep's blasts do the cracking", "yellow");
        label(server, chamber.offset(8, 2, 1), "Explosive sheep: light one with flint and steel", "red");
        label(server, chamber.offset(8, 1, 1), "It pops its fleece off, breaking nothing", "gray");
        BlockPos panelMaster = new BlockPos(128, 37, 152);
        if (level.getBlockEntity(panelMaster) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.StatusPanelBlockEntity panel
                && !panel.links().contains(chamber)) {
            BarelyFunctionalContraptions.LOGGER.info("EXTEND implosion chamber at {} linked to the status panel: {}", chamber, panel.toggleLink(level, chamber));
        }
        BarelyFunctionalContraptions.LOGGER.info("EXTEND implosion chamber built at {}", chamber);
    }

    /**
     * An Energy sheep in a little fenced pen beside the first Hume Field Generator's two cubes (cell (3, 6), west end),
     * so the generator fills the cubes, the sheep drains them, and it powers a Wool Packer a few blocks south of it,
     * wirelessly, smelting Cobblestone from a chest above into a chest in the floor. Added to the cell without
     * rebuilding it; the furnace is more than 8 blocks from the other generators' blocks, so their states don't change.
     */
    /**
     * The Implosion Chamber's cell (4, 6): a Magnet sheep standing between the two Explosive sheep that are lit by hand,
     * east of the pen, to sweep up the wool they pop off, with a label. Run again it replaces the sheep and label.
     */
    static void magnetSheepWorldScene(MinecraftServer server) {
        ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
        ServerLevel level = player.level();
        origin = player.blockPosition();
        BlockPos chamber = origin.offset(0, 0, -3).offset(-3, 0, -1); // as implosionWorldScene places it
        BlockPos spot = chamber.offset(9, 0, -2);
        var magnet = BarelyFunctionalContraptions.id("magnet");
        for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, new net.minecraft.world.phys.AABB(spot).inflate(2, 3, 2),
                e -> e instanceof net.minecraft.world.entity.Display.TextDisplay
                        || (e instanceof net.minecraft.world.entity.animal.sheep.Sheep sh && com.jax3.barelyfunctionalcontraptions.entity.MagnetSheep.isMagnetSheep(sh)))) e.discard();
        int uses = com.jax3.barelyfunctionalcontraptions.resource.SheepResourceRegistry.server().byId(magnet).orElseThrow().effectiveInfusionUses();
        var sheep = Vanilla.SHEEP.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        sheep.snapTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, 180, 0); // facing south, towards the Explosive sheep
        sheep.setPersistenceRequired();
        sheep.setNoAi(true); // stays put between them, like they do
        level.addFreshEntity(sheep);
        com.jax3.barelyfunctionalcontraptions.entity.SheepInfusionEvents.setInfusion(sheep,
                com.jax3.barelyfunctionalcontraptions.entity.SheepInfusion.NONE.withResource(magnet, uses));
        // A block above the Explosive sheep's labels, three blocks south, so they don't overlap.
        for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, new net.minecraft.world.phys.AABB(spot).inflate(0.5, 6, 0.5),
                e -> e instanceof net.minecraft.world.entity.Display.TextDisplay)) e.discard();
        label(server, spot.above(4), "Magnet sheep: sweeps up the wool they pop off", "aqua");
        label(server, spot.above(3), "Shear it to get it all back. Full, its poles flip", "gray");
        BarelyFunctionalContraptions.LOGGER.info("EXTEND magnet sheep at {}, {} from the Explosive sheep at {} and {}", sheep.position(),
                String.format(java.util.Locale.ROOT, "%.1f", sheep.position().distanceTo(net.minecraft.world.phys.Vec3.atBottomCenterOf(chamber).add(7.5, 0, 0.5))),
                chamber.offset(8, 0, 1), chamber.offset(10, 0, 1));
    }

    static void energySheepWorldScene(MinecraftServer server) {
        ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
        ServerLevel level = player.level();
        origin = player.blockPosition();
        BlockPos g = origin.offset(0, 0, -3);
        BlockPos cubes = g.offset(HUME_WORLD_X[0], 0, -1).west(); // the lower of its two cubes
        BlockPos pen = cubes.offset(-2, 0, 0);                    // the middle of the pen, two west of the cubes
        for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, new net.minecraft.world.phys.AABB(pen).inflate(3, 4, 8),
                e -> e instanceof net.minecraft.world.entity.animal.sheep.Sheep || e instanceof net.minecraft.world.entity.item.ItemEntity)) e.discard();
        // A 1x3 pen (north-south) between fences, and the furnace's spot south of it.
        for (BlockPos p : BlockPos.betweenClosed(pen.offset(-1, 0, -2), pen.offset(1, 3, 2))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        for (int dz = -2; dz <= 2; dz++) {
            for (int dx : new int[]{-1, 1}) level.setBlock(pen.offset(dx, 0, dz), Blocks.OAK_FENCE.defaultBlockState(), 3);
        }
        level.setBlock(pen.north(2), Blocks.OAK_FENCE.defaultBlockState(), 3);
        level.setBlock(pen.south(2), Blocks.OAK_FENCE.defaultBlockState(), 3);
        for (BlockPos p : BlockPos.betweenClosed(pen.offset(-1, 0, -2), pen.offset(1, 0, 2))) {
            level.setBlock(p, level.getBlockState(p).getBlock().defaultBlockState(), 3); // let the fences join up
        }
        var energy = BarelyFunctionalContraptions.id("energy");
        int uses = com.jax3.barelyfunctionalcontraptions.resource.SheepResourceRegistry.server().byId(energy).orElseThrow().effectiveInfusionUses();
        var sheep = Vanilla.SHEEP.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        sheep.snapTo(pen.getX() + 0.5, pen.getY(), pen.getZ() + 0.5, 90, 0);
        sheep.setPersistenceRequired();
        level.addFreshEntity(sheep);
        com.jax3.barelyfunctionalcontraptions.entity.SheepInfusionEvents.setInfusion(sheep,
                com.jax3.barelyfunctionalcontraptions.entity.SheepInfusion.NONE.withResource(energy, uses));
        // Its Wool Packer: four south of the pen, fed Iron Wool from a chest above, packing bales into a chest in the floor.
        BlockPos furnace = pen.south(5);
        for (BlockPos p : BlockPos.betweenClosed(furnace.offset(-1, 0, -1), furnace.offset(1, 3, 1))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        level.setBlock(furnace, ModBlocks.WOOL_PACKER.get().defaultBlockState(), 3);
        level.setBlock(furnace.above(), Blocks.HOPPER.defaultBlockState().setValue(net.minecraft.world.level.block.HopperBlock.FACING, Direction.DOWN), 3);
        level.setBlock(furnace.above(2), Blocks.CHEST.defaultBlockState(), 3);
        level.setBlock(furnace.below(), Blocks.HOPPER.defaultBlockState().setValue(net.minecraft.world.level.block.HopperBlock.FACING, Direction.DOWN), 3);
        level.setBlock(furnace.below(2), Blocks.CHEST.defaultBlockState(), 3);
        if (level.getBlockEntity(furnace.above(2)) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity feed) {
            for (int i = 0; i < feed.getContainerSize(); i++) feed.setItem(i, ResourceWoolItem.create(BarelyFunctionalContraptions.id("iron"), 64));
        }
        label(server, furnace.above(4), "Energy sheep: drains the cubes,", "yellow");
        label(server, furnace.above(3), "powers this packer wirelessly", "yellow");
        BarelyFunctionalContraptions.LOGGER.info("EXTEND energy sheep at {} by the cubes at {}, its furnace at {}", pen, cubes, furnace);
    }

    /**
     * Dragon sheep in the Zero Point beams of the cell round the player: for each linked lead module (pointing up, south
     * or east), one Dragon sheep in the beam where there's room (the beam catches it and shuttles it) (air, with something to stand on; for an
     * upright beam, just above the floor module). They're kept still (no AI) so they stay in the beam.
     */
    static void zeroPointDragonScene(MinecraftServer server) {
        ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
        ServerLevel level = player.level();
        origin = player.blockPosition();
        var area = new net.minecraft.world.phys.AABB(origin).inflate(14, 10, 14);
        for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, area,
                e -> com.jax3.barelyfunctionalcontraptions.blockentity.ZeroPointEnergyModuleBlockEntity.isDragonSheep(e))) e.discard();
        int placed = 0;
        for (BlockPos p : BlockPos.betweenClosed(origin.offset(-14, -4, -14), origin.offset(14, 10, 14))) {
            if (!(level.getBlockEntity(p) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.ZeroPointEnergyModuleBlockEntity zpe)) continue;
            Direction facing = level.getBlockState(p).getValue(com.jax3.barelyfunctionalcontraptions.block.ZeroPointEnergyModuleBlock.FACING);
            int distance = zpe.getLinkDistance();
            if (distance <= 0 || !com.jax3.barelyfunctionalcontraptions.blockentity.ZeroPointEnergyModuleBlockEntity.isLead(facing)) continue;
            BlockPos lead = p.immutable();
            int here = 0;
            for (int i = 1; i < distance && here < 1; i++) {
                BlockPos at = lead.relative(facing, i);
                boolean upright = facing == Direction.UP;
                if (upright && i > 1) break; // one on the floor module; the rest of an upright beam is in the air
                if (!level.getBlockState(at).isAir() || level.getBlockState(at.above()).canOcclude()) continue;
                if (!upright && i == 1) continue; // not right against the emitter
                if (!upright && !level.getBlockState(at.below()).isFaceSturdy(level, at.below(), Direction.UP)) {
                    // A beam a block above the floor: stand the sheep on a purpur block, up into it.
                    BlockPos step = at.below();
                    if (!level.getBlockState(step).isAir() || !level.getBlockState(step.below()).isFaceSturdy(level, step.below(), Direction.UP)) continue;
                    level.setBlock(step, Blocks.PURPUR_BLOCK.defaultBlockState(), 3);
                }
                infusedWorldSheep(level, at, "dragon", facing.toYRot(), true);
                here++;
                i++; // leave a block between them
            }
            placed += here;
            BarelyFunctionalContraptions.LOGGER.info("EXTEND zero point pair at {} facing {} gap {}: {} Dragon sheep", lead, facing, distance - 1, here);
            if (here > 0) label(server, lead.relative(facing, distance / 2).above(upLabel(facing)), "The beam shuttles its Dragon sheep", "light_purple");
        }
        BarelyFunctionalContraptions.LOGGER.info("EXTEND zero point dragons: {} placed round {}", placed, origin);
    }

    /** How far above a beam's middle its Dragon sheep label goes: clear of an upright beam's side, over a sideways one. */
    static int upLabel(Direction facing) {
        return facing == Direction.UP ? 0 : 2;
    }

    /**
     * Three Sculk sheep in a little fenced pen against the north side of the first Hume Field Generator (cell (3, 6),
     * the one its cubes catch everything from), steadying its field so its window shows a narrower range.
     */
    static void humeFieldSculkScene(MinecraftServer server) {
        ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
        ServerLevel level = player.level();
        origin = player.blockPosition();
        BlockPos core = origin.offset(0, 0, -3).offset(HUME_WORLD_X[0], 0, -1); // its north-west bottom block
        // The pen: fences from one west of it to one east of it, three blocks north, inside 2 wide and 2 deep.
        BlockPos nw = core.offset(-1, 0, -4), se = core.offset(2, 0, -1);
        for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, net.minecraft.world.phys.AABB.encapsulatingFullBlocks(nw, se).inflate(1, 3, 1),
                e -> com.jax3.barelyfunctionalcontraptions.blockentity.HumeFieldGeneratorBlockEntity.isSculkSheep(e))) e.discard();
        for (BlockPos p : BlockPos.betweenClosed(nw, se.above(2))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        for (BlockPos p : BlockPos.betweenClosed(nw, se)) {
            boolean edge = p.getX() == nw.getX() || p.getX() == se.getX() || p.getZ() == nw.getZ() || p.getZ() == se.getZ();
            if (edge) level.setBlock(p, Blocks.OAK_FENCE.defaultBlockState(), 3);
        }
        for (BlockPos p : BlockPos.betweenClosed(nw, se)) level.setBlock(p, level.getBlockState(p).getBlock().defaultBlockState(), 3); // join the fences
        BlockPos inside = core.offset(0, 0, -3);
        infusedWorldSheep(level, inside, "warden", 180, false);
        infusedWorldSheep(level, inside.east(), "warden", 180, false);
        infusedWorldSheep(level, inside.south(), "warden", 180, false);
        label(server, core.offset(1, 3, -3), "Sculk sheep steady its field", "aqua");
        BarelyFunctionalContraptions.LOGGER.info("EXTEND hume field sculk sheep at {} for the generator at {}", inside, core);
    }

    /**
     * The three generator reworks: a sideways Zero Point pair with a 10-block gap catching a Dragon sheep that walks in
     * and shuttling it (shots as it goes, then the module's window); a vertical pair shuttling one up and down; the Hume
     * Field Generator with four Sculk sheep, its window; JEI's Mycelial fuel page for Brown Mushroom Wool:
     * {@code -PharnessScene=reworks}.
     */
    static void reworksTick(Minecraft mc, MinecraftServer server) {
        if (tick == 40) server.execute(() -> {
            ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
            ServerLevel level = player.level();
            origin = player.blockPosition();
            for (String c : new String[]{"time set noon", "gamemode creative @a", "gamerule doDaylightCycle false"}) command(server, c);
            for (BlockPos p : BlockPos.betweenClosed(origin.offset(-6, 0, -20), origin.offset(20, 12, 4))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
            for (BlockPos p : BlockPos.betweenClosed(origin.offset(-6, -1, -20), origin.offset(20, -1, 4))) level.setBlock(p, Blocks.SMOOTH_STONE.defaultBlockState(), 2);
            // Sideways: west module at x 0, east at x 11, a block above the floor so the beam runs through a sheep's body.
            var zpe = ModBlocks.ZERO_POINT_ENERGY_MODULE.get().defaultBlockState();
            var facing = com.jax3.barelyfunctionalcontraptions.block.ZeroPointEnergyModuleBlock.FACING;
            BlockPos w = origin.offset(0, 0, -8), e = origin.offset(11, 0, -8);
            level.setBlock(w.below(), Blocks.POLISHED_DEEPSLATE.defaultBlockState(), 3);
            level.setBlock(w, zpe.setValue(facing, Direction.EAST), 3);
            level.setBlock(e, zpe.setValue(facing, Direction.WEST), 3);
            infusedWorldSheep(level, origin.offset(3, 0, -8), "dragon", 90, false); // walks into the beam: it catches it
            // Vertical: floor module and one 6 above.
            BlockPos f = origin.offset(15, 0, -8);
            level.setBlock(f, zpe.setValue(facing, Direction.UP), 3);
            level.setBlock(f.above(6), Blocks.POLISHED_DEEPSLATE.defaultBlockState(), 3);
            level.setBlock(f.above(5), zpe.setValue(facing, Direction.DOWN), 3);
            infusedWorldSheep(level, f.above(), "dragon", 0, true);
            // Hume Field Generator with four Sculk sheep, a cube to take its power.
            BlockPos hume = origin.offset(-4, 0, -14);
            for (int part = 0; part < 4; part++)
                for (int layer = 0; layer < 3; layer++)
                    level.setBlock(hume.offset(part & 1, layer, part >> 1), ModBlocks.HUME_FIELD_GENERATOR.get().defaultBlockState()
                            .setValue(com.jax3.barelyfunctionalcontraptions.block.HumeFieldGeneratorBlock.PART, part)
                            .setValue(com.jax3.barelyfunctionalcontraptions.block.HumeFieldGeneratorBlock.LAYER, layer), 3);
            level.setBlock(hume.west(), ModBlocks.HUME_ENERGY_CUBE.get().defaultBlockState(), 3);
            for (int k = 0; k < 4; k++) infusedWorldSheep(level, hume.offset(-1 + k, 0, 3), "warden", 180, true);
            label(server, w.above(2).east(5), "walks into the beam", "light_purple");
        });
        switch (tick) {
            case 60 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 20", origin.getX() + 7.5, origin.getY() + 2, origin.getZ() + 2.5));
            case 120, 160, 200 -> { McClient.clearChat(mc); shot(mc, "zpe_shuttle_" + tick); logZpe(server); }
            case 205 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 30", origin.getX() + 0.5, origin.getY(), origin.getZ() - 5.5));
            case 210 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                BlockPos w = origin.offset(0, 0, -8);
                if (player.level().getBlockEntity(w) instanceof net.minecraft.world.MenuProvider be) player.openMenu(be, w);
            });
            case 230 -> { McClient.clearChat(mc); shot(mc, "zpe_window"); }
            case 235 -> { McClient.setScreen(mc, null); server.execute(() -> server.getPlayerList().getPlayers().getFirst().closeContainer()); }
            case 240 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 0", origin.getX() + 15.5, origin.getY() + 2, origin.getZ() - 1.5));
            case 280, 300 -> { McClient.clearChat(mc); shot(mc, "zpe_vertical_" + tick); logZpe(server); }
            case 305 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 30", origin.getX() - 3.0, origin.getY(), origin.getZ() - 8.5));
            case 310 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                BlockPos hume = origin.offset(-4, 0, -14);
                if (player.level().getBlockEntity(hume) instanceof net.minecraft.world.MenuProvider be) player.openMenu(be, hume);
            });
            case 340 -> { McClient.clearChat(mc); shot(mc, "hume_window"); }
            case 345 -> {
                McClient.setScreen(mc, null);
                server.execute(() -> server.getPlayerList().getPlayers().getFirst().closeContainer());
            }
            case 355 -> {
                if (net.neoforged.fml.ModList.get().isLoaded("jei")) {
                    boolean shown = com.jax3.barelyfunctionalcontraptions.compat.jei.JeiDevHook.show(
                            com.jax3.barelyfunctionalcontraptions.item.ResourceWoolItem.create(BarelyFunctionalContraptions.id("brown_mushroom"), 1), false);
                    BarelyFunctionalContraptions.LOGGER.warn("REWORK jei shown {}", shown);
                }
            }
            case 380 -> shot(mc, "mycelial_wool_fuel");
            case 390 -> mc.stop();
            default -> {}
        }
    }

    static void logZpe(MinecraftServer server) {
        server.execute(() -> {
            ServerLevel level = server.overworld();
            for (BlockPos p : new BlockPos[]{origin.offset(0, 0, -8), origin.offset(15, 0, -8)}) {
                if (!(level.getBlockEntity(p) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.ZeroPointEnergyModuleBlockEntity be)) continue;
                var sheep = be.heldSheep();
                BarelyFunctionalContraptions.LOGGER.warn("REWORK zpe {}: gap {}, holding {}, {} FE/t, sheep at {}", p, be.getLinkDistance() - 1, be.isHolding(),
                        be.getPairOutput(), sheep == null ? "-" : sheep.position());
            }
            for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.animal.sheep.Sheep.class, new net.minecraft.world.phys.AABB(origin).inflate(30),
                    com.jax3.barelyfunctionalcontraptions.blockentity.ZeroPointEnergyModuleBlockEntity::isDragonSheep))
                BarelyFunctionalContraptions.LOGGER.warn("REWORK dragon at {} (origin {}) noAi {} noGravity {}", e.position(), origin, e.isNoAi(), e.isNoGravity());
        });
    }

    /**
     * Fits a Sheep Attractor to every machine on the platform that calls its sheep back (they used to do it on their
     * own): on its top if that's free, else on the first free side.
     */
    static void fitSheepAttractors(MinecraftServer server) {
        ServerLevel level = server.overworld();
        var block = ModBlocks.SHEEP_ATTRACTOR.get();
        int fitted = 0;
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 33, 24), new BlockPos(146, 40, 192))) {
            var be = level.getBlockEntity(p);
            if (!(be instanceof com.jax3.barelyfunctionalcontraptions.blockentity.BlazeFurnaceBlockEntity || be instanceof com.jax3.barelyfunctionalcontraptions.blockentity.ChillerBlockEntity
                    || be instanceof com.jax3.barelyfunctionalcontraptions.blockentity.StaticGeneratorBlockEntity
                    || be instanceof com.jax3.barelyfunctionalcontraptions.blockentity.ThermalReactionChamberBlockEntity
                    || be instanceof com.jax3.barelyfunctionalcontraptions.blockentity.EchoChamberBlockEntity)) continue;
            BlockPos machine = p.immutable();
            if (com.jax3.barelyfunctionalcontraptions.block.SheepAttractorBlock.fitted(level, machine)) continue;
            // Every block of the machine (the Echo Chamber has 27), the top ones first.
            var kind = level.getBlockState(machine).getBlock();
            java.util.List<BlockPos> parts = new java.util.ArrayList<>();
            for (BlockPos q : BlockPos.betweenClosed(machine.offset(-2, 0, -2), machine.offset(2, 2, 2))) if (level.getBlockState(q).is(kind)) parts.add(q.immutable());
            parts.sort(java.util.Comparator.comparingInt((BlockPos q) -> -q.getY()));
            fit:
            for (Direction face : new Direction[]{Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
                for (BlockPos part : parts) {
                    if (!level.getBlockState(part.relative(face)).isAir()) continue;
                    level.setBlock(part.relative(face), block.defaultBlockState()
                            .setValue(com.jax3.barelyfunctionalcontraptions.block.SheepAttractorBlock.FACING, face), 3);
                    if (!com.jax3.barelyfunctionalcontraptions.block.SheepAttractorBlock.fitted(level, machine)) {
                        level.setBlock(part.relative(face), Blocks.AIR.defaultBlockState(), 3); // another machine's block of the same kind
                        continue;
                    }
                    fitted++;
                    BarelyFunctionalContraptions.LOGGER.info("EXTEND sheep attractor on the {} at {} ({} of {})", kind.getName().getString(), machine, face, part);
                    break fit;
                }
            }
        }
        BarelyFunctionalContraptions.LOGGER.info("EXTEND fitted {} sheep attractors", fitted);
    }

    /** Links the test world's three Hume Field Generators (cell (3, 6)) to its Machine Status Panel, if they aren't yet. */
    static void linkHumeFieldToPanel(MinecraftServer server) {
        ServerLevel level = server.getPlayerList().getPlayers().getFirst().level();
        BlockPos panelMaster = new BlockPos(128, 37, 152);
        if (!(level.getBlockEntity(panelMaster) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.StatusPanelBlockEntity panel)) return;
        for (int dx : HUME_WORLD_X) {
            BlockPos core = new BlockPos(101 + dx, 35, 176);
            var result = panel.links().contains(core) ? null : panel.toggleLink(level, core);
            BarelyFunctionalContraptions.LOGGER.info("EXTEND hume field at {} linked to the status panel: {}", core, result);
        }
    }

    /**
     * The Grass Seeder for the test world: one in the middle of a fenced 5x5 pen of grass eaten into patches of dirt,
     * with a gate at the front, 64 Bone Meal, Trim on, its area outlined, and four plain sheep free to wander and graze. Automatic
     * Shears in the back fence (powered by a Creative Generator behind them) shear the sheep that wander in front of
     * them, and the Seeder gets them grazing and regrowing their wool: the pen runs itself.
     */
    static void seederWorldScene(MinecraftServer server) {
        ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
        ServerLevel level = player.level();
        origin = player.blockPosition();
        for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false"}) {
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
        }
        BlockPos o = origin, g = o.offset(0, 0, -3);
        // (Built again over an earlier copy: its sheep and label go first.)
        for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, new net.minecraft.world.phys.AABB(g).inflate(7, 6, 7),
                e -> e instanceof Sheep || e instanceof net.minecraft.world.entity.Display.TextDisplay)) e.discard();
        for (BlockPos p : BlockPos.betweenClosed(g.offset(-6, 0, -6), g.offset(6, 6, 6))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        var rnd = new java.util.Random(8);
        for (BlockPos p : BlockPos.betweenClosed(g.offset(-6, -1, -6), g.offset(6, -1, 6))) {
            boolean inPen = Math.abs(p.getX() - g.getX()) <= 2 && Math.abs(p.getZ() - g.getZ()) <= 2;
            level.setBlock(p, (inPen && rnd.nextInt(5) < 2 ? Blocks.DIRT : Blocks.GRASS_BLOCK).defaultBlockState(), 2);
        }
        level.setBlock(g, ModBlocks.GRASS_SEEDER.get().defaultBlockState(), 3);
        if (level.getBlockEntity(g) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.GrassSeederBlockEntity be) {
            be.setShowsArea(true);
            be.setTrim(true); // so it never overgrows and hides its sheep from the shears
            be.insertBoneMeal(new ItemStack(Items.BONE_MEAL, 64));
        }
        // The fence round the pen, a gate at the front, and the shears in the middle of the back.
        var fence = Blocks.OAK_FENCE.defaultBlockState();
        for (int d = -3; d <= 3; d++) {
            level.setBlock(g.offset(-3, 0, d), fence, 3);
            level.setBlock(g.offset(3, 0, d), fence, 3);
            if (d != 0) level.setBlock(g.offset(d, 0, -3), fence, 3);
            level.setBlock(g.offset(d, 0, 3), d == 0 ? Blocks.OAK_FENCE_GATE.defaultBlockState() : fence, 3);
        }
        level.setBlock(g.offset(0, 0, -3), ModBlocks.AUTOMATIC_SHEARS.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.block.AutomaticShearsBlock.FACING, Direction.SOUTH), 3);
        level.setBlock(g.offset(0, 0, -4), ModBlocks.CREATIVE_GENERATOR.get().defaultBlockState(), 3);
        for (double[] p : new double[][]{{-1.5, -1.2}, {1.6, -0.9}, {-1.2, 1.7}, {1.4, 1.5}}) {
            Sheep sheep = Vanilla.SHEEP.create(level, EntitySpawnReason.COMMAND);
            sheep.snapTo(g.getX() + 0.5 + p[0], g.getY(), g.getZ() + 0.5 + p[1], (float) (p[0] * 60), 0);
            sheep.setPersistenceRequired();
            level.addFreshEntity(sheep);
        }
        label(server, g.above(3), "Grass Seeder", "green");
    }

    /**
     * The Herd Counter for the test world: a fenced 5x5 pen (a gate at the front) of eight sheep free to wander, Iron,
     * Gold, Copper and plain, one a lamb, watched by two counters. The one on the west counts every sheep in Full mode at
     * 8, wired through a comparator to a lamp that's lit while the whole herd is in; the one on the north counts the Iron
     * sheep ready to shear, Steady, through a comparator to a lamp of its own. Both areas are outlined.
     */
    static void herdWorldScene(MinecraftServer server) {
        ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
        ServerLevel level = player.level();
        origin = player.blockPosition();
        for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false"}) {
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
        }
        BlockPos o = origin, g = o.offset(0, 0, -3);
        for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, new net.minecraft.world.phys.AABB(g).inflate(8, 6, 8),
                e -> e instanceof Sheep || e instanceof net.minecraft.world.entity.Display.TextDisplay)) e.discard();
        for (BlockPos p : BlockPos.betweenClosed(g.offset(-7, 0, -7), g.offset(6, 6, 6))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        for (BlockPos p : BlockPos.betweenClosed(g.offset(-7, -1, -7), g.offset(6, -1, 6))) level.setBlock(p, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
        var fence = Blocks.OAK_FENCE.defaultBlockState();
        for (int d = -3; d <= 3; d++) {
            level.setBlock(g.offset(-3, 0, d), fence, 3);
            level.setBlock(g.offset(3, 0, d), fence, 3);
            level.setBlock(g.offset(d, 0, -3), fence, 3);
            level.setBlock(g.offset(d, 0, 3), d == 0 ? Blocks.OAK_FENCE_GATE.defaultBlockState() : fence, 3);
        }
        var facing = com.jax3.barelyfunctionalcontraptions.block.HerdCounterBlock.FACING;
        var diode = net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING;
        // West: every sheep, Full at 8.
        BlockPos west = g.offset(-4, 0, 0);
        level.setBlock(west, ModBlocks.HERD_COUNTER.get().defaultBlockState().setValue(facing, Direction.EAST), 3);
        level.setBlock(west.west(), Blocks.COMPARATOR.defaultBlockState().setValue(diode, Direction.EAST), 3);
        level.setBlock(west.west(2), Blocks.REDSTONE_LAMP.defaultBlockState(), 3);
        if (level.getBlockEntity(west) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.HerdCounterBlockEntity be) {
            be.setMode(com.jax3.barelyfunctionalcontraptions.blockentity.HerdCounterBlockEntity.Mode.FULL);
            be.setTarget(8);
            be.setShowsArea(true);
        }
        // North: the Iron sheep ready to shear, Steady.
        BlockPos north = g.offset(0, 0, -4);
        level.setBlock(north, ModBlocks.HERD_COUNTER.get().defaultBlockState().setValue(facing, Direction.SOUTH), 3);
        level.setBlock(north.north(), Blocks.COMPARATOR.defaultBlockState().setValue(diode, Direction.SOUTH), 3);
        level.setBlock(north.north(2), Blocks.REDSTONE_LAMP.defaultBlockState(), 3);
        if (level.getBlockEntity(north) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.HerdCounterBlockEntity be) {
            be.setMode(com.jax3.barelyfunctionalcontraptions.blockentity.HerdCounterBlockEntity.Mode.READY);
            be.setFilter(com.jax3.barelyfunctionalcontraptions.item.ResourceWoolItem.create(BarelyFunctionalContraptions.id("iron"), 1));
            be.setSteady(true);
        }
        String[] kinds = {"iron", "iron", "iron", "gold", "gold", "copper", "", ""};
        double[][] spots = {{-1.5, -1.5}, {0.5, -1.8}, {1.6, 0.2}, {-1.7, 0.6}, {-0.2, 1.6}, {1.5, 1.7}, {0.2, -0.1}, {-1.4, 2.2}};
        for (int i = 0; i < kinds.length; i++) {
            Sheep sheep = Vanilla.SHEEP.create(level, EntitySpawnReason.COMMAND);
            sheep.snapTo(g.getX() + 0.5 + spots[i][0], g.getY(), g.getZ() + 0.5 + spots[i][1], i * 45, 0);
            sheep.setPersistenceRequired();
            if (!kinds[i].isEmpty()) {
                var resource = com.jax3.barelyfunctionalcontraptions.resource.SheepResourceRegistry.server().byId(BarelyFunctionalContraptions.id(kinds[i])).orElseThrow();
                SheepInfusionEvents.setInfusion(sheep, SheepInfusion.NONE.withResource(resource.id(), resource.effectiveInfusionUses()));
            }
            if (i == 4) sheep.setSheared(true);
            if (i == 7) sheep.setAge(-24000);
            level.addFreshEntity(sheep);
        }
        label(server, g.above(3), "Herd Counter", "aqua");
    }

    /**
     * The Machine Status Panel for the test world: nine panels joined into a 3x3 screen on a stone-brick wall, linked to
     * the real machines of the scenes round it on the platform (the nearest of each kind within its range: the Echo
     * Chamber, the Thermal Reaction Chamber, the Grass Seeder, the Herd Counters, the Wool Packers and so on), with a
     * comparator in front of it lighting a lamp while any of them has a problem.
     */
    static void panelWorldScene(MinecraftServer server) {
        ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
        ServerLevel level = player.level();
        origin = player.blockPosition();
        for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false"}) {
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
        }
        BlockPos o = origin, g = o.offset(0, 0, -3);
        for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, new net.minecraft.world.phys.AABB(g).inflate(8, 6, 8),
                e -> e instanceof net.minecraft.world.entity.Display.TextDisplay)) e.discard();
        for (BlockPos p : BlockPos.betweenClosed(g.offset(-7, 0, -7), g.offset(6, 6, 6))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        for (BlockPos p : BlockPos.betweenClosed(g.offset(-4, -1, -5), g.offset(4, -1, 3))) level.setBlock(p, Blocks.POLISHED_ANDESITE.defaultBlockState(), 2);
        for (BlockPos p : BlockPos.betweenClosed(g.offset(-2, 0, -3), g.offset(2, 3, -3))) level.setBlock(p, Blocks.STONE_BRICKS.defaultBlockState(), 2);
        var panelState = ModBlocks.STATUS_PANEL.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.block.StatusPanelBlock.FACING, Direction.SOUTH);
        for (int x = -1; x <= 1; x++) for (int y = 0; y <= 2; y++) level.setBlock(g.offset(x, y, -2), panelState, 3);
        BlockPos topLeft = g.offset(-1, 2, -2);
        level.setBlock(g.offset(0, 0, -1), Blocks.COMPARATOR.defaultBlockState()
                .setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING, Direction.NORTH), 3);
        level.setBlock(g, Blocks.REDSTONE_LAMP.defaultBlockState(), 3);
        if (!(level.getBlockEntity(topLeft) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.StatusPanelBlockEntity panel)) return;
        // The nearest machine of each kind within its range, nearest kinds first.
        int range = com.jax3.barelyfunctionalcontraptions.blockentity.StatusPanelBlockEntity.range() - 2;
        java.util.Map<net.minecraft.world.level.block.Block, BlockPos> nearest = new java.util.HashMap<>();
        for (int cx = (topLeft.getX() - range) >> 4; cx <= (topLeft.getX() + range) >> 4; cx++) {
            for (int cz = (topLeft.getZ() - range) >> 4; cz <= (topLeft.getZ() + range) >> 4; cz++) {
                for (var be : level.getChunk(cx, cz).getBlockEntities().values()) {
                    BlockPos p = be.getBlockPos();
                    if (be instanceof com.jax3.barelyfunctionalcontraptions.blockentity.StatusPanelBlockEntity
                            || !p.closerThan(topLeft, range) || !com.jax3.barelyfunctionalcontraptions.blockentity.MachineReports.supports(be)) continue;
                    var block = be.getBlockState().getBlock();
                    BlockPos best = nearest.get(block);
                    if (best == null || p.distSqr(topLeft) < best.distSqr(topLeft)) nearest.put(block, p.immutable());
                }
            }
        }
        nearest.values().stream().sorted(java.util.Comparator.comparingDouble(p -> p.distSqr(topLeft))).limit(20)
                .forEach(p -> panel.toggleLink(level, p));
        label(server, g.above(4).relative(Direction.NORTH, 2), "Machine Status Panel", "aqua");
        BarelyFunctionalContraptions.LOGGER.info("EXTEND status panel linked {} machines: {}", panel.links().size(), panel.rows().stream()
                .map(r -> r.name().replace("block.barelyfunctionalcontraptions.", "")).toList());
    }

    /**
     * Runs {@code /bfc list} as the player, the way it's typed in chat, and photographs the
     * chat: {@code -PharnessScene=list_command} (with {@code -PharnessWorld="BFC Test World"} to check that world).
     */
    static void listCommandTick(Minecraft mc) {
        switch (tick) {
            case 60 -> { if (mc.player != null) mc.player.connection.sendCommand(BarelyFunctionalContraptions.MOD_ID + " list"); }
            case 70 -> McClient.setScreen(mc, new net.minecraft.client.gui.screens.ChatScreen("", false));
            case 90 -> shot(mc, "list_command");
            case 96 -> mc.stop();
            default -> {}
        }
    }

    /** Photographs each scene {@code extend_world} added (open a copy of the world: it moves the player). */
    /**
     * Checks the test world's Magnet sheep (open a copy with -PharnessWorld): lights one of the two Explosive sheep beside
     * it, shoots the wool flying and the sheep taking it in, logs what's in its fleece, then shoots Jade on it:
     * {@code -PharnessScene=magnet_world_check}.
     */
    static void magnetWorldCheckTick(Minecraft mc, MinecraftServer server) {
        BlockPos spot = new BlockPos(135, 35, 174), explosive = new BlockPos(134, 35, 177);
        java.util.function.Supplier<Sheep> magnetSheep = () -> server.overworld().getEntitiesOfClass(Sheep.class, new net.minecraft.world.phys.AABB(spot).inflate(1.5),
                com.jax3.barelyfunctionalcontraptions.entity.MagnetSheep::isMagnetSheep).stream().findFirst().orElse(null);
        switch (tick) {
            case 40 -> {
                command(server, "time set noon");
                command(server, "gamemode spectator @a");
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %.1f %.1f -15 32", spot.getX() - 0.5, spot.getY() + 3.2, spot.getZ() - 2.5));
            }
            case 50 -> setHudHidden(mc, true);
            case 80 -> server.execute(() -> {
                var lit = server.overworld().getEntitiesOfClass(Sheep.class, new net.minecraft.world.phys.AABB(explosive).inflate(1.2),
                        com.jax3.barelyfunctionalcontraptions.entity.ExplosiveSheep::hasFuse).stream().findFirst();
                BarelyFunctionalContraptions.LOGGER.info("MAGNET CHECK magnet sheep {}, lit an Explosive sheep: {}", magnetSheep.get(),
                        lit.map(com.jax3.barelyfunctionalcontraptions.entity.ExplosiveSheep::light).orElse(false));
            });
            case 116 -> shot(mc, "119_magnet_sheep_world_pop");
            case 200 -> {
                shot(mc, "119_magnet_sheep_world");
                server.execute(() -> {
                    Sheep sheep = magnetSheep.get();
                    BarelyFunctionalContraptions.LOGGER.info("MAGNET CHECK fleece {}, loose wool left {}", sheep == null ? null : com.jax3.barelyfunctionalcontraptions.entity.MagnetSheep.bag(sheep),
                            server.overworld().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(spot).inflate(6)).size());
                });
            }
            case 202 -> {
                command(server, "gamemode creative @a");
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 0 30", spot.getX() + 0.5, spot.getY() + 0.0, spot.getZ() - 1.3));
            }
            case 206 -> { setHudHidden(mc, false); McClient.clearChat(mc); }
            case 230 -> shot(mc, "119_magnet_sheep_world_jade");
            case 234 -> mc.stop();
            default -> {}
        }
    }

    static void worldTourTick(Minecraft mc, MinecraftServer server) {
        // The whole square platform from above its south edge and from straight overhead, then the latest scene.
        String[] tps = {"tp @a 73.5 95 218.5 180 40", "tp @a 73.5 185 108 180 90", "tp @a 129.5 38 162.5 180 12", "tp @a 45.5 40 184.5 180 32",
                "tp @a 101.5 39 186.5 180 22", "tp @a 126.5 39 185.5 180 24"};
        if (tick == 30) {
            setHudHidden(mc, true);
            command(server, "gamemode spectator @a");
        }
        for (int i = 0; i < tps.length; i++) {
            if (tick == 40 + i * 60) command(server, tps[i]);
            if (tick == 90 + i * 60) shot(mc, "tour_" + i);
        }
        // After the shots, out of spectator, so the scene's advancement (players nearby, not spectating) can be checked.
        if (tick == 40 + tps.length * 60 + 5) command(server, "gamemode creative @a");
        // Let the latest scene run a while (it stays loaded round the player), then report how it is doing.
        int report = 40 + tps.length * 60 + 600;
        if (tick == report) {
            server.execute(() -> {
                ServerLevel level = server.getPlayerList().getPlayers().getFirst().level();
                // The upgrade cards' separators: their output chests in the floor.
                for (int dx : new int[]{-4, 0, 4}) {
                    BlockPos sepPos = new BlockPos(73 + dx, 35, 177);
                    if (level.getBlockEntity(sepPos) instanceof MechanicalSeparatorBlockEntity sep
                            && level.getBlockEntity(sepPos.below()) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity out) {
                        int iron = 0;
                        for (int i = 0; i < out.getContainerSize(); i++) if (out.getItem(i).is(Items.RAW_IRON)) iron += out.getItem(i).getCount();
                        BarelyFunctionalContraptions.LOGGER.warn("TOUR upgrades separator at {} with {}: {} Raw Iron out, status {}", sepPos, sep.upgrades().cards(), iron, sep.getStatus());
                    }
                }
                // The Implosion Chamber in cell (4, 6): its blasts and the Sand in its chest under the floor.
                BlockPos implosion = new BlockPos(126, 35, 176);
                if (level.getBlockEntity(implosion) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.ImplosionChamberBlockEntity ic) {
                    int sand = 0;
                    if (level.getBlockEntity(implosion.below(2)) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity c) {
                        for (int k = 0; k < c.getContainerSize(); k++) if (c.getItem(k).is(Items.SAND)) sand += c.getItem(k).getCount();
                    }
                    BarelyFunctionalContraptions.LOGGER.warn("TOUR implosion chamber {}: {} blasts, {} cracked, {} ready / {} regrowing sheep, {} Sand in its chest, slots {}",
                            ic.status(), ic.blasts(), ic.crackedTotal(), ic.readySheep(), ic.regrowingSheep(), sand, ic.inventory().stacks());
                }
                // The Energy sheep in cell (3, 6) and its furnace.
                for (var sh : level.getEntitiesOfClass(net.minecraft.world.entity.animal.sheep.Sheep.class, new net.minecraft.world.phys.AABB(new BlockPos(92, 35, 176)).inflate(3),
                        com.jax3.barelyfunctionalcontraptions.entity.EnergySheep::isEnergySheep)) {
                    String furnaceInfo = level.getBlockEntity(new BlockPos(92, 35, 181)) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.WoolPackerBlockEntity f
                            ? f.status() + " " + f.getEnergyHandler().getAmountAsLong() + " FE" : "missing";
                    BarelyFunctionalContraptions.LOGGER.warn("TOUR energy sheep at {}: charge {}; its furnace {}", sh.blockPosition(),
                            com.jax3.barelyfunctionalcontraptions.entity.EnergySheep.charge(sh), furnaceInfo);
                }
                // The Hume Field Generators in cell (3, 6): delivering, wasting and alone.
                for (int dx : HUME_WORLD_X) {
                    BlockPos core = new BlockPos(101 + dx, 35, 176);
                    if (level.getBlockEntity(core) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.HumeFieldGeneratorBlockEntity hume) {
                        BarelyFunctionalContraptions.LOGGER.warn("TOUR hume field at {}: {}, made {} taken {} by {} blocks, average {}, {} delivered in all, {} pulses",
                                core, hume.status(), hume.generated(), hume.delivered(), hume.receivers(), hume.average(), hume.totalDelivered(), hume.pulses());
                    }
                }
                // The generator cabled to a separator and shears, once wireless.
                if (level.getBlockEntity(new BlockPos(91, 35, 38)) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.MycelialGeneratorBlockEntity gen
                        && level.getBlockEntity(new BlockPos(95, 35, 38)) instanceof MechanicalSeparatorBlockEntity sep
                        && level.getBlockEntity(new BlockPos(99, 35, 38)) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.AutomaticShearsBlockEntity shears) {
                    BarelyFunctionalContraptions.LOGGER.warn("TOUR cabled generator {} {} FE; separator {} FE, {} {}; shears {} FE, {}", gen.getState(), gen.createStatus().energy(),
                            sep.getEnergy().getEnergy(), sep.getInventory().getStack(SeparatorInventory.INPUT), sep.getInventory().getStack(SeparatorInventory.PRIMARY),
                            shears.getEnergy().getEnergy(), shears.getStatus());
                }
                if (level.getBlockEntity(new BlockPos(45, 35, 177)) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.FleeceTrawlerBlockEntity t) {
                    StringBuilder chest = new StringBuilder();
                    if (level.getBlockEntity(new BlockPos(45, 34, 178)) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity c) {
                        for (int s = 0; s < c.getContainerSize(); s++) if (!c.getItem(s).isEmpty()) chest.append(' ').append(c.getItem(s));
                    }
                    BarelyFunctionalContraptions.LOGGER.warn("TOUR trawler {}: pool {}, sheep {}, {}%, hauls {}, lure {}; chest{}", t.status(), t.pool(), t.sheepCount(),
                            t.progressPercent(), t.hauls(), t.getItem(0), chest);
                }
                if (level.getBlockEntity(new BlockPos(128, 37, 152)) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.StatusPanelBlockEntity panel) {
                    if (level.getBlockEntity(new BlockPos(17, 37, 173)) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.CrateControllerBlockEntity cc) {
                        BarelyFunctionalContraptions.LOGGER.warn("TOUR crate controller: {} crates, {} / {} ({}%), {} empty, report {}", cc.crateCount(), cc.stored(), cc.capacity(),
                                cc.percent(), cc.empties(), com.jax3.barelyfunctionalcontraptions.blockentity.MachineReports.report(cc));
                    }
                    StringBuilder wallReport = new StringBuilder();
                    for (int y = 35; y <= 36; y++) for (int x = 14; x <= 20; x++) {
                        if (level.getBlockEntity(new BlockPos(x, y, 173)) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.CrateBlockEntity w) {
                            wallReport.append(' ').append(w.item().getItem()).append('=').append(w.count());
                        }
                    }
                    BarelyFunctionalContraptions.LOGGER.warn("TOUR crate wall:{}", wallReport);
                    if (level.getBlockEntity(new BlockPos(18, 37, 173)) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.CrateBlockEntity bread) {
                        BarelyFunctionalContraptions.LOGGER.warn("TOUR the controller's empty crate now {}", bread.contents());
                    }
                    for (BlockPos p : new BlockPos[]{new BlockPos(13, 35, 178), new BlockPos(21, 35, 178), new BlockPos(16, 35, 173)}) {
                        if (level.getBlockEntity(p) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.CrateBlockEntity crate) {
                            BarelyFunctionalContraptions.LOGGER.warn("TOUR crate at {}: {} {}", p, crate.contents(), level.getBlockState(p));
                        }
                    }
                    BarelyFunctionalContraptions.LOGGER.warn("TOUR status panel: {} machines, signal {}, lamp {}", panel.rows().size(), panel.comparatorSignal(),
                            level.getBlockState(new BlockPos(129, 35, 154)));
                    for (var row : panel.rows()) BarelyFunctionalContraptions.LOGGER.warn("TOUR   {} {} {} at {}", row.name().replace("block.barelyfunctionalcontraptions.", ""),
                            row.report().status(), row.report().number(), row.pos());
                }
                for (BlockPos p : new BlockPos[]{new BlockPos(97, 35, 154), new BlockPos(101, 35, 150)}) {
                    if (level.getBlockEntity(p) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.HerdCounterBlockEntity hc) {
                        BarelyFunctionalContraptions.LOGGER.warn("TOUR herd counter at {}: {} {} (target {}), total {}, signal {}, steady {}, lamp {}", p, hc.mode(), hc.value(), hc.target(),
                                hc.total(), hc.comparatorSignal(), hc.steady(), level.getBlockState(p.relative(level.getBlockState(p)
                                        .getValue(com.jax3.barelyfunctionalcontraptions.block.HerdCounterBlock.FACING).getOpposite(), 2)));
                    }
                }
                if (level.getBlockEntity(new BlockPos(73, 35, 154)) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.GrassSeederBlockEntity seeder) {
                    BarelyFunctionalContraptions.LOGGER.warn("TOUR seeder {} grass {}/{} short {} tended {} grazing {} bone {}+{}", seeder.status(), seeder.grass(),
                            seeder.grass() + seeder.dirt(), seeder.shortGrass(), seeder.tended(), seeder.grazing(), seeder.boneMeal().getCount(), seeder.boneCharges());
                }
                if (level.getBlockEntity(new BlockPos(73, 35, 151)) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.AutomaticShearsBlockEntity shears) {
                    int wool = 0;
                    for (int i = 0; i < shears.getContainerSize(); i++) wool += shears.getItem(i).getCount();
                    BarelyFunctionalContraptions.LOGGER.warn("TOUR shears hold {} wool", wool);
                }
                if (level.getBlockEntity(new BlockPos(17, 35, 154)) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.StaticGeneratorBlockEntity be) {
                    BarelyFunctionalContraptions.LOGGER.warn("TOUR static {} {} FE/t, {} sheep, {} combs, comb wear {}", be.state(), be.generating(), be.herd(),
                            be.combs().size(), be.combs().isEmpty() ? 0 : be.wear(be.combs().getFirst()));
                }
                if (level.getBlockEntity(new BlockPos(129, 35, 131)) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.EchoChamberBlockEntity echo) {
                    BarelyFunctionalContraptions.LOGGER.warn("TOUR echo {} {} FE/t, {} sheep, noise {}", echo.state(), echo.generating(), echo.herd(), echo.noise());
                }
                for (BlockPos p : new BlockPos[]{new BlockPos(17, 35, 153), new BlockPos(17, 35, 152)}) {
                    BarelyFunctionalContraptions.LOGGER.warn("TOUR at {}: {} / {}", p, level.getBlockState(p), level.getBlockEntity(p) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.EnergyMeterBlockEntity m
                            ? "meter rate " + m.rate() : String.valueOf(level.getCapability(net.neoforged.neoforge.capabilities.Capabilities.Energy.BLOCK, p, Direction.NORTH) instanceof net.neoforged.neoforge.transfer.energy.EnergyHandler h ? h.getAmountAsLong() : -1));
                }
            });
        }
        if (tick == report + 10) shot(mc, "tour_last");
        // The Machine Status Panel's window: every machine it shows, the Hume Field Generators at the end.
        if (tick == report + 11) command(server, "tp @a 128.5 36 155.5 180 10"); // within reach of the panel, or its window closes
        if (tick == report + 14) {
            server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                BlockPos master = new BlockPos(128, 37, 152);
                if (player.level().getBlockEntity(master) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.StatusPanelBlockEntity panel) {
                    player.openMenu(panel, master);
                }
            });
        }
        if (tick == report + 18) { setHudHidden(mc, false); McClient.clearChat(mc); McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4); }
        if (tick == report + 30) shot(mc, "tour_panel");
        if (tick == report + 32 && McClient.screen(mc) != null) {
            for (int i = 0; i < 60; i++) McClient.screen(mc).mouseScrolled(mc.getWindow().getGuiScaledWidth() / 2.0, mc.getWindow().getGuiScaledHeight() / 2.0, 0, -1);
        }
        if (tick == report + 34) McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4);
        if (tick == report + 40) shot(mc, "tour_panel_end");
        if (tick == report + 46) mc.stop();
    }

    /**
     * The test world's scenes, as they stood in a row of separate platforms: name, the blocks' bounds (x0, x1, z0, z1,
     * y0, y1), how far up to lift them (so every scene's floor ends up at y = 34), and the grid cell (column, row; the
     * Themed sheep take two cells). {@link #squareWorldTick} moves them all onto one square platform.
     */
    static final Object[][] SQUARE_SCENES = {
            {"Infused sheep, Mechanical Separators and Automatic Shears", new int[]{-14, -4, -13, -4, 4, 4}, 31, 0, 0},
            {"Hume Energy Cubes", new int[]{-25, -10, -10, 3, 33, 38}, 1, 1, 0},
            {"Fluid Reservoir", new int[]{-12, -7, -12, -8, 24, 26}, 9, 2, 0},
            {"Wireless power and Creative Generator", new int[]{1, 22, -10, -8, 33, 36}, 1, 3, 0},
            {"Zero Point Energy Modules", new int[]{35, 41, -11, -7, 33, 41}, 1, 4, 0},
            {"Energy Cables", new int[]{52, 61, -12, -5, 33, 37}, 1, 0, 1},
            {"Fluid Pipes", new int[]{67, 77, -12, -4, 32, 36}, 1, 1, 1},
            {"Item Pipes", new int[]{83, 93, -12, -4, 33, 35}, 1, 2, 1},
            {"Zero Point modules on walls", new int[]{100, 110, -13, -5, 33, 38}, 1, 3, 1},
            {"Bred lambs", new int[]{116, 126, -12, -6, 33, 33}, 1, 4, 1},
            {"Fluid Tanks", new int[]{131, 144, -13, -5, 33, 36}, 1, 0, 2},
            {"New blocks", new int[]{154, 178, -19, -3, 34, 36}, 0, 1, 2},
            {"Themed sheep", new int[]{186, 218, -19, -2, 34, 35}, 0, 2, 2},
            {"Blaze Sheep Furnace", new int[]{226, 244, -19, -1, 34, 35}, 0, 4, 2},
            {"Wool Burners", new int[]{254, 270, -19, -3, 34, 37}, 0, 0, 3},
            {"Wool Packers", new int[]{274, 290, -19, -3, 34, 37}, 0, 1, 3},
            {"Infusion Altar", new int[]{294, 312, -19, -3, 34, 35}, 0, 2, 3},
            {"Snow Sheep Chiller", new int[]{316, 328, -19, -7, 34, 35}, 0, 3, 3},
            {"Powered Furnaces", new int[]{334, 350, -19, -5, 34, 37}, 0, 4, 3},
            {"Woollen Armour", new int[]{354, 370, -19, -5, 34, 34}, 0, 0, 4},
            {"Sheep Treadmills", new int[]{376, 388, -17, -6, 34, 35}, 0, 1, 4},
            {"Ore processing line", new int[]{398, 412, -15, -5, 33, 36}, 0, 2, 4},
            {"Thermal Reaction Chamber", new int[]{415, 429, -21, -6, 33, 36}, 0, 3, 4},
            {"Echo Chamber", new int[]{435, 449, -21, -4, 34, 37}, 0, 4, 4},
            {"Static Generator", new int[]{455, 469, -21, -4, 34, 36}, 0, 0, 5},
            {"Mycelial Generators, Mechanical Separators and Automatic Shears", new int[]{-15, -6, -11, -10, 16, 16}, 19, 1, 5},
    };
    /** The square platform: its north-west corner, its side, and the grid of cells on it. */
    static final int SQUARE_X = 0, SQUARE_Z = 24, SQUARE_SIDE = 146, CELL_W = 28, CELL_D = 23, GRID_X = 3, GRID_Z = 4;

    /** Where a cell's middle is (x, z), for a scene {@code span} cells wide. */
    static int[] cellCentre(int column, int row, int span) {
        return new int[]{SQUARE_X + GRID_X + column * CELL_W + span * CELL_W / 2, SQUARE_Z + GRID_Z + row * CELL_D + CELL_D / 2};
    }

    /**
     * Moves every scene of the test world off its own platform onto one square platform at y = 34, in a grid, with its
     * sheep, labels and armour stands, and re-points the Barely Functional Wrench's generator links; then sets the
     * spawn at the platform's south edge: {@code -PharnessScene=square_world -PharnessWorld="BFC Test World"}.
     */
    static void squareWorldTick(Minecraft mc, MinecraftServer server) {
        if (tick == 40) {
            command(server, "forceload add -96 -96 200 64");
            command(server, "forceload add 201 -96 520 64");
            command(server, String.format(java.util.Locale.ROOT, "forceload add %d %d %d %d", SQUARE_X, SQUARE_Z, SQUARE_X + SQUARE_SIDE, SQUARE_Z + SQUARE_SIDE));
        }
        if (tick == 300) server.execute(() -> squareWorld(server));
        if (tick == 340) server.execute(() -> {
            command(server, "forceload remove all");
            command(server, "gamerule send_command_feedback true");
        });
        if (tick == 360) mc.stop();
    }

    static void squareWorld(MinecraftServer server) {
        ServerLevel level = server.overworld();
        var cmds = server.getCommands();
        java.util.function.Consumer<String> run = c -> cmds.performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), c);
        run.accept("gamerule send_command_feedback false");
        // Each scene's offset, worked out from its cell.
        int n = SQUARE_SCENES.length;
        int[][] offsets = new int[n][];
        for (int i = 0; i < n; i++) {
            int[] b = (int[]) SQUARE_SCENES[i][1];
            int span = "Themed sheep".equals(SQUARE_SCENES[i][0]) ? 2 : 1;
            int[] centre = cellCentre((Integer) SQUARE_SCENES[i][3], (Integer) SQUARE_SCENES[i][4], span);
            offsets[i] = new int[]{centre[0] - (b[0] + b[1] + 1) / 2, (Integer) SQUARE_SCENES[i][2], centre[1] - (b[2] + b[3] + 1) / 2};
        }
        java.util.function.Function<BlockPos, BlockPos> moved = pos -> {
            for (int i = 0; i < n; i++) {
                int[] b = (int[]) SQUARE_SCENES[i][1];
                if (pos.getX() >= b[0] - 1 && pos.getX() <= b[1] + 1 && pos.getZ() >= b[2] - 1 && pos.getZ() <= b[3] + 1 && pos.getY() >= b[4] && pos.getY() <= b[5] + 6) {
                    return pos.offset(offsets[i][0], offsets[i][1], offsets[i][2]);
                }
            }
            return null;
        };
        // The entities of each scene, before moving (the clone would leave them floating).
        java.util.List<java.util.List<net.minecraft.world.entity.Entity>> entities = new java.util.ArrayList<>();
        for (int i = 0; i < n; i++) {
            int[] b = (int[]) SQUARE_SCENES[i][1];
            var box = new net.minecraft.world.phys.AABB(b[0] - 1, b[4], b[2] - 1, b[1] + 2, b[5] + 10, b[3] + 2);
            entities.add(level.getEntities((net.minecraft.world.entity.Entity) null, box,
                    e -> !(e instanceof ServerPlayer) && !(e instanceof net.minecraft.world.entity.monster.Enemy)
                            && !(e instanceof net.minecraft.world.entity.ExperienceOrb) && !(e instanceof net.minecraft.world.entity.item.ItemEntity)));
        }
        // The platform: smooth stone, a stone-brick line between the cells, a polished-deepslate rim.
        for (int x = SQUARE_X; x < SQUARE_X + SQUARE_SIDE; x++) {
            for (int z = SQUARE_Z; z < SQUARE_Z + SQUARE_SIDE; z++) {
                boolean rim = x == SQUARE_X || z == SQUARE_Z || x == SQUARE_X + SQUARE_SIDE - 1 || z == SQUARE_Z + SQUARE_SIDE - 1;
                int gx = x - SQUARE_X - GRID_X, gz = z - SQUARE_Z - GRID_Z;
                boolean line = (gx >= 0 && gx <= 5 * CELL_W && gx % CELL_W == 0 && gz >= 0 && gz <= 6 * CELL_D)
                        || (gz >= 0 && gz <= 6 * CELL_D && gz % CELL_D == 0 && gx >= 0 && gx <= 5 * CELL_W);
                level.setBlock(new BlockPos(x, 34, z), (rim ? Blocks.POLISHED_DEEPSLATE : line ? Blocks.STONE_BRICKS : Blocks.SMOOTH_STONE).defaultBlockState(), 2);
            }
        }
        // Move each scene's blocks (only its blocks, so the platform stays round them), then its entities.
        for (int i = 0; i < n; i++) {
            int[] b = (int[]) SQUARE_SCENES[i][1], o = offsets[i];
            {
                int y0 = b[4], y1 = b[5] + 6;
                run.accept(String.format(java.util.Locale.ROOT, "clone %d %d %d %d %d %d %d %d %d masked move",
                        b[0] - 1, y0, b[2] - 1, b[1] + 1, y1, b[3] + 1, b[0] - 1 + o[0], y0 + o[1], b[2] - 1 + o[2]));
            }
            for (var e : entities.get(i)) e.teleportTo(e.getX() + o[0], e.getY() + o[1], e.getZ() + o[2]);
            boolean labelled = entities.get(i).stream().anyMatch(e -> e instanceof net.minecraft.world.entity.Display.TextDisplay);
            int[] centre = new int[]{(b[0] + b[1] + 1) / 2 + o[0], (b[2] + b[3] + 1) / 2 + o[2]};
            if (!labelled) label(server, new BlockPos(centre[0], 41, (b[2] + o[2]) - 1), (String) SQUARE_SCENES[i][0], "white");
            BarelyFunctionalContraptions.LOGGER.warn("SQUARE '{}' moved by {} {} {} ({} entities), centre now {} {}", SQUARE_SCENES[i][0], o[0], o[1], o[2],
                    entities.get(i).size(), centre[0], centre[1]);
        }
        // A crafting table left over from an old screenshot.
        level.setBlock(new BlockPos(-17, 39, 8), Blocks.AIR.defaultBlockState(), 3);
        // Clear out wild mobs and leftovers, and stop them spawning in the platform's shadow on the sand below.
        run.accept("gamerule spawn_mobs false");
        // (Discarded, not killed: a killed slime splits into smaller ones.)
        for (var e : java.util.List.copyOf((java.util.Collection<net.minecraft.world.entity.Entity>) com.google.common.collect.Lists.newArrayList(level.getAllEntities()))) {
            if (e instanceof net.minecraft.world.entity.monster.Enemy || e instanceof net.minecraft.world.entity.item.ItemEntity
                    || e instanceof net.minecraft.world.entity.ExperienceOrb) e.discard();
        }
        int sx = SQUARE_X + SQUARE_SIDE / 2;
        run.accept(String.format(java.util.Locale.ROOT, "setworldspawn %d 35 %d", sx, SQUARE_Z + SQUARE_SIDE - 3));
        ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
        player.teleportTo(level, sx + 0.5, 35, SQUARE_Z + SQUARE_SIDE - 2.5, java.util.Set.of(), 180, 10, true);
        BarelyFunctionalContraptions.LOGGER.warn("SQUARE done; spawn {} 35 {}", sx, SQUARE_Z + SQUARE_SIDE - 3);
    }

    /** Logs each separate group of blocks above the superflat ground (the scenes), with its bounds and entities. */
    static void surveyWorld(MinecraftServer server) {
        ServerLevel level = server.overworld();
        int x0 = -96, x1 = 520, z0 = -96, z1 = 200, y0 = 4, y1 = 90;
        int w = x1 - x0 + 1, d = z1 - z0 + 1, hgt = y1 - y0 + 1;
        boolean[] solid = new boolean[w * d * hgt];
        for (int cx = x0 >> 4; cx <= x1 >> 4; cx++) for (int cz = z0 >> 4; cz <= z1 >> 4; cz++) level.getChunk(cx, cz);
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) for (int y = y0; y <= y1; y++) {
            if (!level.getBlockState(m.set(x, y, z)).isAir()) solid[((x - x0) * d + (z - z0)) * hgt + (y - y0)] = true;
        }
        boolean[] seen = new boolean[solid.length];
        java.util.ArrayDeque<Integer> queue = new java.util.ArrayDeque<>();
        for (int i = 0; i < solid.length; i++) {
            if (!solid[i] || seen[i]) continue;
            int minX = Integer.MAX_VALUE, minY = minX, minZ = minX, maxX = Integer.MIN_VALUE, maxY = maxX, maxZ = maxX, count = 0;
            seen[i] = true; queue.add(i);
            while (!queue.isEmpty()) {
                int k = queue.poll(); count++;
                int y = k % hgt, z = (k / hgt) % d, x = k / hgt / d;
                minX = Math.min(minX, x); maxX = Math.max(maxX, x); minY = Math.min(minY, y); maxY = Math.max(maxY, y); minZ = Math.min(minZ, z); maxZ = Math.max(maxZ, z);
                for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) for (int dy = -1; dy <= 1; dy++) {
                    int nx = x + dx, ny = y + dy, nz = z + dz;
                    if (nx < 0 || ny < 0 || nz < 0 || nx >= w || ny >= hgt || nz >= d) continue;
                    int n = (nx * d + nz) * hgt + ny;
                    if (solid[n] && !seen[n]) { seen[n] = true; queue.add(n); }
                }
            }
            if (count < 1 || minZ + z0 > 23 && count > 100) continue;
            if (minZ + z0 <= 23 || count < 40) {
                StringBuilder what = new StringBuilder();
                java.util.Set<String> names = new java.util.TreeSet<>();
                for (int xx = minX + x0; xx <= maxX + x0; xx++) for (int zz = minZ + z0; zz <= maxZ + z0; zz++) for (int yy = minY + y0; yy <= maxY + y0; yy++) {
                    var st = level.getBlockState(new BlockPos(xx, yy, zz));
                    if (!st.isAir()) names.add(st.getBlock().getDescriptionId().replace("block.minecraft.", "").replace("block.barelyfunctionalcontraptions.", "bfc:"));
                }
                BarelyFunctionalContraptions.LOGGER.warn("SURVEY blocks {}", names);
            }
            var box = new net.minecraft.world.phys.AABB(minX + x0, minY + y0, minZ + z0, maxX + x0 + 1, maxY + y0 + 1, maxZ + z0 + 1).inflate(1, 4, 1);
            var ents = level.getEntities((net.minecraft.world.entity.Entity) null, box, e -> !(e instanceof ServerPlayer));
            java.util.Map<String, Integer> kinds = new java.util.TreeMap<>();
            for (var e : ents) kinds.merge(net.minecraft.world.entity.EntityType.getKey(e.getType()).getPath(), 1, Integer::sum);
            BarelyFunctionalContraptions.LOGGER.warn("SURVEY x {}..{} y {}..{} z {}..{} blocks {} entities {}", minX + x0, maxX + x0, minY + y0, maxY + y0, minZ + z0, maxZ + z0, count, kinds);
        }
    }

    /**
     * A basic performance check on the test world (open it with -PharnessWorld): stands over the middle of the platform,
     * so every cell runs, warms up for 10 s, then logs the server's tick times every 5 s for a minute, with how many of the
     * mod's block entities and infused sheep are loaded: {@code -PharnessScene=perf}. Add -PharnessJfr=<file> to profile.
     */
    static void perfTick(Minecraft mc, MinecraftServer server) {
        if (tick == 30) {
            setHudHidden(mc, true);
            command(server, "gamemode spectator @a");
            command(server, "tp @a 73.5 70 108.5 180 90");
        }
        if (tick >= 240 && tick <= 1440 && tick % 100 == 40) {
            server.execute(() -> {
                long[] times = server.getTickTimesNanos();
                double mean = 0, max = 0;
                int n = 0;
                for (long t : times) {
                    if (t <= 0) continue;
                    mean += t / 1e6;
                    max = Math.max(max, t / 1e6);
                    n++;
                }
                ServerLevel level = server.overworld();
                int ours = 0;
                java.util.Map<String, Integer> kinds = new java.util.TreeMap<>();
                var chunkSource = level.getChunkSource();
                for (int cx = -1; cx <= 10; cx++) {
                    for (int cz = 0; cz <= 13; cz++) {
                        var chunk = chunkSource.getChunkNow(cx, cz);
                        if (chunk == null) continue;
                        for (var be : chunk.getBlockEntities().values()) {
                            var id = net.minecraft.core.registries.BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(be.getType());
                            if (id != null && id.getNamespace().equals(BarelyFunctionalContraptions.MOD_ID)) {
                                ours++;
                                kinds.merge(id.getPath(), 1, Integer::sum);
                            }
                        }
                    }
                }
                int sheep = 0, infused = 0;
                for (var e : level.getAllEntities()) {
                    if (e instanceof net.minecraft.world.entity.animal.sheep.Sheep sh) {
                        sheep++;
                        if (com.jax3.barelyfunctionalcontraptions.entity.SheepInfusionEvents.getInfusion(sh).isInfused()) infused++;
                    }
                }
                BarelyFunctionalContraptions.LOGGER.warn("PERF tick {}: last {} ticks mean {} ms, max {} ms; {} mod block entities, {} sheep ({} infused)",
                        tick, n, String.format(java.util.Locale.ROOT, "%.2f", n == 0 ? 0 : mean / n), String.format(java.util.Locale.ROOT, "%.2f", max), ours, sheep, infused);
                if (tick == 240) BarelyFunctionalContraptions.LOGGER.warn("PERF block entities: {}", kinds);
            });
        }
        if (tick == 1460) mc.stop();
    }

    static net.minecraft.world.phys.Vec3 extendReturn = net.minecraft.world.phys.Vec3.ZERO;
    static float extendYaw, extendPitch;

    static void extendWorldTick(Minecraft mc, MinecraftServer server) {
        Object[][] scenes = extraScenes();
        int start = 60, per = 80;
        int end = start + scenes.length * per;
        if (tick == start) {
            server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                extendReturn = player.position();
                extendYaw = player.getYRot();
                extendPitch = player.getXRot();
                BarelyFunctionalContraptions.LOGGER.info("EXTEND player starts at {}", extendReturn);
                server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "forceload add 0 160 145 200");
                extendPlatform(server); // (moves the return spot to the new spawn)
                server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "forceload remove 0 160 145 200");
            });
        }
        if (tick >= start && tick < end) {
            int i = (tick - start) / per, step = (tick - start) % per;
            int[] cell = cellCentre((Integer) scenes[i][1], (Integer) scenes[i][2], 1);
            // The scenes build round the player, from 12 blocks north of them to 5 south: stand so that's the cell's middle.
            int x = cell[0], z = cell[1] + 3;
            if (step == 0) {
                server.execute(() -> {
                    ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                    player.getAbilities().flying = true;
                    player.onUpdateAbilities();
                    player.teleportTo(x + 0.5, 35, z + 0.5);
                });
            } else if (step == 40) {
                server.execute(() -> {
                    ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                    player.teleportTo(x + 0.5, 35, z + 0.5); // exactly on the spot, in case it drifted
                    // Earlier scenes built here have since moved onto the square platform (squareWorld).
                    switch ((String) scenes[i][0]) {
                        case "grass seeder" -> seederWorldScene(server);
                        case "herd counter" -> herdWorldScene(server);
                        case "status panel" -> panelWorldScene(server);
                        case "crates" -> crateWorldScene(server);
                        case "fleece trawler" -> trawlerWorldScene(server);
                        case "upgrades" -> upgradeWorldScene(server);
                        case "hume field" -> humeFieldWorldScene(server);
                        case "hume field on the panel" -> linkHumeFieldToPanel(server);
                        case "implosion chamber" -> implosionWorldScene(server);
                        case "energy sheep" -> energySheepWorldScene(server);
                        case "zero point dragons" -> zeroPointDragonScene(server);
                        case "hume field sculk" -> humeFieldSculkScene(server);
                        case "fit sheep attractors" -> fitSheepAttractors(server);
                        case "magnet sheep" -> magnetSheepWorldScene(server);
                        case "tidal basin" -> tidalBasinWorldScene(server);
                        default -> throw new IllegalStateException("no builder for " + scenes[i][0]);
                    }
                    BarelyFunctionalContraptions.LOGGER.info("EXTEND scene '{}' built at origin {}", scenes[i][0], origin);
                });
            }
        }
        if (tick == end + 20) {
            server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                player.teleportTo(player.level(), extendReturn.x, extendReturn.y, extendReturn.z, java.util.Set.of(), extendYaw, extendPitch, true);
                // The scenes turn command feedback off for clean shots; the shared world must keep it on, or commands
                // such as /bfc list show nothing.
                server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "gamerule send_command_feedback true");
                // Save the Thermal Reaction Chamber, the Echo Chamber, the Static Generator and their cube banks empty, so they
                // run for a while when someone visits.
                ServerLevel level = player.level();
                // The Echo Chamber (its port, from the back) and its cube bank, and the Static Generator and its cubes, from
                // the north; the Thermal Reaction Chamber and its cubes (x = 101) from above.
                BlockPos[] drain = {new BlockPos(129, 35, 130), new BlockPos(129, 35, 128), new BlockPos(17, 35, 154), new BlockPos(17, 35, 152),
                        new BlockPos(101, 35, 131), new BlockPos(101, 35, 133)};
                for (BlockPos p : drain) {
                    Direction side = p.getX() == 101 ? Direction.UP : Direction.NORTH;
                    var handler = level.getCapability(net.neoforged.neoforge.capabilities.Capabilities.Energy.BLOCK, p, side);
                    if (handler == null) continue;
                    for (int k = 0; k < 10_000 && handler.getAmountAsLong() > 0; k++) { // a cube bank only gives so much at a time
                        try (Transaction tx = Transaction.openRoot()) {
                            handler.extract(Integer.MAX_VALUE, tx);
                            tx.commit();
                        }
                    }
                    BarelyFunctionalContraptions.LOGGER.info("EXTEND drained {} to {}", p, handler.getAmountAsLong());
                }
                BarelyFunctionalContraptions.LOGGER.info("EXTEND player back at {}", player.position());
            });
        }
        if (tick == end + 60) mc.stop();
    }

    /** The survey_world scene. */
    static void surveyWorldTick(Minecraft mc, MinecraftServer server) {
        if (tick == 40) {
            command(server, "forceload add -96 -96 200 64");
            command(server, "forceload add 201 -96 520 64");
        }
        if (tick == 300) server.execute(() -> surveyWorld(server));
        if (tick == 302) server.execute(() -> {
            ServerLevel level = server.overworld();
            StringBuilder col = new StringBuilder();
            for (int y = -64; y < 40; y++) {
                var st = level.getBlockState(new BlockPos(-10, y, 0));
                if (!st.isAir()) col.append(y).append('=').append(st.getBlock().getDescriptionId()).append(' ');
            }
            BarelyFunctionalContraptions.LOGGER.warn("SURVEY column -10,0: {}", col);
            for (var e : level.getAllEntities()) {
                if (!(e instanceof ServerPlayer)) BarelyFunctionalContraptions.LOGGER.warn("SURVEY entity {} at {}", net.minecraft.world.entity.EntityType.getKey(e.getType()).getPath(), e.blockPosition());
            }
        });
        if (tick == 320) mc.stop();
    }
}
