package com.jax3.barelyfunctionalcontraptions.compat.jade;

import com.jax3.barelyfunctionalcontraptions.BarelyFunctionalContraptions;
import com.jax3.barelyfunctionalcontraptions.blockentity.MachineReports;
import com.jax3.barelyfunctionalcontraptions.blockentity.TidalBasinBlockEntity;
import com.jax3.barelyfunctionalcontraptions.config.Tuning;
import com.jax3.barelyfunctionalcontraptions.util.Numbers;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/**
 * Tidal Basin: its status (in its colour), what it makes now, the tide (rising or falling) and the moon, its Tide sheep
 * and its pool. From what the client already knows (its numbers are synced once a second).
 */
public enum TidalBasinProvider implements IBlockComponentProvider {
    INSTANCE;

    public static final Identifier UID = BarelyFunctionalContraptions.id("tidal_basin");
    private static final int GREY = 0xAAAAAA, SEA = 0x8FD3FF;

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (!(accessor.getBlockEntity() instanceof TidalBasinBlockEntity be)) return;
        var report = MachineReports.report(be);
        if (report != null) tooltip.add(report.statusText().copy().withColor(report.level().color & 0xFFFFFF));
        String key = "gui.barelyfunctionalcontraptions.tidal_basin.";
        tooltip.add(Component.translatable(key + "power", Numbers.grouped(be.generating())).withColor(be.generating() > 0 ? SEA : GREY));
        long time = accessor.getLevel().getDefaultClockTime();
        Component way = Component.translatable(key + TidalBasinBlockEntity.tideKey(time));
        tooltip.add(Component.translatable("jade.barelyfunctionalcontraptions.tidal_basin.tide",
                Math.round((be.tide() + 1) * 50) + "%", way).withColor(GREY));
        tooltip.add(Component.translatable(key + "moon." + Math.floorMod(be.moon(), 8)).withColor(GREY));
        tooltip.add(Component.translatable(key + "sheep", be.sheepCount(), Tuning.TIDAL_BASIN_MAX_SHEEP)
                .withColor(be.sheepCount() > 0 ? SEA : GREY));
        tooltip.add(Component.translatable(key + "pool", be.pool()).withColor(GREY));
    }

    @Override
    public Identifier getUid() {
        return UID;
    }
}
