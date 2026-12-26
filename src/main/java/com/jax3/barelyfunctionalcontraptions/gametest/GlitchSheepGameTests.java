package com.jax3.barelyfunctionalcontraptions.gametest;

import com.jax3.barelyfunctionalcontraptions.BarelyFunctionalContraptions;
import com.jax3.barelyfunctionalcontraptions.blockentity.HerdCounterBlockEntity;
import com.jax3.barelyfunctionalcontraptions.entity.GlitchSheep;
import com.jax3.barelyfunctionalcontraptions.entity.GlitchState;
import com.jax3.barelyfunctionalcontraptions.entity.SheepInfusion;
import com.jax3.barelyfunctionalcontraptions.entity.SheepInfusionEvents;
import com.jax3.barelyfunctionalcontraptions.item.ResourceWoolItem;
import com.jax3.barelyfunctionalcontraptions.registry.ModAttachments;
import com.jax3.barelyfunctionalcontraptions.registry.ModItems;
import com.jax3.barelyfunctionalcontraptions.resource.SheepResourceRegistry;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.IShearable;

/** The Glitch sheep: blinking out and back, where it comes back, what its fleece settles on, and the Herd Counter that pins it down. */
final class GlitchSheepGameTests {
    private GlitchSheepGameTests() {}

    static final Identifier GLITCH = BarelyFunctionalContraptions.id("glitch");

    /** A stone floor over the whole big structure, and a Glitch sheep (no AI) in its middle; world positions. */
    private static Sheep glitchOnFloor(GameTestHelper h) {
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 0, 0), new BlockPos(11, 0, 11))) h.setBlock(p, Blocks.STONE);
        return ModGameTests.echoSheep(h, h.absolutePos(new BlockPos(6, 1, 6)), "glitch");
    }

    /** Brings it back at once, the way its own check does when its time is up. */
    private static void dueNow(GameTestHelper h, Sheep sheep) {
        GlitchState s = GlitchSheep.state(sheep);
        sheep.setData(ModAttachments.GLITCH_STATE, new GlitchState(s.settled(), s.nextBlink(), h.getLevel().getGameTime(), s.hiddenFlags()));
        GlitchSheep.tick(h.getLevel(), sheep);
    }

    /**
     * It blinks out: hidden, out of reach (no shearing, no damage) and moved 2 to 4 blocks onto the floor; when its time
     * is up it comes back as it was (wool on, its AI as before).
     */
    static void blinksOutAndBack(GameTestHelper h) {
        Sheep sheep = glitchOnFloor(h);
        h.assertTrue(GlitchSheep.isGlitchSheep(sheep), "it's a Glitch sheep");
        h.assertTrue(SheepResourceRegistry.server().byFeedingItem(new ItemStack(Items.ENDER_PEARL)).map(r -> r.id().equals(GLITCH)).orElse(false),
                "an Ender Pearl is what makes a Glitch sheep");
        h.assertTrue(SheepResourceRegistry.server().byId(BarelyFunctionalContraptions.id("quantum")).map(r -> r.id().equals(GLITCH)).orElse(false),
                "its old id (the Quantum sheep) finds the Glitch sheep");
        Vec3 from = sheep.position();
        h.assertTrue(GlitchSheep.blinkOut(h.getLevel(), sheep, 4), "it finds somewhere to come back to");
        h.assertTrue(GlitchSheep.isGone(sheep) && sheep.isInvisible(), "gone: invisible");
        h.assertFalse(((IShearable) sheep).isShearable(null, new ItemStack(Items.SHEARS), h.getLevel(), sheep.blockPosition()), "nothing can shear it while it's gone");
        float health = sheep.getHealth();
        sheep.hurtServer(h.getLevel(), h.getLevel().damageSources().generic(), 4);
        h.assertTrue(sheep.getHealth() == health, "nor hurt it");
        double moved = Math.sqrt(Math.pow(sheep.getX() - from.x, 2) + Math.pow(sheep.getZ() - from.z, 2));
        h.assertTrue(moved >= 1.9 && moved <= 4.01, "it moved 2 to 4 blocks, moved " + moved);
        h.assertTrue(h.getLevel().getBlockState(sheep.blockPosition().below()).is(Blocks.STONE), "onto the stone floor");
        dueNow(h, sheep);
        h.assertFalse(GlitchSheep.isGone(sheep) || sheep.isInvisible(), "it's back and visible");
        h.assertFalse(sheep.isSheared(), "with its wool on, as it had");
        h.assertTrue(sheep.isNoAi(), "and its AI as it was (off, for the test)");
        h.assertTrue(GlitchSheep.state(sheep).nextBlink() > h.getLevel().getGameTime() + 20L * 29, "its next blink is 30 to 90 seconds off");
        h.assertTrue(((IShearable) sheep).isShearable(null, new ItemStack(Items.SHEARS), h.getLevel(), sheep.blockPosition()), "it can be sheared again");
        h.succeed();
    }

    /**
     * It only comes back where it can stand: not on magma, into water, onto a fence or under a slab, and with nowhere
     * safe it stays where it is.
     */
    static void comesBackOnlyOnSafeGround(GameTestHelper h) {
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 0, 0), new BlockPos(11, 0, 11))) h.setBlock(p, Blocks.MAGMA_BLOCK);
        Sheep sheep = ModGameTests.echoSheep(h, h.absolutePos(new BlockPos(6, 1, 6)), "glitch");
        var level = h.getLevel();
        BlockPos water = h.absolutePos(new BlockPos(3, 1, 6)), fence = h.absolutePos(new BlockPos(6, 1, 3)), slab = h.absolutePos(new BlockPos(9, 1, 6));
        h.setBlock(new BlockPos(3, 0, 6), Blocks.STONE);
        h.setBlock(new BlockPos(3, 1, 6), Blocks.WATER);
        h.setBlock(new BlockPos(6, 1, 3), Blocks.OAK_FENCE);
        h.setBlock(new BlockPos(9, 0, 6), Blocks.STONE);
        h.setBlock(new BlockPos(9, 2, 6), Blocks.STONE_SLAB);
        h.assertFalse(GlitchSheep.standsAt(level, sheep, h.absolutePos(new BlockPos(5, 1, 6))), "not on magma");
        h.assertFalse(GlitchSheep.standsAt(level, sheep, water), "not into water");
        h.assertFalse(GlitchSheep.standsAt(level, sheep, fence.above()), "not on top of a fence");
        h.assertFalse(GlitchSheep.standsAt(level, sheep, slab), "not with a slab where its head would be");
        Vec3 from = sheep.position();
        h.assertFalse(GlitchSheep.blinkOut(level, sheep, 4), "with nowhere safe in reach it doesn't go");
        h.assertFalse(GlitchSheep.isGone(sheep) || sheep.isInvisible(), "and stays, visible");
        h.assertTrue(sheep.position().equals(from), "where it was");
        // One good spot: it's the only place it comes back to.
        BlockPos good = h.absolutePos(new BlockPos(6, 1, 9));
        h.setBlock(new BlockPos(6, 0, 9), Blocks.STONE);
        h.assertTrue(GlitchSheep.standsAt(level, sheep, good), "stone with air above is safe");
        for (int i = 0; i < 20; i++) {
            Vec3 spot = GlitchSheep.safeSpot(level, sheep, 4);
            h.assertTrue(spot == null || spot.equals(Vec3.atBottomCenterOf(good)), "only the stone spot, got " + spot);
        }
        h.succeed();
    }

    /**
     * Its fleece settles only on the plain resource sheep round it, one chance each (3 Iron, 1 Gold: not the Magnet or
     * Wither sheep), and shearing gives that wool at half the amount; with none near, its own wool.
     */
    static void settlesOnNearbyResourceSheep(GameTestHelper h) {
        Sheep sheep = glitchOnFloor(h);
        for (int i = 0; i < 3; i++) ModGameTests.echoSheep(h, h.absolutePos(new BlockPos(2 + i, 1, 2)), "iron");
        ModGameTests.echoSheep(h, h.absolutePos(new BlockPos(9, 1, 2)), "gold");
        ModGameTests.echoSheep(h, h.absolutePos(new BlockPos(2, 1, 9)), "magnet");
        ModGameTests.echoSheep(h, h.absolutePos(new BlockPos(9, 1, 9)), "wither");
        Identifier iron = BarelyFunctionalContraptions.id("iron"), gold = BarelyFunctionalContraptions.id("gold");
        var shares = GlitchSheep.shares(sheep);
        h.assertTrue(shares.size() == 2 && shares.getOrDefault(iron, 0) == 3 && shares.getOrDefault(gold, 0) == 1
                && shares.keySet().iterator().next().equals(iron), "it could settle on Iron (3) or Gold (1), most first, got " + shares);
        int ironTimes = 0;
        Vec3 centre = sheep.position();
        for (int i = 0; i < 200; i++) {
            // Back to the middle each time, so every sheep stays in reach however it wandered.
            sheep.teleportTo(centre.x, centre.y, centre.z);
            GlitchSheep.blinkOut(h.getLevel(), sheep, 2);
            dueNow(h, sheep);
            Optional<Identifier> settled = GlitchSheep.state(sheep).settled();
            h.assertTrue(settled.isPresent() && (settled.get().equals(iron) || settled.get().equals(gold)), "it settles on Iron or Gold, got " + settled);
            if (settled.get().equals(iron)) ironTimes++;
        }
        h.assertTrue(ironTimes > 120 && ironTimes < 185, "Iron about three times in four, got " + ironTimes + " of 200");

        // Shearing it settled on Iron gives Iron wool, about half an Iron sheep's.
        sheep.setData(ModAttachments.GLITCH_STATE, new GlitchState(Optional.of(iron), h.getLevel().getGameTime() + 2_000, 0, 0));
        List<ItemStack> drops = ((IShearable) sheep).onSheared(null, new ItemStack(Items.SHEARS), h.getLevel(), sheep.blockPosition());
        int ironWool = drops.stream().filter(s -> s.is(ModItems.RESOURCE_WOOL.get()) && iron.equals(ResourceWoolItem.getResourceId(s))).mapToInt(ItemStack::getCount).sum();
        int full = SheepResourceRegistry.server().byId(iron).orElseThrow().effectiveWoolDropCount();
        h.assertTrue(ironWool >= 1 && ironWool <= Math.max(1, (full + 2) / 2 + 1), "Iron wool at half the amount (an Iron sheep gives " + full + "), got " + drops);
        h.assertTrue(drops.stream().noneMatch(s -> GLITCH.equals(ResourceWoolItem.getResourceId(s))), "and none of its own");

        // On its own: it settles on nothing and grows its own wool.
        Sheep alone = ModGameTests.echoSheep(h, h.absolutePos(new BlockPos(6, 12, 6)), "glitch");
        h.setBlock(new BlockPos(6, 11, 6), Blocks.STONE);
        h.assertTrue(GlitchSheep.superposition(alone).isEmpty(), "nothing near it to settle on");
        List<ItemStack> own = ((IShearable) alone).onSheared(null, new ItemStack(Items.SHEARS), h.getLevel(), alone.blockPosition());
        h.assertTrue(own.stream().anyMatch(s -> GLITCH.equals(ResourceWoolItem.getResourceId(s))), "it gives its own Glitch wool, got " + own);
        h.succeed();
    }

    /**
     * A Herd Counter counting it observes it: due to blink, it stays (and its fleece stays as it is). Once the counter is
     * gone and its watch has run out, it blinks. A gone sheep isn't counted.
     */
    static void herdCounterObservesIt(GameTestHelper h) {
        HerdCounterBlockEntity counter = ModGameTests.buildHerdCounter(h);
        BlockPos at = counter.getBlockPos();
        var level = h.getLevel();
        Sheep sheep = ModGameTests.echoSheep(h, at.offset(0, 0, 3), "glitch");
        ModGameTests.echoSheep(h, at.offset(2, 0, 3), "iron");
        Identifier iron = BarelyFunctionalContraptions.id("iron");
        sheep.setData(ModAttachments.GLITCH_STATE, new GlitchState(Optional.of(iron), level.getGameTime(), 0, 0));
        counter.count(level, at, level.getBlockState(at));
        h.assertTrue(counter.total() == 2, "it counts both sheep, got " + counter.total());
        h.assertTrue(GlitchSheep.isObserved(sheep, level.getGameTime()), "counting it observes it");
        h.assertTrue(GlitchSheep.looksObserved(sheep, level.getGameTime()), "and clients are told, so it's drawn without its glitch");
        h.assertTrue(GlitchSheep.inCounterArea(sheep), "and it stands in the counter's area");
        GlitchSheep.tick(level, sheep);
        h.assertFalse(GlitchSheep.isGone(sheep), "due to blink, it stays while it's watched");
        h.assertTrue(GlitchSheep.state(sheep).nextBlink() > level.getGameTime(), "its blink is put off");
        h.assertTrue(GlitchSheep.state(sheep).settled().map(iron::equals).orElse(false), "its fleece stays on Iron");
        level.removeBlock(at, false);
        long watched = level.getGameTime();
        ModGameTests.waitFor(h, 60, () -> !GlitchSheep.isObserved(sheep, level.getGameTime()), () -> "the watch never ran out", () -> {
            h.assertTrue(level.getGameTime() - watched >= 20, "the watch lasts until about the next count");
            sheep.setData(ModAttachments.GLITCH_STATE, GlitchSheep.state(sheep).withNextBlink(level.getGameTime()));
            GlitchSheep.tick(level, sheep);
            h.assertTrue(GlitchSheep.isGone(sheep), "unwatched and due, it blinks out");
            HerdCounterBlockEntity again = ModGameTests.buildHerdCounter(h);
            again.count(level, again.getBlockPos(), level.getBlockState(again.getBlockPos()));
            h.assertTrue(again.total() == 1, "a counter doesn't count it while it's gone, got " + again.total());
            h.succeed();
        });
    }

    /**
     * The manual's Ender Pearl farm: a Glitch sheep alone under a Herd Counter, due to blink, stays put; powered
     * Automatic Shears shear its own Glitch Wool, and a Mechanical Separator turns that into an Ender Pearl and an
     * Amethyst Shard.
     */
    static void enderPearlFarm(GameTestHelper h) {
        HerdCounterBlockEntity counter = ModGameTests.buildHerdCounter(h);
        BlockPos at = counter.getBlockPos();
        var level = h.getLevel();
        Sheep sheep = ModGameTests.echoSheep(h, at.offset(0, 0, 3), "glitch");
        sheep.setData(ModAttachments.GLITCH_STATE, new GlitchState(Optional.empty(), level.getGameTime(), 0, 0));
        BlockPos shearsAt = at.offset(-3, 0, 3);
        level.setBlockAndUpdate(shearsAt, com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.AUTOMATIC_SHEARS.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.block.AutomaticShearsBlock.FACING, net.minecraft.core.Direction.EAST));
        var shears = (com.jax3.barelyfunctionalcontraptions.blockentity.AutomaticShearsBlockEntity) level.getBlockEntity(shearsAt);
        var separator = ModGameTests.separator(h, new BlockPos(9, 1, 9));
        counter.count(level, at, level.getBlockState(at));
        h.onEachTick(() -> {
            shears.getEnergy().set(shears.getEnergy().getCapacityAsInt());
            separator.getEnergy().set(separator.getEnergy().getCapacityAsInt());
            // Due to blink every tick: only the counter keeps it here.
            if (!GlitchSheep.isGone(sheep)) sheep.setData(ModAttachments.GLITCH_STATE, GlitchSheep.state(sheep).withNextBlink(level.getGameTime()));
        });
        h.assertTrue(GlitchSheep.superposition(sheep).isEmpty(), "no plain resource sheep near it to settle on");
        ModGameTests.waitFor(h, 200, () -> sheep.isSheared(), () -> "the shears never sheared it", () -> {
            h.assertFalse(GlitchSheep.isGone(sheep), "counted, it never blinked out");
            h.assertTrue(GlitchSheep.isObserved(sheep, level.getGameTime()), "the counter is observing it");
            ItemStack wool = ItemStack.EMPTY;
            for (int i = 0; i < shears.getContainerSize(); i++) {
                if (GLITCH.equals(ResourceWoolItem.getResourceId(shears.getItem(i)))) wool = shears.getItem(i).copy();
            }
            h.assertFalse(wool.isEmpty(), "the shears hold its own Glitch Wool");
            separator.getInventory().setStack(com.jax3.barelyfunctionalcontraptions.blockentity.SeparatorInventory.INPUT, wool.copyWithCount(1));
            ModGameTests.waitFor(h, 400, () -> !separator.getInventory().getStack(com.jax3.barelyfunctionalcontraptions.blockentity.SeparatorInventory.PRIMARY).isEmpty(),
                    () -> "the separator never finished the wool", () -> {
                var inv = separator.getInventory();
                ItemStack pearl = inv.getStack(com.jax3.barelyfunctionalcontraptions.blockentity.SeparatorInventory.PRIMARY);
                h.assertTrue(pearl.is(Items.ENDER_PEARL) && pearl.getCount() == 1, "1 Ender Pearl, got " + pearl);
                h.assertTrue(inv.getStack(com.jax3.barelyfunctionalcontraptions.blockentity.SeparatorInventory.SECONDARY).is(Items.AMETHYST_SHARD),
                        "and an Amethyst Shard, got " + inv.getStack(com.jax3.barelyfunctionalcontraptions.blockentity.SeparatorInventory.SECONDARY));
                h.succeed();
            });
        });
    }

    /**
     * The manual's fleece copying: in a pen with one Diamond sheep its fleece settles on Diamond; on a lead it doesn't
     * blink, so it can be walked away; in its own pen under a Herd Counter it keeps Diamond and shears Diamond Wool.
     */
    static void copiesARareFleece(GameTestHelper h) {
        Sheep sheep = glitchOnFloor(h);
        ModGameTests.echoSheep(h, h.absolutePos(new BlockPos(10, 1, 10)), "diamond");
        Identifier diamond = BarelyFunctionalContraptions.id("diamond");
        var level = h.getLevel();
        GlitchSheep.blinkOut(level, sheep, 2);
        dueNow(h, sheep);
        h.assertTrue(GlitchSheep.state(sheep).settled().map(diamond::equals).orElse(false), "with only a Diamond sheep near, it settles on Diamond");

        // On a lead, due to blink: it stays.
        Sheep holder = ModGameTests.plainSheep(h, h.absolutePos(new BlockPos(7, 1, 6)));
        sheep.setLeashedTo(holder, true);
        h.assertTrue(sheep.isLeashed(), "it's on a lead");
        sheep.setData(ModAttachments.GLITCH_STATE, GlitchSheep.state(sheep).withNextBlink(level.getGameTime()));
        GlitchSheep.tick(level, sheep);
        h.assertFalse(GlitchSheep.isGone(sheep), "on a lead and due, it doesn't blink");
        sheep.removeLeash();
        holder.discard();

        // Its own pen, away from the Diamond sheep, under a counter: due to blink, it stays on Diamond.
        HerdCounterBlockEntity counter = ModGameTests.buildHerdCounter(h);
        BlockPos at = counter.getBlockPos();
        BlockPos pen = at.offset(0, 0, 3);
        sheep.teleportTo(pen.getX() + 0.5, pen.getY(), pen.getZ() + 0.5);
        counter.count(level, at, level.getBlockState(at));
        sheep.setData(ModAttachments.GLITCH_STATE, GlitchSheep.state(sheep).withNextBlink(level.getGameTime()));
        GlitchSheep.tick(level, sheep);
        h.assertFalse(GlitchSheep.isGone(sheep), "counted, it stays");
        h.assertTrue(GlitchSheep.state(sheep).settled().map(diamond::equals).orElse(false), "and its fleece stays on Diamond");
        List<ItemStack> drops = ((IShearable) sheep).onSheared(null, new ItemStack(Items.SHEARS), level, sheep.blockPosition());
        int wool = drops.stream().filter(s -> diamond.equals(ResourceWoolItem.getResourceId(s))).mapToInt(ItemStack::getCount).sum();
        h.assertTrue(wool >= 1, "shearing it gives Diamond Wool, got " + drops);
        h.succeed();
    }

    /** Saved while gone, it loads gone (AI paused, marked sheared), is hidden again as it joins the world, and still comes back as it was. */
    static void savedWhileGone(GameTestHelper h) {
        Sheep sheep = glitchOnFloor(h);
        sheep.setNoAi(false);
        GlitchSheep.blinkOut(h.getLevel(), sheep, 4);
        var saved = net.minecraft.world.level.storage.TagValueOutput.createWithContext(net.minecraft.util.ProblemReporter.DISCARDING, h.getLevel().registryAccess());
        sheep.saveWithoutId(saved);
        Sheep copy = com.jax3.barelyfunctionalcontraptions.compat.Vanilla.SHEEP.create(h.getLevel(), net.minecraft.world.entity.EntitySpawnReason.LOAD);
        copy.load(net.minecraft.world.level.storage.TagValueInput.create(net.minecraft.util.ProblemReporter.DISCARDING, h.getLevel().registryAccess(), saved.buildResult()));
        h.assertTrue(GlitchSheep.isGone(copy), "the copy loads gone");
        h.assertTrue(copy.isNoAi(), "the copy loads with its AI paused");
        h.assertTrue(copy.isSheared(), "the copy loads marked sheared");
        GlitchState state = GlitchSheep.state(copy);
        h.assertTrue(!state.had(GlitchState.WAS_SHEARED) && !state.had(GlitchState.WAS_INVISIBLE) && !state.had(GlitchState.HAD_NO_AI),
                "it remembers it had its wool, was visible and had its AI");
        copy.setUUID(java.util.UUID.randomUUID());
        h.getLevel().addFreshEntity(copy);
        h.assertTrue(copy.isInvisible(), "hidden again as it joins the world (invisibility itself isn't saved)");
        dueNow(h, copy);
        h.assertFalse(copy.isInvisible() || copy.isNoAi() || copy.isSheared(), "the loaded one comes back as it was");
        copy.discard();
        h.succeed();
    }

    /** Its infusion taken away while it's gone: it comes back where it is, a plain sheep, its state cleared. */
    static void notGlitchAnyMore(GameTestHelper h) {
        Sheep sheep = glitchOnFloor(h);
        GlitchSheep.blinkOut(h.getLevel(), sheep, 4);
        SheepInfusionEvents.setInfusion(sheep, SheepInfusion.NONE);
        GlitchSheep.tick(h.getLevel(), sheep);
        h.assertFalse(GlitchSheep.isGone(sheep) || sheep.isInvisible() || sheep.isSheared(), "it's back, visible, wool on");
        h.assertFalse(sheep.hasData(ModAttachments.GLITCH_STATE), "with no Glitch state left");
        h.succeed();
    }
}
