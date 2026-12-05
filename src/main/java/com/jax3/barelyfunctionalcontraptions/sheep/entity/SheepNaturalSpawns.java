package com.jax3.barelyfunctionalcontraptions.sheep.entity;

import com.jax3.barelyfunctionalcontraptions.BarelyFunctionalContraptions;
import com.jax3.barelyfunctionalcontraptions.compat.Vanilla;
import com.jax3.barelyfunctionalcontraptions.config.ModConfigs;
import com.jax3.barelyfunctionalcontraptions.sheep.resource.SheepResource;
import com.jax3.barelyfunctionalcontraptions.sheep.resource.SheepResourceRegistry;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * Wood and Stone sheep found in the wild.
 *
 * <ul>
 *     <li><b>Wood sheep in forests:</b> a sheep that spawns naturally (or with the world) in a biome tagged
 *     {@code barelyfunctionalcontraptions:wood_sheep_spawn_in} (forests and taigas) comes infused with Wood, at
 *     {@code woodSheepChance} (0.2) per sheep.</li>
 *     <li><b>Stone sheep in caves:</b> sheep never spawn underground on their own, so every {@code caveSheepSeconds}
 *     (30) each player gets one try: a spot 24 to 48 blocks away, on a natural stone floor
 *     ({@code minecraft:base_stone_overworld}) with room above and no sky, in a biome tagged
 *     {@code barelyfunctionalcontraptions:stone_sheep_spawn_in} (the Overworld). If there are fewer than
 *     {@code caveSheepMaxNearby} (3) Stone sheep within 48 blocks of it, one or two Stone sheep spawn there.</li>
 * </ul>
 * Both come infused for their full shearings, like a spawn egg's.
 */
public final class SheepNaturalSpawns {
    private SheepNaturalSpawns() {}

    public static final Identifier WOOD = BarelyFunctionalContraptions.id("wood");
    public static final Identifier STONE = BarelyFunctionalContraptions.id("stone");
    public static final TagKey<Biome> WOOD_SHEEP_BIOMES = TagKey.create(Registries.BIOME, BarelyFunctionalContraptions.id("wood_sheep_spawn_in"));
    public static final TagKey<Biome> STONE_SHEEP_BIOMES = TagKey.create(Registries.BIOME, BarelyFunctionalContraptions.id("stone_sheep_spawn_in"));
    /** How far from the player a cave sheep may appear: out of sight, but close enough to find. */
    public static final int MIN_DISTANCE = 24, MAX_DISTANCE = 48;
    /** How far round a cave spot other Stone sheep count towards {@code caveSheepMaxNearby}. */
    public static final int CROWD_RADIUS = 48;

    /** Whether a sheep spawning for {@code reason} in {@code biome} should be a Wood sheep, given a 0-1 {@code roll}. */
    public static boolean isWoodSheep(Holder<Biome> biome, EntitySpawnReason reason, double roll) {
        if (reason != EntitySpawnReason.NATURAL && reason != EntitySpawnReason.CHUNK_GENERATION) return false;
        return biome.is(WOOD_SHEEP_BIOMES) && roll < ModConfigs.getDouble(ModConfigs.SERVER.woodSheepChance);
    }

    @SubscribeEvent
    public static void onFinalizeSpawn(FinalizeSpawnEvent event) {
        if (!(event.getEntity() instanceof Sheep sheep) || sheep.isBaby()) return;
        BlockPos pos = BlockPos.containing(event.getX(), event.getY(), event.getZ());
        if (isWoodSheep(event.getLevel().getBiome(pos), event.getSpawnType(), sheep.getRandom().nextDouble())) infuse(sheep, WOOD);
    }

    /** Infuses {@code sheep} with {@code resource} for its full shearings; false if that resource isn't loaded. */
    static boolean infuse(Sheep sheep, Identifier resource) {
        Optional<SheepResource> r = SheepResourceRegistry.server().byId(resource);
        r.ifPresent(res -> SheepInfusionEvents.setInfusion(sheep, SheepInfusion.NONE.withResource(res.id(), SheepInfusionEvents.infusionUses(sheep, res))));
        return r.isPresent();
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD) return;
        int seconds = ModConfigs.getInt(ModConfigs.SERVER.caveSheepSeconds);
        if (seconds <= 0 || level.getGameTime() % (seconds * 20L) != 0) return;
        if (!level.getGameRules().get(net.minecraft.world.level.gamerules.GameRules.SPAWN_MOBS)) return;
        for (ServerPlayer player : level.players()) {
            if (player.isSpectator()) continue;
            BlockPos spot = pickSpot(level, player.blockPosition(), level.getRandom());
            if (spot != null && level.getNearestPlayer(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, MIN_DISTANCE, false) == null) {
                trySpawnCaveSheep(level, spot);
            }
        }
    }

    /** A random spot 24 to 48 blocks from {@code around}, dropped to the first floor below it (within 16 blocks), or null. */
    static BlockPos pickSpot(ServerLevel level, BlockPos around, RandomSource random) {
        double angle = random.nextDouble() * Math.PI * 2;
        int distance = MIN_DISTANCE + random.nextInt(MAX_DISTANCE - MIN_DISTANCE + 1);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(around.getX() + (int) Math.round(Math.cos(angle) * distance),
                around.getY() + random.nextInt(33) - 16, around.getZ() + (int) Math.round(Math.sin(angle) * distance));
        if (!level.isLoaded(pos)) return null;
        for (int i = 0; i < 16 && pos.getY() > level.getMinY(); i++, pos.move(0, -1, 0)) {
            if (level.getBlockState(pos).isAir() && !level.getBlockState(pos.below()).isAir()) return pos.immutable();
        }
        return null;
    }

    /** Whether a Stone sheep may stand at {@code pos}: a natural stone floor, room for it, and no sky above. */
    public static boolean isCaveSpot(ServerLevel level, BlockPos pos) {
        return level.isLoaded(pos)
                && level.getBlockState(pos.below()).is(BlockTags.BASE_STONE_OVERWORLD)
                && level.getBlockState(pos).isAir() && level.getBlockState(pos.above()).isAir()
                && !level.canSeeSky(pos)
                && level.getBiome(pos).is(STONE_SHEEP_BIOMES);
    }

    /** Stone sheep within {@link #CROWD_RADIUS} of {@code pos}. */
    public static int stoneSheepNear(ServerLevel level, BlockPos pos) {
        return level.getEntitiesOfClass(Sheep.class, new net.minecraft.world.phys.AABB(pos).inflate(CROWD_RADIUS),
                s -> SheepInfusionEvents.getInfusion(s).resource().map(STONE::equals).orElse(false)).size();
    }

    /** Spawns one or two Stone sheep at {@code pos} if it's a cave spot that isn't crowded; returns how many. */
    public static int trySpawnCaveSheep(ServerLevel level, BlockPos pos) {
        int room = ModConfigs.getInt(ModConfigs.SERVER.caveSheepMaxNearby) - stoneSheepNear(level, pos);
        if (room <= 0 || !isCaveSpot(level, pos)) return 0;
        int count = Math.min(room, 1 + level.getRandom().nextInt(2));
        int spawned = 0;
        for (int i = 0; i < count; i++) {
            Sheep sheep = Vanilla.SHEEP.create(level, EntitySpawnReason.NATURAL);
            if (sheep == null) break;
            sheep.snapTo(pos.getX() + 0.3 + level.getRandom().nextDouble() * 0.4, pos.getY(), pos.getZ() + 0.3 + level.getRandom().nextDouble() * 0.4,
                    level.getRandom().nextFloat() * 360F, 0F);
            sheep.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.NATURAL, null);
            if (!infuse(sheep, STONE)) break;
            level.addFreshEntity(sheep);
            spawned++;
        }
        return spawned;
    }
}
