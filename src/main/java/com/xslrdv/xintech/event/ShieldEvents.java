package com.xslrdv.xintech.event;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.item.EnergyShieldItem;
import com.xslrdv.xintech.registry.ModSounds;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;

@EventBusSubscriber(modid = XInTech.MODID)
public class ShieldEvents {

    @SubscribeEvent
    public static void onShieldBlock(LivingShieldBlockEvent event) {
        LivingEntity defender = event.getEntity();
        if (!(defender.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        ItemStack shield = defender.getUseItem();
        if (!(shield.getItem() instanceof EnergyShieldItem)) {
            return;
        }

        SoundEvent blockSound = EnergyShieldItem.hasEnergy(shield)
            ? ModSounds.ENERGY_SHIELD_BLOCK.get()
            : ModSounds.ENERGY_SHIELD_BLOCK_RAW.get();

        serverLevel.playSound(
            null,
            defender.getX(),
            defender.getY(),
            defender.getZ(),
            blockSound,
            SoundSource.PLAYERS,
            0.8F,
            0.9F + serverLevel.getRandom().nextFloat() * 0.2F
        );

        int thornsModules = EnergyShieldItem.getThornsModules(shield);
        if (thornsModules <= 0) {
            return;
        }

        DamageSource source = event.getDamageSource();
        Entity attacker = source.getEntity();
        if (attacker == null) {
            attacker = source.getDirectEntity();
        }
        if (attacker == null) {
            return;
        }

        int cost = EnergyShieldItem.getThornsEnergyCost(shield);
        int stored = EnergyShieldItem.getStoredEnergy(shield);
        if (stored < cost) {
            return;
        }

        EnergyShieldItem.setStoredEnergy(shield, stored - cost);

        float thornsDamage = thornsModules * EnergyShieldItem.THORNS_DAMAGE_PER_MODULE;
        attacker.hurtServer(serverLevel, serverLevel.damageSources().thorns(defender), thornsDamage);

        serverLevel.playSound(
            null,
            attacker.getX(),
            attacker.getY(),
            attacker.getZ(),
            ModSounds.ENERGY_SHIELD_THORNS.get(),
            SoundSource.PLAYERS,
            1.0F,
            0.9F + serverLevel.getRandom().nextFloat() * 0.2F
        );
    }
}
