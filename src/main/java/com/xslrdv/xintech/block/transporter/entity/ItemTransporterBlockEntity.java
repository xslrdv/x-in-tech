package com.xslrdv.xintech.block.transporter.entity;

import com.xslrdv.xintech.block.transporter.ItemTransporterBlock;
import com.xslrdv.xintech.block.transporter.ItemTransporterConnection;
import com.xslrdv.xintech.registry.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;

public class ItemTransporterBlockEntity extends BlockEntity {
    private static final int TICK_INTERVAL = 20;
    private static final int MAX_TRANSFER_PER_TICK = 1;
    private static final int MAX_NETWORK_SIZE = 256;

    private int tickCounter = 0;

    public ItemTransporterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ITEM_TRANSPORTER.get(), pos, state);
    }

    public void serverTick(Level level, BlockPos pos, BlockState state) {
        if (++this.tickCounter < TICK_INTERVAL) {
            return;
        }
        this.tickCounter = 0;

        List<Direction> extractDirs = new ArrayList<>();
        for (Direction dir : Direction.values()) {
            if (state.getValue(ItemTransporterBlock.PROPERTY_BY_DIRECTION.get(dir)) == ItemTransporterConnection.EXTRACT) {
                extractDirs.add(dir);
            }
        }
        if (extractDirs.isEmpty()) {
            return;
        }

        List<Target> targets = findTargets(level, pos);
        if (targets.isEmpty()) {
            return;
        }

        for (Direction extractDir : extractDirs) {
            BlockPos sourcePos = pos.relative(extractDir);
            ResourceHandler<ItemResource> source = level.getCapability(
                Capabilities.Item.BLOCK,
                sourcePos,
                extractDir.getOpposite()
            );
            if (source == null) {
                continue;
            }
            transferFromSource(level, source, sourcePos, extractDir.getOpposite(), targets);
        }
    }

    private void transferFromSource(
        Level level,
        ResourceHandler<ItemResource> source,
        BlockPos sourcePos,
        Direction sourceSide,
        List<Target> targets
    ) {
        int remaining = MAX_TRANSFER_PER_TICK;

        for (int slot = 0; slot < source.size() && remaining > 0; slot++) {
            ItemResource resource = source.getResource(slot);
            if (resource.isEmpty()) {
                continue;
            }

            for (Target target : targets) {
                if (remaining <= 0) {
                    break;
                }
                if (target.pos.equals(sourcePos) && target.side == sourceSide) {
                    continue;
                }

                ResourceHandler<ItemResource> dest = level.getCapability(
                    Capabilities.Item.BLOCK,
                    target.pos,
                    target.side
                );
                if (dest == null) {
                    continue;
                }

                try (Transaction tx = Transaction.openRoot()) {
                    int extracted = source.extract(resource, remaining, tx);
                    if (extracted <= 0) {
                        continue;
                    }
                    int inserted = dest.insert(resource, extracted, tx);
                    if (inserted > 0) {
                        if (inserted < extracted) {
                            try (Transaction exactTx = Transaction.openRoot()) {
                                int ex2 = source.extract(resource, inserted, exactTx);
                                int in2 = dest.insert(resource, ex2, exactTx);
                                if (in2 == ex2 && ex2 > 0) {
                                    exactTx.commit();
                                    remaining -= in2;
                                }
                            }
                        } else {
                            tx.commit();
                            remaining -= inserted;
                        }
                    }
                }
            }
        }
    }

    private List<Target> findTargets(Level level, BlockPos startPos) {
        List<Target> targets = new ArrayList<>();
        Set<BlockPos> visited = new HashSet<>();
        Queue<BlockPos> queue = new ArrayDeque<>();

        visited.add(startPos);
        queue.add(startPos);

        while (!queue.isEmpty() && visited.size() < MAX_NETWORK_SIZE) {
            BlockPos current = queue.poll();
            BlockState currentState = level.getBlockState(current);
            if (!(currentState.getBlock() instanceof ItemTransporterBlock)) {
                continue;
            }

            for (Direction dir : Direction.values()) {
                ItemTransporterConnection conn = currentState.getValue(ItemTransporterBlock.PROPERTY_BY_DIRECTION.get(dir));
                if (conn == ItemTransporterConnection.NONE) {
                    continue;
                }

                BlockPos neighborPos = current.relative(dir);
                BlockState neighborState = level.getBlockState(neighborPos);

                if (neighborState.getBlock() instanceof ItemTransporterBlock) {
                    if (visited.add(neighborPos)) {
                        queue.add(neighborPos);
                    }
                } else if (conn == ItemTransporterConnection.CONNECTED) {
                    targets.add(new Target(neighborPos, dir.getOpposite()));
                }
            }
        }

        return targets;
    }

    private record Target(BlockPos pos, Direction side) {}
}
