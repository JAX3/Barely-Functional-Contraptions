package com.jax3.barelyfunctionalcontraptions.client.harness;

import com.jax3.barelyfunctionalcontraptions.BarelyFunctionalContraptions;
import com.jax3.barelyfunctionalcontraptions.compat.McTest;
import com.jax3.barelyfunctionalcontraptions.compat.McClient;
import com.jax3.barelyfunctionalcontraptions.compat.Vanilla;
import com.jax3.barelyfunctionalcontraptions.blockentity.MechanicalSeparatorBlockEntity;
import com.jax3.barelyfunctionalcontraptions.blockentity.SeparatorInventory;
import com.jax3.barelyfunctionalcontraptions.block.MechanicalSeparatorBlock;
import com.jax3.barelyfunctionalcontraptions.entity.SheepInfusion;
import com.jax3.barelyfunctionalcontraptions.entity.SheepInfusionEvents;
import com.jax3.barelyfunctionalcontraptions.item.ResourceWoolItem;
import com.jax3.barelyfunctionalcontraptions.registry.ModBlocks;
import com.jax3.barelyfunctionalcontraptions.registry.ModItems;
import com.jax3.barelyfunctionalcontraptions.resource.SheepResourceRegistry;
import java.io.IOException;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.FileUtil;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import com.jax3.barelyfunctionalcontraptions.client.*;

import static com.jax3.barelyfunctionalcontraptions.client.harness.DevScreenshotHarness.*;
import static com.jax3.barelyfunctionalcontraptions.client.harness.WorldScenes.*;
import static com.jax3.barelyfunctionalcontraptions.client.harness.SheepScenes.*;
import static com.jax3.barelyfunctionalcontraptions.client.harness.PowerScenes.*;
import static com.jax3.barelyfunctionalcontraptions.client.harness.MachineScenes.*;
import static com.jax3.barelyfunctionalcontraptions.client.harness.UiScenes.*;

/** Helpers shared by the harness scenes: commands, camera, clicks, screenshots and common set-ups. Dev only, like {@link DevScreenshotHarness}. */
final class HarnessActions {
    private HarnessActions() {}


    static void setHudHidden(Minecraft mc, boolean hidden) {
        McClient.setHudHidden(mc, hidden);
    }

    static void command(MinecraftServer server, String cmd) {
        server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), cmd));
    }

    static void look(MinecraftServer server, float yaw, float pitch) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                String.format(java.util.Locale.ROOT, "tp @a %d %d %d %.1f %.1f", origin.getX(), origin.getY(), origin.getZ(), yaw, pitch));
    }

    /** Generator, separator and shears side by side, each idle (left) and running (right), floating in the sky. */
    static void machineRow(MinecraftServer server) {
        ServerLevel level = server.overworld();
        BlockPos row = origin.offset(0, 12, -5);
        var sepState = ModBlocks.MECHANICAL_SEPARATOR.get().defaultBlockState().setValue(MechanicalSeparatorBlock.FACING, Direction.SOUTH);
        var shearsState = ModBlocks.AUTOMATIC_SHEARS.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.block.AutomaticShearsBlock.FACING, Direction.SOUTH);
        var genState = com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.MYCELIAL_GENERATOR.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.block.MycelialGeneratorBlock.FACING, Direction.SOUTH);
        BlockPos[] positions = {row.offset(-5, 0, 0), row.offset(-4, 0, 0), row.offset(-1, 0, 0), row.offset(0, 0, 0), row.offset(3, 0, 0), row.offset(4, 0, 0)};
        var states = new net.minecraft.world.level.block.state.BlockState[]{genState, genState, sepState, sepState, shearsState, shearsState};
        for (int i = 0; i < positions.length; i++) level.setBlock(positions[i], states[i], 3);
        // Running copies: fuel for the generator, wool + a creative generator behind the separator, FE for the shears.
        if (level.getBlockEntity(positions[1]) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.MycelialGeneratorBlockEntity generator) {
            generator.getInventory().setStackInSlot(com.jax3.barelyfunctionalcontraptions.capability.GeneratorItemHandler.FUEL_SLOT,
                    new ItemStack(Items.RED_MUSHROOM, 32));
            generator.getTank().fillInternal(net.neoforged.neoforge.transfer.fluid.FluidResource.of(net.minecraft.world.level.material.Fluids.WATER), 8000);
        }
        level.setBlock(positions[3].north(), ModBlocks.CREATIVE_GENERATOR.get().defaultBlockState(), 3);
        if (level.getBlockEntity(positions[3]) instanceof MechanicalSeparatorBlockEntity be) fill(be, 64);
        if (level.getBlockEntity(positions[5]) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.AutomaticShearsBlockEntity shearsBe) {
            shearsBe.getEnergy().set(30_000);
        }
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 8", row.getX() + 0.0, row.getY() + 1, row.getZ() + 6.2));
    }

    /**
     * Opens a crafting table and lays a recipe's ingredients out in its grid from the recipe's own pattern, so the
     * result slot shows what it makes (exactly what a player would see).
     */
    static void showRecipe(MinecraftServer server, String name) {
        ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
        ServerLevel level = player.level();
        player.getInventory().clearContent();
        BlockPos table = player.blockPosition().above(2);
        level.setBlock(table, Blocks.CRAFTING_TABLE.defaultBlockState(), 3);
        var key = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.RECIPE, BarelyFunctionalContraptions.id(name));
        var holder = server.getRecipeManager().byKey(key).orElse(null);
        if (holder == null || !(holder.value() instanceof net.minecraft.world.item.crafting.ShapedRecipe recipe)) {
            BarelyFunctionalContraptions.LOGGER.warn("Harness: no shaped recipe {}", key);
            return;
        }
        player.openMenu(new net.minecraft.world.SimpleMenuProvider((id, inventory, p) -> new net.minecraft.world.inventory.CraftingMenu(
                id, inventory, net.minecraft.world.inventory.ContainerLevelAccess.create(level, table)),
                net.minecraft.network.chat.Component.translatable("container.crafting")));
        if (!(player.containerMenu instanceof net.minecraft.world.inventory.CraftingMenu menu)) return;
        var ingredients = recipe.getIngredients();
        for (int row = 0; row < recipe.getHeight(); row++) {
            for (int col = 0; col < recipe.getWidth(); col++) {
                var ingredient = ingredients.get(row * recipe.getWidth() + col);
                if (ingredient.isEmpty()) continue;
                int slot = 1 + row * 3 + col; // slot 0 is the result
                // A resource's wool or bale is one item with the resource in a component, so it's made, not looked up.
                var custom = ingredient.get().getCustomIngredient();
                if (custom instanceof com.jax3.barelyfunctionalcontraptions.recipe.ResourceWoolIngredient wool && wool.resource().isPresent()) {
                    menu.getSlot(slot).set(com.jax3.barelyfunctionalcontraptions.item.ResourceWoolItem.create(wool.resource().get(), 1));
                    continue;
                }
                if (custom instanceof com.jax3.barelyfunctionalcontraptions.recipe.WoolBaleIngredient bale && bale.resource().isPresent()) {
                    menu.getSlot(slot).set(com.jax3.barelyfunctionalcontraptions.item.WoolBaleItem.create(bale.resource().get(), 1));
                    continue;
                }
                var item = com.jax3.barelyfunctionalcontraptions.util.IngredientItems.of(ingredient.get()).findFirst();
                item.ifPresent(holderItem -> menu.getSlot(slot).set(new ItemStack(holderItem)));
            }
        }
        menu.broadcastChanges();
    }

    static void fill(MechanicalSeparatorBlockEntity be, int wool) {
        try (Transaction tx = Transaction.openRoot()) {
            for (int i = 0; i < 200; i++) be.getEnergy().insert(1000, tx);
            tx.commit();
        }
        be.getInventory().setStack(SeparatorInventory.INPUT, ResourceWoolItem.create(BarelyFunctionalContraptions.id("iron"), wool));
    }

    static void label(MinecraftServer server, BlockPos at, String text, String colour) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), String.format(java.util.Locale.ROOT,
                "summon text_display %.2f %.2f %.2f {billboard:\"center\",text:{text:\"%s\",color:\"%s\"},background:1342177280,transformation:{left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],translation:[0f,0f,0f],scale:[1.3f,1.3f,1.3f]}}",
                at.getX() + 0.5, at.getY() + 0.2, at.getZ() + 0.5, text, colour));
    }

    /** A grown, infused sheep of this resource at the middle of {@code at}, facing {@code yaw}; kept when the world is saved. */
    static net.minecraft.world.entity.animal.sheep.Sheep infusedWorldSheep(ServerLevel level, BlockPos at, String resource, float yaw, boolean still) {
        var id = BarelyFunctionalContraptions.id(resource);
        int uses = com.jax3.barelyfunctionalcontraptions.resource.SheepResourceRegistry.server().byId(id).orElseThrow().effectiveInfusionUses();
        var sheep = Vanilla.SHEEP.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        sheep.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, yaw, 0);
        sheep.setPersistenceRequired();
        if (still) sheep.setNoAi(true);
        level.addFreshEntity(sheep);
        com.jax3.barelyfunctionalcontraptions.entity.SheepInfusionEvents.setInfusion(sheep,
                com.jax3.barelyfunctionalcontraptions.entity.SheepInfusion.NONE.withResource(id, uses));
        return sheep;
    }

    /**
     * A Machine Status Panel on a stone wall, linked to a running Wool Packer, a Grass Seeder out of fuel, a half-full
     * Hume Energy Cube and a Herd Counter (that one through the real wrench clicks), with a comparator lighting a lamp
     * while anything has a problem: {@code -PharnessScene=status_panel}.
     */
    /** A crate with {@code contents}, front to the south: dyed {@code lining}, or (null) lined to match its item. */
    static com.jax3.barelyfunctionalcontraptions.blockentity.CrateBlockEntity placeCrate(ServerLevel level, BlockPos at,
            net.minecraft.world.item.@org.jspecify.annotations.Nullable DyeColor lining, boolean strapped, com.jax3.barelyfunctionalcontraptions.blockentity.CrateContents contents) {
        level.setBlock(at, ModBlocks.CRATE.get().defaultBlockState().setValue(com.jax3.barelyfunctionalcontraptions.block.CrateBlock.FACING, Direction.SOUTH)
                .setValue(com.jax3.barelyfunctionalcontraptions.block.CrateBlock.LINING, lining == null ? net.minecraft.world.item.DyeColor.WHITE : lining)
                .setValue(com.jax3.barelyfunctionalcontraptions.block.CrateBlock.DYED, lining != null)
                .setValue(com.jax3.barelyfunctionalcontraptions.block.CrateBlock.STRAPPED, strapped), 3);
        var be = (com.jax3.barelyfunctionalcontraptions.blockentity.CrateBlockEntity) level.getBlockEntity(at);
        be.setContents(contents);
        return be;
    }

    /** Moves the mouse to ({@code x}, {@code y}) inside a centred window of the given size. */
    static void hover(Minecraft mc, int width, int height, int x, int y) {
        var window = mc.getWindow();
        double scale = window.getGuiScale();
        int left = (window.getGuiScaledWidth() - width) / 2, top = (window.getGuiScaledHeight() - height) / 2;
        com.jax3.barelyfunctionalcontraptions.compat.McClient.mouseMove(mc, window.handle(), (left + x) * scale, (top + y) * scale);
    }

    /** Opens the window of the block at {@code pos}, as a right-click does. */
    static void openAt(MinecraftServer server, BlockPos pos) {
        server.execute(() -> {
            ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
            if (player.level().getBlockEntity(pos) instanceof net.minecraft.world.MenuProvider provider) player.openMenu(provider, pos);
        });
    }

    static void setSide(ServerLevel level, BlockPos pos, Direction dir, com.jax3.barelyfunctionalcontraptions.blockentity.PipeSide.Mode mode) {
        if (!(level.getBlockEntity(pos) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.PipeBlockEntity<?> pipe)) return;
        pipe.setSide(dir, com.jax3.barelyfunctionalcontraptions.blockentity.PipeSide.DEFAULT.withMode(mode));
        var block = (com.jax3.barelyfunctionalcontraptions.block.ConduitBlock) level.getBlockState(pos).getBlock();
        level.setBlock(pos, block.withConnections(level.getBlockState(pos), level, pos), 3);
    }

    static void shot(Minecraft mc, String name) {
        Screenshot.grab(mc.gameDirectory, name + ".png", McClient.mainTarget(mc), 1,
                msg -> BarelyFunctionalContraptions.LOGGER.warn("Harness screenshot {}: {}", name, msg.getString()));
    }
}
