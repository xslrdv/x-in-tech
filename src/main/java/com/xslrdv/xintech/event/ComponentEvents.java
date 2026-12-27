package com.xslrdv.xintech.event;

import java.util.List;
import java.util.Optional;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.registry.ModItems;

import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.item.component.BlocksAttacks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

@EventBusSubscriber(modid = XInTech.MODID)
public class ComponentEvents {

    @SubscribeEvent
    public static void onModifyDefaultComponents(ModifyDefaultComponentsEvent event) {
        event.modify(ModItems.ENERGY_SHIELD.get(), (builder, lookup, item) -> {
            HolderSet.Named<DamageType> bypassedBy = lookup
                .lookupOrThrow(Registries.DAMAGE_TYPE)
                .getOrThrow(DamageTypeTags.BYPASSES_SHIELD);

            builder.set(
                DataComponents.BLOCKS_ATTACKS,
                new BlocksAttacks(
                    0.25F,
                    1.0F,
                    List.of(new BlocksAttacks.DamageReduction(90.0F, Optional.empty(), 0.0F, 1.0F)),
                    new BlocksAttacks.ItemDamageFunction(3.0F, 1.0F, 1.0F),
                    Optional.of(bypassedBy),
                    Optional.empty(),
                    Optional.of(SoundEvents.SHIELD_BREAK)
                )
            );
        });
    }
}