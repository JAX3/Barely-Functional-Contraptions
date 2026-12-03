package com.jax3.barelyfunctionalcontraptions.sheep.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * Sheared sheep whose wool burns in the Mycelial Generator (the Mushroom sheep: see
 * {@link com.jax3.barelyfunctionalcontraptions.mycelial.fuel.FuelRegistry#woolFuel}) graze mycelium the way any sheep
 * grazes grass: standing on it, now and then they eat it back to dirt and regrow their wool. The generator's quirk,
 * spreading mycelium round it, feeds the sheep that fuel it. With {@code mobGriefing} off they still regrow, but leave
 * the mycelium, as vanilla sheep leave grass.
 */
public final class MyceliumGrazing {
    private MyceliumGrazing() {}

    /** Ticks between tries. */
    public static final int INTERVAL = 20;
    /** One try in this many (each {@link #INTERVAL}) grazes: about once a minute, as often as a sheep eats grass. */
    public static final int CHANCE = 50;

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof Sheep sheep) || !(sheep.level() instanceof ServerLevel level)) return;
        if ((sheep.tickCount + sheep.getId()) % INTERVAL != 0 || !sheep.isSheared() || sheep.isBaby()) return;
        if (sheep.getRandom().nextInt(CHANCE) != 0) return;
        tryGraze(level, sheep);
    }

    /** Whether this sheep's wool burns in the Mycelial Generator. */
    public static boolean grazesMycelium(Sheep sheep) {
        return SheepInfusionEvents.getInfusedResource(sheep)
                .map(r -> com.jax3.barelyfunctionalcontraptions.mycelial.fuel.FuelRegistry.woolFuel(
                        com.jax3.barelyfunctionalcontraptions.sheep.items.ResourceWoolItem.create(r.id(), 1)) != null)
                .orElse(false);
    }

    /** Eats the mycelium under {@code sheep} if it's a sheared Mushroom sheep standing on some; returns whether it did. */
    public static boolean tryGraze(ServerLevel level, Sheep sheep) {
        if (!sheep.isSheared() || !grazesMycelium(sheep)) return false;
        BlockPos below = sheep.blockPosition().below();
        if (!level.getBlockState(below).is(Blocks.MYCELIUM)) return false;
        if (level.getGameRules().get(net.minecraft.world.level.gamerules.GameRules.MOB_GRIEFING)) {
            level.levelEvent(2001, below, Block.getId(Blocks.MYCELIUM.defaultBlockState()));
            level.setBlock(below, Blocks.DIRT.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
        level.broadcastEntityEvent(sheep, (byte) 10); // the head-down eating animation
        sheep.ate();
        return true;
    }
}
