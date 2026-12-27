package com.xslrdv.xintech.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.xslrdv.xintech.item.EnergyShieldItem;
import com.xslrdv.xintech.registry.ModItems;
import com.xslrdv.xintech.registry.ModRecipes;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public record FabricatorShieldRepairRecipe(int energyCost, int craftingTime) implements FabricatorRecipe {

    public FabricatorShieldRepairRecipe {
        energyCost = Math.max(0, energyCost);
        craftingTime = Math.max(1, craftingTime);
    }

    public static final MapCodec<FabricatorShieldRepairRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
        Codec.intRange(0, Integer.MAX_VALUE).optionalFieldOf("energy", DEFAULT_ENERGY_COST).forGetter(recipe -> recipe.energyCost),
        Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("time", DEFAULT_CRAFTING_TIME).forGetter(recipe -> recipe.craftingTime)
    ).apply(inst, FabricatorShieldRepairRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, FabricatorShieldRepairRecipe> STREAM_CODEC =
        StreamCodec.composite(
            ByteBufCodecs.VAR_INT, recipe -> recipe.energyCost,
            ByteBufCodecs.VAR_INT, recipe -> recipe.craftingTime,
            FabricatorShieldRepairRecipe::new
        );

    @Override
    public boolean matches(FabricatorRecipeInput input, Level level) {
        ItemStack shield = ItemStack.EMPTY;
        ItemStack ingot = ItemStack.EMPTY;
        int nonEmptyCount = 0;

        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            nonEmptyCount++;
            if (stack.getItem() instanceof EnergyShieldItem) {
                if (!shield.isEmpty()) return false;
                shield = stack;
            } else if (stack.is(ModItems.CERAMITE_INGOT.get())) {
                if (!ingot.isEmpty()) return false;
                ingot = stack;
            } else {
                return false;
            }
        }

        return nonEmptyCount == 2 && !shield.isEmpty() && !ingot.isEmpty() && shield.getDamageValue() > 0;
    }

    @Override
    public ItemStack assemble(FabricatorRecipeInput input) {
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.getItem() instanceof EnergyShieldItem) {
                ItemStack repaired = stack.copyWithCount(1);
                repaired.setDamageValue(0);
                return repaired;
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStackTemplate result() {
        return new ItemStackTemplate(ModItems.ENERGY_SHIELD.get(), 1);
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }

    @Override
    public RecipeSerializer<? extends Recipe<FabricatorRecipeInput>> getSerializer() {
        return ModRecipes.FABRICATOR_SHIELD_REPAIR_SERIALIZER.get();
    }

    @Override
    public RecipeType<? extends Recipe<FabricatorRecipeInput>> getType() {
        return ModRecipes.FABRICATOR_TYPE.get();
    }

    @Override
    public String group() {
        return "";
    }

    @Override
    public boolean showNotification() {
        return false;
    }
}
