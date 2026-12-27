package com.xslrdv.xintech.recipe;

import com.xslrdv.xintech.registry.ModRecipes;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStackTemplate;

public record FabricatorShapedRecipe(ShapedRecipePattern pattern, ItemStackTemplate result, int energyCost, int craftingTime) 
    implements FabricatorRecipe {

    public FabricatorShapedRecipe {
        energyCost = Math.max(0, energyCost);
        craftingTime = Math.max(1, craftingTime);
    }

    public static final MapCodec<FabricatorShapedRecipe> CODEC = RecordCodecBuilder
        .mapCodec(inst -> inst.group(
            ShapedRecipePattern.MAP_CODEC.forGetter(recipe -> recipe.pattern),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(recipe -> recipe.result),
            Codec.intRange(0, Integer.MAX_VALUE).optionalFieldOf("energy", DEFAULT_ENERGY_COST).forGetter(recipe -> recipe.energyCost),
            Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("time", DEFAULT_CRAFTING_TIME).forGetter(recipe -> recipe.craftingTime)
        ).apply(inst, (pattern, result, energy, time) -> new FabricatorShapedRecipe(
            pattern,
            result,
            energy != null ? energy : DEFAULT_ENERGY_COST,
            time != null ? time : DEFAULT_CRAFTING_TIME
        )));

    public static final StreamCodec<RegistryFriendlyByteBuf, FabricatorShapedRecipe> STREAM_CODEC =
        StreamCodec.composite(
            ShapedRecipePattern.STREAM_CODEC, recipe -> recipe.pattern,
            ItemStackTemplate.STREAM_CODEC, recipe -> recipe.result,
            ByteBufCodecs.VAR_INT, recipe -> recipe.energyCost,
            ByteBufCodecs.VAR_INT, recipe -> recipe.craftingTime,
            (pattern, result, energy, time) -> new FabricatorShapedRecipe(
                pattern,
                result,
                energy != null ? energy : DEFAULT_ENERGY_COST,
                time != null ? time : DEFAULT_CRAFTING_TIME
            )
        );

    @Override
    public boolean matches(FabricatorRecipeInput input, Level level) {
        return this.pattern.matches(input.asCraftingInput());
    }

    @Override
    public ItemStack assemble(FabricatorRecipeInput input) {
        return this.result.create();
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.createFromOptionals(this.pattern.ingredients());
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }

    @Override
    public RecipeSerializer<? extends Recipe<FabricatorRecipeInput>> getSerializer() {
        return ModRecipes.FABRICATOR_SERIALIZER.get();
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
