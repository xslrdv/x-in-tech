package com.xslrdv.xintech.client.sound;

import com.xslrdv.xintech.block.FabricatorBlock;
import com.xslrdv.xintech.block.entity.FabricatorBlockEntity;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class FabricatorSoundInstance extends AbstractTickableSoundInstance {
    private final FabricatorBlockEntity blockEntity;

    public FabricatorSoundInstance(FabricatorBlockEntity be, SoundEvent soundEvent) {
        super(soundEvent, SoundSource.BLOCKS, SoundInstance.createUnseededRandom());
        this.blockEntity = be;
        BlockPos pos = be.getBlockPos();
        this.x = pos.getX() + 0.5;
        this.y = pos.getY() + 0.5;
        this.z = pos.getZ() + 0.5;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.8F;
        this.pitch = 1.0F;
    }

    @Override
    public void tick() {
        Level level = this.blockEntity.getLevel();
        if (level == null || this.blockEntity.isRemoved()) {
            this.stop();
            return;
        }

        BlockState state = level.getBlockState(this.blockEntity.getBlockPos());
        if (!state.hasProperty(FabricatorBlock.WORKING) || !state.getValue(FabricatorBlock.WORKING)) {
            this.stop();
        }
    }
}
