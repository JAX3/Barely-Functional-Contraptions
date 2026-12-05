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
import static com.jax3.barelyfunctionalcontraptions.client.harness.MachineScenes.*;

/** Harness scenes for menus, the creative tab, the guide, item handling, and the default scene run with no scene name. Dev only, like {@link DevScreenshotHarness}. */
final class UiScenes {
    private UiScenes() {}


    /**
     * Lists every entry of the mod's config files as the in-game config screen labels it (the value's own translation
     * key, a section's level key, else {@code <modid>.configuration.<key>}), whether that key is translated, and the
     * text shown, to {@code config_audit.json} in the run folder: {@code -PharnessScene=config_audit}.
     */
    static void configAudit() {
        com.google.gson.JsonArray rows = new com.google.gson.JsonArray();
        for (var entry : net.neoforged.fml.config.ModConfigs.getFileMap().entrySet()) {
            var config = entry.getValue();
            if (!config.getModId().equals(BarelyFunctionalContraptions.MOD_ID) || !(config.getSpec() instanceof net.neoforged.neoforge.common.ModConfigSpec spec)) continue;
            auditLevel(rows, entry.getKey(), spec, spec.getSpec(), new java.util.ArrayList<>());
        }
        try {
            java.nio.file.Files.writeString(java.nio.file.Path.of("config_audit.json"), new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(rows));
            BarelyFunctionalContraptions.LOGGER.warn("CONFIG AUDIT wrote {} entries", rows.size());
        } catch (IOException e) {
            BarelyFunctionalContraptions.LOGGER.error("CONFIG AUDIT failed", e);
        }
    }

    static void auditLevel(com.google.gson.JsonArray rows, String file, net.neoforged.neoforge.common.ModConfigSpec spec,
                                   com.electronwill.nightconfig.core.UnmodifiableConfig level, java.util.List<String> path) {
        for (var e : level.entrySet()) {
            java.util.List<String> keyPath = new java.util.ArrayList<>(path);
            keyPath.add(e.getKey());
            Object value = e.getRawValue();
            String key;
            String comment;
            boolean section = value instanceof com.electronwill.nightconfig.core.UnmodifiableConfig;
            if (value instanceof net.neoforged.neoforge.common.ModConfigSpec.ValueSpec vs) {
                key = vs.getTranslationKey();
                comment = vs.getComment();
            } else {
                key = spec.getLevelTranslationKey(keyPath);
                comment = spec.getLevelComment(keyPath);
            }
            if (key == null) key = BarelyFunctionalContraptions.MOD_ID + ".configuration." + e.getKey();
            com.google.gson.JsonObject row = new com.google.gson.JsonObject();
            row.addProperty("file", file);
            row.addProperty("path", String.join(".", keyPath));
            row.addProperty("section", section);
            row.addProperty("key", key);
            row.addProperty("translated", net.minecraft.locale.Language.getInstance().has(key));
            row.addProperty("label", net.minecraft.locale.Language.getInstance().getOrDefault(key));
            row.addProperty("width", net.minecraft.client.Minecraft.getInstance().font.width(net.minecraft.locale.Language.getInstance().getOrDefault(key)));
            row.addProperty("tooltip", net.minecraft.locale.Language.getInstance().has(key + ".tooltip") ? net.minecraft.locale.Language.getInstance().getOrDefault(key + ".tooltip") : null);
            row.addProperty("comment", comment);
            rows.add(row);
            if (section) auditLevel(rows, file, spec, (com.electronwill.nightconfig.core.UnmodifiableConfig) value, keyPath);
        }
    }

    /** Opens the in-game config screen for one of the mod's config files, the way Mods > Config > (file) does. */
    static void openConfig(Minecraft mc, String fileName) {
        var config = net.neoforged.fml.config.ModConfigs.getFileMap().get(fileName);
        if (config == null) {
            BarelyFunctionalContraptions.LOGGER.warn("Harness: no config file {}", fileName);
            return;
        }
        var parent = new net.neoforged.neoforge.client.gui.ConfigurationScreen(
                ModList.get().getModContainerById(BarelyFunctionalContraptions.MOD_ID).orElseThrow(), null);
        McClient.setScreen(mc, new net.neoforged.neoforge.client.gui.ConfigurationScreen.ConfigurationSectionScreen(parent, config.getType(), config,
                net.minecraft.network.chat.Component.translatable("barelyfunctionalcontraptions.configuration.section." + fileName.replace("barelyfunctionalcontraptions-", "barelyfunctionalcontraptions.").replace("-", ".") + ".title")));
    }

    /** Presses the button labelled {@code label} on the open screen (searching nested lists), like a click. */
    static void pressButton(Minecraft mc, String label) {
        if (McClient.screen(mc) == null || !pressIn(McClient.screen(mc).children(), label)) {
            BarelyFunctionalContraptions.LOGGER.warn("Harness: no button '{}' on {}", label, McClient.screen(mc));
        }
    }

    static boolean pressIn(java.util.List<? extends net.minecraft.client.gui.components.events.GuiEventListener> children, String label) {
        // A config row is a container holding a label widget ("Zero Point Energy Module...") and its "Edit..." button.
        boolean labelHere = children.stream().anyMatch(c -> c instanceof net.minecraft.client.gui.components.AbstractWidget w
                && w.getMessage().getString().startsWith(label));
        for (var child : children) {
            if (child instanceof net.minecraft.client.gui.components.Button button
                    && (labelHere || button.getMessage().getString().equals(label))) {
                button.onPress(new net.minecraft.client.input.KeyEvent(257, 0, 0));
                return true;
            }
        }
        for (var child : children) {
            if (child instanceof net.minecraft.client.gui.components.events.ContainerEventHandler container && pressIn(container.children(), label)) {
                return true;
            }
        }
        return false;
    }

    /** Opens the creative inventory on {@code tab} (set before opening, so the screen also turns to that tab's page). */
    static void openCreativeTab(Minecraft mc, net.minecraft.world.item.CreativeModeTab tab) {
        try {
            var field = net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen.class.getDeclaredField("selectedTab");
            field.setAccessible(true);
            field.set(null, tab);
        } catch (ReflectiveOperationException e) {
            BarelyFunctionalContraptions.LOGGER.warn("Harness: could not preselect the creative tab", e);
        }
        McClient.setScreen(mc, new net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen(
                mc.player, mc.player.connection.enabledFeatures(), true));
    }

    static BlockPos reservoirPos;

    /** A Fluid Reservoir on a 2x2 pool in the sky, watering a Mycelial Generator beside it, plus one on dry stone. */
    static void reservoirScene(MinecraftServer server) {
        ServerLevel level = server.overworld();
        BlockPos base = origin.offset(-1, 20, -6);
        for (int x = -1; x <= 4; x++) {
            for (int z = -1; z <= 3; z++) {
                level.setBlock(base.offset(x, 0, z), Blocks.STONE.defaultBlockState(), 3);
                boolean pool = x >= 0 && x <= 1 && z >= 0 && z <= 1;
                level.setBlock(base.offset(x, 1, z), pool ? Blocks.WATER.defaultBlockState()
                        : x <= 2 ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 3);
            }
        }
        reservoirPos = base.offset(0, 2, 0);
        level.setBlock(reservoirPos, ModBlocks.FLUID_RESERVOIR.get().defaultBlockState(), 3);
        if (level.getBlockEntity(reservoirPos) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.FluidReservoirBlockEntity be) {
            be.getTank().generate(5_500);
            be.setItem(0, new ItemStack(Items.BUCKET, 3));
        }
        BlockPos generatorPos = reservoirPos.west();
        level.setBlock(generatorPos, com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.MYCELIAL_GENERATOR.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.block.MycelialGeneratorBlock.FACING, Direction.SOUTH), 3);
        if (level.getBlockEntity(generatorPos) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.MycelialGeneratorBlockEntity generator) {
            generator.getInventory().setStackInSlot(com.jax3.barelyfunctionalcontraptions.capability.GeneratorItemHandler.FUEL_SLOT,
                    new ItemStack(Items.RED_MUSHROOM, 32));
            generator.getTank().fillInternal(net.neoforged.neoforge.transfer.fluid.FluidResource.of(net.minecraft.world.level.material.Fluids.WATER), 100_000);
        }
        // A second reservoir on dry stone, half full, to show the water level in its windows.
        BlockPos dry = base.offset(3, 1, 1);
        level.setBlock(dry, ModBlocks.FLUID_RESERVOIR.get().defaultBlockState(), 3);
        if (level.getBlockEntity(dry) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.FluidReservoirBlockEntity be) {
            be.getTank().generate(5_000);
        }
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 150 32", base.getX() + 3.5, base.getY() + 4, base.getZ() + 5.5));
    }

    static void openReservoir(MinecraftServer server) {
        ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
        if (player.level().getBlockEntity(reservoirPos) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.FluidReservoirBlockEntity be) {
            player.openMenu(be, reservoirPos);
        }
    }

    /** The crafted contraptions, in the order docs/REFERENCE.md shows them. */
    static final String[] RECIPES = {"functional_machine_block", "mycelial_generator", "wrench", "mechanical_separator",
            "automatic_shears", "fluid_reservoir", "hume_energy_cube", "zero_point_energy_module"};

    /**
     * The Creative Generator powering three contraptions at once: a separator with wool on one side, Automatic Shears
     * on the other and two Hume Energy Cubes stacked on top (charging).
     */
    static void creativeScene(MinecraftServer server) {
        ServerLevel level = server.overworld();
        BlockPos base = origin.offset(30, 30, -4);
        for (int x = -2; x <= 2; x++) for (int z = -1; z <= 1; z++) level.setBlock(base.offset(x, -1, z), Blocks.SMOOTH_STONE.defaultBlockState(), 3);
        level.setBlock(base.west(), ModBlocks.MECHANICAL_SEPARATOR.get().defaultBlockState().setValue(MechanicalSeparatorBlock.FACING, Direction.SOUTH), 3);
        if (level.getBlockEntity(base.west()) instanceof MechanicalSeparatorBlockEntity separator) {
            separator.getInventory().setStack(SeparatorInventory.INPUT, ResourceWoolItem.create(BarelyFunctionalContraptions.id("gold"), 16));
        }
        level.setBlock(base.east(), ModBlocks.AUTOMATIC_SHEARS.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.block.AutomaticShearsBlock.FACING, Direction.SOUTH), 3);
        level.setBlock(base, ModBlocks.CREATIVE_GENERATOR.get().defaultBlockState(), 3);
        placeCube(level, base.above(), 0);
        placeCube(level, base.above(2), 0);
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 20", base.getX() + 0.5, base.getY() + 2, base.getZ() + 5.0));
    }

    static BlockPos zeroPointBase;

    /**
     * A linked pair of Zero Point Energy Modules: one on a stone floor pointing up, one under a stone overhang six
     * blocks above pointing down, with the beam between them, charging a Hume Energy Cube beside the floor module.
     */
    static void zeroPointScene(MinecraftServer server) {
        ServerLevel level = server.overworld();
        BlockPos base = origin.offset(48, 30, -4);
        zeroPointBase = base;
        for (int x = -3; x <= 3; x++) for (int z = -2; z <= 2; z++) level.setBlock(base.offset(x, -1, z), Blocks.SMOOTH_STONE.defaultBlockState(), 3);
        // A pillar behind and an overhang over the floor module.
        for (int y = 0; y <= 6; y++) level.setBlock(base.offset(0, y, -2), Blocks.STONE_BRICKS.defaultBlockState(), 3);
        for (int x = -1; x <= 1; x++) for (int z = -2; z <= 0; z++) level.setBlock(base.offset(x, 7, z), Blocks.STONE_BRICKS.defaultBlockState(), 3);
        var module = ModBlocks.ZERO_POINT_ENERGY_MODULE.get().defaultBlockState();
        var facing = com.jax3.barelyfunctionalcontraptions.block.ZeroPointEnergyModuleBlock.FACING;
        level.setBlock(base, module.setValue(facing, Direction.UP), 3);
        level.setBlock(base.above(6), module.setValue(facing, Direction.DOWN), 3);
        placeCube(level, base.east(), 0);
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 -12", base.getX() + 0.5, base.getY() + 1, base.getZ() + 8.5));
    }

    static BlockPos cableBase;

    /**
     * A running Mycelial Generator feeding a run of Energy Cables: straight on into a Hume Energy Cube, branching off
     * to a Mechanical Separator, and up a riser into Automatic Shears.
     */
    static void cableScene(MinecraftServer server) {
        ServerLevel level = server.overworld();
        BlockPos base = origin.offset(64, 30, -4);
        cableBase = base;
        for (int x = -2; x <= 7; x++) for (int z = -3; z <= 4; z++) {
            level.setBlock(base.offset(x, -1, z), Blocks.SMOOTH_STONE.defaultBlockState(), 3);
            for (int y = 0; y <= 4; y++) level.setBlock(base.offset(x, y, z), Blocks.AIR.defaultBlockState(), 3);
        }
        level.setBlock(base, com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.MYCELIAL_GENERATOR.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.block.MycelialGeneratorBlock.FACING, Direction.SOUTH), 3);
        if (level.getBlockEntity(base) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.MycelialGeneratorBlockEntity generator) {
            generator.getInventory().setStackInSlot(com.jax3.barelyfunctionalcontraptions.capability.GeneratorItemHandler.FUEL_SLOT, new ItemStack(Items.RED_MUSHROOM, 32));
            generator.getTank().fillInternal(net.neoforged.neoforge.transfer.fluid.FluidResource.of(net.minecraft.world.level.material.Fluids.WATER), 8000);
        }
        placeCube(level, base.east(5), 0);
        level.setBlock(base.offset(3, 0, 3), ModBlocks.MECHANICAL_SEPARATOR.get().defaultBlockState().setValue(MechanicalSeparatorBlock.FACING, Direction.SOUTH), 3);
        if (level.getBlockEntity(base.offset(3, 0, 3)) instanceof MechanicalSeparatorBlockEntity be) {
            be.getInventory().setStack(SeparatorInventory.INPUT, ResourceWoolItem.create(BarelyFunctionalContraptions.id("iron"), 16));
        }
        level.setBlock(base.offset(1, 3, 0), ModBlocks.AUTOMATIC_SHEARS.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.block.AutomaticShearsBlock.FACING, Direction.SOUTH), 3);
        var cable = ModBlocks.ENERGY_CABLE.get();
        for (BlockPos pos : java.util.List.of(base.east(1), base.east(2), base.east(3), base.east(4), base.offset(3, 0, 1), base.offset(3, 0, 2),
                base.offset(1, 1, 0), base.offset(1, 2, 0))) {
            level.setBlock(pos, cable.withConnections(cable.defaultBlockState(), level, pos), 3);
        }
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 200 25", base.getX() + 0.5, base.getY() + 2, base.getZ() + 7.0));
    }

    static BlockPos pipeBase;

    /**
     * A Fluid Reservoir on a 2x2 pool, piping water to two Mycelial Generators: one straight ahead and one up a riser
     * on a stone ledge.
     */
    static void pipeScene(MinecraftServer server) {
        ServerLevel level = server.overworld();
        BlockPos base = origin.offset(80, 30, -4);
        pipeBase = base.south();
        for (int x = -3; x <= 7; x++) for (int z = -3; z <= 5; z++) {
            level.setBlock(base.offset(x, -2, z), Blocks.SMOOTH_STONE.defaultBlockState(), 3);
            level.setBlock(base.offset(x, -1, z), Blocks.SMOOTH_STONE.defaultBlockState(), 3);
            for (int y = 0; y <= 4; y++) level.setBlock(base.offset(x, y, z), Blocks.AIR.defaultBlockState(), 3);
        }
        for (int x = -1; x <= 0; x++) for (int z = -1; z <= 0; z++) level.setBlock(base.offset(x, -1, z), Blocks.WATER.defaultBlockState(), 3);
        level.setBlock(base, ModBlocks.FLUID_RESERVOIR.get().defaultBlockState(), 3);
        var generator = com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.MYCELIAL_GENERATOR.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.block.MycelialGeneratorBlock.FACING, Direction.SOUTH);
        level.setBlock(base.offset(5, 0, 1), generator, 3);
        for (int y = 0; y <= 1; y++) level.setBlock(base.offset(3, y, -2), Blocks.STONE_BRICKS.defaultBlockState(), 3);
        level.setBlock(base.offset(3, 2, -2), generator, 3);
        var pipe = ModBlocks.FLUID_PIPE.get();
        for (BlockPos pos : java.util.List.of(base.south(), base.offset(1, 0, 1), base.offset(2, 0, 1), base.offset(3, 0, 1), base.offset(4, 0, 1),
                base.offset(3, 0, 0), base.offset(3, 0, -1), base.offset(3, 1, -1), base.offset(3, 2, -1))) {
            level.setBlock(pos, pipe.withConnections(pipe.defaultBlockState(), level, pos), 3);
        }
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 200 25", base.getX() + 0.5, base.getY() + 2, base.getZ() + 8.0));
    }

    static BlockPos itemPipeBase;

    /**
     * Automatic Shears full of Iron Wool, piped into the side of a powered Mechanical Separator, whose bottom output is
     * piped on into a chest.
     */
    static void itemPipeScene(MinecraftServer server) {
        ServerLevel level = server.overworld();
        BlockPos base = origin.offset(96, 30, -4);
        itemPipeBase = base;
        for (int x = -3; x <= 7; x++) for (int z = -3; z <= 5; z++) {
            level.setBlock(base.offset(x, -1, z), Blocks.SMOOTH_STONE.defaultBlockState(), 3);
            for (int y = 0; y <= 4; y++) level.setBlock(base.offset(x, y, z), Blocks.AIR.defaultBlockState(), 3);
        }
        level.setBlock(base, ModBlocks.AUTOMATIC_SHEARS.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.block.AutomaticShearsBlock.FACING, Direction.SOUTH), 3);
        if (level.getBlockEntity(base) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.AutomaticShearsBlockEntity shears) {
            shears.setItem(0, ResourceWoolItem.create(BarelyFunctionalContraptions.id("iron"), 64));
            shears.setItem(1, ResourceWoolItem.create(BarelyFunctionalContraptions.id("iron"), 64));
        }
        BlockPos separatorPos = base.offset(3, 1, 0);
        level.setBlock(separatorPos, ModBlocks.MECHANICAL_SEPARATOR.get().defaultBlockState().setValue(MechanicalSeparatorBlock.FACING, Direction.SOUTH), 3);
        level.setBlock(separatorPos.north(), ModBlocks.CREATIVE_GENERATOR.get().defaultBlockState(), 3);
        level.setBlock(base.offset(6, 0, 0), Blocks.CHEST.defaultBlockState(), 3);
        var pipe = ModBlocks.ITEM_PIPE.get();
        for (BlockPos pos : java.util.List.of(base.east(1), base.offset(1, 1, 0), base.offset(2, 1, 0), base.east(3), base.east(4), base.east(5))) {
            level.setBlock(pos, pipe.withConnections(pipe.defaultBlockState(), level, pos), 3);
        }
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 200 25", base.getX() + 2.0, base.getY() + 2, base.getZ() + 7.5));
    }

    static BlockPos sidewaysBase;

    /**
     * Zero Point modules on walls: an east-west pair across a 6-block room with red and yellow glass in the gap, and a
     * north-south pair crossing above it, plus a floor-to-ceiling pair in the corner for comparison.
     */
    static void sidewaysScene(MinecraftServer server) {
        ServerLevel level = server.overworld();
        BlockPos base = origin.offset(112, 30, -4);
        sidewaysBase = base;
        for (int x = -2; x <= 8; x++) for (int z = -4; z <= 4; z++) {
            level.setBlock(base.offset(x, -1, z), Blocks.SMOOTH_STONE.defaultBlockState(), 3);
            for (int y = 0; y <= 6; y++) level.setBlock(base.offset(x, y, z), Blocks.AIR.defaultBlockState(), 3);
        }
        // Two walls, 7 apart, east and west.
        for (int y = 0; y <= 4; y++) for (int z = -3; z <= 3; z++) {
            level.setBlock(base.offset(-1, y, z), Blocks.STONE_BRICKS.defaultBlockState(), 3);
            level.setBlock(base.offset(7, y, z), Blocks.STONE_BRICKS.defaultBlockState(), 3);
        }
        var module = ModBlocks.ZERO_POINT_ENERGY_MODULE.get().defaultBlockState();
        var facing = com.jax3.barelyfunctionalcontraptions.block.ZeroPointEnergyModuleBlock.FACING;
        level.setBlock(base.above(), module.setValue(facing, Direction.EAST), 3);
        level.setBlock(base.offset(6, 1, 0), module.setValue(facing, Direction.WEST), 3);
        level.setBlock(base.offset(2, 1, 0), Vanilla.stainedGlass(DyeColor.RED).defaultBlockState(), 3);
        level.setBlock(base.offset(4, 1, 0), Vanilla.stainedGlassPane(DyeColor.YELLOW).defaultBlockState(), 3);
        // A north-south pair higher up, hanging off two pillars.
        for (int y = 0; y <= 4; y++) {
            level.setBlock(base.offset(3, y, -4), Blocks.STONE_BRICKS.defaultBlockState(), 3);
        }
        level.setBlock(base.offset(3, 3, -3), module.setValue(facing, Direction.SOUTH), 3);
        level.setBlock(base.offset(3, 3, 3), module.setValue(facing, Direction.NORTH), 3);
        level.setBlock(base.offset(3, 3, 4), Blocks.STONE_BRICKS.defaultBlockState(), 3);
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 25", base.getX() + 3.5, base.getY() + 5, base.getZ() + 10.0));
    }

    /**
     * Three pairs of sheep bred the vanilla way on a grass pad: Iron + Iron, Gold + plain white, Diamond + Emerald.
     * Each lamb is born infused with one of its parents' resources.
     */
    static void breedingScene(MinecraftServer server) {
        ServerLevel level = server.overworld();
        BlockPos base = origin.offset(128, 30, -4);
        for (int x = -2; x <= 8; x++) for (int z = -3; z <= 3; z++) {
            level.setBlock(base.offset(x, -1, z), Blocks.GRASS_BLOCK.defaultBlockState(), 3);
            for (int y = 0; y <= 3; y++) level.setBlock(base.offset(x, y, z), Blocks.AIR.defaultBlockState(), 3);
        }
        String[][] pairs = {{"iron", "iron"}, {"gold", null}, {"diamond", "emerald"}};
        for (int i = 0; i < pairs.length; i++) {
            Sheep a = null, b = null;
            for (int k = 0; k < 2; k++) {
                Sheep sh = Vanilla.SHEEP.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                if (sh == null) return;
                sh.setNoAi(true);
                sh.snapTo(base.getX() + i * 3 + 0.5 + k * 1.2, base.getY(), base.getZ() - 0.5, 200, 0);
                if (pairs[i][k] != null) {
                    SheepInfusionEvents.setInfusion(sh, new SheepInfusion(Optional.of(BarelyFunctionalContraptions.id(pairs[i][k])), 9, 0));
                }
                level.addFreshEntity(sh);
                if (k == 0) a = sh; else b = sh;
            }
            var before = new java.util.HashSet<>(level.getEntitiesOfClass(Sheep.class, a.getBoundingBox().inflate(3), Sheep::isBaby));
            a.spawnChildFromBreeding(level, b);
            // Move the new lamb to the front so it isn't hidden behind its parents.
            for (Sheep lamb : level.getEntitiesOfClass(Sheep.class, a.getBoundingBox().inflate(3), l -> l.isBaby() && !before.contains(l))) {
                lamb.setNoAi(true);
                lamb.snapTo(base.getX() + i * 3 + 1.1, base.getY(), base.getZ() + 1.3, 200, 0);
            }
        }
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 30", base.getX() + 4.0, base.getY() + 3, base.getZ() + 6.0));
    }

    static BlockPos tankBase;

    /**
     * Fluid Tanks: a 2x2x2 group a little over half full of water, a 3-high tower of lava two thirds full, a single
     * tank a quarter full, and an L of three water tanks, on a stone pad.
     */
    static void tankScene(MinecraftServer server) {
        ServerLevel level = server.overworld();
        BlockPos base = origin.offset(144, 30, -4);
        tankBase = base;
        for (int x = -3; x <= 10; x++) for (int z = -4; z <= 4; z++) {
            level.setBlock(base.offset(x, -1, z), Blocks.SMOOTH_STONE.defaultBlockState(), 3);
            for (int y = 0; y <= 5; y++) level.setBlock(base.offset(x, y, z), Blocks.AIR.defaultBlockState(), 3);
        }
        var tank = ModBlocks.FLUID_TANK.get().defaultBlockState();
        var water = net.neoforged.neoforge.transfer.fluid.FluidResource.of(net.minecraft.world.level.material.Fluids.WATER);
        var lava = net.neoforged.neoforge.transfer.fluid.FluidResource.of(net.minecraft.world.level.material.Fluids.LAVA);
        java.util.function.BiConsumer<BlockPos, Object[]> fill = (pos, f) -> {
            if (level.getBlockEntity(pos) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.FluidTankBlockEntity be) {
                be.storage().set(0, (net.neoforged.neoforge.transfer.fluid.FluidResource) f[0], (Integer) f[1]);
            }
        };
        // 2x2x2 of water: 70,000 of 128,000 mB (the group settles it: bottom full, top a little over a third).
        for (int x = 0; x <= 1; x++) for (int y = 0; y <= 1; y++) for (int z = 0; z <= 1; z++) level.setBlock(base.offset(x, y, z), tank, 3);
        for (int x = 0; x <= 1; x++) for (int z = 0; z <= 1; z++) fill.accept(base.offset(x, 0, z), new Object[]{water, 16_000});
        fill.accept(base.offset(0, 1, 0), new Object[]{water, 6_000});
        // A 3-high tower of lava, two thirds full.
        for (int y = 0; y <= 2; y++) level.setBlock(base.offset(4, y, 0), tank, 3);
        fill.accept(base.offset(4, 0, 0), new Object[]{lava, 16_000});
        fill.accept(base.offset(4, 1, 0), new Object[]{lava, 16_000});
        // A single tank, a quarter full of water.
        level.setBlock(base.offset(6, 0, 1), tank, 3);
        fill.accept(base.offset(6, 0, 1), new Object[]{water, 4_000});
        // An L of three, half full.
        level.setBlock(base.offset(8, 0, 0), tank, 3);
        level.setBlock(base.offset(8, 0, 1), tank, 3);
        level.setBlock(base.offset(9, 0, 1), tank, 3);
        fill.accept(base.offset(8, 0, 0), new Object[]{water, 24_000 > 16_000 ? 16_000 : 0});
        fill.accept(base.offset(8, 0, 1), new Object[]{water, 8_000});
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 28", base.getX() + 4.5, base.getY() + 4, base.getZ() + 8.5));
    }

    /** Opens the floor module's GUI for the player. */
    static void openZeroPointGui(MinecraftServer server) {
        ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
        if (server.overworld().getBlockEntity(zeroPointBase) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.ZeroPointEnergyModuleBlockEntity be) {
            player.openMenu(be, zeroPointBase);
        }
    }

    static BlockPos cubeBase;

    /**
     * Hume Energy Cubes: a 2x2x2 group charged by a running generator, a single empty cube, and a full single one,
     * so the window levels can be compared.
     */
    static void cubeScene(MinecraftServer server) {
        ServerLevel level = server.overworld();
        cubeBase = origin.offset(-14, 30, -4);
        for (int x = -1; x <= 9; x++) {
            for (int z = -1; z <= 2; z++) level.setBlock(cubeBase.offset(x, -1, z), Blocks.SMOOTH_STONE.defaultBlockState(), 3);
        }
        level.setBlock(cubeBase, com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.MYCELIAL_GENERATOR.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.block.MycelialGeneratorBlock.FACING, Direction.SOUTH), 3);
        if (level.getBlockEntity(cubeBase) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.MycelialGeneratorBlockEntity generator) {
            generator.getInventory().setStackInSlot(com.jax3.barelyfunctionalcontraptions.capability.GeneratorItemHandler.FUEL_SLOT, new ItemStack(Items.RED_MUSHROOM, 32));
            generator.getTank().fillInternal(net.neoforged.neoforge.transfer.fluid.FluidResource.of(net.minecraft.world.level.material.Fluids.WATER), 8000);
        }
        for (int x = 1; x <= 2; x++) for (int y = 0; y <= 1; y++) for (int z = 0; z <= 1; z++) {
            placeCube(level, cubeBase.offset(x, y, z), 0);
        }
        if (level.getBlockEntity(cubeBase.offset(1, 0, 0)) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.EnergyCubeBlockEntity be) {
            be.storage().set(1_000_000);
            if (level.getBlockEntity(cubeBase.offset(2, 0, 0)) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.EnergyCubeBlockEntity b2) b2.storage().set(1_000_000);
            if (level.getBlockEntity(cubeBase.offset(1, 1, 0)) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.EnergyCubeBlockEntity b3) b3.storage().set(1_000_000);
            if (level.getBlockEntity(cubeBase.offset(2, 1, 0)) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.EnergyCubeBlockEntity b4) b4.storage().set(1_000_000);
        }
        // A 3-high tower at 60%: the energy level runs on through all three windows.
        for (int y = 0; y < 3; y++) placeCube(level, cubeBase.offset(5, y, 0), 600_000);
        // A single empty cube and a single full one.
        placeCube(level, cubeBase.offset(7, 0, 0), 0);
        placeCube(level, cubeBase.offset(9, 0, 0), 1_000_000);
        // An L (like a corner of a wall) and a 3x3 ring with no middle: their inside corners need the diagonal check.
        for (int i = 0; i < 4; i++) placeCube(level, cubeBase.offset(1 + i, -1, 5), 500_000);
        for (int i = 1; i < 4; i++) placeCube(level, cubeBase.offset(1, -1, 5 + i), 500_000);
        for (int x = 0; x < 3; x++) for (int z = 0; z < 3; z++) {
            if (x != 1 || z != 1) placeCube(level, cubeBase.offset(7 + x, -1, 5 + z), 500_000);
        }
        // Odd shapes with inward folds: a 2x2 base with a wall on its back row, and a three-step staircase.
        for (int x = 0; x < 2; x++) for (int z = 0; z < 2; z++) placeCube(level, cubeBase.offset(1 + x, -1, 11 + z), 500_000);
        for (int x = 0; x < 2; x++) placeCube(level, cubeBase.offset(1 + x, 0, 11), 500_000);
        for (int step = 0; step < 3; step++) for (int h = 0; h <= step; h++) placeCube(level, cubeBase.offset(6 + step, -1 + h, 11), 500_000);
        // A floating 3x2 slab (to see the connected bottom faces from below).
        for (int x = 0; x < 3; x++) for (int z = 0; z < 2; z++) placeCube(level, cubeBase.offset(12 + x, 4, z), 500_000);
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 18", cubeBase.getX() + 5.5, cubeBase.getY() + 3, cubeBase.getZ() + 9.5));
    }

    static void placeCube(ServerLevel level, BlockPos pos, int energy) {
        level.setBlock(pos, ModBlocks.HUME_ENERGY_CUBE.get().getStateForPlacement(
                new net.minecraft.world.item.context.DirectionalPlaceContext(level, pos, Direction.DOWN, ItemStack.EMPTY, Direction.UP)), 3);
        if (level.getBlockEntity(pos) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.EnergyCubeBlockEntity be) {
            be.storage().set(energy);
        }
    }

    /** The same readout a right-click on the 2x2x2 group gives. */
    static void cubeMessage(MinecraftServer server) {
        ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
        if (player.level().getBlockEntity(cubeBase.offset(1, 0, 0)) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.EnergyCubeBlockEntity be) {
            var group = be.group();
            player.sendOverlayMessage(net.minecraft.network.chat.Component.translatable("message.barelyfunctionalcontraptions.energy_cube.info",
                    group.size(), String.format(java.util.Locale.ROOT, "%,d", group.amount()), String.format(java.util.Locale.ROOT, "%,d", group.capacity()),
                    String.format(java.util.Locale.ROOT, "%,d", group.rate())).withStyle(net.minecraft.ChatFormatting.LIGHT_PURPLE));
        }
    }

    static void setupScene(MinecraftServer server) {
        ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
        ServerLevel level = player.level();
        origin = player.blockPosition();
        for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false", "gamerule advance_time false", "gamerule advance_weather false"}) {
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
        }
        BlockPos o = origin;
        // Clear a stage in front of the player (north).
        for (BlockPos p : BlockPos.betweenClosed(o.offset(-8, 0, -10), o.offset(8, 5, 2))) {
            level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        }
        for (BlockPos p : BlockPos.betweenClosed(o.offset(-8, -1, -10), o.offset(8, -1, 2))) {
            level.setBlock(p, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
        }
        // Infused sheep in a row, side-on to the camera, plus a plain one for comparison.
        Object[][] sheep = {
                {"iron", DyeColor.WHITE, -4}, {"gold", DyeColor.WHITE, -2}, {"diamond", DyeColor.LIGHT_BLUE, 0},
                {"red_mushroom", DyeColor.WHITE, 2}, {null, DyeColor.WHITE, 4}};
        for (Object[] s : sheep) {
            Sheep sh = Vanilla.SHEEP.create(level, EntitySpawnReason.COMMAND);
            sh.snapTo(o.getX() + (int) s[2] + 0.5, o.getY(), o.getZ() - 5 + 0.5, 90, 0);
            sh.setYHeadRot(90);
            sh.setYBodyRot(90);
            sh.setNoAi(true);
            sh.setColor((DyeColor) s[1]);
            if (s[0] != null) {
                SheepInfusionEvents.setInfusion(sh, new SheepInfusion(Optional.of(BarelyFunctionalContraptions.id((String) s[0])), 9, 0));
            }
            level.addFreshEntity(sh);
        }
        // Two separators: one idle, one running (facing the camera).
        BlockPos idle = o.offset(-2, 0, -8), active = o.offset(2, 0, -8);
        level.setBlock(idle, ModBlocks.MECHANICAL_SEPARATOR.get().defaultBlockState().setValue(MechanicalSeparatorBlock.FACING, Direction.SOUTH), 3);
        level.setBlock(active, ModBlocks.MECHANICAL_SEPARATOR.get().defaultBlockState().setValue(MechanicalSeparatorBlock.FACING, Direction.SOUTH), 3);
        level.setBlock(o.offset(0, 0, -8), ModBlocks.MECHANICAL_SEPARATOR.get().defaultBlockState().setValue(MechanicalSeparatorBlock.FACING, Direction.WEST), 3);
        // The running separator is powered by a Mycelial Generator on its east face (Barely Functional Contraptions integration).
        BlockPos generatorPos = o.offset(3, 0, -8);
        level.setBlock(generatorPos, com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.MYCELIAL_GENERATOR.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.block.MycelialGeneratorBlock.FACING, Direction.SOUTH), 3);
        if (level.getBlockEntity(generatorPos) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.MycelialGeneratorBlockEntity generator) {
            generator.getInventory().setStackInSlot(com.jax3.barelyfunctionalcontraptions.capability.GeneratorItemHandler.FUEL_SLOT,
                    new ItemStack(Items.RED_MUSHROOM, 32));
            generator.getTank().fillInternal(net.neoforged.neoforge.transfer.fluid.FluidResource.of(net.minecraft.world.level.material.Fluids.WATER), 8000);
        }
        level.setBlock(o.offset(5, 0, -3), ModBlocks.CREATIVE_GENERATOR.get().defaultBlockState(), 3);
        if (level.getBlockEntity(active) instanceof MechanicalSeparatorBlockEntity be) {
            fill(be, 64);
        }
        // Automatic Shears beside the camera, facing west, with a gold sheep and a plain sheep in its 3x3 area.
        BlockPos shearsPos = o.offset(6, 0, 0);
        level.setBlock(shearsPos, ModBlocks.AUTOMATIC_SHEARS.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.block.AutomaticShearsBlock.FACING, Direction.WEST), 3);
        if (level.getBlockEntity(shearsPos) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.AutomaticShearsBlockEntity shearsBe) {
            shearsBe.getEnergy().set(30_000); // it runs on FE now
        }
        Object[][] shearSheep = {{"gold", 4, 0}, {null, 4, -1}, {"diamond", 3, 1}};
        for (Object[] s : shearSheep) {
            Sheep sh = Vanilla.SHEEP.create(level, EntitySpawnReason.COMMAND);
            sh.snapTo(o.getX() + (int) s[1] + 0.5, o.getY(), o.getZ() + (int) s[2] + 0.5, 90, 0);
            sh.setNoAi(true);
            sh.setColor(DyeColor.WHITE);
            if (s[0] != null) SheepInfusionEvents.setInfusion(sh, new SheepInfusion(Optional.of(BarelyFunctionalContraptions.id((String) s[0])), 9, 0));
            level.addFreshEntity(sh);
        }
        // Inventory: every wool type plus the machine.
        player.getInventory().clearContent();
        player.getInventory().add(new ItemStack(ModItems.MECHANICAL_SEPARATOR.get(), 4));
        player.getInventory().add(new ItemStack(ModItems.CREATIVE_GENERATOR.get(), 1));
        player.getInventory().add(new ItemStack(ModItems.AUTOMATIC_SHEARS.get(), 2));
        player.getInventory().add(new ItemStack(com.jax3.barelyfunctionalcontraptions.registry.ModItems.MYCELIAL_GENERATOR.get(), 4));
        player.getInventory().add(new ItemStack(com.jax3.barelyfunctionalcontraptions.registry.ModItems.WRENCH.get()));
        player.getInventory().add(new ItemStack(Items.RED_MUSHROOM_BLOCK, 8));
        SheepResourceRegistry.server().all().forEach(r -> player.getInventory().add(ResourceWoolItem.create(r.id(), 16)));
        player.getInventory().add(new ItemStack(Items.IRON_BLOCK, 8));
        player.getInventory().add(new ItemStack(Items.SHEARS));
        look(server, 180, 12);
    }

    static void openSeparator(MinecraftServer server) {
        ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
        BlockPos pos = origin.offset(2, 0, -8);
        if (player.level().getBlockEntity(pos) instanceof MechanicalSeparatorBlockEntity be) {
            player.openMenu(be, pos);
        }
    }

    static void openGenerator(MinecraftServer server) {
        ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
        BlockPos pos = origin.offset(3, 0, -8);
        if (player.level().getBlockEntity(pos) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.MycelialGeneratorBlockEntity be) {
            player.openMenu(be, buf -> buf.writeBlockPos(pos));
        }
    }

    static void openAutomaticShears(MinecraftServer server) {
        ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
        BlockPos pos = origin.offset(6, 0, 0);
        if (player.level().getBlockEntity(pos) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.AutomaticShearsBlockEntity be) {
            player.openMenu(be, pos); // the menu needs the position, exactly like a right-click on the block
        }
    }

    /**
     * Checks real player interactions end to end ({@code -PharnessScene=interactions}): placing an Energy Meter
     * against a running Mycelial Generator with a right-click, and sneak-right-clicking an Item Pipe's plug with the
     * wrench. Results are written to the log as "INTERACTION ...".
     */
    static void interactionsTick(Minecraft mc, MinecraftServer server) {
        BlockPos o = origin;
        switch (tick) {
            case 60 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                ServerLevel level = player.level();
                origin = player.blockPosition();
                BlockPos b = origin;
                for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false"}) {
                    server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
                }
                for (BlockPos p : BlockPos.betweenClosed(b.offset(-6, 0, -6), b.offset(6, 4, 2))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                for (BlockPos p : BlockPos.betweenClosed(b.offset(-6, -1, -6), b.offset(6, -1, 2))) level.setBlock(p, Blocks.STONE.defaultBlockState(), 2);
                // A running generator at (-2, 0, -3), a Hume Energy Cube two blocks east of it; the meter goes in between.
                BlockPos gen = b.offset(-2, 0, -3);
                level.setBlock(gen, com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.MYCELIAL_GENERATOR.get().defaultBlockState()
                        .setValue(com.jax3.barelyfunctionalcontraptions.block.MycelialGeneratorBlock.FACING, Direction.SOUTH), 3);
                if (level.getBlockEntity(gen) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.MycelialGeneratorBlockEntity generator) {
                    generator.getInventory().setStackInSlot(com.jax3.barelyfunctionalcontraptions.capability.GeneratorItemHandler.FUEL_SLOT, new ItemStack(Items.RED_MUSHROOM, 32));
                    generator.getTank().fillInternal(net.neoforged.neoforge.transfer.fluid.FluidResource.of(net.minecraft.world.level.material.Fluids.WATER), 8000);
                }
                level.setBlock(gen.east(2), ModBlocks.HUME_ENERGY_CUBE.get().defaultBlockState(), 3);
                // A chest with an Item Pipe on its east side, at (2, 0, -3).
                level.setBlock(b.offset(2, 0, -3), Blocks.CHEST.defaultBlockState(), 3);
                var pipeBlock = ModBlocks.ITEM_PIPE.get();
                level.setBlock(b.offset(3, 0, -3), pipeBlock.withConnections(pipeBlock.defaultBlockState(), level, b.offset(3, 0, -3)), 3);
                player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
                player.getInventory().setItem(0, new ItemStack(ModItems.ENERGY_METER.get(), 4));
                player.getInventory().setItem(1, new ItemStack(com.jax3.barelyfunctionalcontraptions.registry.ModItems.WRENCH.get()));
                // Stand south of the gap, looking north at it: how a player would usually place the meter.
                server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                        String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 30", gen.getX() + 1.5, gen.getY(), gen.getZ() + 2.5));
            });
            case 80 -> {
                // Right-click the floor in the gap between the generator and the cube, holding the meter.
                mc.player.getInventory().setSelectedSlot(0);
                BlockPos floor = origin.offset(-1, -1, -3);
                var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(floor).add(0, 0.5, 0), Direction.UP, floor, false);
                var result = mc.gameMode.useItemOn(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND, hit);
                BarelyFunctionalContraptions.LOGGER.warn("INTERACTION meter place result {}", result);
            }
            case 90 -> server.execute(() -> {
                BlockPos meter = origin.offset(-1, 0, -3);
                var state = server.overworld().getBlockState(meter);
                BarelyFunctionalContraptions.LOGGER.warn("INTERACTION meter state {}", state);
            });
            case 160 -> server.execute(() -> {
                BlockPos meter = origin.offset(-1, 0, -3);
                var level = server.overworld();
                String rate = level.getBlockEntity(meter) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.EnergyMeterBlockEntity be ? be.rate() + " FE/t, total " + be.total() : "no meter";
                long cube = level.getCapability(net.neoforged.neoforge.capabilities.Capabilities.Energy.BLOCK, origin.offset(0, 0, -3), Direction.UP) instanceof net.neoforged.neoforge.transfer.energy.EnergyHandler h ? h.getAmountAsLong() : -1;
                BarelyFunctionalContraptions.LOGGER.warn("INTERACTION meter reads {}; cube holds {}", rate, cube);
            });
            case 170 -> {
                // Sneak + right-click the pipe's west plug with the wrench.
                McClient.setScreen(mc, null);
                mc.player.getInventory().setSelectedSlot(1);
                mc.options.keyShift.setDown(true);
            }
            case 175 -> {
                BlockPos pipe = origin.offset(3, 0, -3);
                // On the top of the pipe's middle, not on the plug: the easy click to make.
                var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(pipe).add(0, 0.19, 0), Direction.UP, pipe, false);
                var result = mc.gameMode.useItemOn(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND, hit);
                BarelyFunctionalContraptions.LOGGER.warn("INTERACTION wrench sneak-click result {} (client sneaking {})", result, mc.player.isShiftKeyDown());
            }
            case 195 -> {
                mc.options.keyShift.setDown(false);
                BarelyFunctionalContraptions.LOGGER.warn("INTERACTION screen after sneak-click: {}", McClient.screen(mc));
                shot(mc, "66_interaction_filter");
            }
            case 200 -> mc.stop();
            default -> {}
        }
    }

    /** Every block added in the latest update, labelled: {@code -PharnessScene=new_blocks}. */
    static void newBlocksTick(Minecraft mc, MinecraftServer server) {
        switch (tick) {
            case 60 -> server.execute(() -> newBlocksScene(server));
            case 70 -> setHudHidden(mc, true);
            case 160 -> shot(mc, "62_new_blocks");
            case 162 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 22", origin.getX() - 4.0, origin.getY() + 2, origin.getZ() + 0.5));
            case 200 -> shot(mc, "63_new_blocks_power");
            case 202 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 22", origin.getX() + 6.0, origin.getY() + 2, origin.getZ() + 0.5));
            case 240 -> shot(mc, "64_new_blocks_pipes");
            case 242 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                BlockPos pipePos = origin.offset(3, 0, -4);
                if (!(player.level().getBlockEntity(pipePos) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.PipeBlockEntity<?> pipe)) return;
                var side = com.jax3.barelyfunctionalcontraptions.blockentity.PipeSide.DEFAULT.withMode(com.jax3.barelyfunctionalcontraptions.blockentity.PipeSide.Mode.PULL);
                for (String id : new String[]{"iron_ingot", "gold_ingot", "copper_ingot", "diamond", "redstone"}) side = side.toggle(net.minecraft.resources.Identifier.withDefaultNamespace(id));
                pipe.setSide(Direction.WEST, side);
                player.getInventory().setItem(0, new ItemStack(com.jax3.barelyfunctionalcontraptions.registry.ModItems.WRENCH.get()));
                player.getInventory().setItem(1, new ItemStack(Items.EMERALD, 16));
                player.getInventory().setItem(2, new ItemStack(Items.LAPIS_LAZULI, 32));
                player.getInventory().setItem(3, new ItemStack(Items.COAL, 64));
                net.minecraft.network.chat.Component title = net.minecraft.network.chat.Component.translatable("gui.barelyfunctionalcontraptions.pipe_filter.title", ModBlocks.ITEM_PIPE.get().getName(),
                        com.jax3.barelyfunctionalcontraptions.block.ConduitBlock.sideNameOf(Direction.WEST));
                player.openMenu(new net.minecraft.world.SimpleMenuProvider(
                        (id, inventory, p) -> new com.jax3.barelyfunctionalcontraptions.menu.PipeFilterMenu(id, inventory, pipe, Direction.WEST), title),
                        buf -> {
                            buf.writeBlockPos(pipePos);
                            Direction.STREAM_CODEC.encode(buf, Direction.WEST);
                        });
            });
            case 246 -> setHudHidden(mc, false);
            case 248 -> com.jax3.barelyfunctionalcontraptions.compat.McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4);
            case 265 -> shot(mc, "65_pipe_filter");
            case 275 -> mc.stop();
            default -> {}
        }
    }

    static void newBlocksScene(MinecraftServer server) {
        ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
        ServerLevel level = player.level();
        origin = player.blockPosition();
        for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false", "gamerule advance_time false", "gamerule advance_weather false"}) {
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
        }
        BlockPos o = origin;
        for (BlockPos p : BlockPos.betweenClosed(o.offset(-12, 0, -10), o.offset(12, 6, 6))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        for (BlockPos p : BlockPos.betweenClosed(o.offset(-12, -1, -10), o.offset(12, -1, 6))) level.setBlock(p, Blocks.POLISHED_ANDESITE.defaultBlockState(), 2);
        int z = -4;
        var panel = ModBlocks.GLOW_PANEL.get().defaultBlockState();
        // Glow Panel in the sun; a Glow Ink sheep on a panel; a panel shaded by stone, with the Contraptions Manual framed on the stone.
        level.setBlock(o.offset(-8, 0, z), panel, 3);
        label(server, o.offset(-8, 1, z), "Glow Panel", "aqua");
        level.setBlock(o.offset(-6, 0, z), panel, 3);
        infusedWorldSheep(level, o.offset(-6, 1, z), "glow_ink", 0, true);
        label(server, o.offset(-6, 3, z), "Glow Ink sheep", "aqua");
        level.setBlock(o.offset(-4, 0, z), panel, 3);
        level.setBlock(o.offset(-4, 1, z), Blocks.STONE_BRICKS.defaultBlockState(), 3);
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), String.format(java.util.Locale.ROOT,
                "summon item_frame %d %d %d {Facing:3b,Fixed:1b,Item:{id:\"barelyfunctionalcontraptions:contraptions_manual\",count:1}}",
                o.getX() - 4, o.getY() + 1, o.getZ() + z + 1));
        label(server, o.offset(-4, 3, z), "Contraptions Manual", "yellow");
        // Energy Meter: a Glow Panel in the sun -> meter -> Hume Energy Cube (a steady 60 FE/t).
        level.setBlock(o.offset(-2, 0, z), panel, 3);
        level.setBlock(o.offset(-1, 0, z), ModBlocks.ENERGY_METER.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.block.EnergyMeterBlock.FACING, Direction.EAST)
                .setValue(com.jax3.barelyfunctionalcontraptions.block.EnergyMeterBlock.SCREEN, Direction.SOUTH), 3);
        level.setBlock(o.offset(0, 0, z), ModBlocks.HUME_ENERGY_CUBE.get().defaultBlockState(), 3);
        label(server, o.offset(-1, 1, z), "Energy Meter", "light_purple");
        // Item Pipes: chest -> Pull (orange) ... Push (green) -> chest.
        level.setBlock(o.offset(2, 0, z), Blocks.CHEST.defaultBlockState(), 3);
        if (level.getBlockEntity(o.offset(2, 0, z)) instanceof net.minecraft.world.Container chest) chest.setItem(0, new ItemStack(Items.IRON_INGOT, 64));
        level.setBlock(o.offset(5, 0, z), Blocks.CHEST.defaultBlockState(), 3);
        var itemPipe = ModBlocks.ITEM_PIPE.get();
        for (int x = 3; x <= 4; x++) level.setBlock(o.offset(x, 0, z), itemPipe.withConnections(itemPipe.defaultBlockState(), level, o.offset(x, 0, z)), 3);
        setSide(level, o.offset(3, 0, z), Direction.WEST, com.jax3.barelyfunctionalcontraptions.blockentity.PipeSide.Mode.PULL);
        setSide(level, o.offset(4, 0, z), Direction.EAST, com.jax3.barelyfunctionalcontraptions.blockentity.PipeSide.Mode.PUSH);
        label(server, o.offset(3, 1, z), "Item Pipe: Pull / Push", "gold");
        // Fluid Pipes: Fluid Tank -> Pull ... Push -> Fluid Tank.
        level.setBlock(o.offset(7, 0, z), ModBlocks.FLUID_TANK.get().defaultBlockState(), 3);
        level.setBlock(o.offset(10, 0, z), ModBlocks.FLUID_TANK.get().defaultBlockState(), 3);
        var fluidPipe = ModBlocks.FLUID_PIPE.get();
        for (int x = 8; x <= 9; x++) level.setBlock(o.offset(x, 0, z), fluidPipe.withConnections(fluidPipe.defaultBlockState(), level, o.offset(x, 0, z)), 3);
        setSide(level, o.offset(8, 0, z), Direction.WEST, com.jax3.barelyfunctionalcontraptions.blockentity.PipeSide.Mode.PULL);
        setSide(level, o.offset(9, 0, z), Direction.EAST, com.jax3.barelyfunctionalcontraptions.blockentity.PipeSide.Mode.PUSH);
        label(server, o.offset(8, 2, z), "Fluid Pipe: Pull / Push", "aqua");
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 15", o.getX() + 1.0, o.getY() + 3, o.getZ() + 8.5));
    }

    /**
     * A charged Hume Energy Cube and a filled Fluid Tank broken with real creative clicks drop themselves with what they
     * held; the items' tooltips show it: {@code -PharnessScene=keep_contents}.
     */
    static void keepContentsTick(Minecraft mc, MinecraftServer server) {
        BlockPos cubePos = origin == null ? null : origin.offset(0, 0, -2);
        BlockPos tankPos = origin == null ? null : origin.offset(1, 0, -2);
        switch (tick) {
            case 60 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                ServerLevel level = player.level();
                origin = player.blockPosition();
                command(server, "gamemode creative @a");
                for (BlockPos p : BlockPos.betweenClosed(origin.offset(-3, 0, -5), origin.offset(3, 3, 2))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                BlockPos c = origin.offset(0, 0, -2), t = origin.offset(1, 0, -2);
                level.setBlock(c, ModBlocks.HUME_ENERGY_CUBE.get().defaultBlockState(), 3);
                level.setBlock(t, ModBlocks.FLUID_TANK.get().defaultBlockState(), 3);
                if (level.getBlockEntity(c) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.EnergyCubeBlockEntity cube) cube.storage().set(750_000);
                if (level.getBlockEntity(t) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.FluidTankBlockEntity tank) {
                    try (var tx = net.neoforged.neoforge.transfer.transaction.Transaction.openRoot()) {
                        tank.getFluidHandler().insert(net.neoforged.neoforge.transfer.fluid.FluidResource.of(net.minecraft.world.level.material.Fluids.LAVA), 12_000, tx);
                        tx.commit();
                    }
                }
                player.getInventory().clearContent();
            });
            // Real creative left clicks on each block.
            case 80 -> { if (mc.gameMode != null) mc.gameMode.startDestroyBlock(cubePos, Direction.UP); }
            case 90 -> { if (mc.gameMode != null) mc.gameMode.startDestroyBlock(tankPos, Direction.UP); }
            case 110 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                for (var e : player.level().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(origin).inflate(6))) {
                    ItemStack item = e.getItem();
                    BarelyFunctionalContraptions.LOGGER.info("DROPPED {} energy={} fluid={}", item,
                            item.get(com.jax3.barelyfunctionalcontraptions.registry.ModDataComponents.MACHINE_CONTENTS.get()),
                            java.util.Optional.ofNullable(item.get(com.jax3.barelyfunctionalcontraptions.registry.ModDataComponents.FLUID_CONTENTS.get())).map(f -> f.copy().getAmount() + " " + f.copy().getHoverName().getString()).orElse("none"));
                    player.getInventory().add(item.copy());
                    e.discard();
                }
                BarelyFunctionalContraptions.LOGGER.info("BLOCKS cube={} tank={}", player.level().getBlockState(origin.offset(0, 0, -2)), player.level().getBlockState(origin.offset(1, 0, -2)));
            });
            case 115 -> command(server, "gamemode survival @a");
            case 125 -> { if (mc.player != null) McClient.setScreen(mc, new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)); }
            case 135 -> hover(mc, 176, 166, 16, 150); // hotbar slot 1: the cube
            case 150 -> shot(mc, "97_cube_keeps_energy");
            case 152 -> hover(mc, 176, 166, 34, 150); // hotbar slot 2: the tank
            case 167 -> shot(mc, "97_tank_keeps_fluid");
            case 175 -> mc.stop();
            default -> {}
        }
    }

    /** For the README: every block on stepped rows, the creative tabs, and every built-in sheep: {@code -PharnessScene=showcase}. */
    static void showcaseTick(Minecraft mc, MinecraftServer server) {
        switch (tick) {
            case 60 -> server.execute(() -> showcaseScene(server));
            case 70 -> {
                setHudHidden(mc, true);
                command(server, "gamemode spectator @a"); // floats where it is put, so the camera can sit up high
            }
            case 75 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 28", origin.getX() + 0.5, origin.getY() + 5, origin.getZ() + 2.5));
            case 158, 228 -> {
                if (mc.player != null) BarelyFunctionalContraptions.LOGGER.info("CAMERA at {} yaw={} pitch={} origin={}", mc.player.position(), mc.player.getYRot(), mc.player.getXRot(), origin);
            }
            case 160 -> shot(mc, "showcase_blocks");
            case 162 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 0 33", origin.getX() + 0.5, origin.getY() + 7, origin.getZ() + 11.0));
            case 230 -> shot(mc, "showcase_sheep");
            case 232 -> {
                command(server, "gamemode creative @a");
                openCreativeTab(mc, com.jax3.barelyfunctionalcontraptions.registry.ContraptionsCreativeTab.MAIN.get());
            }
            case 250 -> shot(mc, "showcase_tab_main");
            case 252 -> openCreativeTab(mc, com.jax3.barelyfunctionalcontraptions.registry.ContraptionsCreativeTab.RESOURCE_WOOL.get());
            case 256, 236 -> com.jax3.barelyfunctionalcontraptions.compat.McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4); // no tooltip in the shot
            case 270 -> shot(mc, "showcase_tab_wool");
            case 272 -> {
                // Scroll to the bottom of the tab, where the spawn eggs are, and point at one for its tooltip.
                if (McClient.screen(mc) != null) McClient.screen(mc).mouseScrolled(213, 120, 0, -20);
            }
            case 276 -> com.jax3.barelyfunctionalcontraptions.compat.McClient.mouseMove(mc, mc.getWindow().handle(), EGG_MOUSE_X, EGG_MOUSE_Y);
            case 290 -> shot(mc, "showcase_tab_eggs");
            case 294 -> {
                com.jax3.barelyfunctionalcontraptions.compat.McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4);
                McClient.setScreen(mc, new GuideScreen());
            }
            case 300 -> {
                if (McClient.screen(mc) instanceof GuideScreen guide) guide.openTab(GuideBook.Tab.RECIPES);
                com.jax3.barelyfunctionalcontraptions.compat.McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4); // no tooltip in the shots
            }
            case 310 -> shot(mc, "99_guide_recipes_machines");
            case 312 -> { if (McClient.screen(mc) instanceof GuideScreen guide) guide.openChapter("Mechanical Separator"); }
            case 322 -> shot(mc, "99_guide_recipes_separator");
            case 324 -> { if (McClient.screen(mc) instanceof GuideScreen guide) guide.openChapter("Infusion Altar"); }
            case 336 -> shot(mc, "99_guide_recipes_altar");
            case 338 -> { if (McClient.screen(mc) instanceof GuideScreen guide) guide.openChapter("Wool Bales"); }
            case 348 -> shot(mc, "99_guide_recipes_bales");
            case 362 -> { if (McClient.screen(mc) instanceof GuideScreen guide) { guide.openTab(GuideBook.Tab.POWER); guide.openChapter("Glow Panels"); } }
            case 372 -> shot(mc, "83_guide_power_tab");
            case 376 -> mc.stop();
            default -> {}
        }
    }

    static final int EGG_MOUSE_X = 455, EGG_MOUSE_Y = 455;

    static final String[][] SHOWCASE_ROWS = {
            {"mechanical_separator", "automatic_shears", "wool_packer", "infusion_altar", "wool_bale"},
            {"mycelial_generator", "zero_point_energy_module", "glow_panel", "blaze_furnace"},
            {"hume_energy_cube", "fluid_tank", "fluid_reservoir", "creative_generator"},
            {"energy_cable", "fluid_pipe", "item_pipe", "energy_meter", "functional_machine_block"},
    };

    static void showcaseScene(MinecraftServer server) {
        ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
        ServerLevel level = player.level();
        origin = player.blockPosition();
        for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false", "gamerule advance_time false",
                "gamerule advance_weather false", "gamerule spawn_mobs false"}) {
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
        }
        BlockPos o = origin;
        for (BlockPos p : BlockPos.betweenClosed(o.offset(-14, 0, -14), o.offset(14, 10, 40))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        for (BlockPos p : BlockPos.betweenClosed(o.offset(-14, -1, -14), o.offset(14, -1, 40))) level.setBlock(p, Blocks.POLISHED_ANDESITE.defaultBlockState(), 2);
        // Stepped rows: the front row on the floor, each further row a block higher, so every label shows.
        for (int row = 0; row < SHOWCASE_ROWS.length; row++) {
            int z = -3 - row * 3, y = row;
            if (y > 0) {
                for (BlockPos p : BlockPos.betweenClosed(o.offset(-9, 0, z - 1), o.offset(9, y - 1, z + 1))) level.setBlock(p, Blocks.SMOOTH_STONE.defaultBlockState(), 2);
            }
            String[] names = SHOWCASE_ROWS[row];
            for (int i = 0; i < names.length; i++) {
                BlockPos at = o.offset((int) Math.round((i - (names.length - 1) / 2.0) * 4), y, z);
                var block = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(BarelyFunctionalContraptions.id(names[i]));
                net.minecraft.world.level.block.state.BlockState state = block.defaultBlockState();
                for (var prop : state.getProperties()) {
                    if (prop.getName().equals("facing") && prop.getPossibleValues().contains(Direction.SOUTH)) {
                        state = setUnchecked(state, prop, Direction.SOUTH);
                    }
                }
                level.setBlock(at, state, 3);
                if (level.getBlockEntity(at) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.WoolBaleBlockEntity bale) {
                    bale.setResource(BarelyFunctionalContraptions.id("gold"));
                    level.sendBlockUpdated(at, bale.getBlockState(), bale.getBlockState(), 3);
                }
                net.minecraft.network.chat.Component name = new ItemStack(block).getHoverName();
                if (names[i].equals("wool_bale")) name = net.minecraft.network.chat.Component.literal("Wool Bale");
                String[] colours = {"light_purple", "gold", "yellow", "aqua"};
                label(server, at.above(), name.getString(), colours[row]);
            }
        }
        // Every built-in sheep in a pen further back, each with its name.
        var resources = com.jax3.barelyfunctionalcontraptions.resource.SheepResourceRegistry.server().all().stream()
                .filter(r -> r.id().getNamespace().equals(BarelyFunctionalContraptions.MOD_ID)).toList();
        // As square a grid as the count allows (5 x 5 for the 25 built-in sheep), so no row is left nearly empty.
        int perRow = (int) Math.ceil(Math.sqrt(resources.size()));
        for (int i = 0; i < resources.size(); i++) {
            var r = resources.get(i);
            int col = i % perRow, row = i / perRow;
            double x = o.getX() + 0.5 + (col - (perRow - 1) / 2.0) * 3.8;
            double z = o.getZ() + 16.5 + row * 4.0;
            Sheep sh = Vanilla.SHEEP.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            sh.snapTo(x, o.getY(), z, 160, 0); // facing the camera, which looks south from in front of the pen
            sh.setYHeadRot(160);
            sh.setYBodyRot(160);
            sh.yBodyRotO = 160;
            sh.setNoAi(true);
            com.jax3.barelyfunctionalcontraptions.entity.SheepInfusionEvents.setInfusion(sh,
                    new com.jax3.barelyfunctionalcontraptions.entity.SheepInfusion(java.util.Optional.of(r.id()), 9, 0));
            level.addFreshEntity(sh);
            double scale = r.appearance().scale();
            label(server, BlockPos.containing(x, o.getY() + 1.1 + (scale > 1 ? 1.1 : 0), z), r.name().getString(), "white");
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    static net.minecraft.world.level.block.state.BlockState setUnchecked(net.minecraft.world.level.block.state.BlockState state,
                                                                                net.minecraft.world.level.block.state.properties.Property prop, Comparable value) {
        return state.setValue(prop, value);
    }

    /** A real left click on the middle of row {@code row} of the open creative screen's item grid, on its banner's title. */
    static void clickCreativeRow(Minecraft mc, int row) {
        if (!(McClient.screen(mc) instanceof net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen screen)) return;
        var window = mc.getWindow();
        double scale = window.getGuiScale();
        long handle = window.handle();
        com.jax3.barelyfunctionalcontraptions.compat.McClient.mouseMove(mc, handle, (screen.getLeftPos() + 60) * scale, (screen.getTopPos() + 26 + row * 18) * scale);
        com.jax3.barelyfunctionalcontraptions.compat.McClient.mouseButton(mc, handle, new net.minecraft.client.input.MouseButtonInfo(com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT, 0), 1);
        com.jax3.barelyfunctionalcontraptions.compat.McClient.mouseButton(mc, handle, new net.minecraft.client.input.MouseButtonInfo(com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT, 0), 0);
        com.jax3.barelyfunctionalcontraptions.compat.McClient.mouseMove(mc, handle, 4, 4);
    }

    /** The GuideME pages, for {@link #guideMeTick}; filled when the scene starts. */
    static java.util.List<String> guidePages = java.util.List.of();

    /**
     * Every page of the GuideME guide in turn, each shot once it has drawn (its diagram included):
     * {@code -PharnessScene=guideme} (needs GuideME, which the dev runs have). Shots are {@code guideme_<page>.png}.
     * {@code -PharnessGuidePage=<prefix>} shoots only the pages whose path starts with it.
     */
    static void guideMeTick(Minecraft mc, MinecraftServer server) {
        int start = 80, per = 50;
        if (tick == 60) {
            setHudHidden(mc, true);
            mc.options.guiScale().set(2);
            mc.execute(mc::resizeGui);
            String only = System.getProperty("barelyfunctionalcontraptions.screenshotHarness.guidePage", "");
            String root = "guides/barelyfunctionalcontraptions/guide/";
            guidePages = mc.getResourceManager().listResources("guides/barelyfunctionalcontraptions/guide", id -> id.getPath().endsWith(".md"))
                    .keySet().stream().map(id -> id.getPath().substring(root.length())).filter(p -> java.util.Arrays.stream(only.split(",")).anyMatch(p::startsWith)).sorted().toList();
            BarelyFunctionalContraptions.LOGGER.info("[harness] {} GuideME pages", guidePages.size());
        }
        if (tick < start) return;
        int i = (tick - start) / per, step = (tick - start) % per;
        if (i >= guidePages.size()) {
            if (step == 5) mc.stop();
            return;
        }
        String page = guidePages.get(i);
        if (step == 0) mc.execute(() -> com.jax3.barelyfunctionalcontraptions.compat.guideme.GuideMeCompat.open(mc.player, page));
        // Park the cursor bottom left, off the navigation toggle (top left), which opens the page list on hover.
        if (step == 10) McClient.mouseMove(mc, mc.getWindow().handle(), 2, mc.getWindow().getScreenHeight() - 2);
        if (step == per - 5) shot(mc, "guideme_" + page.replace(".md", "").replace('/', '_'));
    }

    /** The wrench_dismantle scene. */
    static void wrenchDismantleTick(Minecraft mc, MinecraftServer server) {
        // A survival player with the wrench hits a Wool Packer (with Iron Wool in it) once, through the real
        // attack key: it should break at once and both go into the inventory.
        switch (tick) {
            case 60 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                origin = player.blockPosition();
                server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "gamemode survival @a");
                player.getInventory().clearContent();
                player.getInventory().setItem(0, new ItemStack(com.jax3.barelyfunctionalcontraptions.registry.ModItems.WRENCH.get()));
                player.getInventory().setSelectedSlot(0);
                BlockPos at = origin.offset(0, 0, -2);
                player.level().setBlock(at, ModBlocks.WOOL_PACKER.get().defaultBlockState(), 3);
                if (player.level().getBlockEntity(at) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.WoolPackerBlockEntity be) {
                    be.setItem(com.jax3.barelyfunctionalcontraptions.blockentity.WoolPackerBlockEntity.INPUT, ResourceWoolItem.create(BarelyFunctionalContraptions.id("iron"), 7));
                }
            });
            case 70 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 35", origin.getX() + 0.5, origin.getY(), origin.getZ() + 0.5));
            case 90 -> net.minecraft.client.KeyMapping.click(mc.options.keyAttack.getKey());
            case 110 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                BarelyFunctionalContraptions.LOGGER.warn("DISMANTLE block now {}, furnaces {}, raw iron {}",
                        player.level().getBlockState(origin.offset(0, 0, -2)).getBlock(),
                        player.getInventory().countItem(ModItems.WOOL_PACKER.get()), player.getInventory().countItem(Items.RAW_IRON));
            });
            case 115 -> mc.execute(() -> McClient.setScreen(mc, new InventoryScreen(mc.player)));
            case 135 -> shot(mc, "wrench_dismantle");
            case 140 -> mc.stop();
            default -> {}
        }
    }

    /** The creative_sections scene. */
    static void creativeSectionsTick(Minecraft mc, MinecraftServer server) {
        switch (tick) {
            case 60 -> command(server, "gamemode creative @a");
            case 80 -> openCreativeTab(mc, com.jax3.barelyfunctionalcontraptions.registry.ContraptionsCreativeTab.MAIN.get());
            case 110 -> shot(mc, "28_creative_tab_main");
            case 112 -> clickCreativeRow(mc, 0); // a real click on the Power banner
            case 130 -> shot(mc, "28_creative_tab_main_folded");
            case 132 -> clickCreativeRow(mc, 0);
            case 140 -> openCreativeTab(mc, com.jax3.barelyfunctionalcontraptions.registry.ContraptionsCreativeTab.RESOURCE_WOOL.get());
            case 170 -> shot(mc, "27_creative_tab_wool");
            case 172 -> clickCreativeRow(mc, 0); // Resource Wool
            case 190 -> shot(mc, "27_creative_tab_wool_folded");
            case 192 -> clickCreativeRow(mc, 1); // then Wool Bales, now on the second row: the eggs show
            case 210 -> shot(mc, "27_creative_tab_eggs");
            case 212 -> clickCreativeRow(mc, 0);
            case 214 -> clickCreativeRow(mc, 1);
            case 215 -> mc.stop();
            default -> {}
        }
    }

    /** The config_audit scene. */
    static void configAuditTick(Minecraft mc, MinecraftServer server) {
        // The audit, then a few config screens with the longest labels.
        String[][] screens = {{"synced", null}, {"synced", "Zero Point Energy Module"}, {"synced", "Mycelium Spreading"},
                {"synced", "Sheep Stats"}, {"synced", "Thermal Reaction Chamber"}, {"synced", "Mycelial Generator"}, {"client", null}};
        if (tick == 40) configAudit();
        int i = (tick - 60) / 30, step = (tick - 60) % 30;
        if (tick >= 60 && i < screens.length) {
            if (step == 0) {
                openConfig(mc, "barelyfunctionalcontraptions-" + screens[i][0] + ".toml");
                if (screens[i][1] != null) pressButton(mc, screens[i][1]);
            } else if (step == 20) {
                shot(mc, "config_" + i);
            }
        } else if (tick >= 60) {
            mc.stop();
        }
    }

    /** The default scene, run when no scene is named: the original tour of the mod's blocks and windows. */
    static void defaultTick(Minecraft mc, MinecraftServer server) {
    switch (tick) {
        case 60 -> server.execute(() -> setupScene(server));
        case 90 -> command(server, "bfc generate material slime");
        case 110 -> command(server, "bfc generate item minecraft:amethyst_block");
        case 130 -> command(server, "bfc generate item minecraft:iron_block");
        case 140 -> command(server, "bfc generate item minecraft:emerald_block");
        case 150 -> server.execute(() -> {
            ServerPlayer p = server.getPlayerList().getPlayers().getFirst();
            p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(Items.HONEY_BLOCK));
            server.getCommands().performPrefixedCommand(p.createCommandSourceStack(), "bfc generate hand");
        });
        case 175 -> command(server, "bfc generate remove slime");
        case 190 -> setHudHidden(mc, true);
        case 200 -> shot(mc, "01_world_sheep");
        case 210 -> server.execute(() -> look(server, 180, 28));
        case 240 -> shot(mc, "02_separators");
        case 250 -> {
            setHudHidden(mc, false);
            command(server, "gamemode survival @a");
            mc.execute(() -> McClient.setScreen(mc, new InventoryScreen(mc.player)));
        }
        case 290 -> shot(mc, "03_inventory_jei");
        case 300 -> {
            McClient.setScreen(mc, null);
            server.execute(() -> openSeparator(server));
        }
        case 360 -> shot(mc, "04_separator_gui");
        case 370 -> {
            mc.player.closeContainer();
            if (ModList.get().isLoaded("jei")) {
                com.jax3.barelyfunctionalcontraptions.compat.jei.JeiDevHook.showCategory(true);
            }
        }
        case 410 -> shot(mc, "05_jei_infusion");
        case 420 -> {
            McClient.setScreen(mc, null);
            if (ModList.get().isLoaded("jei")) {
                com.jax3.barelyfunctionalcontraptions.compat.jei.JeiDevHook.showCategory(false);
            }
        }
        case 460 -> {
            shot(mc, "06_jei_separation");
            if (ModList.get().isLoaded("jei")) {
                BarelyFunctionalContraptions.LOGGER.warn("Harness JEI report: {}", com.jax3.barelyfunctionalcontraptions.compat.jei.JeiDevHook.separatorReport());
                BarelyFunctionalContraptions.LOGGER.warn("Harness JEI tag report: {}", com.jax3.barelyfunctionalcontraptions.compat.jei.JeiDevHook.tagReport());
            }
        }
        case 470 -> {
            McClient.setScreen(mc, null);
            server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                    String.format(java.util.Locale.ROOT, "tp @a %d %d %d 200 22", origin.getX() - 1, origin.getY() + 1, origin.getZ() - 2)));
        }
        case 500 -> { setHudHidden(mc, true); shot(mc, "07_sheep_closeup"); }
        case 502 -> {
            setHudHidden(mc, false);
            // Look at the diamond sheep (Jade shows its infusion).
            server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                    String.format(java.util.Locale.ROOT, "tp @a %d.5 %d %d.5 180 30", origin.getX(), origin.getY(), origin.getZ() - 3)));
        }
        case 520 -> shot(mc, "09_jade_sheep");
        case 525 -> server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                String.format(java.util.Locale.ROOT, "tp @a %d.5 %d %d.5 180 25", origin.getX() + 2, origin.getY(), origin.getZ() - 6)));
        case 545 -> shot(mc, "10_jade_separator");
        case 550 -> {
            setHudHidden(mc, false);
            McClient.setScreen(mc, McTest.modListScreen(null));
        }
        case 553 -> {
            // Click the first entry (this mod, sorted A-Z) so the info panel shows its banner.
            var handle = mc.getWindow().handle();
            double scale = mc.getWindow().getGuiScale();
            com.jax3.barelyfunctionalcontraptions.compat.McClient.mouseMove(mc, handle, 70 * scale, 45 * scale);
            com.jax3.barelyfunctionalcontraptions.compat.McClient.mouseButton(mc, handle, new net.minecraft.client.input.MouseButtonInfo(com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT, 0), 1);
            com.jax3.barelyfunctionalcontraptions.compat.McClient.mouseButton(mc, handle, new net.minecraft.client.input.MouseButtonInfo(com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT, 0), 0);
            com.jax3.barelyfunctionalcontraptions.compat.McClient.mouseMove(mc, handle, 2, 2);
        }
        case 560 -> shot(mc, "08_mod_list");
        case 565 -> {
            McClient.setScreen(mc, null);
            server.execute(() -> openGenerator(server));
        }
        case 600 -> shot(mc, "11_generator_gui");
        case 605 -> {
            mc.player.closeContainer();
            server.execute(() -> openAutomaticShears(server));
        }
        case 630 -> shot(mc, "12_automatic_shears_gui");
        case 635 -> {
            mc.player.closeContainer();
            setHudHidden(mc, true);
            command(server, "gamemode spectator @a"); // hover above the sheep instead of falling
            server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                    String.format(java.util.Locale.ROOT, "tp @a %d.5 %d %d.5 -99 24", origin.getX(), origin.getY() + 3, origin.getZ() + 1)));
        }
        case 660 -> shot(mc, "13_automatic_shears");
        case 670 -> server.execute(() -> machineRow(server));
        case 700 -> shot(mc, "14_machine_fronts");
        case 705 -> server.execute(() -> reservoirScene(server));
        case 745 -> shot(mc, "15_fluid_reservoir");
        case 750 -> server.execute(() -> openReservoir(server));
        case 775 -> { setHudHidden(mc, false); }
        case 790 -> shot(mc, "16_fluid_reservoir_gui");
        case 800 -> {
            mc.player.closeContainer();
            setHudHidden(mc, true);
        }
        case 1040 -> {
            mc.player.closeContainer();
            server.execute(() -> cubeScene(server));
        }
        case 1075 -> server.execute(() -> cubeMessage(server));
        case 1080 -> { setHudHidden(mc, false); }
        case 1085 -> shot(mc, "21_energy_cubes");
        case 1090 -> server.execute(() -> {
            ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
            BlockPos pos = cubeBase.offset(1, 0, 0);
            // Stand next to the cube first: menus close when the player is too far away to use the block.
            player.teleportTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 3.5);
            if (player.level().getBlockEntity(pos) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.EnergyCubeBlockEntity be) {
                player.openMenu(be, pos);
            }
        });
        case 1125 -> shot(mc, "22_energy_cube_gui");
        case 1127 -> {
            mc.player.closeContainer();
            setHudHidden(mc, true);
            server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                    String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 160 -55", cubeBase.getX() + 14.5, cubeBase.getY() + 1, cubeBase.getZ() + 3.5)));
        }
        case 1145 -> shot(mc, "23_energy_cubes_below");
        case 1147 -> server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 75", cubeBase.getX() + 5.5, cubeBase.getY() + 7, cubeBase.getZ() + 9.5)));
        case 1165 -> shot(mc, "24_energy_cube_corners");
        case 1167 -> server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 150 35", cubeBase.getX() + 7.0, cubeBase.getY() + 3, cubeBase.getZ() + 17.0)));
        case 1185 -> shot(mc, "25_energy_cube_folds");
        // Crafting recipes, shown in a real crafting table: one every 25 ticks.
        case 1190, 1215, 1240, 1265, 1290, 1315, 1340, 1365 -> {
            int index = (tick - 1190) / 25;
            if (index > 0) mc.player.closeContainer();
            setHudHidden(mc, false);
            server.execute(() -> showRecipe(server, RECIPES[index]));
        }
        case 1210, 1235, 1260, 1285, 1310, 1335, 1360, 1385 -> shot(mc, "recipe_" + RECIPES[(tick - 1210) / 25]);
        case 1390 -> {
            mc.player.closeContainer();
            setHudHidden(mc, true);
            server.execute(() -> creativeScene(server));
        }
        case 1435 -> shot(mc, "26_creative_generator");
        case 1438 -> command(server, "gamemode creative @a");
        case 1445 -> openCreativeTab(mc, com.jax3.barelyfunctionalcontraptions.registry.ContraptionsCreativeTab.RESOURCE_WOOL.get());
        case 1460 -> shot(mc, "27_creative_tab_wool");
        case 1465 -> openCreativeTab(mc, com.jax3.barelyfunctionalcontraptions.registry.ContraptionsCreativeTab.MAIN.get());
        case 1480 -> shot(mc, "28_creative_tab_main");
        case 1485 -> {
            McClient.setScreen(mc, null);
            server.execute(() -> zeroPointScene(server));
        }
        case 1530 -> shot(mc, "29_zero_point_modules");
        case 1532 -> {
            setHudHidden(mc, false);
            command(server, "clear @a");
            server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                    String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 27", zeroPointBase.getX() + 0.5, zeroPointBase.getY(), zeroPointBase.getZ() + 3.0)));
        }
        case 1555 -> shot(mc, "30_zero_point_jade");
        case 1558 -> server.execute(() -> openZeroPointGui(server));
        case 1580 -> shot(mc, "31_zero_point_gui");
        case 1582 -> {
            mc.player.closeContainer();
            server.execute(() -> server.overworld().setBlock(zeroPointBase.above(3), Blocks.STONE.defaultBlockState(), 3));
        }
        case 1595 -> server.execute(() -> openZeroPointGui(server));
        case 1615 -> shot(mc, "32_zero_point_gui_blocked");
        case 1617 -> {
            // Leave the saved test world with a working pair.
            mc.player.closeContainer();
            server.execute(() -> server.overworld().setBlock(zeroPointBase.above(3), Blocks.AIR.defaultBlockState(), 3));
        }
        case 1619 -> {
            // Looking up at the ceiling module, to check the beam reaches its emitter.
            setHudHidden(mc, true);
            server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                    String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 -50", zeroPointBase.getX() + 0.5, zeroPointBase.getY() + 2, zeroPointBase.getZ() + 3.5)));
        }
        case 1640 -> shot(mc, "33_zero_point_beam_top");
        case 1642 -> server.execute(() -> {
            // Stained glass recolours the beam like a beacon's: red, then yellow mixing in to make orange.
            ServerLevel level = server.overworld();
            level.setBlock(zeroPointBase.above(2), Vanilla.stainedGlass(DyeColor.RED).defaultBlockState(), 3);
            level.setBlock(zeroPointBase.above(4), Vanilla.stainedGlass(DyeColor.YELLOW).defaultBlockState(), 3);
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), String.format(java.util.Locale.ROOT,
                    "tp @a %.1f %d %.1f 180 -12", zeroPointBase.getX() + 0.5, zeroPointBase.getY() + 1, zeroPointBase.getZ() + 8.5));
        });
        case 1670 -> shot(mc, "34_zero_point_coloured_beam");
        case 1672 -> server.execute(() -> {
            // A pig wanders into the beam: it is hurt and set on fire.
            var pig = Vanilla.PIG.create(server.overworld(), net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            if (pig != null) {
                pig.setNoAi(true);
                pig.snapTo(zeroPointBase.getX() + 0.5, zeroPointBase.getY() + 0.5, zeroPointBase.getZ() + 0.5, 90, 0);
                server.overworld().addFreshEntity(pig);
            }
        });
        case 1679 -> shot(mc, "35_zero_point_beam_burns");
        case 1681 -> {
            // The advancement tab: everything earned except the hidden "Don't Cross the Streams".
            command(server, "advancement grant @a from barelyfunctionalcontraptions:contraptions/root");
            command(server, "advancement revoke @a only barelyfunctionalcontraptions:contraptions/zero_point_death");
        }
        case 1695 -> {
            var advancements = mc.player.connection.getAdvancements();
            McClient.setScreen(mc, new net.minecraft.client.gui.screens.advancements.AdvancementsScreen(advancements));
            advancements.setSelectedTab(advancements.get(BarelyFunctionalContraptions.id("contraptions/root")), true);
        }
        case 1712 -> McClient.clearToasts(mc);
        case 1715 -> shot(mc, "36_advancements");
        case 1720 -> {
            McClient.setScreen(mc, null);
            server.execute(() -> cableScene(server));
        }
        case 1765 -> shot(mc, "37_energy_cables");
        case 1767 -> {
            setHudHidden(mc, false);
            McClient.clearChat(mc); // the advancement announcements from earlier
            command(server, "clear @a");
            // Standing in front of the first cable, looking down at it, so Jade shows the network.
            server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                    String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 29", cableBase.getX() + 1.5, cableBase.getY(), cableBase.getZ() + 2.5)));
        }
        case 1790 -> shot(mc, "38_energy_cable_jade");
        case 1792 -> server.execute(() -> showRecipe(server, "energy_cable"));
        case 1812 -> shot(mc, "recipe_energy_cable");
        case 1815 -> {
            mc.player.closeContainer();
            setHudHidden(mc, true);
            server.execute(() -> pipeScene(server));
        }
        case 1860 -> shot(mc, "39_fluid_pipes");
        case 1862 -> {
            setHudHidden(mc, false);
            command(server, "clear @a");
            // In front of the pipe beside the reservoir, looking down at it, so Jade shows the network.
            server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                    String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 29", pipeBase.getX() + 0.5, pipeBase.getY(), pipeBase.getZ() + 3.0)));
        }
        case 1885 -> shot(mc, "40_fluid_pipe_jade");
        case 1887 -> server.execute(() -> showRecipe(server, "fluid_pipe"));
        case 1907 -> shot(mc, "recipe_fluid_pipe");
        case 1910 -> {
            mc.player.closeContainer();
            setHudHidden(mc, true);
            server.execute(() -> itemPipeScene(server));
        }
        case 1955 -> shot(mc, "41_item_pipes");
        case 1957 -> {
            setHudHidden(mc, false);
            command(server, "clear @a");
            // In front of the pipe beside the shears, looking down at it, so Jade shows the network.
            server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                    String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 29", itemPipeBase.getX() + 1.5, itemPipeBase.getY(), itemPipeBase.getZ() + 2.5)));
        }
        case 1980 -> shot(mc, "42_item_pipe_jade");
        case 1982 -> server.execute(() -> showRecipe(server, "item_pipe"));
        case 2002 -> shot(mc, "recipe_item_pipe");
        case 2005 -> {
            mc.player.closeContainer();
            openConfig(mc, "barelyfunctionalcontraptions-synced.toml");
        }
        case 2025 -> shot(mc, "43_config_sections");
        case 2027 -> pressButton(mc, "Zero Point Energy Module");
        case 2045 -> shot(mc, "44_config_zero_point");
        case 2047 -> {
            openConfig(mc, "barelyfunctionalcontraptions-synced.toml");
            pressButton(mc, "Mycelium Spreading");
        }
        case 2065 -> shot(mc, "45_config_mycelium");
        case 2067 -> {
            McClient.setScreen(mc, null);
            setHudHidden(mc, true);
            server.execute(() -> sidewaysScene(server));
        }
        case 2110 -> shot(mc, "46_zero_point_sideways");
        case 2111 -> {
            setHudHidden(mc, false);
            command(server, "clear @a");
            // Close enough for the module's menu to stay open.
            server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                    String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 10", sidewaysBase.getX() + 2.5, sidewaysBase.getY(), sidewaysBase.getZ() + 3.5)));
        }
        case 2112 -> server.execute(() -> {
            ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
            if (server.overworld().getBlockEntity(sidewaysBase.above()) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.ZeroPointEnergyModuleBlockEntity be) {
                player.openMenu(be, sidewaysBase.above());
            }
        });
        case 2130 -> shot(mc, "47_zero_point_sideways_gui");
        case 2132 -> {
            mc.player.closeContainer();
            setHudHidden(mc, true);
            server.execute(() -> breedingScene(server));
        }
        case 2175 -> shot(mc, "48_bred_lambs");
        case 2177 -> server.execute(() -> tankScene(server));
        case 2230 -> shot(mc, "49_fluid_tanks");
        case 2232 -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 200 12", tankBase.getX() + 5.0, tankBase.getY(), tankBase.getZ() + 4.5));
        case 2255 -> shot(mc, "50_fluid_tanks_close");
        case 2257 -> {
            setHudHidden(mc, false);
            command(server, "clear @a");
            server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                    String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 20", tankBase.getX() + 1.0, tankBase.getY(), tankBase.getZ() + 4.0)));
        }
        case 2262 -> server.execute(() -> {
            ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
            if (server.overworld().getBlockEntity(tankBase) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.FluidTankBlockEntity be) {
                player.openMenu(be, tankBase);
            }
        });
        case 2280 -> shot(mc, "51_fluid_tank_gui");
        case 2282 -> {
            mc.player.closeContainer();
            server.execute(() -> showRecipe(server, "fluid_tank"));
        }
        case 2302 -> shot(mc, "recipe_fluid_tank");
        case 2305 -> {
            mc.player.closeContainer();
            McClient.setScreen(mc, null);
            setHudHidden(mc, false);
            BarelyFunctionalContraptions.LOGGER.warn("Screenshot harness finished; client definitions loaded: {}", SheepResourceRegistry.client().size());
            mc.stop();
        }
        default -> {}
    }

    }
}
