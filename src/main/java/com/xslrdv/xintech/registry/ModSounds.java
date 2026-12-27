package com.xslrdv.xintech.registry;

import com.xslrdv.xintech.XInTech;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
        DeferredRegister.create(Registries.SOUND_EVENT, XInTech.MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> FABRICATOR_WORK =
        SOUND_EVENTS.register(
            "fabricator_work",
            () -> SoundEvent.createVariableRangeEvent(
                Identifier.fromNamespaceAndPath(XInTech.MODID, "fabricator_work")
            )
        );

    public static final DeferredHolder<SoundEvent, SoundEvent> DISINTEGRATOR_HIT =
        SOUND_EVENTS.register(
            "disintegrator_hit",
            () -> SoundEvent.createVariableRangeEvent(
                Identifier.fromNamespaceAndPath(XInTech.MODID, "disintegrator_hit")
            )
        );

    public static final DeferredHolder<SoundEvent, SoundEvent> ENERGY_SHIELD_BLOCK =
        SOUND_EVENTS.register(
            "energy_shield_block",
            () -> SoundEvent.createVariableRangeEvent(
                Identifier.fromNamespaceAndPath(XInTech.MODID, "energy_shield_block")
            )
        );

    public static final DeferredHolder<SoundEvent, SoundEvent> ENERGY_SHIELD_BLOCK_RAW =
        SOUND_EVENTS.register(
            "energy_shield_block_raw",
            () -> SoundEvent.createVariableRangeEvent(
                Identifier.fromNamespaceAndPath(XInTech.MODID, "energy_shield_block_raw")
            )
        );

    public static final DeferredHolder<SoundEvent, SoundEvent> ENERGY_SHIELD_THORNS =
        SOUND_EVENTS.register(
            "energy_shield_thorns",
            () -> SoundEvent.createVariableRangeEvent(
                Identifier.fromNamespaceAndPath(XInTech.MODID, "energy_shield_thorns")
            )
        );

    public static void register(IEventBus eventBus) {
        SOUND_EVENTS.register(eventBus);
    }
}
