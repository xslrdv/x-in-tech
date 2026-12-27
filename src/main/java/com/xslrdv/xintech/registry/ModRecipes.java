package com.xslrdv.xintech.registry;

import com.xslrdv.xintech.XInTech;
import com.xslrdv.xintech.recipe.EnergyTransferShapedRecipe;
import com.xslrdv.xintech.recipe.FabricatorRecipe;
import com.xslrdv.xintech.recipe.FabricatorShapedRecipe;
import com.xslrdv.xintech.recipe.FabricatorShapelessRecipe;
import com.xslrdv.xintech.recipe.FabricatorShieldRepairRecipe;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModRecipes {
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
        DeferredRegister.create(Registries.RECIPE_TYPE, XInTech.MODID);

    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
        DeferredRegister.create(Registries.RECIPE_SERIALIZER, XInTech.MODID);

    public static final DeferredHolder<RecipeType<?>, RecipeType<FabricatorRecipe>> FABRICATOR_TYPE =
        RECIPE_TYPES.register(
            "fabricator",
            () -> RecipeType.simple(Identifier.fromNamespaceAndPath(XInTech.MODID, "fabricator"))
        );


    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<FabricatorShapedRecipe>> 
        FABRICATOR_SERIALIZER = RECIPE_SERIALIZERS.register(
            "fabricator_shaped",
            () -> new RecipeSerializer<>(
            FabricatorShapedRecipe.CODEC,FabricatorShapedRecipe.STREAM_CODEC)
        );

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<FabricatorShapelessRecipe>>
        FABRICATOR_SHAPELESS_SERIALIZER = RECIPE_SERIALIZERS.register(
            "fabricator_shapeless",
            () -> new RecipeSerializer<>(
                FabricatorShapelessRecipe.CODEC,
                FabricatorShapelessRecipe.STREAM_CODEC
            )
        );

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<EnergyTransferShapedRecipe>>
        ENERGY_TRANSFER_SHAPED = RECIPE_SERIALIZERS.register(
            "energy_transfer_shaped",
            () -> new RecipeSerializer<>(EnergyTransferShapedRecipe.CODEC, EnergyTransferShapedRecipe.STREAM_CODEC)
        );

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<FabricatorShieldRepairRecipe>> FABRICATOR_SHIELD_REPAIR_SERIALIZER =
        RECIPE_SERIALIZERS.register("fabricator_shield_repair", () -> new RecipeSerializer<>(
            FabricatorShieldRepairRecipe.CODEC,
            FabricatorShieldRepairRecipe.STREAM_CODEC
        ));

    public static void register(IEventBus eventBus) {
        RECIPE_TYPES.register(eventBus);
        RECIPE_SERIALIZERS.register(eventBus);
    }
}
