package com.xslrdv.xintech.recipe;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeInput;

import java.util.List;

public record FabricatorRecipeInput(int width, int height, List<ItemStack> items) implements RecipeInput {

    public static FabricatorRecipeInput fromContainer(Container container) {
        return new FabricatorRecipeInput(
            3, 3,
            List.of(
                container.getItem(0), container.getItem(1), container.getItem(2),
                container.getItem(3), container.getItem(4), container.getItem(5),
                container.getItem(6), container.getItem(7), container.getItem(8)
            )
        );
    }

    @Override
    public ItemStack getItem(int index) {
        return this.items.get(index);
    }

    @Override
    public int size() {
        return this.items.size();
    }

    public CraftingInput asCraftingInput() {
        return CraftingInput.of(this.width, this.height, this.items);
    }
}
