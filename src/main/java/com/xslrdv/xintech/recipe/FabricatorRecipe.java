package com.xslrdv.xintech.recipe;

import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Recipe;

public interface FabricatorRecipe extends Recipe<FabricatorRecipeInput> {
    int DEFAULT_ENERGY_COST = 500; // FE
    int DEFAULT_CRAFTING_TIME = 160; // 8 sec

    ItemStackTemplate result();
    int energyCost();
    int craftingTime();
}
