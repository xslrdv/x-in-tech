package com.xslrdv.xintech.block.transporter;

import com.xslrdv.xintech.block.transporter.entity.EnergyTransporterBlockEntity;
import com.xslrdv.xintech.registry.ModBlockEntities;
import com.xslrdv.xintech.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.Capabilities;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;

public class EnergyTransporterBlock extends Block implements EntityBlock {
    public static final EnumProperty<ItemTransporterConnection> NORTH = EnumProperty.create("north", ItemTransporterConnection.class);
    public static final EnumProperty<ItemTransporterConnection> SOUTH = EnumProperty.create("south", ItemTransporterConnection.class);
    public static final EnumProperty<ItemTransporterConnection> EAST  = EnumProperty.create("east",  ItemTransporterConnection.class);
    public static final EnumProperty<ItemTransporterConnection> WEST  = EnumProperty.create("west",  ItemTransporterConnection.class);
    public static final EnumProperty<ItemTransporterConnection> UP    = EnumProperty.create("up",    ItemTransporterConnection.class);
    public static final EnumProperty<ItemTransporterConnection> DOWN  = EnumProperty.create("down",  ItemTransporterConnection.class);

    public static final Map<Direction, EnumProperty<ItemTransporterConnection>> PROPERTY_BY_DIRECTION = new EnumMap<>(Direction.class);
    static {
        PROPERTY_BY_DIRECTION.put(Direction.NORTH, NORTH);
        PROPERTY_BY_DIRECTION.put(Direction.SOUTH, SOUTH);
        PROPERTY_BY_DIRECTION.put(Direction.EAST, EAST);
        PROPERTY_BY_DIRECTION.put(Direction.WEST, WEST);
        PROPERTY_BY_DIRECTION.put(Direction.UP, UP);
        PROPERTY_BY_DIRECTION.put(Direction.DOWN, DOWN);
    }

    private static final VoxelShape CORE = Block.box(5, 5, 5, 11, 11, 11);
    private static final Map<Direction, VoxelShape> ARM_SHAPES = new EnumMap<>(Direction.class);
    static {
        ARM_SHAPES.put(Direction.NORTH, Block.box(5, 5, 0, 11, 11, 5));
        ARM_SHAPES.put(Direction.SOUTH, Block.box(5, 5, 11, 11, 11, 16));
        ARM_SHAPES.put(Direction.WEST,  Block.box(0, 5, 5, 5, 11, 11));
        ARM_SHAPES.put(Direction.EAST,  Block.box(11, 5, 5, 16, 11, 11));
        ARM_SHAPES.put(Direction.DOWN,  Block.box(5, 0, 5, 11, 5, 11));
        ARM_SHAPES.put(Direction.UP,    Block.box(5, 11, 5, 11, 16, 11));
    }

    public EnergyTransporterBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
            .setValue(NORTH, ItemTransporterConnection.NONE)
            .setValue(SOUTH, ItemTransporterConnection.NONE)
            .setValue(EAST, ItemTransporterConnection.NONE)
            .setValue(WEST, ItemTransporterConnection.NONE)
            .setValue(UP, ItemTransporterConnection.NONE)
            .setValue(DOWN, ItemTransporterConnection.NONE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, SOUTH, EAST, WEST, UP, DOWN);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = this.defaultBlockState();
        for (Direction dir : Direction.values()) {
            if (canConnectTo(level, pos, dir)) {
                state = state.setValue(PROPERTY_BY_DIRECTION.get(dir), ItemTransporterConnection.CONNECTED);
            }
        }
        return state;
    }

    @Override
    protected BlockState updateShape(
        BlockState state,
        LevelReader level,
        ScheduledTickAccess scheduledTickAccess,
        BlockPos pos,
        Direction direction,
        BlockPos neighborPos,
        BlockState neighborState,
        RandomSource random
    ) {
        EnumProperty<ItemTransporterConnection> prop = PROPERTY_BY_DIRECTION.get(direction);
        ItemTransporterConnection current = state.getValue(prop);
        boolean canConnect = (level instanceof Level lvl) && canConnectTo(lvl, pos, direction);

        if (!canConnect) {
            return state.setValue(prop, ItemTransporterConnection.NONE);
        }
        if (current == ItemTransporterConnection.NONE) {
            return state.setValue(prop, ItemTransporterConnection.CONNECTED);
        }
        return state;
    }

    private boolean canConnectTo(Level level, BlockPos pos, Direction dir) {
        BlockPos targetPos = pos.relative(dir);
        BlockState targetState = level.getBlockState(targetPos);
        if (targetState.getBlock() instanceof EnergyTransporterBlock) {
            return true;
        }
        return level.getCapability(Capabilities.Energy.BLOCK, targetPos, dir.getOpposite()) != null;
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
        if (!stack.is(ModItems.WRENCH.get())) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        Direction dir = getClickedDirection(hit.getLocation(), pos, hit.getDirection());

        if (!canConnectTo(level, pos, dir)) {
            return InteractionResult.PASS;
        }

        EnumProperty<ItemTransporterConnection> prop = PROPERTY_BY_DIRECTION.get(dir);
        ItemTransporterConnection current = state.getValue(prop);
        ItemTransporterConnection next;

        BlockPos neighborPos = pos.relative(dir);
        boolean isTransporterNeighbor = level.getBlockState(neighborPos).getBlock() instanceof EnergyTransporterBlock;

        if (isTransporterNeighbor) {
            next = (current == ItemTransporterConnection.NONE)
                ? ItemTransporterConnection.CONNECTED
                : ItemTransporterConnection.NONE;
        } else {
            next = current.next(); // CONNECTED -> EXTRACT -> NONE -> CONNECTED
        }

        level.setBlock(pos, state.setValue(prop, next), Block.UPDATE_ALL);
        return InteractionResult.SUCCESS;
    }

    private Direction getClickedDirection(Vec3 hitPos, BlockPos blockPos, Direction fallback) {
        double dx = hitPos.x - (blockPos.getX() + 0.5);
        double dy = hitPos.y - (blockPos.getY() + 0.5);
        double dz = hitPos.z - (blockPos.getZ() + 0.5);
        if (Math.abs(dx) < 0.19 && Math.abs(dy) < 0.19 && Math.abs(dz) < 0.19) {
            return fallback;
        }
        return Direction.getApproximateNearest(dx, dy, dz);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape shape = CORE;
        for (Direction dir : Direction.values()) {
            if (state.getValue(PROPERTY_BY_DIRECTION.get(dir)).isConnected()) {
                shape = Shapes.or(shape, ARM_SHAPES.get(dir));
            }
        }
        return shape;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new EnergyTransporterBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) {
            return null;
        }
        return type == ModBlockEntities.ENERGY_TRANSPORTER.get()
            ? (lvl, pos, st, be) -> ((EnergyTransporterBlockEntity) be).serverTick(lvl, pos, st)
            : null;
    }
}
