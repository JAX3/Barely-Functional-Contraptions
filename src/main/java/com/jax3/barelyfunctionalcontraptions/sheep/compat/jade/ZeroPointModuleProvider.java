package com.jax3.barelyfunctionalcontraptions.sheep.compat.jade;

import com.jax3.barelyfunctionalcontraptions.BarelyFunctionalContraptions;
import com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ZeroPointEnergyModuleBlockEntity;
import com.jax3.barelyfunctionalcontraptions.sheep.blocks.ZeroPointEnergyModuleBlock;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/**
 * Zero Point Energy Module: whether it is linked, how far away its partner is and the FE/t the pair makes (all of it available from either module). Uses the link
 * data the block entity already syncs for the beam; stored FE comes from Jade's own energy capability support.
 */
public enum ZeroPointModuleProvider implements IBlockComponentProvider {
    INSTANCE;

    public static final Identifier UID = BarelyFunctionalContraptions.id("zero_point_module");

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (!(accessor.getBlockEntity() instanceof ZeroPointEnergyModuleBlockEntity be)) return;
        int distance = be.getLinkDistance();
        if (distance <= 0) {
            tooltip.add(Component.translatable("jade.barelyfunctionalcontraptions.zpe.unlinked").withStyle(ChatFormatting.RED));
            return;
        }
        String where = switch (accessor.getBlockState().getValue(ZeroPointEnergyModuleBlock.FACING)) {
            case UP -> "above";
            case DOWN -> "below";
            default -> "ahead";
        };
        tooltip.add(Component.translatable("jade.barelyfunctionalcontraptions.zpe.linked_" + where, distance - 1).withColor(0x3FC8FF));
        tooltip.add(Component.translatable("jade.barelyfunctionalcontraptions.zpe.output",
                String.format(Locale.ROOT, "%,d", be.getPairOutput())).withStyle(ChatFormatting.GRAY));
        if (be.getDragons() > 0) tooltip.add(Component.translatable("jade.barelyfunctionalcontraptions.zpe.dragons").withColor(0xD97BFF));
        else tooltip.add(Component.translatable("jade.barelyfunctionalcontraptions.zpe.no_dragon").withStyle(ChatFormatting.RED));
    }

    @Override
    public Identifier getUid() {
        return UID;
    }
}
