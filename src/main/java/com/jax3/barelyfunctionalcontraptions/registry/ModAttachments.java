package com.jax3.barelyfunctionalcontraptions.registry;

import com.jax3.barelyfunctionalcontraptions.BarelyFunctionalContraptions;
import java.util.List;

import com.jax3.barelyfunctionalcontraptions.entity.SheepInfusion;
import java.util.function.Supplier;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> REGISTER = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, BarelyFunctionalContraptions.MOD_ID);

    /** Infusion state of a sheep. Persisted with the entity (only when non-default) and synced to tracking clients. */
    public static final Supplier<AttachmentType<SheepInfusion>> SHEEP_INFUSION = REGISTER.register("sheep_infusion",
            () -> AttachmentType.builder(() -> SheepInfusion.NONE)
                    .serialize(SheepInfusion.CODEC, infusion -> !infusion.equals(SheepInfusion.NONE))
                    .sync(SheepInfusion.STREAM_CODEC)
                    .build());

    /** Bred stats of a sheep (yield, growth, endurance). Persisted once they differ from a wild sheep's, and synced. */
    public static final Supplier<AttachmentType<com.jax3.barelyfunctionalcontraptions.entity.SheepStats>> SHEEP_STATS = REGISTER.register("sheep_stats",
            () -> AttachmentType.builder(() -> com.jax3.barelyfunctionalcontraptions.entity.SheepStats.WILD)
                    .serialize(com.jax3.barelyfunctionalcontraptions.entity.SheepStats.CODEC, stats -> !stats.isWild())
                    .sync(com.jax3.barelyfunctionalcontraptions.entity.SheepStats.STREAM_CODEC)
                    .build());

    /** The player whose skin a sheep wears (fed a Melon Slice). Persisted only when set, and synced to tracking clients. */
    public static final Supplier<AttachmentType<com.jax3.barelyfunctionalcontraptions.entity.SheepSkin>> SHEEP_SKIN = REGISTER.register("sheep_skin",
            () -> AttachmentType.builder(() -> com.jax3.barelyfunctionalcontraptions.entity.SheepSkin.NONE)
                    .serialize(com.jax3.barelyfunctionalcontraptions.entity.SheepSkin.CODEC, skin -> skin.profile().isPresent())
                    .sync(com.jax3.barelyfunctionalcontraptions.entity.SheepSkin.STREAM_CODEC)
                    .build());

    /** How tired a sheep is from the Sheep Treadmill. Persisted while it isn't fresh; the server alone needs it. */
    public static final Supplier<AttachmentType<com.jax3.barelyfunctionalcontraptions.entity.TreadmillWalker>> TREADMILL_WALKER = REGISTER.register("treadmill_walker",
            () -> AttachmentType.builder(() -> com.jax3.barelyfunctionalcontraptions.entity.TreadmillWalker.FRESH)
                    .serialize(com.jax3.barelyfunctionalcontraptions.entity.TreadmillWalker.CODEC,
                            walker -> !walker.equals(com.jax3.barelyfunctionalcontraptions.entity.TreadmillWalker.FRESH))
                    .build());

    /** How worn a sheep's fleece is from a Thermal Reaction Chamber. Persisted while it isn't fresh; server only. */
    public static final Supplier<AttachmentType<com.jax3.barelyfunctionalcontraptions.entity.ThermalFatigue>> THERMAL_FATIGUE = REGISTER.register("thermal_fatigue",
            () -> AttachmentType.builder(() -> com.jax3.barelyfunctionalcontraptions.entity.ThermalFatigue.FRESH)
                    .serialize(com.jax3.barelyfunctionalcontraptions.entity.ThermalFatigue.CODEC,
                            fatigue -> fatigue.ticks() > 0)
                    .build());

    /** FE an Energy sheep holds in its fleece. Persisted while it holds any, and synced (its sparks, Jade). */
    public static final Supplier<AttachmentType<Integer>> SHEEP_CHARGE = REGISTER.register("sheep_charge",
            () -> AttachmentType.builder(() -> 0)
                    .serialize(com.mojang.serialization.Codec.INT.fieldOf("fe"), charge -> charge > 0)
                    .sync(net.minecraft.network.codec.ByteBufCodecs.VAR_INT)
                    .build());

    /** Whether an Energy sheep has been paused with the wrench. Persisted while paused, and synced (Jade, its sparks). */
    public static final Supplier<AttachmentType<Boolean>> SHEEP_PAUSED = REGISTER.register("sheep_paused",
            () -> AttachmentType.builder(() -> false)
                    .serialize(com.mojang.serialization.Codec.BOOL.fieldOf("paused"), paused -> paused)
                    .sync(net.minecraft.network.codec.ByteBufCodecs.BOOL)
                    .build());

    /** The items a Magnet sheep has pulled into its fleece. Persisted while it holds any, and synced (its puffed-up fleece, Jade). */
    public static final Supplier<AttachmentType<List<net.minecraft.world.item.ItemStack>>> SHEEP_BAG = REGISTER.register("sheep_bag",
            () -> AttachmentType.<List<net.minecraft.world.item.ItemStack>>builder(() -> List.of())
                    .serialize(net.minecraft.world.item.ItemStack.CODEC.listOf().fieldOf("items"), bag -> !bag.isEmpty())
                    .sync(net.minecraft.world.item.ItemStack.OPTIONAL_LIST_STREAM_CODEC)
                    .build());

    /** Where a Quantum sheep is in its blinking, and what its fleece settled on. Persisted once it's started, and synced (its fleece, Jade). */
    public static final Supplier<AttachmentType<com.jax3.barelyfunctionalcontraptions.entity.QuantumState>> QUANTUM_STATE = REGISTER.register("quantum_state",
            () -> AttachmentType.builder(() -> com.jax3.barelyfunctionalcontraptions.entity.QuantumState.NONE)
                    .serialize(com.jax3.barelyfunctionalcontraptions.entity.QuantumState.CODEC,
                            state -> !state.equals(com.jax3.barelyfunctionalcontraptions.entity.QuantumState.NONE))
                    .sync(com.jax3.barelyfunctionalcontraptions.entity.QuantumState.STREAM_CODEC)
                    .build());

    private ModAttachments() {}
}
