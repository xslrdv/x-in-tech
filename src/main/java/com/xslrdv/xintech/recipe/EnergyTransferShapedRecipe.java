package com.xslrdv.xintech.recipe;

import com.xslrdv.xintech.item.EnergyCellItem;
import com.xslrdv.xintech.item.FabricatorItem;
import com.xslrdv.xintech.registry.ModRecipes;

import java.util.List;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.Level;

public record EnergyTransferShapedRecipe(ShapedRecipePattern pattern, ItemStackTemplate result)
    implements CraftingRecipe {

    public static final MapCodec<EnergyTransferShapedRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
        ShapedRecipePattern.MAP_CODEC.forGetter(recipe -> recipe.pattern),
        ItemStackTemplate.CODEC.fieldOf("result").forGetter(recipe -> recipe.result)
    ).apply(inst, EnergyTransferShapedRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, EnergyTransferShapedRecipe> STREAM_CODEC =
        StreamCodec.composite(
            ShapedRecipePattern.STREAM_CODEC, recipe -> recipe.pattern,
            ItemStackTemplate.STREAM_CODEC, recipe -> recipe.result,
            EnergyTransferShapedRecipe::new
        );

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return this.pattern.matches(input);
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        ItemStack stack = this.result.create();

        for (int i = 0; i < input.size(); i++) {
            ItemStack ingredient = input.getItem(i);
            if (ingredient.getItem() instanceof EnergyCellItem) {
                int energy = EnergyCellItem.getStoredEnergy(ingredient);
                if (stack.getItem() instanceof FabricatorItem) {
                    FabricatorItem.setStoredEnergy(stack, energy);
                }
                break;
            }
        }

        return stack;
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.createFromOptionals(this.pattern.ingredients());
    }

    @Override
    public CraftingBookCategory category() {
        return CraftingBookCategory.MISC;
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }

    @Override
    public RecipeSerializer<? extends CraftingRecipe> getSerializer() {
        return ModRecipes.ENERGY_TRANSFER_SHAPED.get();
    }

    @Override
    public RecipeType<CraftingRecipe> getType() {
        return RecipeType.CRAFTING;
    }

    @Override
    public String group() {
        return "";
    }

    @Override
    public boolean showNotification() {
        return true;
    }

    @Override
    public List<RecipeDisplay> display() {
        return List.of(
            new ShapedCraftingRecipeDisplay(
                this.pattern.width(),
                this.pattern.height(),
                this.pattern.ingredients().stream()
                    .map(opt -> opt.isPresent() ? opt.get().display() : SlotDisplay.Empty.INSTANCE)
                    .toList(),
                new SlotDisplay.ItemStackSlotDisplay(this.result),
                new SlotDisplay.ItemSlotDisplay(Items.CRAFTING_TABLE)
            )
        );
    }
}
