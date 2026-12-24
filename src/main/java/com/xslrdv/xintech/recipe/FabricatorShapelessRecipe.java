package com.xslrdv.xintech.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.xslrdv.xintech.registry.ModRecipes;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.util.RecipeMatcher;

import java.util.ArrayList;
import java.util.List;

public record FabricatorShapelessRecipe(List<Ingredient> ingredients, ItemStackTemplate result, int energyCost, int craftingTime) 
    implements FabricatorRecipe {

    public FabricatorShapelessRecipe {
        energyCost = Math.max(0, energyCost);
        craftingTime = Math.max(1, craftingTime);
    }

    public static final MapCodec<FabricatorShapelessRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
        Ingredient.CODEC.listOf(1, 9).fieldOf("ingredients").forGetter(recipe -> recipe.ingredients),
        ItemStackTemplate.CODEC.fieldOf("result").forGetter(recipe -> recipe.result),
        Codec.intRange(0, Integer.MAX_VALUE).optionalFieldOf("energy", DEFAULT_ENERGY_COST).forGetter(recipe -> recipe.energyCost),
        Codec.intRange(0, Integer.MAX_VALUE).optionalFieldOf("time", DEFAULT_CRAFTING_TIME).forGetter(recipe -> recipe.craftingTime)
    ).apply(inst, (ingredients, result, energy, time) -> new FabricatorShapelessRecipe(
        ingredients,
        result,
        energy != null ? energy : DEFAULT_ENERGY_COST,
        time != null ? time : DEFAULT_CRAFTING_TIME
    )));

    public static final StreamCodec<RegistryFriendlyByteBuf, FabricatorShapelessRecipe> STREAM_CODEC =
        StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()), recipe -> recipe.ingredients,
            ItemStackTemplate.STREAM_CODEC, recipe -> recipe.result,
            ByteBufCodecs.VAR_INT, recipe -> recipe.energyCost,
            ByteBufCodecs.VAR_INT, recipe -> recipe.craftingTime,
            (ingredients, result, energy, time) -> new FabricatorShapelessRecipe(
                ingredients,
                result,
                energy != null ? energy : DEFAULT_ENERGY_COST,
                time != null ? time : DEFAULT_CRAFTING_TIME
            )
        );

    @Override
    public boolean matches(FabricatorRecipeInput input, Level level) {
        List<ItemStack> nonEmpty = new ArrayList<>();
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (!stack.isEmpty()) {
                nonEmpty.add(stack);
            }
        }
        return nonEmpty.size() == this.ingredients.size()
            && RecipeMatcher.findMatches(nonEmpty, this.ingredients) != null;
    }

    @Override
    public ItemStack assemble(FabricatorRecipeInput input) {
        return this.result.create();
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.create(this.ingredients);
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }

    @Override
    public RecipeSerializer<? extends Recipe<FabricatorRecipeInput>> getSerializer() {
        return ModRecipes.FABRICATOR_SHAPELESS_SERIALIZER.get();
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
