package com.jax3.barelyfunctionalcontraptions.client.harness;

import com.jax3.barelyfunctionalcontraptions.BarelyFunctionalContraptions;
import com.jax3.barelyfunctionalcontraptions.compat.McClient;
import com.jax3.barelyfunctionalcontraptions.compat.Vanilla;
import com.jax3.barelyfunctionalcontraptions.entity.SheepInfusion;
import com.jax3.barelyfunctionalcontraptions.entity.SheepInfusionEvents;
import com.jax3.barelyfunctionalcontraptions.entity.SheepStats;
import com.jax3.barelyfunctionalcontraptions.item.WoolSackItem;
import com.jax3.barelyfunctionalcontraptions.registry.ModDataComponents;
import com.jax3.barelyfunctionalcontraptions.registry.ModItems;
import com.jax3.barelyfunctionalcontraptions.resource.SheepResourceRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import static com.jax3.barelyfunctionalcontraptions.client.harness.DevScreenshotHarness.*;
import static com.jax3.barelyfunctionalcontraptions.client.harness.HarnessActions.*;

/**
 * The Wool Sack with real clicks: an Iron sheep goes into an empty sack and comes out on the floor; then the tooltips
 * and bars of sacks carried 60% and 90% of the way to splitting: {@code -PharnessScene=wool_sack}.
 */
final class WoolSackScene {
    private WoolSackScene() {}

    private static Sheep sheep(ServerLevel level, BlockPos at, String resource, DyeColor colour) {
        Sheep sheep = Vanilla.SHEEP.create(level, EntitySpawnReason.COMMAND);
        sheep.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0, 0);
        sheep.setNoAi(true);
        sheep.setColor(colour);
        level.addFreshEntity(sheep);
        var id = BarelyFunctionalContraptions.id(resource);
        SheepInfusionEvents.setInfusion(sheep, SheepInfusion.NONE.withResource(id,
                SheepResourceRegistry.server().byId(id).orElseThrow().effectiveInfusionUses()));
        SheepInfusionEvents.setStats(sheep, new SheepStats(3, 2, 1));
        return sheep;
    }

    /** A sack holding a sheep, carried {@code share} of the way to splitting. */
    private static ItemStack carried(ServerPlayer player, BlockPos at, String resource, DyeColor colour, double share) {
        ItemStack sack = new ItemStack(ModItems.WOOL_SACK.get());
        WoolSackItem.bag(sack, sheep(player.level(), at, resource, colour), player.level());
        int limit = com.jax3.barelyfunctionalcontraptions.config.ModConfigs.get(
                com.jax3.barelyfunctionalcontraptions.config.ModConfigs.SERVER.woolSackSplitMinutes) * 1200;
        WoolSackItem.carry(sack, player.level(), player, (int) (limit * share));
        return sack;
    }

    private static Sheep nearest(Minecraft mc) {
        return mc.level.getEntitiesOfClass(Sheep.class, new AABB(origin).inflate(6)).stream().findFirst().orElse(null);
    }

    static void tick(Minecraft mc, MinecraftServer server) {
        switch (tick) {
            case 60 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                ServerLevel level = player.level();
                origin = player.blockPosition();
                command(server, "gamemode survival @a");
                command(server, "time set day");
                command(server, "weather clear");
                for (BlockPos p : BlockPos.betweenClosed(origin.offset(-5, 0, -7), origin.offset(5, 4, 3))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                for (BlockPos p : BlockPos.betweenClosed(origin.offset(-5, -1, -7), origin.offset(5, -1, 3))) level.setBlock(p, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
                player.getInventory().clearContent();
                player.getInventory().setItem(0, new ItemStack(ModItems.WOOL_SACK.get()));
                player.getInventory().setItem(1, carried(player, origin.offset(3, 0, 2), "gold", DyeColor.YELLOW, 0.6));
                player.getInventory().setItem(2, carried(player, origin.offset(-3, 0, 2), "copper", DyeColor.ORANGE, 0.9));
                player.getInventory().setSelectedSlot(0);
                sheep(level, origin.offset(0, 0, -3), "iron", DyeColor.LIGHT_BLUE);
            });
            case 64 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 35", origin.getX() + 0.5, origin.getY(), origin.getZ() + 0.5));
            case 90 -> { McClient.clearChat(mc); McClient.clearToasts(mc); }
            case 95 -> shot(mc, "135_wool_sack_before");
            // A real use of the empty sack on the sheep, as a right-click does.
            case 100 -> {
                Sheep target = nearest(mc);
                if (target != null && mc.gameMode != null)
                    BarelyFunctionalContraptions.LOGGER.warn("WOOL SACK use on sheep: {}", mc.gameMode.interact(mc.player, target, new EntityHitResult(target), InteractionHand.MAIN_HAND));
            }
            case 115 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                BarelyFunctionalContraptions.LOGGER.warn("WOOL SACK bagged: sheep left {}, sack holds {}",
                        player.level().getEntitiesOfClass(Sheep.class, new AABB(origin.offset(0, 0, -3)).inflate(1.5)).size(),
                        player.getMainHandItem().get(ModDataComponents.SACKED_SHEEP.get()) != null);
            });
            case 120 -> { McClient.clearChat(mc); McClient.clearToasts(mc); }
            case 125 -> shot(mc, "135_wool_sack_bagged");
            // A real use of the full sack on the grass two blocks ahead.
            case 130 -> {
                BlockPos ground = origin.offset(0, -1, -2);
                var hit = new BlockHitResult(Vec3.atCenterOf(ground).add(0, 0.5, 0), Direction.UP, ground, false);
                if (mc.gameMode != null) BarelyFunctionalContraptions.LOGGER.warn("WOOL SACK use on the grass: {}", mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit));
            }
            case 145 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                for (Sheep s : player.level().getEntitiesOfClass(Sheep.class, new AABB(origin.offset(0, 0, -2)).inflate(1.5)))
                    BarelyFunctionalContraptions.LOGGER.warn("WOOL SACK released: at {}, infused {}, stats {}, colour {}; sack empty {}",
                            s.blockPosition().subtract(origin), SheepInfusionEvents.getInfusion(s).resource(), SheepInfusionEvents.getStats(s), s.getColor(),
                            !player.getMainHandItem().has(ModDataComponents.SACKED_SHEEP.get()));
            });
            case 150 -> { McClient.clearChat(mc); McClient.clearToasts(mc); }
            case 155 -> shot(mc, "135_wool_sack_released");
            case 160 -> { if (mc.player != null) McClient.setScreen(mc, new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)); }
            case 170 -> hover(mc, 176, 166, 34, 150); // hotbar slot 2: the gold sheep, 60%
            case 185 -> shot(mc, "135_wool_sack_tooltip_tight");
            case 187 -> hover(mc, 176, 166, 52, 150); // hotbar slot 3: the copper sheep, 90%
            case 202 -> shot(mc, "135_wool_sack_tooltip_split");
            case 204 -> hover(mc, 176, 166, 16, 150); // hotbar slot 1: empty again
            case 219 -> shot(mc, "135_wool_sack_tooltip_empty");
            case 225 -> mc.stop();
            default -> {}
        }
    }
}
