package com.jax3.barelyfunctionalcontraptions.gametest;

import com.jax3.barelyfunctionalcontraptions.compat.Vanilla;
import com.jax3.barelyfunctionalcontraptions.config.ModConfigs;
import com.jax3.barelyfunctionalcontraptions.entity.MagnetSheep;
import com.jax3.barelyfunctionalcontraptions.entity.SheepInfusionEvents;
import com.jax3.barelyfunctionalcontraptions.entity.SheepStats;
import com.jax3.barelyfunctionalcontraptions.item.SackedSheep;
import com.jax3.barelyfunctionalcontraptions.item.WoolSackItem;
import com.jax3.barelyfunctionalcontraptions.registry.ModDataComponents;
import com.jax3.barelyfunctionalcontraptions.registry.ModItems;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** The Wool Sack: it carries a sheep whole, lets it out again, and splits if it's carried too long. */
final class WoolSackGameTests {
    private WoolSackGameTests() {}

    /** A player holding an empty Wool Sack, standing at {@code pos} (test-relative). */
    private static Player holder(GameTestHelper h, BlockPos pos) {
        Player player = ModGameTests.playerHolding(h, new ItemStack(ModItems.WOOL_SACK.get()));
        player.snapTo(h.absoluteVec(Vec3.atBottomCenterOf(pos)));
        return player;
    }

    /** Uses the sack in {@code player}'s hand on top of the block at {@code ground} (test-relative). */
    private static net.minecraft.world.InteractionResult useOnTop(GameTestHelper h, Player player, BlockPos ground) {
        BlockPos abs = h.absolutePos(ground);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs).add(0, 0.5, 0), Direction.UP, abs, false);
        return player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
    }

    private static List<Sheep> sheepAround(GameTestHelper h, BlockPos pos, double r) {
        return h.getLevel().getEntitiesOfClass(Sheep.class, new AABB(h.absolutePos(pos)).inflate(r), Sheep::isAlive);
    }

    /** An infused sheep with stats goes into the sack through a real interaction, and comes out the same, with a new UUID. */
    static void bagsAndReleases(GameTestHelper h) {
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 0, 0), new BlockPos(6, 0, 6))) h.setBlock(p, Blocks.STONE);
        Sheep sheep = ModGameTests.sheepAt(h, new BlockPos(1, 1, 1), ModGameTests.IRON);
        SheepInfusionEvents.setStats(sheep, new SheepStats(3, 2, 1));
        sheep.setColor(DyeColor.LIGHT_BLUE);
        int uses = SheepInfusionEvents.getInfusion(sheep).usesRemaining();
        java.util.UUID before = sheep.getUUID();
        Player player = holder(h, new BlockPos(2, 1, 1));
        var result = player.interactOn(sheep, InteractionHand.MAIN_HAND, sheep.position());
        h.assertTrue(result.consumesAction(), "using the sack on the sheep does something, got " + result);
        h.assertTrue(sheep.isRemoved(), "the sheep is gone from the world");
        ItemStack sack = player.getMainHandItem();
        SackedSheep sacked = sack.get(ModDataComponents.SACKED_SHEEP.get());
        h.assertTrue(sacked != null, "the sack holds it");
        h.assertTrue(sacked.resource().equals(java.util.Optional.of(ModGameTests.IRON)) && sacked.stats().equals(new SheepStats(3, 2, 1)),
                "the sack knows its infusion and stats, for the tooltip: " + sacked.resource() + " " + sacked.stats());
        // A full sack takes no second sheep.
        Sheep other = ModGameTests.sheepAt(h, new BlockPos(5, 1, 5), null);
        h.assertTrue(!player.interactOn(other, InteractionHand.MAIN_HAND, other.position()).consumesAction() && !other.isRemoved(),
                "a full sack leaves another sheep alone");
        h.assertTrue(useOnTop(h, player, new BlockPos(3, 0, 3)).consumesAction(), "using it on the floor lets the sheep out");
        h.assertTrue(!sack.has(ModDataComponents.SACKED_SHEEP.get()), "the sack is empty again");
        Sheep out = sheepAround(h, new BlockPos(3, 1, 3), 0.8).stream().findFirst().orElseThrow(() -> new AssertionError("no sheep came out on the floor"));
        h.assertTrue(out.blockPosition().equals(h.absolutePos(new BlockPos(3, 1, 3))), "it stands on the block it was let out on, at " + out.blockPosition());
        h.assertTrue(SheepInfusionEvents.getInfusion(out).resource().equals(java.util.Optional.of(ModGameTests.IRON))
                && SheepInfusionEvents.getInfusion(out).usesRemaining() == uses, "its infusion and uses left are kept");
        h.assertTrue(SheepInfusionEvents.getStats(out).equals(new SheepStats(3, 2, 1)), "its stats are kept: " + SheepInfusionEvents.getStats(out));
        h.assertTrue(out.getColor() == DyeColor.LIGHT_BLUE, "its colour is kept");
        h.assertTrue(!out.getUUID().equals(before), "it has a new UUID, so a copied sack can't clash with it");
        h.succeed();
    }

    /** A Magnet sheep keeps the items in its fleece. */
    static void keepsMagnetFleece(GameTestHelper h) {
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 0, 0), new BlockPos(6, 0, 6))) h.setBlock(p, Blocks.STONE);
        Sheep sheep = ModGameTests.sheepAt(h, new BlockPos(2, 1, 2), ModGameTests.MAGNET);
        MagnetSheep.add(sheep, new ItemStack(Items.AMETHYST_SHARD, 7));
        ItemStack sack = new ItemStack(ModItems.WOOL_SACK.get());
        WoolSackItem.bag(sack, sheep, h.getLevel());
        var out = WoolSackItem.release(h.getLevel(), sack.get(ModDataComponents.SACKED_SHEEP.get()), h.absoluteVec(Vec3.atBottomCenterOf(new BlockPos(4, 1, 4))), 0);
        h.assertTrue(out instanceof Sheep, "it comes out");
        h.assertTrue(MagnetSheep.itemCount(out) == 7, "its fleece still holds the 7 amethyst shards, holds " + MagnetSheep.bag(out));
        h.succeed();
    }

    /** It won't let a sheep out inside a wall, and keeps it; it takes only sheep, and not one that's riding something. */
    static void noRoomAndOnlySheep(GameTestHelper h) {
        // A stone post with a ceiling one block above its top: no room for a sheep on it.
        h.setBlock(new BlockPos(3, 1, 3), Blocks.STONE);
        h.setBlock(new BlockPos(3, 3, 3), Blocks.STONE);
        Sheep sheep = ModGameTests.sheepAt(h, new BlockPos(1, 1, 1), null);
        ItemStack sack = new ItemStack(ModItems.WOOL_SACK.get());
        WoolSackItem.bag(sack, sheep, h.getLevel());
        SackedSheep sacked = sack.get(ModDataComponents.SACKED_SHEEP.get());
        h.assertTrue(WoolSackItem.release(h.getLevel(), sacked, h.absoluteVec(Vec3.atBottomCenterOf(new BlockPos(3, 1, 3))), 0) == null,
                "no sheep comes out inside stone");
        Player player = holder(h, new BlockPos(1, 1, 3));
        player.setItemInHand(InteractionHand.MAIN_HAND, sack);
        h.assertTrue(!useOnTop(h, player, new BlockPos(3, 1, 3)).consumesAction() && sack.has(ModDataComponents.SACKED_SHEEP.get()),
                "with no room on top of the post, the sack keeps its sheep");
        h.assertTrue(sheepAround(h, new BlockPos(3, 2, 3), 1).isEmpty(), "and no sheep appears there");
        h.assertTrue(!WoolSackItem.takes(h.spawn(Vanilla.PIG, new BlockPos(5, 1, 5))), "it doesn't take a pig");
        Sheep rider = ModGameTests.sheepAt(h, new BlockPos(5, 1, 1), null);
        var mount = h.spawn(Vanilla.PIG, new BlockPos(5, 1, 2));
        rider.startRiding(mount, true, false);
        h.assertTrue(rider.isPassenger() && !WoolSackItem.takes(rider), "it doesn't take a sheep that's riding something");
        h.succeed();
    }

    /** Carried long enough, it strains and then splits: the sheep and some wool of its colour drop beside the player. */
    static void splitsWhenCarriedTooLong(GameTestHelper h) {
        int limit = ModConfigs.get(ModConfigs.SERVER.woolSackSplitMinutes) * 60 * 20;
        h.assertTrue(limit == 20 * 60 * 20, "it splits after 20 minutes by default, got " + limit + " ticks");
        Sheep sheep = ModGameTests.sheepAt(h, new BlockPos(1, 1, 1), ModGameTests.IRON);
        sheep.setColor(DyeColor.PINK);
        Player player = holder(h, new BlockPos(3, 1, 3));
        ItemStack sack = player.getMainHandItem();
        WoolSackItem.bag(sack, sheep, h.getLevel());
        WoolSackItem.carry(sack, h.getLevel(), player, limit / 2);
        h.assertTrue(!sack.has(ModDataComponents.SACK_TIGHT.get()) && Math.abs(WoolSackItem.fill(sack) - 0.5) < 0.01, "half way, it's snug");
        WoolSackItem.carry(sack, h.getLevel(), player, limit / 5);
        h.assertTrue(sack.has(ModDataComponents.SACK_TIGHT.get()) && !sack.isEmpty(), "past 55% it's tight, and still whole");
        WoolSackItem.carry(sack, h.getLevel(), player, limit);
        h.assertTrue(player.getMainHandItem().isEmpty(), "full, the sack splits and is gone");
        List<Sheep> out = sheepAround(h, new BlockPos(3, 1, 3), 2);
        h.assertTrue(out.size() == 1 && SheepInfusionEvents.getInfusion(out.get(0)).isInfused(), "the infused sheep drops out beside the player: " + out);
        int wool = h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(new BlockPos(3, 1, 3))).inflate(2),
                e -> e.getItem().is(Vanilla.wool(DyeColor.PINK))).stream().mapToInt(e -> e.getItem().getCount()).sum();
        h.assertTrue(wool >= 2 && wool <= 4, "with 2 to 4 pink wool, got " + wool);
        h.succeed();
    }

    /** What the sack holds is saved with it. */
    static void savedWithTheItem(GameTestHelper h) {
        Sheep sheep = ModGameTests.sheepAt(h, new BlockPos(1, 1, 1), ModGameTests.IRON);
        ItemStack sack = new ItemStack(ModItems.WOOL_SACK.get());
        WoolSackItem.bag(sack, sheep, h.getLevel());
        var ops = h.getLevel().registryAccess().createSerializationContext(NbtOps.INSTANCE);
        var saved = ItemStack.CODEC.encodeStart(ops, sack).getOrThrow();
        ItemStack loaded = ItemStack.CODEC.parse(ops, saved).getOrThrow();
        h.assertTrue(loaded.get(ModDataComponents.SACKED_SHEEP.get()).equals(sack.get(ModDataComponents.SACKED_SHEEP.get())), "the sheep survives saving");
        var out = WoolSackItem.release(h.getLevel(), loaded.get(ModDataComponents.SACKED_SHEEP.get()), h.absoluteVec(Vec3.atBottomCenterOf(new BlockPos(4, 1, 4))), 0);
        h.assertTrue(out instanceof Sheep s && SheepInfusionEvents.getInfusion(s).isInfused(), "and comes out infused from the loaded sack");
        h.succeed();
    }
}
