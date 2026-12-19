package com.jax3.barelyfunctionalcontraptions.client.harness;

import com.jax3.barelyfunctionalcontraptions.BarelyFunctionalContraptions;
import com.jax3.barelyfunctionalcontraptions.compat.McClient;
import com.jax3.barelyfunctionalcontraptions.compat.Vanilla;
import com.jax3.barelyfunctionalcontraptions.entity.QuantumSheep;
import com.jax3.barelyfunctionalcontraptions.entity.QuantumState;
import com.jax3.barelyfunctionalcontraptions.entity.SheepInfusion;
import com.jax3.barelyfunctionalcontraptions.entity.SheepInfusionEvents;
import com.jax3.barelyfunctionalcontraptions.registry.ModAttachments;
import com.jax3.barelyfunctionalcontraptions.registry.ModBlocks;
import com.jax3.barelyfunctionalcontraptions.resource.SheepResourceRegistry;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.level.block.Blocks;

import static com.jax3.barelyfunctionalcontraptions.client.harness.DevScreenshotHarness.*;
import static com.jax3.barelyfunctionalcontraptions.client.harness.HarnessActions.*;

/**
 * The Quantum sheep: {@code -PharnessScene=quantum_sheep}. Three in a row (its own fleece, settled on Iron, settled on
 * Gold) in front of a pen of Iron and Gold sheep, the middle one in a Herd Counter's area; a fourth blinks out and comes
 * back; then Jade on the middle one. Dev only, like {@link DevScreenshotHarness}.
 */
final class QuantumSheepScene {
    private QuantumSheepScene() {}

    private static Sheep blinker, middle, golden;

    private static Sheep sheep(ServerLevel level, double x, double y, double z, String resource, float yaw) {
        Sheep sheep = Vanilla.SHEEP.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        sheep.snapTo(x, y, z, yaw, 0);
        sheep.setNoAi(true);
        level.addFreshEntity(sheep);
        Identifier id = BarelyFunctionalContraptions.id(resource);
        int uses = SheepResourceRegistry.server().byId(id).orElseThrow().effectiveInfusionUses();
        SheepInfusionEvents.setInfusion(sheep, SheepInfusion.NONE.withResource(id, uses));
        return sheep;
    }

    /** Sets what its fleece settled on, and keeps it from blinking for the rest of the scene. */
    private static void settle(ServerLevel level, Sheep sheep, String resource) {
        sheep.setData(ModAttachments.QUANTUM_STATE, new QuantumState(
                resource == null ? Optional.empty() : Optional.of(BarelyFunctionalContraptions.id(resource)), level.getGameTime() + 100_000, 0, 0));
    }

    static void tick(Minecraft mc, MinecraftServer server) {
        switch (tick) {
            case 60 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                ServerLevel level = player.level();
                origin = player.blockPosition();
                for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false", "gamemode spectator @a"}) {
                    server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
                }
                for (BlockPos p : BlockPos.betweenClosed(origin.offset(-14, 0, -16), origin.offset(14, 4, 3))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                for (BlockPos p : BlockPos.betweenClosed(origin.offset(-14, -1, -16), origin.offset(14, -1, 3))) level.setBlock(p, Blocks.SMOOTH_STONE.defaultBlockState(), 2);
                double y = origin.getY();
                // The pen behind: three Iron sheep and a Gold one, fenced.
                for (int x = -5; x <= 4; x++) {
                    level.setBlock(origin.offset(x, 0, -14), Blocks.OAK_FENCE.defaultBlockState(), 3);
                    level.setBlock(origin.offset(x, 0, -9), Blocks.OAK_FENCE.defaultBlockState(), 3);
                }
                for (int z = -13; z <= -10; z++) {
                    level.setBlock(origin.offset(-5, 0, z), Blocks.OAK_FENCE.defaultBlockState(), 3);
                    level.setBlock(origin.offset(4, 0, z), Blocks.OAK_FENCE.defaultBlockState(), 3);
                }
                sheep(level, origin.getX() - 3.0, y, origin.getZ() - 11.5, "iron", 200);
                sheep(level, origin.getX() - 0.8, y, origin.getZ() - 12.2, "iron", 150);
                sheep(level, origin.getX() + 1.2, y, origin.getZ() - 10.8, "iron", 170);
                sheep(level, origin.getX() + 3.0, y, origin.getZ() - 12.0, "gold", 210);
                // Three Quantum sheep: its own fleece, settled on Iron (in the Herd Counter's area), settled on Gold.
                settle(level, sheep(level, origin.getX() - 7.5, y, origin.getZ() - 6.5, "quantum", 160), null);
                middle = sheep(level, origin.getX() - 0.5, y, origin.getZ() - 6.5, "quantum", 160);
                settle(level, middle, "iron");
                golden = sheep(level, origin.getX() + 6.5, y, origin.getZ() - 6.5, "quantum", 160);
                settle(level, golden, "gold");
                BlockPos counter = origin.offset(-1, 0, -2);
                level.setBlock(counter, ModBlocks.HERD_COUNTER.get().defaultBlockState()
                        .setValue(com.jax3.barelyfunctionalcontraptions.block.HerdCounterBlock.FACING, Direction.NORTH), 3);
                // The one that blinks, out to the right.
                blinker = sheep(level, origin.getX() + 9.5, y, origin.getZ() - 2.5, "quantum", 120);
                settle(level, blinker, "iron");
            });
            case 62 -> setHudHidden(mc, true);
            case 64 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %.1f %.1f 180 24", origin.getX() - 0.5, origin.getY() + 3.2, origin.getZ() + 3.5));
            case 100 -> shot(mc, "134_quantum_sheep");
            // The middle one close up: an Iron fleece with its violet and cyan shimmer.
            case 102 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 160 18", origin.getX() - 1.5, origin.getY() + 0.9, origin.getZ() - 3.9));
            case 130 -> shot(mc, "134_quantum_sheep_close");
            // The fourth blinks out (a burst of reverse portal), then sparks gather where it comes back.
            case 132 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 160 26", origin.getX() + 7.5, origin.getY() + 2.4, origin.getZ() + 3.5));
            case 160 -> shot(mc, "134_quantum_sheep_before");
            case 162 -> server.execute(() -> {
                ServerLevel level = server.getPlayerList().getPlayers().getFirst().level();
                boolean went = QuantumSheep.blinkOut(level, blinker, 4);
                QuantumState s = QuantumSheep.state(blinker);
                blinker.setData(ModAttachments.QUANTUM_STATE, new QuantumState(s.settled(), 0, level.getGameTime() + 40, s.hiddenFlags()));
                BarelyFunctionalContraptions.LOGGER.warn("QUANTUM blinked out: {}, now at {}", went, blinker.blockPosition());
            });
            case 165 -> shot(mc, "134_quantum_sheep_blink");
            case 193 -> shot(mc, "134_quantum_sheep_gathering");
            case 212 -> {
                BarelyFunctionalContraptions.LOGGER.warn("QUANTUM back: gone {}, visible {}, settled {}", QuantumSheep.isGone(blinker),
                        !blinker.isInvisible(), QuantumSheep.state(blinker).settled());
                shot(mc, "134_quantum_sheep_back");
            }
            // Jade on the middle one: settled on Iron, what it could settle on, observed by the counter.
            case 214 -> {
                command(server, "gamemode creative @a");
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 180 30", origin.getX() - 0.5, origin.getY() + 0.0, origin.getZ() - 3.6));
            }
            case 218 -> { setHudHidden(mc, false); McClient.clearChat(mc); }
            case 242 -> shot(mc, "134_quantum_sheep_jade");
            // The Gold one close up, glitching; then just before it blinks, glitching hard.
            case 244 -> {
                setHudHidden(mc, true);
                command(server, "gamemode spectator @a");
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 165 16", origin.getX() + 5.6, origin.getY() + 0.9, origin.getZ() - 3.4));
            }
            case 262 -> shot(mc, "134_quantum_sheep_glitch");
            case 266 -> shot(mc, "134_quantum_sheep_glitch_2");
            case 270 -> server.execute(() -> {
                ServerLevel level = server.getPlayerList().getPlayers().getFirst().level();
                QuantumState s = QuantumSheep.state(golden);
                golden.setData(ModAttachments.QUANTUM_STATE, s.withNextBlink(level.getGameTime() + 40));
            });
            case 290 -> shot(mc, "134_quantum_sheep_glitch_hard");
            case 294 -> shot(mc, "134_quantum_sheep_glitch_hard_2");
            // The middle one, counted by the Herd Counter: drawn clean.
            case 300 -> {
                BarelyFunctionalContraptions.LOGGER.warn("QUANTUM middle looks observed: {}, gold looks observed: {}",
                        QuantumSheep.looksObserved(middle, middle.level().getGameTime()), QuantumSheep.looksObserved(golden, golden.level().getGameTime()));
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 160 18", origin.getX() - 1.5, origin.getY() + 0.9, origin.getZ() - 3.9));
            }
            case 320 -> shot(mc, "134_quantum_sheep_observed");
            case 324 -> mc.stop();
            default -> {}
        }
    }
}
