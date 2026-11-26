package com.synergy.machines.init.types;

import static com.synergy.machines.Main.MODULE_ID;

import com.synergy.machines.api.RecipeRegister;
import com.synergy.machines.init.builders.framework.recipe.generator.FrameGenRecipeType;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public class zRecipeTypes {

    public static void register(IEventBus bus) {
        SERIALIZERS.register(bus);
        TYPES.register(bus);
    }

    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister
            .create(Registries.RECIPE_SERIALIZER, MODULE_ID);
    public static final DeferredRegister<RecipeType<?>> TYPES = DeferredRegister.create(Registries.RECIPE_TYPE,
            MODULE_ID);

    public static final RecipeRegister<FrameGenRecipeType> FRAMEWORK_GENERATOR = RecipeRegister.of("framework_generator", FrameGenRecipeType::serializer);

}
