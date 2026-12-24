package com.xslrdv.xintech.mixin;

import com.xslrdv.xintech.item.disintegrator.DisintegratorItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

    @Inject(method = "setDamageValue", at = @At("HEAD"), cancellable = true)
    private void xintech$onSetDamageValue(int damage, CallbackInfo ci) {
        ItemStack self = (ItemStack) (Object) this;
        if (!(self.getItem() instanceof DisintegratorItem)) {
            return;
        }

        int currentDamage = self.getDamageValue();
        int delta = damage - currentDamage;

        if (delta > 0) {
            int cost = delta * DisintegratorItem.getActionCost(self);
            DisintegratorItem.consumeEnergy(self, cost);
        }

        if (self.has(DataComponents.DAMAGE)) {
            self.remove(DataComponents.DAMAGE);
        }

        ci.cancel();
    }
}
