package com.xslrdv.xintech.mixin;

import com.xslrdv.xintech.item.EnergyShieldItem;
import com.xslrdv.xintech.item.disintegrator.DisintegratorItem;

import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemStack.class)
public class ItemStackMixin {

    @Inject(method = "setDamageValue", at = @At("HEAD"), cancellable = true)
    private void xintech$onSetDamageValue(int damage, CallbackInfo ci) {
        ItemStack self = (ItemStack) (Object) this;

        if (self.getItem() instanceof DisintegratorItem) {
            int currentDamage = self.getDamageValue();
            int delta = damage - currentDamage;
            if (delta > 0) {
                int stored = DisintegratorItem.getStoredEnergy(self);
                if (stored > 0) {
                    int costPerPoint = DisintegratorItem.getActionCost(self);
                    int cost = costPerPoint * delta;
                    if (stored >= cost) {
                        DisintegratorItem.consumeEnergy(self, cost);
                        ci.cancel();
                    } else {
                        int absorbedPoints = costPerPoint > 0 ? stored / costPerPoint : 0;
                        int remainingDamage = currentDamage + Math.max(0, delta - absorbedPoints);
                        DisintegratorItem.setStoredEnergy(self, 0);
                        if (remainingDamage != damage) {
                            self.setDamageValue(remainingDamage);
                            ci.cancel();
                        }
                    }
                }
            }
            return;
        }

        if (self.getItem() instanceof EnergyShieldItem) {
            int currentDamage = self.getDamageValue();
            int delta = damage - currentDamage;
            if (delta > 0) {
                int stored = EnergyShieldItem.getStoredEnergy(self);
                if (stored > 0) {
                    int cost = EnergyShieldItem.getDamageCost(self, delta);
                    if (stored >= cost) {
                        EnergyShieldItem.setStoredEnergy(self, stored - cost);
                        ci.cancel();
                    } else {
                        int costPerPoint = EnergyShieldItem.getDamageCost(self, 1);
                        int absorbedPoints = costPerPoint > 0 ? stored / costPerPoint : 0;
                        int remainingDamage = currentDamage + Math.max(0, delta - absorbedPoints);
                        EnergyShieldItem.setStoredEnergy(self, 0);
                        if (remainingDamage != damage) {
                            self.setDamageValue(remainingDamage);
                            ci.cancel();
                        }
                    }
                }
            }
        }
    }
}
