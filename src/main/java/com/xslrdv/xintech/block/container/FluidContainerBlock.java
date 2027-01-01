package com.xslrdv.xintech.block.container;

import com.xslrdv.xintech.block.container.entity.FluidContainerBlockEntity;
import com.xslrdv.xintech.registry.ModDataComponents;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.transfer.fluid.FluidUtil;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class FluidContainerBlock extends Block implements EntityBlock {

    public FluidContainerBlock(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FluidContainerBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useItemOn(
        ItemStack stack,
        BlockState state,
        Level level,
        BlockPos pos,
        Player player,
        InteractionHand hand,
        BlockHitResult hit
    ) {
        if (!player.mayBuild() || !level.mayInteract(player, pos)) {
            return InteractionResult.FAIL;
        }

        if (level.getBlockEntity(pos) instanceof FluidContainerBlockEntity be) {
            if (level.isClientSide()) {
                return InteractionResult.SUCCESS;
            }
            try (Transaction tx = Transaction.openRoot()) {
                if (FluidUtil.interactWithFluidHandler(player, hand, pos, be.getTank(), tx)) {
                    tx.commit();
                    return InteractionResult.SUCCESS;
                }
            }
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        List<ItemStack> drops = super.getDrops(state, params);
        if (params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof FluidContainerBlockEntity be) {
            if (!be.getFluid().isEmpty()) {
                for (ItemStack drop : drops) {
                    if (drop.is(this.asItem())) {
                        drop.set(ModDataComponents.STORED_FLUID.get(), SimpleFluidContent.copyOf(be.getFluid()));
                    }
                }
            }
        }
        return drops;
    }
}
