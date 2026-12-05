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

/** GameTests: Implosion Chamber. Registered in {@link ModGameTests}. */
final class ImplosionChamberGameTests {
    private ImplosionChamberGameTests() {}

    /** Its quirk: with spilling certain, a blast throws 2 of the 8 Gravel it made onto the floor of its pen. */
    static void implosionSpills(GameTestHelper h) {
        BlockPos at = new BlockPos(4, 2, 4);
        var be = implosionAt(h, at);
        be.setSpillChanceOverride(1.0);
        be.setTarget(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ImplosionChamberBlockEntity.Target.GRAVEL);
        be.insertInput(new ItemStack(Items.COBBLESTONE, 16));
        h.runAfterDelay(2, () -> {
            be.catchBlast(h.getLevel());
            ItemStack out = be.inventory().get(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ImplosionChamberBlockEntity.OUTPUT);
            h.assertTrue(out.is(Items.GRAVEL) && out.getCount() == 6, "6 of the 8 Gravel stay in, got " + out);
            h.assertTrue(be.spilled() == 2, "it counts 2 spilled, got " + be.spilled());
            var near = new net.minecraft.world.phys.AABB(h.absolutePos(at)).inflate(2);
            int onFloor = h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, near, e -> e.getItem().is(Items.GRAVEL))
                    .stream().mapToInt(e -> e.getItem().getCount()).sum();
            h.assertTrue(onFloor == 2, "2 Gravel on the floor beside it, found " + onFloor);
            h.succeed();
        });
    }

    /** A hopper under the chamber catches everything: even with spilling certain, nothing spills. */
    static void implosionHopperStopsSpills(GameTestHelper h) {
        BlockPos at = new BlockPos(4, 2, 4);
        var be = implosionAt(h, at);
        h.setBlock(at.below(), Blocks.HOPPER);
        be.setSpillChanceOverride(1.0);
        be.setTarget(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ImplosionChamberBlockEntity.Target.GRAVEL);
        be.insertInput(new ItemStack(Items.COBBLESTONE, 16));
        h.runAfterDelay(2, () -> {
            be.catchBlast(h.getLevel());
            h.assertTrue(be.spilled() == 0, "nothing spills over a hopper, spilled " + be.spilled());
            var near = new net.minecraft.world.phys.AABB(h.absolutePos(at)).inflate(2);
            h.assertTrue(h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, near).isEmpty(), "no items on the floor");
            h.succeed();
        });
    }

    /**
     * It lights an Explosive sheep in its pen, and the blast cracks 8 Cobblestone into Gravel; the next sheep's blast
     * cracks that Gravel into Sand (and 8 more Cobblestone into Gravel). Each spark costs its power.
     */
    static void implosionCracks(GameTestHelper h) {
        BlockPos at = new BlockPos(4, 2, 4);
        var be = implosionAt(h, at);
        be.insertInput(new ItemStack(Items.COBBLESTONE, 32));
        int full = be.getEnergyHandler().getAmountAsInt();
        sheepAt(h, at.offset(-2, 0, 0), BarelyFunctionalContraptions.id("explosive"));
        sheepAt(h, at.offset(2, 0, 0), BarelyFunctionalContraptions.id("explosive"));
        h.runAfterDelay(5, () -> h.assertTrue(be.getEnergyHandler().getAmountAsInt() == full - ModConfigs.getInt(ModConfigs.SERVER.implosionSparkEnergy),
                "a spark costs " + ModConfigs.getInt(ModConfigs.SERVER.implosionSparkEnergy) + " FE"));
        h.succeedWhen(() -> {
            h.assertTrue(be.blasts() >= 2, "two blasts, got " + be.blasts());
            h.assertTrue(be.inventory().get(2).is(Items.SAND) && be.inventory().get(2).getCount() == 8, "8 Sand out, got " + be.inventory().get(2));
            h.assertTrue(be.inventory().get(1).is(Items.GRAVEL) && be.inventory().get(1).getCount() == 8, "8 more Gravel waiting, got " + be.inventory().get(1));
            h.assertTrue(be.inventory().get(0).getCount() == 16, "16 Cobblestone left, got " + be.inventory().get(0));
            h.assertTrue(be.crackedTotal() == 24, "24 items cracked a step, got " + be.crackedTotal());
            // It caught its sheep's wool rather than leave it on the ground.
            h.assertTrue(BarelyFunctionalContraptions.id("explosive").equals(com.jax3.barelyfunctionalcontraptions.sheep.items.ResourceWoolItem.getResourceId(
                    be.inventory().get(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ImplosionChamberBlockEntity.WOOL))), "it caught the Explosive Wool");
            h.assertTrue(h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                    new net.minecraft.world.phys.AABB(h.absolutePos(at)).inflate(4)).isEmpty(), "and none is left lying in its pen");
        });
    }

    /** Set to stop at Gravel, one blast sends 8 Gravel straight out, and it won't take Gravel in. */
    static void implosionGravel(GameTestHelper h) {
        BlockPos at = new BlockPos(4, 2, 4);
        var be = implosionAt(h, at);
        be.setTarget(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ImplosionChamberBlockEntity.Target.GRAVEL);
        h.assertTrue(be.insertInput(new ItemStack(Items.GRAVEL, 4)) == 0, "it won't take Gravel when it stops at Gravel");
        be.insertInput(new ItemStack(Items.COBBLESTONE, 10));
        sheepAt(h, at.offset(0, 0, 2), BarelyFunctionalContraptions.id("explosive"));
        h.succeedWhen(() -> {
            h.assertTrue(be.inventory().get(2).is(Items.GRAVEL) && be.inventory().get(2).getCount() == 8, "8 Gravel out, got " + be.inventory().get(2));
            h.assertTrue(be.inventory().get(1).isEmpty(), "nothing held back to crack again");
            h.assertTrue(be.comparatorSignal() > 0, "its comparator reads its output");
        });
    }

    /** No Explosive sheep, no power or nothing to crack: no spark, and its status says why. Other sheep don't count. */
    static void implosionNeeds(GameTestHelper h) {
        BlockPos a = new BlockPos(3, 2, 3), b = new BlockPos(11, 2, 3), c = new BlockPos(3, 2, 11);
        var noSheep = implosionAt(h, a);
        noSheep.insertInput(new ItemStack(Items.COBBLESTONE, 8));
        sheepAt(h, a.offset(1, 0, 1), IRON); // an Iron sheep has no fuse
        var noPower = implosionAt(h, b, false);
        noPower.insertInput(new ItemStack(Items.COBBLESTONE, 8));
        Sheep waiting = sheepAt(h, b.offset(1, 0, 1), BarelyFunctionalContraptions.id("explosive"));
        var idle = implosionAt(h, c);
        Sheep spare = sheepAt(h, c.offset(1, 0, 1), BarelyFunctionalContraptions.id("explosive"));
        h.runAfterDelay(10, () -> {
            h.assertTrue(noSheep.status() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ImplosionChamberBlockEntity.Status.NO_SHEEP, "no Explosive sheep: " + noSheep.status());
            h.assertTrue(noPower.status() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ImplosionChamberBlockEntity.Status.NO_POWER, "no power: " + noPower.status());
            h.assertTrue(!com.jax3.barelyfunctionalcontraptions.sheep.entity.ExplosiveSheep.isLit(waiting), "so its sheep isn't lit");
            h.assertTrue(idle.status() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ImplosionChamberBlockEntity.Status.IDLE, "nothing to crack: " + idle.status());
            h.assertTrue(!com.jax3.barelyfunctionalcontraptions.sheep.entity.ExplosiveSheep.isLit(spare), "and it lights no one");
            h.succeed();
        });
    }

    /** A Range card widens its pen a block each side, a Speed card sparks sooner, and a Muffler card quiets it. */
    static void implosionCards(GameTestHelper h) {
        BlockPos at = new BlockPos(4, 2, 4);
        var be = implosionAt(h, at);
        double width = be.pen().getXsize();
        int ticks = be.sparkTicks();
        be.upgrades().setItem(0, new ItemStack(ModItems.RANGE_UPGRADE.get()));
        h.assertTrue(be.pen().getXsize() == width + 2, "a Range card widens its pen by a block each side: " + width + " -> " + be.pen().getXsize());
        be.upgrades().setItem(1, new ItemStack(ModItems.SPEED_UPGRADE.get()));
        h.assertTrue(be.sparkTicks() < ticks, "a Speed card sparks sooner: " + ticks + " -> " + be.sparkTicks());
        be.upgrades().setItem(1, new ItemStack(ModItems.MUFFLER_UPGRADE.get()));
        h.assertTrue(be.muffled(), "a Muffler card quiets it");
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.upgrade.MachineUpgrades.accepts(h.getBlockState(at), new ItemStack(ModItems.SPEED_UPGRADE.get())),
                "its block takes the cards");
        h.succeed();
    }

    /** Its Machine Status Panel line: its status in the panel's words, and what its output holds. */
    static void implosionReport(GameTestHelper h) {
        BlockPos at = new BlockPos(4, 2, 4);
        var be = implosionAt(h, at);
        var report = com.jax3.barelyfunctionalcontraptions.sheep.blockentity.MachineReports.report(be);
        h.assertTrue(report != null && report.number().equals("0 cracked"), "a new chamber reports, having cracked nothing: " + report);
        be.insertInput(new ItemStack(Items.COBBLESTONE, 16));
        be.setTarget(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ImplosionChamberBlockEntity.Target.GRAVEL);
        h.runAfterDelay(5, () -> {
            var noSheep = com.jax3.barelyfunctionalcontraptions.sheep.blockentity.MachineReports.report(be);
            h.assertTrue(noSheep.status().equals("no_sheep") && noSheep.level() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.MachineReports.Level.PROBLEM,
                    "no Explosive sheep is a problem: " + noSheep);
            be.catchBlast(h.getLevel());
            var after = com.jax3.barelyfunctionalcontraptions.sheep.blockentity.MachineReports.report(be);
            h.assertTrue(after.status().equals("cracking") && after.level() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.MachineReports.Level.RUNNING,
                    "after a blast it's cracking: " + after);
            h.assertTrue(after.number().equals("8 cracked"), "and shows how much it has cracked: " + after.number());
            h.succeed();
        });
    }
}
