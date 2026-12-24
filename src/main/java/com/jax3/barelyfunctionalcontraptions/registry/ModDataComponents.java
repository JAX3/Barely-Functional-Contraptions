package com.jax3.barelyfunctionalcontraptions.registry;

import com.jax3.barelyfunctionalcontraptions.BarelyFunctionalContraptions;
import com.jax3.barelyfunctionalcontraptions.blockentity.MachineContents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import com.mojang.serialization.Codec;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.codec.ByteBufCodecs;

public final class ModDataComponents {
    public static final DeferredRegister.DataComponents REGISTER = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, BarelyFunctionalContraptions.MOD_ID);

    /** Which sheep resource a piece of {@code barelyfunctionalcontraptions:resource_wool} contains. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Identifier>> SHEEP_RESOURCE = REGISTER.registerComponentType(
            "sheep_resource", b -> b.persistent(com.jax3.barelyfunctionalcontraptions.resource.SheepResourceRegistry.ID_CODEC).networkSynchronized(Identifier.STREAM_CODEC).cacheEncoding());

    /** A creative tab's section banner or padding placeholder (see {@link com.jax3.barelyfunctionalcontraptions.registry.TabSection}). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<com.jax3.barelyfunctionalcontraptions.registry.TabSection>> TAB_SECTION = REGISTER.registerComponentType(
            "tab_section", b -> b.persistent(com.jax3.barelyfunctionalcontraptions.registry.TabSection.CODEC)
                    .networkSynchronized(com.jax3.barelyfunctionalcontraptions.registry.TabSection.STREAM_CODEC));

    /** Stored energy/redstone mode kept on a broken Mechanical Separator item. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<MachineContents>> MACHINE_CONTENTS = REGISTER.registerComponentType(
            "machine_contents", b -> b.persistent(MachineContents.CODEC).networkSynchronized(MachineContents.STREAM_CODEC));

    /** The upgrade cards kept on a broken or picked-up machine's item. */
    /** A machine's I/O panel settings, six letters (see {@code SideConfig}), kept on its item when not its defaults. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> IO_SIDES = REGISTER.registerComponentType(
            "io_sides", b -> b.persistent(com.mojang.serialization.Codec.STRING)
                    .networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.STRING_UTF8));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<net.minecraft.world.item.component.ItemContainerContents>> MACHINE_UPGRADES = REGISTER.registerComponentType(
            "machine_upgrades", b -> b.persistent(net.minecraft.world.item.component.ItemContainerContents.CODEC)
                    .networkSynchronized(net.minecraft.world.item.component.ItemContainerContents.STREAM_CODEC));

    /** Fluid kept on a broken Fluid Tank item (that tank's own share of its group). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<net.neoforged.neoforge.fluids.SimpleFluidContent>> FLUID_CONTENTS = REGISTER.registerComponentType(
            "fluid_contents", b -> b.persistent(net.neoforged.neoforge.fluids.SimpleFluidContent.CODEC)
                    .networkSynchronized(net.neoforged.neoforge.fluids.SimpleFluidContent.STREAM_CODEC));

    /** What a broken Wool-Lined Crate held: its item, how many, its lock and its bales. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<com.jax3.barelyfunctionalcontraptions.blockentity.CrateContents>> CRATE_CONTENTS = REGISTER.registerComponentType(
            "crate_contents", b -> b.persistent(com.jax3.barelyfunctionalcontraptions.blockentity.CrateContents.CODEC)
                    .networkSynchronized(com.jax3.barelyfunctionalcontraptions.blockentity.CrateContents.STREAM_CODEC));

    // ---- Mycelial Generator and wrench
    /** The Machine Status Panel a Barely Functional Wrench is linking machines to. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<GlobalPos>> LINKING_PANEL =
            REGISTER.register("linking_panel", () -> DataComponentType.<GlobalPos>builder()
                    .persistent(GlobalPos.CODEC)
                    .networkSynchronized(GlobalPos.STREAM_CODEC)
                    .build());

    /** The Crate Controller a Barely Functional Wrench is linking crates to. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<GlobalPos>> LINKING_CONTROLLER =
            REGISTER.register("linking_controller", () -> DataComponentType.<GlobalPos>builder()
                    .persistent(GlobalPos.CODEC)
                    .networkSynchronized(GlobalPos.STREAM_CODEC)
                    .build());

    // ---- Wool Sack
    /** The sheep in a Wool Sack. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<com.jax3.barelyfunctionalcontraptions.item.SackedSheep>> SACKED_SHEEP =
            REGISTER.registerComponentType("sacked_sheep", b -> b.persistent(com.jax3.barelyfunctionalcontraptions.item.SackedSheep.CODEC)
                    .networkSynchronized(com.jax3.barelyfunctionalcontraptions.item.SackedSheep.STREAM_CODEC));

    /** Set on a Wool Sack whose sheep's wool has grown past half way, for its strained look. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<net.minecraft.util.Unit>> SACK_TIGHT =
            REGISTER.registerComponentType("sack_tight", b -> b.persistent(net.minecraft.util.Unit.CODEC)
                    .networkSynchronized(net.minecraft.util.Unit.STREAM_CODEC));

    private ModDataComponents() {}
}
