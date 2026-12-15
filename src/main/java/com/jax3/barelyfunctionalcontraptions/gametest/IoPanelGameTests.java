package com.jax3.barelyfunctionalcontraptions.gametest;

import static com.jax3.barelyfunctionalcontraptions.gametest.ModGameTests.*;

import com.jax3.barelyfunctionalcontraptions.blockentity.RelativeSide;
import com.jax3.barelyfunctionalcontraptions.blockentity.SeparatorInventory;
import com.jax3.barelyfunctionalcontraptions.config.ModConfigs;
import com.jax3.barelyfunctionalcontraptions.item.ResourceWoolItem;
import com.jax3.barelyfunctionalcontraptions.machine.IoMode;
import com.jax3.barelyfunctionalcontraptions.machine.MachineFrame;
import com.jax3.barelyfunctionalcontraptions.menu.MachineMenu;
import com.jax3.barelyfunctionalcontraptions.registry.ModDataComponents;
import com.jax3.barelyfunctionalcontraptions.upgrade.UpgradeType;
import java.util.LinkedHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/** The I/O panel: each processing machine's faces set what hoppers and pipes may do there. */
final class IoPanelGameTests {
    private IoPanelGameTests() {}

    /**
     * Every processing machine (the ones that take cards) has the panel. Off on a face: pipes see nothing there; back to
     * Input/Output: they see it again. Its update tag, read as that machine reads one on a client, carries the panel.
     */
    static void everyProcessingMachineHasThePanel(GameTestHelper h) {
        var machines = new LinkedHashSet<Block>();
        for (UpgradeType type : UpgradeType.values()) machines.addAll(type.machineBlocks());
        h.assertTrue(machines.size() == 8, "eight processing machines, got " + machines);
        BlockPos pos = new BlockPos(2, 2, 2);
        for (Block block : machines) {
            h.setBlock(pos, block);
            var frame = (MachineFrame) h.getLevel().getBlockEntity(h.absolutePos(pos));
            var sides = frame.sideConfig();
            h.assertTrue(sides != null, block + " has an I/O panel");
            RelativeSide top = RelativeSide.TOP;
            sides.set(top, IoMode.OFF);
            h.assertTrue(h.getLevel().getCapability(Capabilities.Item.BLOCK, h.absolutePos(pos), Direction.UP) == null, block + ": Off on top, pipes see nothing there");
            sides.set(top, IoMode.BOTH);
            h.assertTrue(h.getLevel().getCapability(Capabilities.Item.BLOCK, h.absolutePos(pos), Direction.UP) != null, block + ": Input/Output on top, they do");
            // What a client gets: the update tag, read the way that machine reads it, carries its panel.
            sides.set(top, IoMode.INPUT);
            var update = frame.getUpdateTag(h.getLevel().registryAccess());
            BlockPos other = new BlockPos(5, 2, 5);
            h.setBlock(other, block);
            var copy = (MachineFrame) h.getLevel().getBlockEntity(h.absolutePos(other));
            copy.handleUpdateTag(net.minecraft.world.level.storage.TagValueInput.create(net.minecraft.util.ProblemReporter.DISCARDING, h.getLevel().registryAccess(), update));
            h.assertTrue(copy.sideConfig().get(top) == IoMode.INPUT, block + ": its update tag carries its panel to clients, got " + copy.sideConfig().get(top));
            h.setBlock(other, Blocks.AIR);
            h.setBlock(pos, Blocks.AIR);
        }
        h.succeed();
    }

    /** On the trawler's top: Input takes a lure but gives up no catch, Output the other way round, Off neither. */
    static void modesLimitHoppersAndPipes(GameTestHelper h) {
        var trawler = trawler(h, false);
        trawler.setItem(1, new ItemStack(Items.COD, 4));
        var sides = trawler.sideConfig();
        ItemResource lure = ItemResource.of(ResourceWoolItem.create(IRON, 1)), cod = ItemResource.of(Items.COD);
        for (IoMode mode : IoMode.values()) {
            sides.set(RelativeSide.TOP, mode);
            var handler = trawler.itemsFor(Direction.UP);
            if (mode == IoMode.OFF) {
                h.assertTrue(handler == null, "Off: nothing");
                h.assertTrue(trawler.getSlotsForFace(Direction.UP).length == 0, "and hoppers see no slots");
                continue;
            }
            try (Transaction tx = Transaction.openRoot()) {
                int in = handler.insert(lure, 1, tx);
                int out = handler.extract(1, cod, 1, tx);
                h.assertTrue((in > 0) == mode.canInsert(), mode + ": a lure goes in " + mode.canInsert() + ", got " + in);
                h.assertTrue((out > 0) == mode.canExtract(), mode + ": the catch comes out " + mode.canExtract() + ", got " + out);
            }
            h.assertTrue(trawler.canPlaceItemThroughFace(0, ResourceWoolItem.create(IRON, 1), Direction.UP) == mode.canInsert(), mode + ": hoppers alike, in");
            h.assertTrue(trawler.canTakeItemThroughFace(1, new ItemStack(Items.COD), Direction.UP) == mode.canExtract(), mode + ": hoppers alike, out");
        }
        h.assertTrue(trawler.itemsFor(Direction.DOWN) != null && trawler.canTakeItemThroughFace(1, new ItemStack(Items.COD), Direction.DOWN),
                "the other faces are as they were");
        h.succeed();
    }

    /**
     * The window's buttons change a face (a right-click goes back one); the settings are saved, and kept on the machine's
     * item when it's broken.
     */
    static void panelButtonsAndKeptOnItem(GameTestHelper h) {
        BlockPos pos = new BlockPos(1, 1, 1);
        var packer = cardMachine(h, pos, false, ItemStack.EMPTY);
        var player = h.makeMockPlayer(GameType.SURVIVAL);
        var menu = (MachineMenu) packer.createMenu(0, player.getInventory(), player);
        h.assertTrue(menu.sideConfig() == packer.sideConfig(), "its window reaches its panel");
        h.assertTrue(packer.sideConfig().isDefault() && packer.sideConfig().get(RelativeSide.FRONT) == IoMode.BOTH, "every face Input/Output at first");
        menu.clickMenuButton(player, MachineMenu.sideButton(RelativeSide.LEFT, false));
        h.assertTrue(packer.sideConfig().get(RelativeSide.LEFT) == IoMode.INPUT, "a click: Input");
        menu.clickMenuButton(player, MachineMenu.sideButton(RelativeSide.LEFT, false));
        h.assertTrue(packer.sideConfig().get(RelativeSide.LEFT) == IoMode.OUTPUT, "another: Output");
        menu.clickMenuButton(player, MachineMenu.sideButton(RelativeSide.BACK, true));
        h.assertTrue(packer.sideConfig().get(RelativeSide.BACK) == IoMode.OFF, "a right-click from Input/Output: Off");
        h.assertFalse(menu.clickMenuButton(player, MachineMenu.SIDE_BUTTONS + 12), "no seventh face");
        var saved = net.minecraft.world.level.storage.TagValueOutput.createWithContext(net.minecraft.util.ProblemReporter.DISCARDING, h.getLevel().registryAccess());
        packer.saveWithoutMetadata(saved);
        h.assertTrue(saved.buildResult().getStringOr("io_sides", "").equals(".XO..."), "saved as six letters, in FRONT, BACK, LEFT, RIGHT, TOP, BOTTOM order: " + saved.buildResult());
        var drops = Block.getDrops(packer.getBlockState(), h.getLevel(), h.absolutePos(pos), packer);
        String kept = drops.getFirst().get(ModDataComponents.IO_SIDES.get());
        h.assertTrue(kept != null, "kept on its item, got " + drops);
        h.setBlock(pos, Blocks.AIR);
        var placed = cardMachine(h, pos, false, ItemStack.EMPTY);
        placed.applyComponentsFromItemStack(drops.getFirst());
        h.assertTrue(placed.sideConfig().get(RelativeSide.LEFT) == IoMode.OUTPUT && placed.sideConfig().get(RelativeSide.BACK) == IoMode.OFF
                && placed.sideConfig().get(RelativeSide.TOP) == IoMode.BOTH, "placed again, its faces are back");
        placed.sideConfig().reset();
        var unchanged = Block.getDrops(placed.getBlockState(), h.getLevel(), h.absolutePos(pos), placed);
        h.assertTrue(unchanged.getFirst().get(ModDataComponents.IO_SIDES.get()) == null, "a machine with its defaults keeps nothing on its item");
        h.succeed();
    }

    /**
     * The Mechanical Separator's faces start as its config's item sides (front shut, bottom Output), and it pushes its
     * outputs into whichever faces are set to Output: here a chest behind it.
     */
    static void separatorStartsFromConfigAndPushesToOutputs(GameTestHelper h) {
        BlockPos pos = new BlockPos(2, 2, 2);
        var sep = separator(h, pos);
        var sides = sep.sideConfig();
        boolean anySide = ModConfigs.getBool(ModConfigs.SERVER.extractFromAnySide);
        h.assertTrue(sides.get(RelativeSide.FRONT) == IoMode.OFF && sides.get(RelativeSide.BOTTOM) == IoMode.OUTPUT
                && sides.get(RelativeSide.TOP) == (anySide ? IoMode.BOTH : IoMode.INPUT), "from the config: " + sides.get(RelativeSide.FRONT)
                + " " + sides.get(RelativeSide.BOTTOM) + " " + sides.get(RelativeSide.TOP));
        h.assertTrue(sep.itemsFor(sep.ioFront()) == null, "nothing through its front");
        Direction back = RelativeSide.BACK.toDirection(sep.ioFront());
        BlockPos chest = pos.relative(back);
        h.setBlock(chest, Blocks.CHEST);
        sides.set(RelativeSide.BOTTOM, IoMode.OFF);
        sides.set(RelativeSide.BACK, IoMode.OUTPUT);
        sep.getInventory().addOutput(SeparatorInventory.PRIMARY, new ItemStack(Items.RAW_IRON, 3));
        h.succeedWhen(() -> {
            var box = h.getBlockEntity(chest, ChestBlockEntity.class);
            int iron = 0;
            for (int i = 0; i < box.getContainerSize(); i++) if (box.getItem(i).is(Items.RAW_IRON)) iron += box.getItem(i).getCount();
            h.assertTrue(iron == 3, "pushed into the chest behind it, got " + iron);
        });
    }

    /**
     * The four generators that hold items have the panel too: Off on a face hides their items from pipes there, and
     * each one's update tag, read as that generator reads one on a client, carries the panel.
     */
    static void generatorsHaveThePanel(GameTestHelper h) {
        BlockPos pos = new BlockPos(2, 2, 2), other = new BlockPos(5, 2, 2);
        for (Block block : java.util.List.of(com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.BLAZE_FURNACE.get(),
                com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.SHEEP_TREADMILL.get(),
                com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.THERMAL_REACTION_CHAMBER.get(),
                com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.MYCELIAL_GENERATOR.get())) {
            boolean treadmill = block == com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.SHEEP_TREADMILL.get();
            MachineFrame frame = treadmill ? treadmill(h, pos, false, 0) : place(h, pos, block);
            var sides = frame.sideConfig();
            h.assertTrue(sides != null && sides.isDefault(), block + " has an I/O panel, every face Input/Output");
            h.assertTrue(h.getLevel().getCapability(Capabilities.Item.BLOCK, h.absolutePos(pos), Direction.UP) != null, block + ": pipes see its items on top");
            sides.set(RelativeSide.TOP, IoMode.OFF);
            h.assertTrue(h.getLevel().getCapability(Capabilities.Item.BLOCK, h.absolutePos(pos), Direction.UP) == null, block + ": Off on top, they don't");
            sides.set(RelativeSide.TOP, IoMode.INPUT);
            var update = frame.getUpdateTag(h.getLevel().registryAccess());
            MachineFrame copy = treadmill ? treadmill(h, other, false, 0) : place(h, other, block);
            copy.handleUpdateTag(net.minecraft.world.level.storage.TagValueInput.create(net.minecraft.util.ProblemReporter.DISCARDING, h.getLevel().registryAccess(), update));
            h.assertTrue(copy.sideConfig().get(RelativeSide.TOP) == IoMode.INPUT, block + ": its update tag carries its panel to clients, got " + copy.sideConfig().get(RelativeSide.TOP));
            for (BlockPos p : new BlockPos[] {pos, other, pos.north(), other.north()}) h.setBlock(p, Blocks.AIR);
        }
        h.succeed();
    }

    /**
     * The Mycelial Generator's pipes all see one view of its slots (mushrooms and full containers in, empties out); its
     * panel narrows it per face: Input takes mushrooms but gives up no bucket, Output the other way round.
     */
    static void mycelialGeneratorModes(GameTestHelper h) {
        BlockPos pos = new BlockPos(2, 2, 2);
        var generator = (com.jax3.barelyfunctionalcontraptions.blockentity.MycelialGeneratorBlockEntity) place(h, pos,
                com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.MYCELIAL_GENERATOR.get());
        generator.getInventory().setStackInSlot(com.jax3.barelyfunctionalcontraptions.capability.GeneratorItemHandler.CONTAINER_OUT_SLOT, new ItemStack(Items.BUCKET));
        ItemResource mushroom = ItemResource.of(Items.BROWN_MUSHROOM), bucket = ItemResource.of(Items.BUCKET);
        int out = com.jax3.barelyfunctionalcontraptions.capability.GeneratorItemHandler.CONTAINER_OUT_SLOT;
        for (IoMode mode : IoMode.values()) {
            generator.sideConfig().set(RelativeSide.TOP, mode);
            var handler = generator.itemsFor(Direction.UP);
            if (mode == IoMode.OFF) {
                h.assertTrue(handler == null, "Off: nothing");
                continue;
            }
            try (Transaction tx = Transaction.openRoot()) {
                int in = handler.insert(mushroom, 1, tx);
                int taken = handler.extract(out, bucket, 1, tx);
                h.assertTrue((in > 0) == mode.canInsert(), mode + ": a mushroom goes in " + mode.canInsert() + ", got " + in);
                h.assertTrue((taken > 0) == mode.canExtract(), mode + ": the empty bucket comes out " + mode.canExtract() + ", got " + taken);
            }
        }
        h.succeed();
    }

    private static MachineFrame place(GameTestHelper h, BlockPos pos, Block block) {
        h.setBlock(pos, block);
        return (MachineFrame) h.getLevel().getBlockEntity(h.absolutePos(pos));
    }
}
