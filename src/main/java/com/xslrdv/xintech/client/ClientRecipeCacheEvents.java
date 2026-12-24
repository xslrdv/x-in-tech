package com.xslrdv.xintech.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.recipe.FabricatorShapedRecipe;
import com.xslrdv.xintech.recipe.FabricatorShapelessRecipe;
import com.xslrdv.xintech.registry.ModRecipes;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;

@EventBusSubscriber(modid = XInTech.MODID, value = Dist.CLIENT)
public class ClientRecipeCacheEvents {
    private static List<RecipeEntry> miniSynthesizerRecipes = List.of();

    @SubscribeEvent
    public static void onRecipesReceived(RecipesReceivedEvent event) {
        RecipeMap recipeMap = event.getRecipeMap();
        List<RecipeEntry> list = new ArrayList<>();

        for (RecipeHolder<?> holder : recipeMap.byType(ModRecipes.FABRICATOR_TYPE.get())) {
            if (holder.value() instanceof FabricatorShapedRecipe shaped) {
                ShapedRecipePattern pattern = shaped.pattern();
                List<List<ItemStack>> grid = new ArrayList<>(Collections.nCopies(9, List.of()));
                List<Optional<Ingredient>> ingredients = pattern.ingredients();

                int width = pattern.width();
                int height = pattern.height();
                int offsetX = (3 - width) / 2;
                int offsetY = (3 - height) / 2;

                for (int y = 0; y < height && y < 3; y++) {
                    for (int x = 0; x < width && x < 3; x++) {
                        int patternIndex = y * width + x;
                        int gridIndex = (y + offsetY) * 3 + (x + offsetX);

                        Optional<Ingredient> opt = ingredients.get(patternIndex);
                        if (opt.isPresent()) {
                            List<ItemStack> variants = opt.get().getValues().stream()
                                .map(ItemStack::new)
                                .toList();
                            if (!variants.isEmpty()) {
                                grid.set(gridIndex, variants);
                            }
                        }
                    }
                }

                list.add(new RecipeEntry(holder.id().identifier(), grid, shaped.result().create(), shaped.energyCost(), shaped.craftingTime(), false));
            } else if (holder.value() instanceof FabricatorShapelessRecipe shapeless) {
                List<List<ItemStack>> grid = new ArrayList<>(Collections.nCopies(9, List.of()));
                List<Ingredient> ingredients = shapeless.ingredients();

                for (int i = 0; i < ingredients.size() && i < 9; i++) {
                    List<ItemStack> variants = ingredients.get(i).getValues().stream()
                        .map(ItemStack::new)
                        .toList();
                    if (!variants.isEmpty()) {
                        grid.set(i, variants);
                    }
                }

                list.add(new RecipeEntry(holder.id().identifier(), grid, shapeless.result().create(), shapeless.energyCost(), shapeless.craftingTime(), true));
            }
        }

        miniSynthesizerRecipes = List.copyOf(list);
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        miniSynthesizerRecipes = List.of();
    }

    public static List<RecipeEntry> getMiniSynthesizerRecipes() {
        return miniSynthesizerRecipes;
    }

    
    public record RecipeEntry(
        Identifier id,
        List<List<ItemStack>> inputs,
        ItemStack output,
        int energyCost,
        int craftingTime,
        boolean shapeless
    ) {}

}
