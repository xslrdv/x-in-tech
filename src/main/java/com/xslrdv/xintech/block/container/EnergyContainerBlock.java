package com.xslrdv.xintech.block.container;

import com.xslrdv.xintech.block.container.entity.EnergyContainerBlockEntity;
import com.xslrdv.xintech.registry.ModBlockEntities;
import com.xslrdv.xintech.registry.ModDataComponents;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class EnergyContainerBlock extends Block implements EntityBlock {

    public EnergyContainerBlock(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new EnergyContainerBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) {
            return null;
        }
        return type == ModBlockEntities.ENERGY_CONTAINER.get()
            ? (lvl, pos, st, be) -> ((EnergyContainerBlockEntity) be).serverTick(lvl, pos, st)
            : null;
    }

    @Override
    protected InteractionResult useWithoutItem(
        BlockState state,
        Level level,
        BlockPos pos,
        Player player,
        BlockHitResult hitResult
    ) {
        if (!player.mayBuild() || !level.mayInteract(player, pos)) {
            return InteractionResult.FAIL;
        }

        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            if (level.getBlockEntity(pos) instanceof EnergyContainerBlockEntity be) {
                serverPlayer.openMenu(be);
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        List<ItemStack> drops = super.getDrops(state, params);
        if (params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof EnergyContainerBlockEntity be) {
            int energy = be.getEnergy();
            if (energy > 0) {
                for (ItemStack drop : drops) {
                    if (drop.is(this.asItem())) {
                        drop.set(ModDataComponents.STORED_ENERGY.get(), energy);
                    }
                }
            }
            for (int i = 0; i < be.getSlots().getContainerSize(); i++) {
                ItemStack slotStack = be.getSlots().getItem(i);
                if (!slotStack.isEmpty()) {
                    drops.add(slotStack.copy());
                }
            }
        }
        return drops;
    }
}
