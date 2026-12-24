package com.xslrdv.xintech.datamap;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record FurnaceGeneratorFuelData(int burnTime, int energyPerTick) {
    public static final Codec<FurnaceGeneratorFuelData> CODEC = RecordCodecBuilder.create(instance ->
        instance.group(
            Codec.INT.fieldOf("burn_time").forGetter(data -> data.burnTime()),
            Codec.INT.fieldOf("energy_per_tick").forGetter(data -> data.energyPerTick())
        ).apply(instance, (burnTime, energyPerTick) -> new FurnaceGeneratorFuelData(burnTime, energyPerTick))
    );
}