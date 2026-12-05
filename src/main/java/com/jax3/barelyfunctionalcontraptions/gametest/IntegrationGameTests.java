package com.jax3.barelyfunctionalcontraptions.gametest;

import com.jax3.barelyfunctionalcontraptions.compat.Vanilla;
import com.jax3.barelyfunctionalcontraptions.BarelyFunctionalContraptions;
import com.jax3.barelyfunctionalcontraptions.mycelial.blockentity.GeneratorState;
import com.jax3.barelyfunctionalcontraptions.mycelial.blockentity.MycelialGeneratorBlockEntity;
import com.jax3.barelyfunctionalcontraptions.mycelial.capability.GeneratorItemHandler;
import com.jax3.barelyfunctionalcontraptions.mycelial.fuel.FuelRegistry;
import com.jax3.barelyfunctionalcontraptions.sheep.blockentity.MechanicalSeparatorBlockEntity;
import com.jax3.barelyfunctionalcontraptions.sheep.blockentity.SeparatorInventory;
import com.jax3.barelyfunctionalcontraptions.sheep.entity.SheepInfusionEvents;
import com.jax3.barelyfunctionalcontraptions.sheep.items.ResourceWoolItem;
import com.jax3.barelyfunctionalcontraptions.sheep.resource.SheepResource;
import com.jax3.barelyfunctionalcontraptions.sheep.resource.SheepResourceRegistry;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.transfer.fluid.FluidResource;

/**
 * GameTests for where the sheep machines and the Mycelial Generator meet, and for the mod as a whole (its packets,
 * advancements, old IDs). Run with {@code ./gradlew runGameTestServer} with the rest.
 */
public final class IntegrationGameTests {
    private static final Identifier STRUCTURE = BarelyFunctionalContraptions.id("test_platform");
    private static final Identifier IRON = BarelyFunctionalContraptions.id("iron");
    private static final Identifier RED_MUSHROOM = BarelyFunctionalContraptions.id("red_mushroom");
    private static final Identifier BROWN_MUSHROOM = BarelyFunctionalContraptions.id("brown_mushroom");

    /** Registered, with every other test, by {@code sheep.gametest.ModGameTests}. */
    public static final Map<String, Consumer<GameTestHelper>> TESTS = new LinkedHashMap<>();

    static {
        TESTS.put("integration_mycelial_generator_powers_separator", IntegrationGameTests::mycelialGeneratorPowersSeparator);
        TESTS.put("integration_advancements", IntegrationGameTests::advancements);
        TESTS.put("fluid_pipe_connects_to_pipes_and_tanks", IntegrationGameTests::pipeConnects);
        TESTS.put("fluid_pipe_reservoir_waters_two_generators", IntegrationGameTests::pipeWatersGenerators);
        TESTS.put("fluid_pipe_respects_transfer_rate", IntegrationGameTests::pipeRate);
        TESTS.put("fluid_pipe_break_splits_network", IntegrationGameTests::pipeBreakSplits);
        TESTS.put("integration_fluid_tank_waters_generator", IntegrationGameTests::tankWatersGenerator);
        TESTS.put("integration_fluid_tank_with_pipes", IntegrationGameTests::tankWithPipes);
        TESTS.put("integration_mycelial_generator_powers_separator_through_cables", IntegrationGameTests::generatorThroughCables);
        TESTS.put("integration_mushroom_infuses_sheep", IntegrationGameTests::mushroomInfusesSheep);
        TESTS.put("integration_mushroom_wool_fuels_generator", IntegrationGameTests::mushroomWoolFuelsGenerator);
        TESTS.put("integration_mushroom_wool_burns_in_the_generator", IntegrationGameTests::mushroomWoolBurns);
        TESTS.put("integration_mushroom_sheep_graze_mycelium", IntegrationGameTests::mushroomSheepGraze);
        TESTS.put("integration_mycelial_generator_powers_automatic_shears", IntegrationGameTests::generatorPowersAutomaticShears);
        TESTS.put("shift_placing_faces_machines_away", IntegrationGameTests::shiftPlacingFacesAway);
        TESTS.put("integration_fluid_reservoir_waters_generator", IntegrationGameTests::reservoirWatersGenerator);
        TESTS.put("integration_generator_charges_energy_cube", IntegrationGameTests::generatorChargesCube);
        TESTS.put("wrench_old_id_still_loads", IntegrationGameTests::wrenchOldIdLoads);
        TESTS.put("every_packet_is_registered", IntegrationGameTests::everyPacketRegistered);
    }

    private IntegrationGameTests() {}

    // ------------------------------------------------------------------ helpers

    private static MycelialGeneratorBlockEntity generator(GameTestHelper h, BlockPos pos, ItemStack fuel, int water) {
        h.setBlock(pos, com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.MYCELIAL_GENERATOR.get());
        MycelialGeneratorBlockEntity generator = h.getBlockEntity(pos, MycelialGeneratorBlockEntity.class);
        if (!fuel.isEmpty()) {
            generator.getInventory().setStackInSlot(GeneratorItemHandler.FUEL_SLOT, fuel);
        }
        if (water > 0) {
            generator.getTank().fillInternal(FluidResource.of(Fluids.WATER), water);
        }
        return generator;
    }

    /** A separator facing north, so its back (south) face accepts energy. */
    private static MechanicalSeparatorBlockEntity separator(GameTestHelper h, BlockPos pos) {
        h.setBlock(pos, com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.MECHANICAL_SEPARATOR.get().defaultBlockState());
        return h.getBlockEntity(pos, MechanicalSeparatorBlockEntity.class);
    }

    // ------------------------------------------------------------------ tests

    /**
     * Every packet in the mod is registered: finds each class implementing {@code CustomPacketPayload} in the mod's
     * own files and checks its {@code TYPE} was registered by {@code ModNetwork}. (1.5.32 left two out, and the
     * Mycelial Generator's window showed only zeros; no other test sends packets, so none noticed.)
     */
    private static void everyPacketRegistered(GameTestHelper h) {
        var scan = net.neoforged.fml.ModList.get().getModFileById(BarelyFunctionalContraptions.MOD_ID).getFile().getScanResult();
        org.objectweb.asm.Type payload = org.objectweb.asm.Type.getType(net.minecraft.network.protocol.common.custom.CustomPacketPayload.class);
        java.util.List<String> found = new java.util.ArrayList<>(), missing = new java.util.ArrayList<>();
        for (var data : scan.getClasses()) {
            if (!data.interfaces().contains(payload)) continue;
            try {
                Class<?> type = Class.forName(data.clazz().getClassName());
                found.add(type.getSimpleName());
                if (!com.jax3.barelyfunctionalcontraptions.sheep.network.ModNetwork.registered().contains(type.getField("TYPE").get(null))) {
                    missing.add(type.getSimpleName());
                }
            } catch (ReflectiveOperationException e) {
                missing.add(data.clazz().getClassName() + " (no public static TYPE: " + e + ")");
            }
        }
        h.assertTrue(found.size() >= 5, "found the mod's packets: " + found);
        h.assertTrue(missing.isEmpty(), "packets not registered in ModNetwork: " + missing);
        h.succeed();
    }

    /** A Mycelial Generator placed against a Mechanical Separator powers it with no cables in between. */
    private static void mycelialGeneratorPowersSeparator(GameTestHelper h) {
        MechanicalSeparatorBlockEntity separator = separator(h, new BlockPos(3, 1, 3));
        MycelialGeneratorBlockEntity generator = generator(h, new BlockPos(3, 1, 4), new ItemStack(Items.BROWN_MUSHROOM, 8), 4000);
        separator.getInventory().setStack(SeparatorInventory.INPUT, ResourceWoolItem.create(IRON, 1));
        h.succeedWhen(() -> {
            h.assertTrue(generator.getState() == GeneratorState.RUNNING, "generator should be running, was " + generator.getState());
            h.assertTrue(separator.getInventory().getStack(SeparatorInventory.PRIMARY).is(Items.RAW_IRON),
                    "separator should finish iron wool on mycelial power");
            h.assertTrue(separator.getInventory().getStack(SeparatorInventory.SECONDARY).is(Items.STRING), "string output expected");
        });
    }

    /** A Mycelial Generator runs a Mechanical Separator three Energy Cables away. */
    private static void generatorThroughCables(GameTestHelper h) {
        MycelialGeneratorBlockEntity generator = generator(h, new BlockPos(0, 1, 2), new ItemStack(Items.BROWN_MUSHROOM, 8), 4000);
        MechanicalSeparatorBlockEntity separator = separator(h, new BlockPos(4, 1, 2));
        var cableBlock = com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.ENERGY_CABLE.get();
        for (int x = 1; x <= 3; x++) {
            BlockPos pos = new BlockPos(x, 1, 2);
            h.setBlock(pos, cableBlock.withConnections(cableBlock.defaultBlockState(), h.getLevel(), h.absolutePos(pos)));
        }
        separator.getInventory().setStack(SeparatorInventory.INPUT, ResourceWoolItem.create(IRON, 1));
        h.succeedWhen(() -> {
            h.assertTrue(generator.getState() == GeneratorState.RUNNING, "generator should be running, was " + generator.getState());
            h.assertTrue(separator.getInventory().getStack(SeparatorInventory.PRIMARY).is(Items.RAW_IRON),
                    "separator should finish iron wool on power carried by the cables");
        });
    }

    /** A Mycelial Generator against the back of an unpowered Automatic Shears powers it, and it shears the sheep in front. */
    private static void generatorPowersAutomaticShears(GameTestHelper h) {
        BlockPos shearsPos = new BlockPos(3, 1, 1);
        h.setBlock(shearsPos, com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.AUTOMATIC_SHEARS.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.AutomaticShearsBlock.FACING, net.minecraft.core.Direction.SOUTH));
        var shears = h.getBlockEntity(shearsPos, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.AutomaticShearsBlockEntity.class);
        MycelialGeneratorBlockEntity generator = generator(h, new BlockPos(3, 1, 0), new ItemStack(Items.BROWN_MUSHROOM, 8), 4000);
        Sheep sheep = h.spawn(Vanilla.SHEEP, new BlockPos(3, 1, 3));
        sheep.setNoAi(true);
        sheep.setColor(DyeColor.WHITE);
        h.assertTrue(shears.getEnergy().getEnergy() == 0, "starts unpowered");
        h.succeedWhen(() -> {
            h.assertTrue(generator.getState() == GeneratorState.RUNNING, "generator running, was " + generator.getState());
            h.assertTrue(sheep.isSheared(), "sheep sheared on mycelial power");
            boolean stored = false;
            for (int i = 0; i < shears.getContainerSize(); i++) stored |= shears.getItem(i).is(Vanilla.wool(DyeColor.WHITE));
            h.assertTrue(stored, "wool stored in the shears");
        });
    }

    /**
     * Every machine with a front faces the player when placed normally, and away from them when placed while holding
     * Shift. Placement goes through the real block item, the same path as a right-click.
     */
    private static void shiftPlacingFacesAway(GameTestHelper h) {
        record Machine(net.minecraft.world.item.Item item, net.minecraft.world.level.block.Block block,
                       net.minecraft.world.level.block.state.properties.EnumProperty<net.minecraft.core.Direction> facing) {}
        List<Machine> machines = List.of(
                new Machine(com.jax3.barelyfunctionalcontraptions.registry.ModItems.MYCELIAL_GENERATOR.get(),
                        com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.MYCELIAL_GENERATOR.get(),
                        com.jax3.barelyfunctionalcontraptions.mycelial.block.MycelialGeneratorBlock.FACING),
                new Machine(com.jax3.barelyfunctionalcontraptions.registry.ModItems.MECHANICAL_SEPARATOR.get(),
                        com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.MECHANICAL_SEPARATOR.get(),
                        com.jax3.barelyfunctionalcontraptions.sheep.blocks.MechanicalSeparatorBlock.FACING),
                new Machine(com.jax3.barelyfunctionalcontraptions.registry.ModItems.AUTOMATIC_SHEARS.get(),
                        com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.AUTOMATIC_SHEARS.get(),
                        com.jax3.barelyfunctionalcontraptions.sheep.blocks.AutomaticShearsBlock.FACING));
        int x = 1;
        for (Machine machine : machines) {
            for (boolean sneaking : new boolean[]{false, true}) {
                BlockPos target = new BlockPos(x++, 1, 3);
                h.setBlock(target.below(), net.minecraft.world.level.block.Blocks.STONE); // solid floor to click on
                Player player = h.makeMockPlayer(GameType.SURVIVAL);
                player.setYRot(0.0F); // looking south (+Z)
                player.setShiftKeyDown(sneaking);
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(machine.item()));
                // Click the top of the block below the target, as a player placing it on the floor would.
                BlockPos floor = h.absolutePos(target.below());
                var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(floor).add(0, 0.5, 0),
                        net.minecraft.core.Direction.UP, floor, false);
                var result = player.getMainHandItem().useOn(new net.minecraft.world.item.context.UseOnContext(player, InteractionHand.MAIN_HAND, hit));
                h.assertTrue(result.consumesAction(), machine.block() + " should be placed, got " + result);
                h.assertBlockPresent(machine.block(), target);
                var expected = sneaking ? net.minecraft.core.Direction.SOUTH : net.minecraft.core.Direction.NORTH;
                var facing = h.getBlockState(target).getValue(machine.facing());
                h.assertTrue(facing == expected, machine.block() + (sneaking ? " placed while sneaking" : " placed normally")
                        + " should face " + expected + ", faces " + facing);
            }
        }
        h.succeed();
    }

    /**
     * The advancement tab: every advancement loads with the right parent, and the two special ones are granted by
     * Automatic Shears shearing a sheep near you, and by dying to a Zero
     * Point beam (and not by dying any other way).
     */
    /** Wrenches saved before 1.5.29 under "mycelium_wrench" load as the renamed wrench. */
    private static void wrenchOldIdLoads(GameTestHelper h) {
        var wrench = com.jax3.barelyfunctionalcontraptions.registry.ModItems.WRENCH.get();
        Identifier oldId = BarelyFunctionalContraptions.id("mycelium_wrench");
        h.assertTrue(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(oldId) == wrench,
                "the old id looks up the wrench, got " + net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(oldId));
        var json = com.google.gson.JsonParser.parseString("{\"id\":\"" + oldId + "\",\"count\":1}");
        var ops = h.getLevel().registryAccess().createSerializationContext(com.mojang.serialization.JsonOps.INSTANCE);
        ItemStack loaded = ItemStack.CODEC.parse(ops, json).getOrThrow();
        h.assertTrue(loaded.is(wrench), "a stack saved under the old id loads as the wrench, got " + loaded);
        h.succeed();
    }

    private static void advancements(GameTestHelper h) {
        var server = h.getLevel().getServer();
        String[][] tree = {
                {"root", null}, {"mycelial_generator", "root"}, {"wrench", "mycelial_generator"},
                {"mechanical_separator", "root"}, {"automatic_shears", "root"},
                {"auto_shear", "automatic_shears"}, {"fluid_reservoir", "root"}, {"hume_energy_cube", "root"},
                {"zero_point_energy_module", "root"}, {"zero_point_death", "zero_point_energy_module"}, {"energy_cable", "root"}, {"fluid_pipe", "root"}, {"item_pipe", "root"}, {"fluid_tank", "root"}, {"energy_meter", "energy_cable"}, {"glow_panel", "root"},
                {"some_assembly_required", "root"}, {"maximum_overdrive", "some_assembly_required"}};
        for (String[] entry : tree) {
            var advancement = server.getAdvancements().get(BarelyFunctionalContraptions.id("contraptions/" + entry[0]));
            h.assertTrue(advancement != null, "advancement " + entry[0] + " is loaded");
            var parent = advancement.value().parent();
            h.assertTrue(entry[1] == null ? parent.isEmpty()
                            : parent.map(id -> id.equals(BarelyFunctionalContraptions.id("contraptions/" + entry[1]))).orElse(false),
                    entry[0] + " has parent " + entry[1] + ", got " + parent);
            h.assertTrue(advancement.value().display().isPresent(), entry[0] + " shows in the tab");
        }

        // A server player that never logs in (so no network traffic) and ignores the wrench's chat messages.
        var player = new net.minecraft.server.level.ServerPlayer(server, h.getLevel(),
                new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "adv-test"), net.minecraft.server.level.ClientInformation.createDefault()) {
            @Override
            public void sendSystemMessage(net.minecraft.network.chat.Component message, boolean overlay) {}

            @Override
            public void sendSystemMessage(net.minecraft.network.chat.Component message) {}
        };
        BlockPos shearsPos = new BlockPos(3, 1, 0);
        player.setPos(net.minecraft.world.phys.Vec3.atCenterOf(h.absolutePos(shearsPos.above())));
        String shear = com.jax3.barelyfunctionalcontraptions.registry.ModAdvancements.AUTO_SHEAR;
        String death = com.jax3.barelyfunctionalcontraptions.registry.ModAdvancements.ZERO_POINT_DEATH;

        // Don't Cross the Streams: only a Zero Point beam death counts.
        var beam = h.getLevel().damageSources().source(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ZeroPointEnergyModuleBlockEntity.BEAM_DAMAGE);
        com.jax3.barelyfunctionalcontraptions.registry.ModAdvancements.onDeath(player, h.getLevel().damageSources().inFire());
        h.assertFalse(com.jax3.barelyfunctionalcontraptions.registry.ModAdvancements.isDone(player, death), "an ordinary fire death doesn't count");
        com.jax3.barelyfunctionalcontraptions.registry.ModAdvancements.onDeath(player, beam);
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.registry.ModAdvancements.isDone(player, death), "a beam death grants Don't Cross the Streams");

        // Shear Genius: powered Automatic Shears shear a sheep while the player stands next to them.
        h.setBlock(shearsPos, com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.AUTOMATIC_SHEARS.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.AutomaticShearsBlock.FACING, net.minecraft.core.Direction.SOUTH));
        var shears = h.getBlockEntity(shearsPos, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.AutomaticShearsBlockEntity.class);
        shears.getEnergy().set(shears.getEnergy().getCapacityAsInt());
        Sheep sheep = h.spawn(Vanilla.SHEEP, new BlockPos(3, 1, 2));
        sheep.setNoAi(true);
        h.assertFalse(com.jax3.barelyfunctionalcontraptions.registry.ModAdvancements.isDone(player, shear), "not before the shears run");
        // The shears look for players in the level's player list; add ours (without logging in) until the shears run.
        h.getLevel().players().add(player);
        try {
            shears.shearArea(h.getLevel(), h.absolutePos(shearsPos), net.minecraft.core.Direction.SOUTH);
        } finally {
            h.getLevel().players().remove(player);
        }
        h.assertTrue(sheep.isSheared(), "the shears shear the sheep");
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.registry.ModAdvancements.isDone(player, shear), "watching it grants Shear Genius");

        // Someone far away doesn't get it.
        var farAway = new net.minecraft.server.level.ServerPlayer(server, h.getLevel(),
                new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "adv-test-far"), net.minecraft.server.level.ClientInformation.createDefault());
        farAway.setPos(net.minecraft.world.phys.Vec3.atCenterOf(h.absolutePos(shearsPos)).add(40, 0, 0));
        Sheep sheep2 = h.spawn(Vanilla.SHEEP, new BlockPos(4, 1, 2));
        sheep2.setNoAi(true);
        h.getLevel().players().add(farAway);
        try {
            shears.shearArea(h.getLevel(), h.absolutePos(shearsPos), net.minecraft.core.Direction.SOUTH);
        } finally {
            h.getLevel().players().remove(farAway);
        }
        h.assertTrue(sheep2.isSheared(), "the second sheep is sheared");
        h.assertFalse(com.jax3.barelyfunctionalcontraptions.registry.ModAdvancements.isDone(farAway, shear), "40 blocks away is too far");
        h.succeed();
    }

    /** Mushrooms (the Mycelial Generator's fuel) are a built-in sheep resource. */
    private static void mushroomInfusesSheep(GameTestHelper h) {
        SheepResourceRegistry registry = SheepResourceRegistry.server();
        h.assertTrue(registry.byId(RED_MUSHROOM).isPresent(), "red mushroom resource should be loaded");
        h.assertTrue(registry.byId(BROWN_MUSHROOM).isPresent(), "brown mushroom resource should be loaded");

        Sheep sheep = h.spawn(Vanilla.SHEEP, new BlockPos(3, 1, 3));
        sheep.setNoAi(true);
        sheep.setColor(DyeColor.WHITE);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.RED_MUSHROOM, 2));
        // Every sheep needs the Infusion Altar by default; this test feeds by hand, as tier 1 sheep could before.
        var handFeeding = com.jax3.barelyfunctionalcontraptions.config.ModConfigs.SERVER.handFeedingMaxTier;
        int oldHandFeeding = handFeeding.get();
        handFeeding.set(Math.max(oldHandFeeding, 1));
        try {
            player.interactOn(sheep, InteractionHand.MAIN_HAND, sheep.position());
        } finally {
            handFeeding.set(oldHandFeeding);
        }

        h.assertTrue(SheepInfusionEvents.getInfusedResource(sheep).map(SheepResource::id).map(RED_MUSHROOM::equals).orElse(false),
                "feeding a red mushroom should infuse the sheep with red mushroom");
        h.assertTrue(player.getMainHandItem().getCount() == 1, "one mushroom should be consumed");
        h.succeed();
    }

    /**
     * The full loop: mushroom wool goes through a separator powered by a Mycelial Generator, and the mushrooms that come
     * out are accepted as fuel by a second generator, which starts running on them.
     */
    private static void mushroomWoolFuelsGenerator(GameTestHelper h) {
        MechanicalSeparatorBlockEntity separator = separator(h, new BlockPos(3, 1, 3));
        generator(h, new BlockPos(3, 1, 4), new ItemStack(Items.BROWN_MUSHROOM, 8), 4000);
        // A separate generator (not touching the first) with water but no fuel yet.
        MycelialGeneratorBlockEntity consumer = generator(h, new BlockPos(1, 1, 1), ItemStack.EMPTY, 4000);
        separator.getInventory().setStack(SeparatorInventory.INPUT, ResourceWoolItem.create(RED_MUSHROOM, 1));

        h.startSequence()
                .thenWaitUntil(() -> h.assertTrue(separator.getInventory().getStack(SeparatorInventory.PRIMARY).is(Items.RED_MUSHROOM),
                        "separator should turn red mushroom wool into red mushrooms"))
                .thenExecute(() -> {
                    ItemStack mushrooms = separator.getInventory().getStack(SeparatorInventory.PRIMARY).copy();
                    h.assertTrue(mushrooms.getCount() >= 2 && mushrooms.getCount() <= 4, "expected 2-4 mushrooms, got " + mushrooms.getCount());
                    h.assertTrue(FuelRegistry.isFuel(mushrooms), "separated mushrooms must be generator fuel");
                    separator.getInventory().setStack(SeparatorInventory.PRIMARY, ItemStack.EMPTY);
                    consumer.getInventory().setStackInSlot(GeneratorItemHandler.FUEL_SLOT, mushrooms);
                })
                .thenWaitUntil(() -> h.assertTrue(consumer.getState() == GeneratorState.RUNNING,
                        "generator fuelled with separated mushrooms should run, was " + consumer.getState()))
                .thenSucceed();
    }

    /**
     * Mushroom Wool goes straight into a Mycelial Generator as fuel, as its mushrooms for three times as long (a wool
     * separates into 2-4): Brown for 1,200 ticks, Red for 1,800 at 1.25x. Wool of other resources doesn't burn.
     */
    private static void mushroomWoolBurns(GameTestHelper h) {
        var brown = FuelRegistry.get(ResourceWoolItem.create(BROWN_MUSHROOM, 1));
        var red = FuelRegistry.get(ResourceWoolItem.create(RED_MUSHROOM, 1));
        var brownMushroom = FuelRegistry.get(new ItemStack(Items.BROWN_MUSHROOM));
        var redMushroom = FuelRegistry.get(new ItemStack(Items.RED_MUSHROOM));
        h.assertTrue(brown != null && brownMushroom != null && brown.burnTicks() == brownMushroom.burnTicks() * 3
                && brown.energyMultiplier() == brownMushroom.energyMultiplier(), "Brown Mushroom Wool burns as three Brown Mushrooms: " + brown);
        h.assertTrue(red != null && redMushroom != null && red.burnTicks() == redMushroom.burnTicks() * 3
                && red.energyMultiplier() == redMushroom.energyMultiplier(), "Red Mushroom Wool burns as three Red Mushrooms: " + red);
        h.assertFalse(FuelRegistry.isFuel(ResourceWoolItem.create(IRON, 1)), "Iron Wool doesn't burn");
        MycelialGeneratorBlockEntity generator = generator(h, new BlockPos(3, 1, 3), ResourceWoolItem.create(BROWN_MUSHROOM, 2), 4000);
        int ticks = brown.burnTicks();
        h.succeedWhen(() -> {
            h.assertTrue(generator.getState() == GeneratorState.RUNNING, "it runs on Mushroom Wool, was " + generator.getState());
            h.assertTrue(generator.getBurnRemaining() > ticks - 40 && generator.getBurnRemaining() <= ticks,
                    "one wool burns for " + ticks + " ticks, " + generator.getBurnRemaining() + " left");
            h.assertTrue(generator.getInventory().getStackInSlot(GeneratorItemHandler.FUEL_SLOT).getCount() == 1, "one wool went in");
        });
    }

    /**
     * A sheared Mushroom sheep standing on mycelium grazes it like grass: the mycelium turns to dirt and its wool grows
     * back. A sheared Iron sheep doesn't, nor does a Mushroom sheep on stone.
     */
    private static void mushroomSheepGraze(GameTestHelper h) {
        var level = h.getLevel();
        java.util.function.BiFunction<BlockPos, Identifier, Sheep> sheared = (at, resource) -> {
            Sheep sheep = h.spawn(Vanilla.SHEEP, at);
            sheep.setNoAi(true);
            SheepInfusionEvents.setInfusion(sheep, com.jax3.barelyfunctionalcontraptions.sheep.entity.SheepInfusion.NONE.withResource(resource, 10));
            sheep.setSheared(true);
            return sheep;
        };
        h.setBlock(new BlockPos(1, 0, 1), net.minecraft.world.level.block.Blocks.MYCELIUM);
        h.setBlock(new BlockPos(4, 0, 1), net.minecraft.world.level.block.Blocks.MYCELIUM);
        h.setBlock(new BlockPos(1, 0, 4), net.minecraft.world.level.block.Blocks.STONE);
        Sheep mushroom = sheared.apply(new BlockPos(1, 1, 1), BROWN_MUSHROOM);
        Sheep iron = sheared.apply(new BlockPos(4, 1, 1), IRON);
        Sheep onStone = sheared.apply(new BlockPos(1, 1, 4), RED_MUSHROOM);
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.entity.MyceliumGrazing.tryGraze(level, mushroom), "the Mushroom sheep grazes");
        h.assertBlockPresent(net.minecraft.world.level.block.Blocks.DIRT, new BlockPos(1, 0, 1));
        h.assertFalse(mushroom.isSheared(), "and its wool grows back");
        h.assertFalse(com.jax3.barelyfunctionalcontraptions.sheep.entity.MyceliumGrazing.tryGraze(level, iron), "an Iron sheep doesn't graze mycelium");
        h.assertBlockPresent(net.minecraft.world.level.block.Blocks.MYCELIUM, new BlockPos(4, 0, 1));
        h.assertTrue(iron.isSheared(), "and stays sheared");
        h.assertFalse(com.jax3.barelyfunctionalcontraptions.sheep.entity.MyceliumGrazing.tryGraze(level, onStone), "nor does a Mushroom sheep on stone");
        h.succeed();
    }

    /** A Fluid Reservoir on a 2x2 pool pushes its water straight into a Mycelial Generator placed beside it. */
    private static void reservoirWatersGenerator(GameTestHelper h) {
        for (int x = 0; x <= 3; x++) {
            for (int z = 0; z <= 3; z++) {
                boolean inside = x >= 1 && x <= 2 && z >= 1 && z <= 2;
                h.setBlock(new BlockPos(x, 0, z), net.minecraft.world.level.block.Blocks.STONE);
                h.setBlock(new BlockPos(x, 1, z), inside ? net.minecraft.world.level.block.Blocks.WATER : net.minecraft.world.level.block.Blocks.STONE);
            }
        }
        BlockPos reservoirPos = new BlockPos(1, 2, 1);
        h.setBlock(reservoirPos, com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.FLUID_RESERVOIR.get());
        BlockPos generatorPos = new BlockPos(1, 2, 0);
        h.setBlock(generatorPos, com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.MYCELIAL_GENERATOR.get());
        var generator = h.getBlockEntity(generatorPos, com.jax3.barelyfunctionalcontraptions.mycelial.blockentity.MycelialGeneratorBlockEntity.class);
        h.assertTrue(generator.getTank().getFluidAmount() == 0, "generator starts dry");
        h.startSequence()
                .thenWaitUntil(() -> h.assertTrue(generator.getTank().getFluidAmount() >= 2_000,
                        "the generator fills with water from the reservoir, at " + generator.getTank().getFluidAmount()))
                .thenSucceed();
    }

    // ------------------------------------------------------------------ fluid pipes

    /** Places a conduit the way a player would: every side worked out from what is around it. */
    private static void conduit(GameTestHelper h, BlockPos pos, com.jax3.barelyfunctionalcontraptions.sheep.blocks.ConduitBlock block) {
        h.setBlock(pos, block.withConnections(block.defaultBlockState(), h.getLevel(), h.absolutePos(pos)));
    }

    private static com.jax3.barelyfunctionalcontraptions.sheep.blockentity.FluidPipeBlockEntity pipe(GameTestHelper h, BlockPos pos) {
        conduit(h, pos, com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.FLUID_PIPE.get());
        return h.getBlockEntity(pos, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.FluidPipeBlockEntity.class);
    }

    private static com.jax3.barelyfunctionalcontraptions.sheep.blocks.CableConnection side(GameTestHelper h, BlockPos pos, net.minecraft.core.Direction dir) {
        return h.getBlockState(pos).getValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.ConduitBlock.SIDES.get(dir));
    }

    /** A 2x2 water pool with a Fluid Reservoir on one corner of it, at (1, 2, 1). */
    private static com.jax3.barelyfunctionalcontraptions.sheep.blockentity.FluidReservoirBlockEntity reservoirOnPool(GameTestHelper h) {
        for (int x = 0; x <= 3; x++) {
            for (int z = 0; z <= 3; z++) {
                boolean inside = x >= 1 && x <= 2 && z >= 1 && z <= 2;
                h.setBlock(new BlockPos(x, 0, z), net.minecraft.world.level.block.Blocks.STONE);
                h.setBlock(new BlockPos(x, 1, z), inside ? net.minecraft.world.level.block.Blocks.WATER : net.minecraft.world.level.block.Blocks.STONE);
            }
        }
        BlockPos reservoirPos = new BlockPos(1, 2, 1);
        h.setBlock(reservoirPos, com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.FLUID_RESERVOIR.get());
        return h.getBlockEntity(reservoirPos, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.FluidReservoirBlockEntity.class);
    }

    /** Pipes join pipes, plug into tanks, and ignore Energy Cables, Hume Energy Cubes and stone. */
    private static void pipeConnects(GameTestHelper h) {
        var CABLE = com.jax3.barelyfunctionalcontraptions.sheep.blocks.CableConnection.CABLE;
        var MACHINE = com.jax3.barelyfunctionalcontraptions.sheep.blocks.CableConnection.MACHINE;
        var NONE = com.jax3.barelyfunctionalcontraptions.sheep.blocks.CableConnection.NONE;
        var E = net.minecraft.core.Direction.EAST;
        var W = net.minecraft.core.Direction.WEST;
        var U = net.minecraft.core.Direction.UP;
        var N = net.minecraft.core.Direction.NORTH;
        h.setBlock(new BlockPos(1, 1, 2), com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.FLUID_RESERVOIR.get());
        h.setBlock(new BlockPos(2, 2, 2), com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.HUME_ENERGY_CUBE.get());
        conduit(h, new BlockPos(2, 1, 1), com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.ENERGY_CABLE.get());
        var a = pipe(h, new BlockPos(2, 1, 2));
        var b = pipe(h, new BlockPos(3, 1, 2));
        h.assertTrue(side(h, new BlockPos(2, 1, 2), W) == MACHINE, "plugs into the reservoir");
        h.assertTrue(side(h, new BlockPos(2, 1, 2), E) == CABLE && side(h, new BlockPos(3, 1, 2), W) == CABLE, "joins the next pipe");
        h.assertTrue(side(h, new BlockPos(2, 1, 2), U) == NONE, "ignores the energy cube (no fluid connection)");
        h.assertTrue(side(h, new BlockPos(2, 1, 2), N) == NONE, "doesn't join the energy cable");
        h.assertTrue(side(h, new BlockPos(2, 1, 1), net.minecraft.core.Direction.SOUTH) == NONE, "the energy cable doesn't join the pipe either");
        h.assertTrue(a.network() == b.network() && a.network().size() == 2 && a.network().endpoints().size() == 1,
                "one network of 2 pipes with the reservoir plugged in");
        h.setBlock(new BlockPos(4, 1, 2), com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.MYCELIAL_GENERATOR.get());
        h.assertTrue(side(h, new BlockPos(3, 1, 2), E) == MACHINE && a.network().endpoints().size() == 2, "plugs into a generator placed later");
        h.succeed();
    }

    /** A reservoir on a pool fills two Mycelial Generators through a branching run of pipes, sharing the water. */
    private static void pipeWatersGenerators(GameTestHelper h) {
        reservoirOnPool(h);
        var first = generator(h, new BlockPos(4, 2, 4), ItemStack.EMPTY, 0);
        var second = generator(h, new BlockPos(2, 2, 5), ItemStack.EMPTY, 0);
        for (BlockPos pos : List.of(new BlockPos(1, 2, 2), new BlockPos(1, 2, 3), new BlockPos(1, 2, 4), new BlockPos(2, 2, 4), new BlockPos(3, 2, 4))) {
            pipe(h, pos);
        }
        h.succeedWhen(() -> {
            h.assertTrue(first.getTank().getFluidAmount() >= 1_000 && second.getTank().getFluidAmount() >= 1_000,
                    "both generators get water through the pipes: " + first.getTank().getFluidAmount() + " / " + second.getTank().getFluidAmount());
        });
    }

    /** With transferRate = 100 a pipe network never moves more than 100 mB in a tick. */
    private static void pipeRate(GameTestHelper h) {
        var rateValue = com.jax3.barelyfunctionalcontraptions.config.ModConfigs.SERVER.pipeTransferRate;
        int old = rateValue.get();
        rateValue.set(100);
        var reservoir = reservoirOnPool(h);
        reservoir.getTank().generate(8_000);
        var target = generator(h, new BlockPos(1, 2, 4), ItemStack.EMPTY, 0);
        pipe(h, new BlockPos(1, 2, 2));
        pipe(h, new BlockPos(1, 2, 3));
        int[] start = new int[1];
        h.runAfterDelay(2, () -> start[0] = target.getTank().getFluidAmount());
        h.runAfterDelay(12, () -> {
            try {
                int gained = target.getTank().getFluidAmount() - start[0];
                h.assertTrue(gained > 0 && gained <= 10 * 100, "10 ticks at 100 mB/t, gained " + gained);
            } finally {
                rateValue.set(old);
            }
            h.succeed();
        });
    }

    private static com.jax3.barelyfunctionalcontraptions.sheep.blockentity.FluidTankBlockEntity tankAt(GameTestHelper h, BlockPos pos, int water) {
        h.setBlock(pos, com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.FLUID_TANK.get());
        var tank = h.getBlockEntity(pos, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.FluidTankBlockEntity.class);
        if (water > 0) {
            tank.storage().set(0, FluidResource.of(Fluids.WATER), water);
        }
        return tank;
    }

    /** A tank of water pushes into a Mycelial Generator beside it (autoOutput). */
    private static void tankWatersGenerator(GameTestHelper h) {
        tankAt(h, new BlockPos(2, 1, 2), 8_000);
        var generator = generator(h, new BlockPos(3, 1, 2), ItemStack.EMPTY, 0);
        h.succeedWhen(() -> h.assertTrue(generator.getTank().getFluidAmount() >= 2_000,
                "the tank fills the generator, at " + generator.getTank().getFluidAmount()));
    }

    /**
     * A reservoir pipes water into a tank and a generator on one network: the generator is served first. A second,
     * full tank on the same network is never drained into the first: tanks don't feed tanks through pipes.
     */
    private static void tankWithPipes(GameTestHelper h) {
        reservoirOnPool(h);
        var empty = tankAt(h, new BlockPos(1, 2, 5), 0);
        var full = tankAt(h, new BlockPos(3, 2, 4), 16_000);
        var generator = generator(h, new BlockPos(0, 2, 4), ItemStack.EMPTY, 0);
        for (BlockPos pos : List.of(new BlockPos(1, 2, 2), new BlockPos(1, 2, 3), new BlockPos(1, 2, 4), new BlockPos(2, 2, 4))) pipe(h, pos);
        h.succeedWhen(() -> {
            h.assertTrue(generator.getTank().getFluidAmount() >= 1_000, "the generator gets water, " + generator.getTank().getFluidAmount());
            h.assertTrue(empty.getFluid().getAmount() >= 500, "the empty tank fills from the reservoir, " + empty.getFluid().getAmount());
            h.assertTrue(full.getFluid().getAmount() == 16_000, "the full tank isn't drained by pipes, " + full.getFluid().getAmount());
        });
    }

    /** Breaking the middle pipe splits the network: the generator stops filling. */
    private static void pipeBreakSplits(GameTestHelper h) {
        reservoirOnPool(h);
        var target = generator(h, new BlockPos(1, 2, 5), ItemStack.EMPTY, 0);
        var near = pipe(h, new BlockPos(1, 2, 2));
        pipe(h, new BlockPos(1, 2, 3));
        var far = pipe(h, new BlockPos(1, 2, 4));
        int[] stopped = new int[1];
        h.runAfterDelay(30, () -> {
            h.assertTrue(target.getTank().getFluidAmount() > 0, "filling before the break");
            h.setBlock(new BlockPos(1, 2, 3), net.minecraft.world.level.block.Blocks.AIR);
            h.assertTrue(near.network() != far.network() && near.network().size() == 1, "split into two networks of 1");
            stopped[0] = target.getTank().getFluidAmount();
        });
        h.runAfterDelay(40, () -> {
            h.assertTrue(target.getTank().getFluidAmount() == stopped[0], "no water crosses the gap");
            h.succeed();
        });
    }

    // ------------------------------------------------------------------ the Barely Functional Wrench and machines

    private static net.minecraft.core.GlobalPos global(GameTestHelper h, BlockPos pos) {
        return net.minecraft.core.GlobalPos.of(h.getLevel().dimension(), h.absolutePos(pos));
    }

    /** A running Mycelial Generator touching a Hume Energy Cube charges it, and through it a separator on the far side. */
    private static void generatorChargesCube(GameTestHelper h) {
        MycelialGeneratorBlockEntity generator = generator(h, new BlockPos(1, 1, 3), new ItemStack(Items.BROWN_MUSHROOM, 8), 4000);
        h.setBlock(new BlockPos(2, 1, 3), com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.HUME_ENERGY_CUBE.get());
        h.setBlock(new BlockPos(3, 1, 3), com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.HUME_ENERGY_CUBE.get());
        var cubeEnd = h.getBlockEntity(new BlockPos(3, 1, 3), com.jax3.barelyfunctionalcontraptions.sheep.blockentity.EnergyCubeBlockEntity.class);
        MechanicalSeparatorBlockEntity separator = separator(h, new BlockPos(4, 1, 3));
        separator.getInventory().setStack(SeparatorInventory.INPUT, ResourceWoolItem.create(IRON, 1));
        h.succeedWhen(() -> {
            h.assertTrue(generator.getState() == GeneratorState.RUNNING, "generator running, was " + generator.getState());
            h.assertTrue(cubeEnd.group().size() == 2, "two cubes, one group");
            h.assertTrue(separator.getInventory().getStack(SeparatorInventory.PRIMARY).is(Items.RAW_IRON),
                    "the separator finishes iron wool on power passed through the cubes");
        });
    }
}
