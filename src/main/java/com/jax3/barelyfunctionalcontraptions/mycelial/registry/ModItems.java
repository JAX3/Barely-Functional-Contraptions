package com.jax3.barelyfunctionalcontraptions.mycelial.registry;

import com.jax3.barelyfunctionalcontraptions.mycelial.MycelialPower;
import com.jax3.barelyfunctionalcontraptions.mycelial.item.WrenchItem;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MycelialPower.MOD_ID);

    public static final DeferredItem<BlockItem> MYCELIAL_GENERATOR = ITEMS.registerSimpleBlockItem(ModBlocks.MYCELIAL_GENERATOR);

    // registerItem supplies Properties with the item's registry id already set (required since 1.21.2).
    public static final DeferredItem<WrenchItem> WRENCH = ITEMS.registerItem("wrench",
            WrenchItem::new, properties -> properties.stacksTo(1));

    static {
        // Until 1.5.29 the wrench was registered as "mycelium_wrench", from when it belonged to the Mycelial
        // Generator. The alias turns wrenches saved under the old id (inventories, chests, machines) into this one.
        ITEMS.addAlias(Identifier.fromNamespaceAndPath(MycelialPower.MOD_ID, "mycelium_wrench"),
                Identifier.fromNamespaceAndPath(MycelialPower.MOD_ID, "wrench"));
    }

    private ModItems() {
    }
}
