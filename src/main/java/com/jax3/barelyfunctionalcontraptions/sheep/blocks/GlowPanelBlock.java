package com.jax3.barelyfunctionalcontraptions.sheep.blocks;

import com.jax3.barelyfunctionalcontraptions.sheep.blockentity.GlowPanelBlockEntity;
import com.jax3.barelyfunctionalcontraptions.sheep.registry.ModBlockEntities;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import com.jax3.barelyfunctionalcontraptions.sheep.config.ModConfigs;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * The Glow Panel: a thin panel (like a daylight detector) whose cells light up while it is making power, brighter the
 * more it makes: {@link #GLOW} 0 is dark, 1 dim (dusk, rain), 2 half (a Glow Ink sheep at night) and 3 full (noon sun).
 */
public class GlowPanelBlock extends BaseEntityBlock {
    /**
     * Minecraft 26.2 asks every block entity block for a codec; 26.3 doesn't. Not an override, so it builds for both.
     */
    protected com.mojang.serialization.MapCodec<? extends BaseEntityBlock> codec() {
        return com.mojang.serialization.MapCodec.unit(this);
    }

    public static final IntegerProperty GLOW = IntegerProperty.create("glow", 0, 3);
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 6, 16);

    public GlowPanelBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(GLOW, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(GLOW);
    }

    /**
     * How brightly the cells glow for {@code generating} FE/t: its share of the best a panel can make (the larger of
     * {@code sunRate} and {@code lightRate}) in thirds, rounded up, so any power at all shows at least a dim glow.
     */
    public static int glowFor(int generating) {
        if (generating <= 0) return 0;
        int best = Math.max(ModConfigs.getInt(ModConfigs.SERVER.glowPanelSunRate), ModConfigs.getInt(ModConfigs.SERVER.glowPanelLightRate));
        if (best <= 0) return 3;
        return Math.clamp((generating * 3 + best - 1) / best, 1, 3);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean useShapeForLightOcclusion(BlockState state) {
        return true;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GlowPanelBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (!(level instanceof ServerLevel serverLevel)) return null;
        return createTickerHelper(type, ModBlockEntities.GLOW_PANEL.get(),
                (l, pos, s, be) -> GlowPanelBlockEntity.serverTick(serverLevel, pos, s, be));
    }

    /** A Brush cleans the dust off it (its quirk), using a little of the brush. */
    @Override
    protected InteractionResult useItemOn(net.minecraft.world.item.ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          net.minecraft.world.InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(net.minecraft.world.item.Items.BRUSH) || !(level.getBlockEntity(pos) instanceof GlowPanelBlockEntity be)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (be.dust() <= 0) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (level instanceof ServerLevel server) {
            be.clean();
            stack.hurtAndBreak(1, player, hand);
            server.playSound(null, pos, net.minecraft.sounds.SoundEvents.BRUSH_GENERIC, net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 1.0F);
            server.sendParticles(net.minecraft.core.particles.ParticleTypes.WHITE_ASH, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 20, 0.35, 0.05, 0.35, 0.02);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof GlowPanelBlockEntity be) {
            player.sendOverlayMessage(Component.translatable("message.barelyfunctionalcontraptions.glow_panel." + be.source().name().toLowerCase(Locale.ROOT),
                    be.generating(), String.format(Locale.ROOT, "%,d", be.getEnergyHandler().getAmountAsInt()))
                    .withStyle(be.generating() > 0 ? ChatFormatting.AQUA : ChatFormatting.GRAY)
                    .append(be.dust() > 0 ? Component.translatable("message.barelyfunctionalcontraptions.glow_panel.dust", be.dust())
                            .withStyle(ChatFormatting.GRAY) : Component.empty()));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, net.minecraft.core.Direction direction) {
        return level.getBlockEntity(pos) instanceof GlowPanelBlockEntity be ? be.comparatorSignal() : 0;
    }
}
