package com.jax3.barelyfunctionalcontraptions.registry;

import com.jax3.barelyfunctionalcontraptions.BarelyFunctionalContraptions;
import com.jax3.barelyfunctionalcontraptions.sheep.blocks.AutomaticShearsBlock;
import com.jax3.barelyfunctionalcontraptions.sheep.blocks.CreativeGeneratorBlock;
import com.jax3.barelyfunctionalcontraptions.sheep.blocks.MechanicalSeparatorBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import com.jax3.barelyfunctionalcontraptions.mycelial.block.MycelialGeneratorBlock;

public final class ModBlocks {
    public static final DeferredRegister.Blocks REGISTER = DeferredRegister.createBlocks(BarelyFunctionalContraptions.MOD_ID);

    /** Iron-tier machine: needs a stone pickaxe or better, hardness 3.5 (like a furnace), blast resistance 6. */
    public static final DeferredBlock<MechanicalSeparatorBlock> MECHANICAL_SEPARATOR = REGISTER.registerBlock("mechanical_separator",
            MechanicalSeparatorBlock::new,
            p -> p.mapColor(MapColor.METAL)
                    .strength(3.5F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.IRON)
                    .pushReaction(com.jax3.barelyfunctionalcontraptions.compat.Mc.PUSH_IMMOVABLE)
                    .lightLevel(state -> state.getValue(MechanicalSeparatorBlock.ACTIVE) ? 7 : 0));

    /** Shears sheep in the 3x3 area in front of it into a 9-slot inventory. Stone pickaxe, like a dispenser. */
    public static final DeferredBlock<AutomaticShearsBlock> AUTOMATIC_SHEARS = REGISTER.registerBlock("automatic_shears",
            AutomaticShearsBlock::new,
            p -> p.mapColor(MapColor.METAL)
                    .strength(3.5F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.IRON)
                    .lightLevel(state -> state.getValue(AutomaticShearsBlock.ACTIVE) ? 7 : 0));

    /** Makes water while sitting on an infinite water source; 10-bucket tank. Stone pickaxe, like the other machines. */
    public static final DeferredBlock<com.jax3.barelyfunctionalcontraptions.sheep.blocks.FluidReservoirBlock> FLUID_RESERVOIR = REGISTER.registerBlock("fluid_reservoir",
            com.jax3.barelyfunctionalcontraptions.sheep.blocks.FluidReservoirBlock::new,
            p -> p.mapColor(MapColor.METAL)
                    .strength(3.5F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.IRON));

    /** Stores FE; touching cubes form one battery whose buffer and transfer rate grow with every cube. */
    public static final DeferredBlock<com.jax3.barelyfunctionalcontraptions.sheep.blocks.EnergyCubeBlock> HUME_ENERGY_CUBE = REGISTER.registerBlock("hume_energy_cube",
            com.jax3.barelyfunctionalcontraptions.sheep.blocks.EnergyCubeBlock::new,
            p -> p.mapColor(MapColor.COLOR_PURPLE)
                    .strength(3.5F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.IRON)
                    .lightLevel(state -> state.getValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.EnergyCubeBlock.CHARGE)));

    /** Stores one fluid; touching tanks form one tank whose capacity and transfer rate grow with every tank. */
    public static final DeferredBlock<com.jax3.barelyfunctionalcontraptions.sheep.blocks.FluidTankBlock> FLUID_TANK = REGISTER.registerBlock("fluid_tank",
            com.jax3.barelyfunctionalcontraptions.sheep.blocks.FluidTankBlock::new,
            p -> p.mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .strength(3.5F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.IRON)
                    .noOcclusion());

    /** Nine Blue Steel in a block: what the mod's recipes use where they once took a Block of Iron. */
    public static final DeferredBlock<net.minecraft.world.level.block.Block> BLUE_STEEL_BLOCK = REGISTER.registerSimpleBlock("blue_steel_block",
            p -> p.mapColor(MapColor.METAL)
                    .strength(5.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.IRON));

    /** Crafting component for every machine: the blue-steel casing on its own. Stone pickaxe, like the machines. */
    public static final DeferredBlock<net.minecraft.world.level.block.Block> FUNCTIONAL_MACHINE_BLOCK = REGISTER.registerSimpleBlock("functional_machine_block",
            p -> p.mapColor(MapColor.METAL)
                    .strength(3.5F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.IRON));

    /** Generates FE in pairs: one on the floor, one on the ceiling above it. Stone pickaxe; glows while linked. */
    public static final DeferredBlock<com.jax3.barelyfunctionalcontraptions.sheep.blocks.ZeroPointEnergyModuleBlock> ZERO_POINT_ENERGY_MODULE = REGISTER.registerBlock("zero_point_energy_module",
            com.jax3.barelyfunctionalcontraptions.sheep.blocks.ZeroPointEnergyModuleBlock::new,
            p -> p.mapColor(MapColor.METAL)
                    .strength(3.5F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.IRON)
                    .noOcclusion()
                    .lightLevel(state -> state.getValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.ZeroPointEnergyModuleBlock.LINKED) ? 9 : 0));

    /** Carries FE between generators, cubes and machines. Breaks quickly with a pickaxe, like a rail. */
    @SuppressWarnings("deprecation") // forceSolidOff has no replacement; without it a cable joined on many sides counts as solid
    public static final DeferredBlock<com.jax3.barelyfunctionalcontraptions.sheep.blocks.EnergyCableBlock> ENERGY_CABLE = REGISTER.registerBlock("energy_cable",
            com.jax3.barelyfunctionalcontraptions.sheep.blocks.EnergyCableBlock::new,
            p -> p.mapColor(MapColor.METAL)
                    .strength(0.7F, 6.0F)
                    .sound(SoundType.IRON)
                    .noOcclusion()
                    .forceSolidOff());

    /** Carries fluids between tanks: the Energy Cable's twin. */
    @SuppressWarnings("deprecation") // forceSolidOff has no replacement; without it a cable joined on many sides counts as solid
    public static final DeferredBlock<com.jax3.barelyfunctionalcontraptions.sheep.blocks.FluidPipeBlock> FLUID_PIPE = REGISTER.registerBlock("fluid_pipe",
            com.jax3.barelyfunctionalcontraptions.sheep.blocks.FluidPipeBlock::new,
            p -> p.mapColor(MapColor.METAL)
                    .strength(0.7F, 6.0F)
                    .sound(SoundType.IRON)
                    .noOcclusion()
                    .forceSolidOff());

    /** Carries items between inventories: the Energy Cable's twin. */
    @SuppressWarnings("deprecation") // forceSolidOff has no replacement; without it a cable joined on many sides counts as solid
    public static final DeferredBlock<com.jax3.barelyfunctionalcontraptions.sheep.blocks.ItemPipeBlock> ITEM_PIPE = REGISTER.registerBlock("item_pipe",
            com.jax3.barelyfunctionalcontraptions.sheep.blocks.ItemPipeBlock::new,
            p -> p.mapColor(MapColor.METAL)
                    .strength(0.7F, 6.0F)
                    .sound(SoundType.IRON)
                    .noOcclusion()
                    .forceSolidOff());

    /** Creative-only infinite FE source: unbreakable in survival, no recipe. */
    public static final DeferredBlock<CreativeGeneratorBlock> CREATIVE_GENERATOR = REGISTER.registerBlock("creative_generator",
            CreativeGeneratorBlock::new,
            p -> p.mapColor(MapColor.COLOR_PURPLE)
                    .strength(-1.0F, 3_600_000.0F)
                    .noLootTable()
                    .sound(SoundType.IRON)
                    .lightLevel(state -> 10));

    /** Passes Forge Energy through, back to front, and measures it. Breaks fast like the cables. */
    public static final DeferredBlock<com.jax3.barelyfunctionalcontraptions.sheep.blocks.EnergyMeterBlock> ENERGY_METER = REGISTER.registerBlock("energy_meter",
            com.jax3.barelyfunctionalcontraptions.sheep.blocks.EnergyMeterBlock::new,
            p -> p.mapColor(MapColor.METAL)
                    .strength(1.5F, 6.0F)
                    .sound(SoundType.IRON));

    /** Makes FE from sunlight or block light falling on its top. */
    public static final DeferredBlock<com.jax3.barelyfunctionalcontraptions.sheep.blocks.GlowPanelBlock> GLOW_PANEL = REGISTER.registerBlock("glow_panel",
            com.jax3.barelyfunctionalcontraptions.sheep.blocks.GlowPanelBlock::new,
            p -> p.mapColor(MapColor.COLOR_CYAN)
                    .strength(1.5F, 6.0F)
                    .sound(SoundType.IRON)
                    .lightLevel(state -> state.getValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.GlowPanelBlock.GLOW)));

    /** Makes FE from the heat of Blaze sheep around it. */
    public static final DeferredBlock<com.jax3.barelyfunctionalcontraptions.sheep.blocks.BlazeFurnaceBlock> BLAZE_FURNACE = REGISTER.registerBlock("blaze_furnace",
            com.jax3.barelyfunctionalcontraptions.sheep.blocks.BlazeFurnaceBlock::new,
            p -> p.mapColor(MapColor.NETHER)
                    .strength(3.5F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.IRON)
                    .lightLevel(state -> state.getValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.BlazeFurnaceBlock.LIT) ? 13 : 0));

    /** Freezes water into Ice with the cold of the Snow sheep around it. */
    public static final DeferredBlock<com.jax3.barelyfunctionalcontraptions.sheep.blocks.ChillerBlock> CHILLER = REGISTER.registerBlock("chiller",
            com.jax3.barelyfunctionalcontraptions.sheep.blocks.ChillerBlock::new,
            p -> p.mapColor(MapColor.ICE)
                    .strength(3.5F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.IRON));

    /** Infuses the sheep beside it, with catalysts and power: the only way to infuse tier 2 resources. */
    public static final DeferredBlock<com.jax3.barelyfunctionalcontraptions.sheep.blocks.InfusionAltarBlock> INFUSION_ALTAR = REGISTER.registerBlock("infusion_altar",
            com.jax3.barelyfunctionalcontraptions.sheep.blocks.InfusionAltarBlock::new,
            p -> p.mapColor(MapColor.COLOR_PURPLE)
                    .strength(3.5F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.IRON)
                    .noOcclusion()
                    .lightLevel(state -> state.getValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.InfusionAltarBlock.ACTIVE) ? 10 : 4));

    /** Late-game 2x2x3 generator: a random amount of power each tick straight into its neighbours, no buffer, and a nauseating pulse. */
    public static final DeferredBlock<com.jax3.barelyfunctionalcontraptions.sheep.blocks.HumeFieldGeneratorBlock> HUME_FIELD_GENERATOR =
            REGISTER.registerBlock("hume_field_generator",
                    com.jax3.barelyfunctionalcontraptions.sheep.blocks.HumeFieldGeneratorBlock::new,
                    p -> p.mapColor(MapColor.COLOR_PURPLE).strength(3.5F, 6.0F).sound(SoundType.IRON).noOcclusion().lightLevel(state -> 7));

    /** Mid-game generator, two blocks tall: sheep rubbing against Copper Combs build static, which its dome arcs into power. */
    public static final DeferredBlock<com.jax3.barelyfunctionalcontraptions.sheep.blocks.StaticGeneratorBlock> STATIC_GENERATOR =
            REGISTER.registerBlock("static_generator",
                    com.jax3.barelyfunctionalcontraptions.sheep.blocks.StaticGeneratorBlock::new,
                    p -> p.mapColor(MapColor.COLOR_ORANGE).strength(3.5F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.IRON).noOcclusion()
                            .lightLevel(state -> state.getValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.StaticGeneratorBlock.ACTIVE) ? 6 : 0));

    /** A copper post with bristles for a Static Generator's sheep to rub against; oxidises while it's worked. */
    public static final DeferredBlock<com.jax3.barelyfunctionalcontraptions.sheep.blocks.CopperCombBlock> COPPER_COMB =
            REGISTER.registerBlock("copper_comb",
                    com.jax3.barelyfunctionalcontraptions.sheep.blocks.CopperCombBlock::new,
                    p -> p.mapColor(MapColor.COLOR_ORANGE).strength(2.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.IRON).noOcclusion());

    /** A half-slab lure that, clipped onto a sheep machine, makes it call its sheep back into its area. */
    public static final DeferredBlock<com.jax3.barelyfunctionalcontraptions.sheep.blocks.SheepAttractorBlock> SHEEP_ATTRACTOR =
            REGISTER.registerBlock("sheep_attractor",
                    com.jax3.barelyfunctionalcontraptions.sheep.blocks.SheepAttractorBlock::new,
                    p -> p.mapColor(MapColor.METAL).strength(2.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.IRON).noOcclusion());

    /** A wall screen showing how the machines linked to it are doing. */
    public static final DeferredBlock<com.jax3.barelyfunctionalcontraptions.sheep.blocks.StatusPanelBlock> STATUS_PANEL =
            REGISTER.registerBlock("status_panel",
                    com.jax3.barelyfunctionalcontraptions.sheep.blocks.StatusPanelBlock::new,
                    p -> p.mapColor(MapColor.COLOR_BLUE).strength(1.5F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.IRON).noOcclusion()
                            .lightLevel(state -> 4));

    /** Holds lots of one kind of item and shows it on its front; bulges when nearly full, and may burst. */
    public static final DeferredBlock<com.jax3.barelyfunctionalcontraptions.sheep.blocks.CrateBlock> CRATE =
            REGISTER.registerBlock("wool_lined_crate",
                    com.jax3.barelyfunctionalcontraptions.sheep.blocks.CrateBlock::new,
                    p -> p.mapColor(MapColor.WOOD).strength(2.5F).sound(SoundType.WOOD).ignitedByLava());

    /** Fishes the pool in front of it, its winch driven by Tide sheep swimming there. */
    public static final DeferredBlock<com.jax3.barelyfunctionalcontraptions.sheep.blocks.FleeceTrawlerBlock> FLEECE_TRAWLER =
            REGISTER.registerBlock("fleece_trawler",
                    com.jax3.barelyfunctionalcontraptions.sheep.blocks.FleeceTrawlerBlock::new,
                    p -> p.mapColor(MapColor.COLOR_BLUE).strength(3.5F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.IRON));

    /** Links Wool-Lined Crates into one store, for pipes, hoppers and a Machine Status Panel. */
    public static final DeferredBlock<com.jax3.barelyfunctionalcontraptions.sheep.blocks.CrateControllerBlock> CRATE_CONTROLLER =
            REGISTER.registerBlock("crate_controller",
                    com.jax3.barelyfunctionalcontraptions.sheep.blocks.CrateControllerBlock::new,
                    p -> p.mapColor(MapColor.WOOD).strength(2.5F).sound(SoundType.WOOD).ignitedByLava());

    /** Counts the sheep in the pen in front of its screen, and puts any count on a comparator. */
    public static final DeferredBlock<com.jax3.barelyfunctionalcontraptions.sheep.blocks.HerdCounterBlock> HERD_COUNTER =
            REGISTER.registerBlock("herd_counter",
                    com.jax3.barelyfunctionalcontraptions.sheep.blocks.HerdCounterBlock::new,
                    p -> p.mapColor(MapColor.COLOR_BLUE).strength(2.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.IRON).noOcclusion());

    /** Keeps a pen green: turns eaten dirt back to grass, grows short grass, and gets sheared sheep grazing sooner. */
    public static final DeferredBlock<com.jax3.barelyfunctionalcontraptions.sheep.blocks.GrassSeederBlock> GRASS_SEEDER =
            REGISTER.registerBlock("grass_seeder",
                    com.jax3.barelyfunctionalcontraptions.sheep.blocks.GrassSeederBlock::new,
                    p -> p.mapColor(MapColor.COLOR_GREEN).strength(3.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.IRON).noOcclusion());

    /** Cracks Cobblestone into Gravel and Gravel into Sand with the blasts of the Explosive sheep in its pen. */
    public static final DeferredBlock<com.jax3.barelyfunctionalcontraptions.sheep.blocks.ImplosionChamberBlock> IMPLOSION_CHAMBER =
            REGISTER.registerBlock("implosion_chamber",
                    com.jax3.barelyfunctionalcontraptions.sheep.blocks.ImplosionChamberBlock::new,
                    p -> p.mapColor(MapColor.COLOR_BLUE).strength(3.5F, 1200.0F).requiresCorrectToolForDrops().sound(SoundType.IRON));

    /** Late-game generator, 3x3x3: Warden sheep in front of its dish turn the vibrations they hear into power. */
    public static final DeferredBlock<com.jax3.barelyfunctionalcontraptions.sheep.blocks.EchoChamberBlock> ECHO_CHAMBER =
            REGISTER.registerBlock("echo_chamber",
                    com.jax3.barelyfunctionalcontraptions.sheep.blocks.EchoChamberBlock::new,
                    p -> p.mapColor(MapColor.COLOR_CYAN).strength(5.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.IRON).noOcclusion());

    /** Late-game generator: power from Blaze sheep on its hot side against Snow sheep on its cold side. */
    public static final DeferredBlock<com.jax3.barelyfunctionalcontraptions.sheep.blocks.ThermalReactionChamberBlock> THERMAL_REACTION_CHAMBER =
            REGISTER.registerBlock("thermal_reaction_chamber",
                    com.jax3.barelyfunctionalcontraptions.sheep.blocks.ThermalReactionChamberBlock::new,
                    p -> p.mapColor(MapColor.COLOR_BLUE).strength(5.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.IRON)
                            .lightLevel(state -> state.getValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.ThermalReactionChamberBlock.ACTIVE) ? 10 : 0));

    /** A sheep walks its belt for wheat and makes FE. */
    public static final DeferredBlock<com.jax3.barelyfunctionalcontraptions.sheep.blocks.SheepTreadmillBlock> SHEEP_TREADMILL =
            REGISTER.registerBlock("sheep_treadmill",
                    com.jax3.barelyfunctionalcontraptions.sheep.blocks.SheepTreadmillBlock::new,
                    p -> p.mapColor(MapColor.COLOR_BLUE).strength(3.5F, 6.0F).sound(SoundType.IRON).noOcclusion());

    /** Presses 9 of one resource wool into a Wool Bale. */
    public static final DeferredBlock<com.jax3.barelyfunctionalcontraptions.sheep.blocks.WoolPackerBlock> WOOL_PACKER = REGISTER.registerBlock("wool_packer",
            com.jax3.barelyfunctionalcontraptions.sheep.blocks.WoolPackerBlock::new,
            p -> p.mapColor(MapColor.METAL)
                    .strength(3.5F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.IRON));

    /** 9 resource wool pressed into one block. Soft like a hay bale; quickest with a hoe. */
    public static final DeferredBlock<com.jax3.barelyfunctionalcontraptions.sheep.blocks.WoolBaleBlock> WOOL_BALE = REGISTER.registerBlock("wool_bale",
            com.jax3.barelyfunctionalcontraptions.sheep.blocks.WoolBaleBlock::new,
            p -> p.mapColor(MapColor.WOOL)
                    .strength(0.8F)
                    .sound(SoundType.WOOL)
                    .ignitedByLava());

    /** The invisible light a glowing sheep leaves where it stands; removes itself once the sheep has moved on. */
    public static final DeferredBlock<com.jax3.barelyfunctionalcontraptions.sheep.blocks.SheepGlowBlock> SHEEP_GLOW = REGISTER.registerBlock("sheep_glow",
            com.jax3.barelyfunctionalcontraptions.sheep.blocks.SheepGlowBlock::new,
            p -> p.replaceable()
                    .noCollision()
                    .noOcclusion()
                    .noLootTable()
                    .instabreak()
                    .pushReaction(com.jax3.barelyfunctionalcontraptions.compat.Mc.PUSH_BREAKS)
                    .mapColor(MapColor.NONE)
                    .lightLevel(state -> state.getValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.SheepGlowBlock.LEVEL)));

    // ---- Mycelial Generator and wrench
    // registerBlock supplies Properties with the block's registry id already set (required since 1.21.2).
    public static final DeferredBlock<MycelialGeneratorBlock> MYCELIAL_GENERATOR = REGISTER.registerBlock("mycelial_generator",
            MycelialGeneratorBlock::new,
            properties -> properties
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(3.5F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.IRON)
                    .pushReaction(com.jax3.barelyfunctionalcontraptions.compat.Mc.PUSH_IMMOVABLE)
                    .lightLevel(state -> state.getValue(MycelialGeneratorBlock.LIGHT)));

    private ModBlocks() {}
}
