package com.synergy.machines.init.builders.rock_crusher.recipe;

import java.util.*;

import com.synergy.machines.api.MachineType;
import com.synergy.machines.api.machine.*;
import com.synergy.machines.api.machine.recipe.BaseMachineRecipeBuilder;
import com.synergy.machines.api.machine.recipe.BaseMachineRecipeType;
import com.synergy.machines.init.types.zMachines;

import net.minecraft.advancements.Criterion;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.registries.DeferredHolder;

import com.devdyna.cakesticklib.api.recipe.recipeBuilder.*;
import com.devdyna.cakesticklib.api.recipe.recipeOutput.ChanceOutput;
import com.devdyna.cakesticklib.api.utils.x;

public class RockCrusherRecipeBuilder extends BaseMachineRecipeBuilder<RockCrusherRecipeBuilder>
        implements FluidAttach.Input.SizedFluid<RockCrusherRecipeBuilder>,
        ItemAttach.Input.ItemCounted<RockCrusherRecipeBuilder> {

    private List<ChanceOutput.Item> result;
    private SizedFluidIngredient fluid;
    private SizedIngredient input;

    private RockCrusherRecipeBuilder(HolderLookup.Provider p) {
        super(p);
        this.energy = 1500;
        this.ticks = 120;
        this.criteria = new LinkedHashMap<String, Criterion<?>>();
        this.result = new ArrayList<>(9);
    }

    public static RockCrusherRecipeBuilder of(HolderLookup.Provider p) {
        return new RockCrusherRecipeBuilder(p);
    }

    @Override
    public Recipe<?> createRecipe() {
        return new RockCrusherRecipeType(ticks, energy, fluid, input, result);
    }

    @Override
    public MachineType<? extends BaseMachineBlock, ? extends BaseMachineBE, ? extends BaseMachineMenu, ? extends BaseMachineRecipeType<? extends RecipeInput>> getMachine() {
        return zMachines.ROCK_CRUSHER;
    }

    @Override
    public RockCrusherRecipeBuilder getBuilder() {
        return this;
    }

    @Override
    public RockCrusherRecipeBuilder fluid(SizedFluidIngredient fluid) {
        this.fluid = fluid;
        return getBuilder();
    }

    public RockCrusherRecipeBuilder addResult(ItemStackTemplate item, float chance) {
        if (this.result.size() < 9)
            this.result.add(ChanceOutput.Item.of(item, chance));
        return this;
    }

    public RockCrusherRecipeBuilder addResult(Item item, float chance) {
        return addResult(x.itemTemplate(item), chance);
    }

    public RockCrusherRecipeBuilder addResult(DeferredHolder<Item, Item> item, float chance) {
        return addResult(item.get(), chance);
    }

    public RockCrusherRecipeBuilder addResult(Item item, int count, float chance) {
        return addResult(x.itemTemplate(item, count), chance);
    }

    public RockCrusherRecipeBuilder addResult(DeferredHolder<Item, Item> item, int count, float chance) {
        return addResult(item.get(), count, chance);
    }

    @Override
    public RockCrusherRecipeBuilder input(SizedIngredient input) {
        this.input = input;
        return getBuilder();
    }

    @Override
    public String defineID() {
        return x.name(input);
    }

}
