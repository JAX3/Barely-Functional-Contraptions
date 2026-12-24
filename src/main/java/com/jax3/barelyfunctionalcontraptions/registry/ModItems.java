package com.jax3.barelyfunctionalcontraptions.registry;

import com.jax3.barelyfunctionalcontraptions.BarelyFunctionalContraptions;
import com.jax3.barelyfunctionalcontraptions.item.ResourceWoolItem;
import net.minecraft.world.item.BlockItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import com.jax3.barelyfunctionalcontraptions.item.WrenchItem;
import net.minecraft.resources.Identifier;

public final class ModItems {
    public static final DeferredRegister.Items REGISTER = DeferredRegister.createItems(BarelyFunctionalContraptions.MOD_ID);

    /**
     * A single item for every kind of infused wool. The {@link ModDataComponents#SHEEP_RESOURCE} component identifies
     * the resource, so data packs can add new wool types at runtime without registering new items.
     */
    public static final DeferredItem<ResourceWoolItem> RESOURCE_WOOL = REGISTER.registerItem("resource_wool", ResourceWoolItem::new);

    public static final DeferredItem<BlockItem> FUNCTIONAL_MACHINE_BLOCK = REGISTER.registerSimpleBlockItem(ModBlocks.FUNCTIONAL_MACHINE_BLOCK);
    /** An Iron Ingot worked with wool: what the mod's recipes take where they once took an Iron Ingot. */
    public static final DeferredItem<net.minecraft.world.item.Item> BLUE_STEEL = REGISTER.registerSimpleItem("blue_steel");
    public static final DeferredItem<BlockItem> BLUE_STEEL_BLOCK = REGISTER.registerSimpleBlockItem(ModBlocks.BLUE_STEEL_BLOCK);
    /** A blank upgrade card: crafted into the Speed and Efficiency cards. */
    public static final DeferredItem<net.minecraft.world.item.Item> UPGRADE_BASE = REGISTER.registerSimpleItem("upgrade_base");
    public static final DeferredItem<com.jax3.barelyfunctionalcontraptions.item.UpgradeItem> SPEED_UPGRADE = REGISTER.registerItem("speed_upgrade",
            p -> new com.jax3.barelyfunctionalcontraptions.item.UpgradeItem(com.jax3.barelyfunctionalcontraptions.upgrade.UpgradeType.SPEED, p));
    public static final DeferredItem<com.jax3.barelyfunctionalcontraptions.item.UpgradeItem> EFFICIENCY_UPGRADE = REGISTER.registerItem("efficiency_upgrade",
            p -> new com.jax3.barelyfunctionalcontraptions.item.UpgradeItem(com.jax3.barelyfunctionalcontraptions.upgrade.UpgradeType.EFFICIENCY, p));
    public static final DeferredItem<com.jax3.barelyfunctionalcontraptions.item.UpgradeItem> CAPACITY_UPGRADE = REGISTER.registerItem("capacity_upgrade",
            p -> new com.jax3.barelyfunctionalcontraptions.item.UpgradeItem(com.jax3.barelyfunctionalcontraptions.upgrade.UpgradeType.CAPACITY, p));
    public static final DeferredItem<com.jax3.barelyfunctionalcontraptions.item.UpgradeItem> RANGE_UPGRADE = REGISTER.registerItem("range_upgrade",
            p -> new com.jax3.barelyfunctionalcontraptions.item.UpgradeItem(com.jax3.barelyfunctionalcontraptions.upgrade.UpgradeType.RANGE, p));
    public static final DeferredItem<com.jax3.barelyfunctionalcontraptions.item.UpgradeItem> YIELD_UPGRADE = REGISTER.registerItem("yield_upgrade",
            p -> new com.jax3.barelyfunctionalcontraptions.item.UpgradeItem(com.jax3.barelyfunctionalcontraptions.upgrade.UpgradeType.YIELD, p));
    public static final DeferredItem<com.jax3.barelyfunctionalcontraptions.item.UpgradeItem> MUFFLER_UPGRADE = REGISTER.registerItem("muffler_upgrade",
            p -> new com.jax3.barelyfunctionalcontraptions.item.UpgradeItem(com.jax3.barelyfunctionalcontraptions.upgrade.UpgradeType.MUFFLER, p));

    public static final DeferredItem<BlockItem> MECHANICAL_SEPARATOR = REGISTER.registerSimpleBlockItem(ModBlocks.MECHANICAL_SEPARATOR);

    public static final DeferredItem<BlockItem> AUTOMATIC_SHEARS = REGISTER.registerSimpleBlockItem(ModBlocks.AUTOMATIC_SHEARS);

    public static final DeferredItem<BlockItem> FLUID_RESERVOIR = REGISTER.registerSimpleBlockItem(ModBlocks.FLUID_RESERVOIR);

    public static final DeferredItem<BlockItem> HUME_ENERGY_CUBE = REGISTER.registerSimpleBlockItem(ModBlocks.HUME_ENERGY_CUBE);
    public static final DeferredItem<BlockItem> FLUID_TANK = REGISTER.registerSimpleBlockItem(ModBlocks.FLUID_TANK);
    public static final DeferredItem<BlockItem> ZERO_POINT_ENERGY_MODULE = REGISTER.registerSimpleBlockItem(ModBlocks.ZERO_POINT_ENERGY_MODULE);
    public static final DeferredItem<BlockItem> ENERGY_CABLE = REGISTER.registerSimpleBlockItem(ModBlocks.ENERGY_CABLE);
    public static final DeferredItem<BlockItem> FLUID_PIPE = REGISTER.registerSimpleBlockItem(ModBlocks.FLUID_PIPE);
    public static final DeferredItem<BlockItem> ITEM_PIPE = REGISTER.registerSimpleBlockItem(ModBlocks.ITEM_PIPE);

    public static final DeferredItem<BlockItem> CREATIVE_GENERATOR = REGISTER.registerSimpleBlockItem(ModBlocks.CREATIVE_GENERATOR,
            p -> p.rarity(net.minecraft.world.item.Rarity.EPIC));

    public static final DeferredItem<BlockItem> ENERGY_METER = REGISTER.registerSimpleBlockItem(ModBlocks.ENERGY_METER);

    public static final DeferredItem<BlockItem> GLOW_PANEL = REGISTER.registerSimpleBlockItem(ModBlocks.GLOW_PANEL);
    public static final DeferredItem<BlockItem> BLAZE_FURNACE = REGISTER.registerSimpleBlockItem(ModBlocks.BLAZE_FURNACE);
    public static final DeferredItem<BlockItem> CHILLER = REGISTER.registerSimpleBlockItem(ModBlocks.CHILLER);

    public static final DeferredItem<BlockItem> WOOL_PACKER = REGISTER.registerSimpleBlockItem(ModBlocks.WOOL_PACKER);
    public static final DeferredItem<BlockItem> INFUSION_ALTAR = REGISTER.registerSimpleBlockItem(ModBlocks.INFUSION_ALTAR);
    public static final DeferredItem<BlockItem> HUME_FIELD_GENERATOR = REGISTER.registerSimpleBlockItem(ModBlocks.HUME_FIELD_GENERATOR);
    public static final DeferredItem<BlockItem> ECHO_CHAMBER = REGISTER.registerSimpleBlockItem(ModBlocks.ECHO_CHAMBER);
    public static final DeferredItem<BlockItem> STATIC_GENERATOR = REGISTER.registerSimpleBlockItem(ModBlocks.STATIC_GENERATOR);
    public static final DeferredItem<BlockItem> COPPER_COMB = REGISTER.registerSimpleBlockItem(ModBlocks.COPPER_COMB);
    public static final DeferredItem<BlockItem> SHEEP_ATTRACTOR = REGISTER.registerSimpleBlockItem(ModBlocks.SHEEP_ATTRACTOR);
    public static final DeferredItem<BlockItem> GRASS_SEEDER = REGISTER.registerSimpleBlockItem(ModBlocks.GRASS_SEEDER);
    public static final DeferredItem<BlockItem> IMPLOSION_CHAMBER = REGISTER.registerSimpleBlockItem(ModBlocks.IMPLOSION_CHAMBER);
    public static final DeferredItem<BlockItem> HERD_COUNTER = REGISTER.registerSimpleBlockItem(ModBlocks.HERD_COUNTER);
    public static final DeferredItem<BlockItem> STATUS_PANEL = REGISTER.registerSimpleBlockItem(ModBlocks.STATUS_PANEL);
    public static final DeferredItem<BlockItem> CRATE = REGISTER.registerSimpleBlockItem(ModBlocks.CRATE);
    public static final DeferredItem<BlockItem> CRATE_CONTROLLER = REGISTER.registerSimpleBlockItem(ModBlocks.CRATE_CONTROLLER);
    public static final DeferredItem<BlockItem> FLEECE_TRAWLER = REGISTER.registerSimpleBlockItem(ModBlocks.FLEECE_TRAWLER);
    public static final DeferredItem<BlockItem> TIDAL_BASIN = REGISTER.registerSimpleBlockItem(ModBlocks.TIDAL_BASIN);
    /** The heart of a Tidal Basin: Nautilus Shells and Prismarine Crystals round a Tide Wool Bale. */
    public static final DeferredItem<net.minecraft.world.item.Item> TIDE_CORE = REGISTER.registerSimpleItem("tide_core");
    /** Straps a Wool-Lined Crate shut so it never bursts. */
    public static final DeferredItem<net.minecraft.world.item.Item> CRATE_STRAP = REGISTER.registerSimpleItem("crate_strap");
    public static final DeferredItem<BlockItem> SHEEP_TREADMILL = REGISTER.registerSimpleBlockItem(ModBlocks.SHEEP_TREADMILL);
    public static final DeferredItem<BlockItem> THERMAL_REACTION_CHAMBER = REGISTER.registerSimpleBlockItem(ModBlocks.THERMAL_REACTION_CHAMBER);

    /** 9 resource wool in one; like resource wool, the {@link ModDataComponents#SHEEP_RESOURCE} component says which. */
    public static final DeferredItem<com.jax3.barelyfunctionalcontraptions.item.WoolBaleItem> WOOL_BALE = REGISTER.registerItem("wool_bale",
            p -> new com.jax3.barelyfunctionalcontraptions.item.WoolBaleItem(ModBlocks.WOOL_BALE.get(), p.useBlockDescriptionPrefix()));

    /** A sheep spawn egg per resource; the {@link ModDataComponents#SHEEP_RESOURCE} component says which, and the sheep comes infused. */
    public static final DeferredItem<com.jax3.barelyfunctionalcontraptions.item.ResourceSheepSpawnEggItem> RESOURCE_SHEEP_SPAWN_EGG = REGISTER.registerItem("resource_sheep_spawn_egg",
            com.jax3.barelyfunctionalcontraptions.item.ResourceSheepSpawnEggItem::new);

    /** The in-game guide. */
    public static final DeferredItem<com.jax3.barelyfunctionalcontraptions.item.GuideBookItem> CONTRAPTIONS_MANUAL = REGISTER.registerItem("contraptions_manual",
            com.jax3.barelyfunctionalcontraptions.item.GuideBookItem::new, p -> p.stacksTo(1));

    /**
     * An invisible placeholder for the main creative tab's section banners and the blanks after each section; the
     * {@link ModDataComponents#TAB_SECTION} component says which. It's never meant to be held: the tab won't let you
     * pick it up, and JEI and the search tab leave it out.
     */
    public static final DeferredItem<net.minecraft.world.item.Item> TAB_SECTION = REGISTER.registerItem("tab_section",
            net.minecraft.world.item.Item::new, p -> p.stacksTo(1));

    // ---- Mycelial Generator and wrench
    public static final DeferredItem<BlockItem> MYCELIAL_GENERATOR = REGISTER.registerSimpleBlockItem(ModBlocks.MYCELIAL_GENERATOR);

    // registerItem supplies Properties with the item's registry id already set (required since 1.21.2).
    public static final DeferredItem<WrenchItem> WRENCH = REGISTER.registerItem("wrench",
            WrenchItem::new, properties -> properties.stacksTo(1));

    /** Carries one sheep, with everything it saves; it splits if carried too long. */
    public static final DeferredItem<com.jax3.barelyfunctionalcontraptions.item.WoolSackItem> WOOL_SACK = REGISTER.registerItem("wool_sack",
            com.jax3.barelyfunctionalcontraptions.item.WoolSackItem::new, properties -> properties.stacksTo(1));

    static {
        // Until 1.5.29 the wrench was registered as "mycelium_wrench", from when it belonged to the Mycelial
        // Generator. The alias turns wrenches saved under the old id (inventories, chests, machines) into this one.
        REGISTER.addAlias(BarelyFunctionalContraptions.id("mycelium_wrench"),
                BarelyFunctionalContraptions.id("wrench"));
    }

    private ModItems() {}
}
