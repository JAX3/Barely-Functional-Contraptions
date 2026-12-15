package com.jax3.barelyfunctionalcontraptions.blockentity;

import com.jax3.barelyfunctionalcontraptions.config.Tuning;
import com.jax3.barelyfunctionalcontraptions.block.AutomaticShearsBlock;
import com.jax3.barelyfunctionalcontraptions.config.ModConfigs;
import com.jax3.barelyfunctionalcontraptions.menu.AutomaticShearsMenu;
import com.jax3.barelyfunctionalcontraptions.registry.ModBlockEntities;
import com.jax3.barelyfunctionalcontraptions.registry.ModDataComponents;
import com.jax3.barelyfunctionalcontraptions.registry.ModTags;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.IShearable;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import org.jspecify.annotations.Nullable;

/**
 * The Automatic Shears: an FE-powered machine that, every {@code [automatic_shears] shearInterval} ticks, shears every
 * ready sheep standing in the 3x3 area in front of it and keeps the wool in its 9-slot inventory.
 *
 * <ul>
 *     <li>Each sheep sheared costs {@code energyPerShear} FE from its buffer. Energy is accepted on every face except
 *     the front, from any FE cable or generator (a Mycelial Generator placed against it works directly).</li>
 *     <li>Shearing goes through NeoForge's {@link IShearable}, the same path as hand shears and dispensers, so infused
 *     sheep drop resource wool and use up one infusion use exactly as usual.</li>
 *     <li>Which mobs it shears is the entity tag {@code #barelyfunctionalcontraptions:auto_shearable} (sheep by default), so it
 *     never turns a mooshroom into a cow or takes a snow golem's pumpkin.</li>
 *     <li>The inventory is output-only: players, hoppers below and pipes can take items out but cannot put items in.
 *     When it is full it stops shearing; if one sheep's drops don't all fit, the rest are dropped on the ground at the
 *     sheep, so nothing is ever deleted.</li>
 *     <li>Redstone control works like the Mechanical Separator's (ignored / with signal / without signal / disabled).
 *     Energy and the redstone mode are kept when the block is broken.</li>
 * </ul>
 */
public class AutomaticShearsBlockEntity extends com.jax3.barelyfunctionalcontraptions.machine.MachineFrame
        implements com.jax3.barelyfunctionalcontraptions.upgrade.Upgradeable, AreaDisplay, com.jax3.barelyfunctionalcontraptions.machine.InventoryHolder, net.minecraft.world.MenuProvider {
    public static final int AREA_COLOR = 0xFF7FD3FF;
    public static final int SIZE = 9;
    /** Number of int fields synced to the menu (split into 16-bit halves where needed). */
    public static final int DATA_COUNT = 12;
    /** Ticks the status stays on "Shearing" after a sweep that sheared something. */
    private static final int SHEARING_DISPLAY_TICKS = 12;

    // Its modules: power in on every side but the front, two upgrade slots, nine output-only slots, and its name.
    private final MachineEnergy energy = install(com.jax3.barelyfunctionalcontraptions.machine.EnergyModule.of(new MachineEnergy(
            () -> Tuning.AUTOMATIC_SHEARS_ENERGY_CAPACITY, () -> Tuning.AUTOMATIC_SHEARS_MAX_ENERGY_INPUT, this::setChanged))
            .onSides((state, side) -> side != state.getValue(AutomaticShearsBlock.FACING))).handler();
    private final com.jax3.barelyfunctionalcontraptions.upgrade.MachineUpgrades upgrades = install(new com.jax3.barelyfunctionalcontraptions.upgrade.MachineUpgrades(this));
    /** Its I/O panel: what hoppers and pipes may do on each face (every face both ways at first). */
    private final com.jax3.barelyfunctionalcontraptions.machine.SideConfig sides = install(new com.jax3.barelyfunctionalcontraptions.machine.SideConfig(this));
    private final com.jax3.barelyfunctionalcontraptions.machine.MachineInventory inventory = install(outputSlots());
    private final com.jax3.barelyfunctionalcontraptions.machine.NameModule name = install(new com.jax3.barelyfunctionalcontraptions.machine.NameModule(Component.translatable("block.barelyfunctionalcontraptions.automatic_shears")));
    private int cooldown;
    private int interval = 20;
    private int shearingDisplay;
    private MachineStatus status = MachineStatus.IDLE;
    private RedstoneMode redstoneMode = Tuning.SEPARATOR_DEFAULT_REDSTONE_MODE;
    private boolean powered;
    private boolean showArea;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            int cost = energyPerShear();
            return switch (index) {
                case 0 -> energy.getEnergy() & 0xFFFF;
                case 1 -> energy.getEnergy() >>> 16;
                case 2 -> energy.getCapacityAsInt() & 0xFFFF;
                case 3 -> energy.getCapacityAsInt() >>> 16;
                case 4 -> Math.max(0, cooldown);
                case 5 -> interval;
                case 6 -> status.ordinal();
                case 7 -> redstoneMode.ordinal();
                case 8 -> powered ? 1 : 0;
                case 9 -> cost & 0xFFFF;
                case 10 -> cost >>> 16;
                case 11 -> showArea ? 1 : 0;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            // Server-authoritative; the client-side menu keeps its own SimpleContainerData copy.
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public AutomaticShearsBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.AUTOMATIC_SHEARS.get(), pos, state);
    }

    /** Output only: nothing can be put in by players, hoppers or pipes, and everything can be taken out. */
    private static com.jax3.barelyfunctionalcontraptions.machine.MachineInventory outputSlots() {
        var slots = com.jax3.barelyfunctionalcontraptions.machine.MachineInventory.builder().savedAsList();
        for (int i = 0; i < SIZE; i++) slots.slot(null, stack -> false, true);
        return slots.build();
    }

    // ------------------------------------------------------------------ ticking

    public static void serverTick(ServerLevel level, BlockPos pos, BlockState state, AutomaticShearsBlockEntity be) {
        be.tick(level, pos, state);
    }

    private void tick(ServerLevel level, BlockPos pos, BlockState state) {
        energy.refreshLimits(0, upgrades.effects().capacity()); // a Capacity card holds and takes in more
        powered = level.hasNeighborSignal(pos);
        interval = upgrades.effects().ticks(Math.max(1, ModConfigs.getInt(ModConfigs.SERVER.automaticShearsInterval)));
        if (cooldown > interval) cooldown = interval;
        if (shearingDisplay > 0) shearingDisplay--;
        RedstoneMode mode = Tuning.SEPARATOR_REDSTONE_CONTROL_ENABLED ? redstoneMode : Tuning.SEPARATOR_DEFAULT_REDSTONE_MODE;

        if (!mode.allows(powered)) {
            status = MachineStatus.REDSTONE_DISABLED;
        } else if (!hasSpace()) {
            status = MachineStatus.OUTPUT_FULL;
        } else if (energy.getEnergy() < energyPerShear()) {
            status = MachineStatus.NO_ENERGY;
        } else if (--cooldown > 0) {
            status = shearingDisplay > 0 ? MachineStatus.PROCESSING : MachineStatus.IDLE;
        } else {
            cooldown = interval;
            if (shearArea(level, pos, state.getValue(AutomaticShearsBlock.FACING)) > 0) shearingDisplay = SHEARING_DISPLAY_TICKS;
            status = shearingDisplay > 0 ? MachineStatus.PROCESSING : MachineStatus.IDLE;
        }
        boolean active = status == MachineStatus.IDLE || status == MachineStatus.PROCESSING;
        if (state.getValue(AutomaticShearsBlock.ACTIVE) != active) {
            level.setBlock(pos, state.setValue(AutomaticShearsBlock.ACTIVE, active), Block.UPDATE_ALL);
        }
    }

    /** FE each sheep it shears costs, with its upgrade cards. */
    public int energyPerShear() {
        return upgrades.effects().energy(ModConfigs.getInt(ModConfigs.SERVER.automaticShearsEnergyPerShear));
    }

    /**
     * The 3x3 area in front of the block: the three block columns 1-3 blocks out, one column either side of the centre
     * line, from one block below the machine to one block above it. A mob counts when its feet are inside.
     */
    public static AABB shearingArea(BlockPos pos, Direction facing) {
        return shearingArea(pos, facing, 0);
    }

    /**
     * {@link #shearingArea(BlockPos, Direction)} grown by {@code extra} blocks on every side but its back (Range upgrade
     * cards): still starting one block in front of the shears, {@code 3 + 2 x extra} wide and deep.
     */
    public static AABB shearingArea(BlockPos pos, Direction facing, int extra) {
        BlockPos centre = pos.relative(facing, 2 + extra);
        int r = 1 + extra;
        return new AABB(centre.getX() - r, pos.getY() - 1, centre.getZ() - r, centre.getX() + r + 1, pos.getY() + 2, centre.getZ() + r + 1);
    }

    /** Shears every ready mob in the area that it has energy and room for. Returns how many were sheared. */
    public int shearArea(ServerLevel level, BlockPos pos, Direction facing) {
        if (!hasSpace()) return 0;
        AABB area = shearingArea(pos, facing, rangeBonus());
        List<Mob> mobs = level.getEntitiesOfClass(Mob.class, area, mob -> mob.isAlive()
                && mob.typeHolder().is(ModTags.AUTO_SHEARABLE) && area.contains(mob.position()));
        int cost = energyPerShear();
        int sheared = 0;
        for (Mob mob : mobs) {
            if (!(mob instanceof IShearable shearable)) continue;
            ItemStack shears = new ItemStack(Items.SHEARS); // a fresh pair each time: the machine never wears out
            BlockPos at = mob.blockPosition();
            // A sheep hidden in tall grass (an overgrown Grass Seeder's pen) is out of the blades' sight.
            if (level.getBlockState(at).is(net.minecraft.world.level.block.Blocks.TALL_GRASS)) continue;
            if (!shearable.isShearable(null, shears, level, at)) continue;
            if (!energy.consume(cost)) break; // out of power: the rest wait for the next sweep
            for (ItemStack drop : shearable.onSheared(null, shears, level, at)) {
                ItemStack rest = insert(drop.copy());
                if (!rest.isEmpty()) {
                    // Inventory filled up mid-way: put the rest on the ground at the sheep rather than delete it.
                    ItemEntity entity = new ItemEntity(level, mob.getX(), mob.getY() + 0.5, mob.getZ(), rest);
                    entity.setDefaultPickUpDelay();
                    level.addFreshEntity(entity);
                }
            }
            sheared++;
            maybeNick(level, mob);
            if (!hasSpace()) break;
        }
        if (sheared > 0) {
            setChanged();
            com.jax3.barelyfunctionalcontraptions.registry.ModAdvancements.awardNearby(level, pos,
                    com.jax3.barelyfunctionalcontraptions.registry.ModAdvancements.AUTO_SHEAR_RADIUS,
                    com.jax3.barelyfunctionalcontraptions.registry.ModAdvancements.AUTO_SHEAR);
        }
        return sheared;
    }

    /** Half a heart, the most a nick does. */
    public static final float NICK_DAMAGE = 1.0F;
    /** These shears' own nick odds, for tests ({@link com.jax3.barelyfunctionalcontraptions.machine.Quirks#NONE}: the config's). */
    private double nickChanceOverride = com.jax3.barelyfunctionalcontraptions.machine.Quirks.NONE;

    public void setNickChanceOverride(double chance) {
        nickChanceOverride = chance;
    }

    /** Sheep nicked since it was loaded (for its window and Jade). */
    private int nicks;

    /**
     * The blades slip now and then ({@code nickChance}): the sheep is nicked for half a heart and bleats, but a nick
     * never kills, so a sheep with a heart or less left is spared.
     */
    private void maybeNick(ServerLevel level, Mob mob) {
        double chance = com.jax3.barelyfunctionalcontraptions.machine.Quirks.chance(ModConfigs.getDouble(ModConfigs.SERVER.automaticShearsNickChance), nickChanceOverride);
        if (chance <= 0 || level.getRandom().nextDouble() >= chance || mob.getHealth() <= NICK_DAMAGE + 1.0F) return;
        if (mob.hurtServer(level, level.damageSources().generic(), NICK_DAMAGE)) {
            nicks++;
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.DAMAGE_INDICATOR, mob.getX(), mob.getY() + mob.getBbHeight(), mob.getZ(), 2, 0.2, 0.1, 0.2, 0.0);
        }
    }

    /** Sheep it has nicked since it was loaded. */
    public int nicks() {
        return nicks;
    }

    /** True while at least one more item fits somewhere. */
    public boolean hasSpace() {
        for (ItemStack stack : inventory.stacks()) {
            if (stack.isEmpty() || stack.getCount() < getMaxStackSize(stack)) return true;
        }
        return false;
    }

    /** Puts {@code stack} into the inventory, merging with matching stacks first. Returns what did not fit. */
    public ItemStack insert(ItemStack stack) {
        for (int pass = 0; pass < 2 && !stack.isEmpty(); pass++) {
            for (int i = 0; i < SIZE && !stack.isEmpty(); i++) {
                ItemStack target = inventory.get(i);
                boolean merge = pass == 0 && !target.isEmpty() && ItemStack.isSameItemSameComponents(stack, target);
                boolean fill = pass == 1 && target.isEmpty();
                if (!merge && !fill) continue;
                int move = Math.min(stack.getCount(), getMaxStackSize(stack) - target.getCount());
                if (move <= 0) continue;
                if (fill) {
                    inventory.set(i, stack.split(move));
                } else {
                    target.grow(move);
                    stack.shrink(move);
                }
            }
        }
        setChanged();
        return stack;
    }

    // ------------------------------------------------------------------ accessors

    public MachineEnergy getEnergy() {
        return energy;
    }

    /** FE input on every face except the front. */
    public @Nullable EnergyHandler getEnergyHandler(@Nullable Direction side) {
        return energyFor(side);
    }

    /** Ticks between its sweeps now, with its upgrade cards. */
    public int getInterval() {
        return interval;
    }

    public MachineStatus getStatus() {
        return status;
    }

    public RedstoneMode getRedstoneMode() {
        return redstoneMode;
    }

    public void setRedstoneMode(RedstoneMode mode) {
        redstoneMode = mode;
        setChanged();
    }

    public void cycleRedstoneMode() {
        if (!Tuning.SEPARATOR_REDSTONE_CONTROL_ENABLED) return;
        setRedstoneMode(redstoneMode.next());
    }

    // ------------------------------------------------------------------ area outline

    @Override
    public boolean showsArea() {
        return showArea;
    }

    @Override
    public void setShowsArea(boolean show) {
        showArea = show;
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    public AABB displayedArea() {
        return shearingArea(worldPosition, getBlockState().getValue(AutomaticShearsBlock.FACING), rangeBonus());
    }

    @Override
    public int areaColor() {
        return AREA_COLOR;
    }

    /** Clients only need the area setting (and its cards, from the upgrade module). */
    @Override
    protected void writeClientData(net.minecraft.nbt.CompoundTag tag) {
        tag.putBoolean("show_area", showArea);
    }

    // ------------------------------------------------------------------ its slots and window

    @Override
    public com.jax3.barelyfunctionalcontraptions.machine.MachineInventory inventory() {
        return inventory;
    }

    @Override
    public Component getDisplayName() {
        return name.name();
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, net.minecraft.world.entity.player.Player player) {
        return new AutomaticShearsMenu(containerId, inventory, this, data);
    }

    // ------------------------------------------------------------------ persistence

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input); // its modules: energy, upgrades, items, name
        cooldown = input.getIntOr("cooldown", 0);
        redstoneMode = RedstoneMode.byId(input.getIntOr("redstone_mode", redstoneMode.ordinal()));
        showArea = input.getBooleanOr("show_area", false);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output); // its modules
        output.putInt("cooldown", cooldown);
        output.putInt("redstone_mode", redstoneMode.ordinal());
        output.putBoolean("show_area", showArea);
    }

    /** Broken blocks keep their stored energy and redstone mode (same component as the separator). */
    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components); // its cards and name
        if (energy.getEnergy() > 0 || redstoneMode != RedstoneMode.IGNORED) {
            components.set(ModDataComponents.MACHINE_CONTENTS.get(), new MachineContents(energy.getEnergy(), redstoneMode));
        }
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components); // its cards and name first
        energy.refreshLimits(0, upgrades.effects().capacity()); // so the energy it kept fits a Capacity card's buffer
        MachineContents contents = components.get(ModDataComponents.MACHINE_CONTENTS.get());
        if (contents != null) {
            energy.set(Math.min(contents.energy(), energy.getCapacityAsInt()));
            redstoneMode = contents.redstoneMode();
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public void removeComponentsFromTag(ValueOutput output) {
        super.removeComponentsFromTag(output);
        output.discard("energy");
        output.discard("redstone_mode");
    }

    @Override
    public com.jax3.barelyfunctionalcontraptions.upgrade.MachineUpgrades upgrades() {
        return upgrades;
    }
}
