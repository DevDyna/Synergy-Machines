package com.synergy.machines.init.builders.framework.recipe.generator;

import java.util.*;

import com.synergy.machines.api.MachineType;
import com.synergy.machines.api.machine.*;
import com.synergy.machines.api.machine.recipe.BaseMachineRecipeBuilder;
import com.synergy.machines.api.machine.recipe.BaseMachineRecipeType;
import com.synergy.machines.init.types.zMachines;

import net.minecraft.advancements.Criterion;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import com.devdyna.cakesticklib.api.recipe.recipeBuilder.*;
import com.devdyna.cakesticklib.api.utils.x;

public class FrameGenRecipeBuilder extends BaseMachineRecipeBuilder<FrameGenRecipeBuilder>
        implements ItemAttach.Input.ItemCounted<FrameGenRecipeBuilder>,
        ItemAttach.Output.SimpleOutputItem<FrameGenRecipeBuilder>,
        FluidAttach.Input.DoubleSizedFluid<FrameGenRecipeBuilder> {

    private SizedFluidIngredient left;
    private SizedFluidIngredient right;
    private SizedIngredient catalyst;
    private ItemStackTemplate output;

    private FrameGenRecipeBuilder(HolderLookup.Provider p) {
        super(p);
        this.criteria = new LinkedHashMap<String, Criterion<?>>();
        this.energy = 10;
        this.ticks = 20;
    }

    public static FrameGenRecipeBuilder of(HolderLookup.Provider p) {
        return new FrameGenRecipeBuilder(p);
    }

    @Override
    public Recipe<?> createRecipe() {
        return new FrameGenRecipeType(ticks, energy, left, right, catalyst, output);
    }

    @Override
    public MachineType<? extends BaseMachineBlock, ? extends BaseMachineBE, ? extends BaseMachineMenu, ? extends BaseMachineRecipeType<? extends RecipeInput>> getMachine() {
        return zMachines.FRAMEWORK;
    }

    @Override
    public FrameGenRecipeBuilder getBuilder() {
        return this;
    }

    @Override
    public FrameGenRecipeBuilder output(ItemStackTemplate output) {
        this.output = output;
        return getBuilder();

    }

    @Override
    public String defineID() {
        return x.name(output) + (catalyst != null ? ("_from_" + x.name(catalyst)) : "");
    }

    @Override
    public FrameGenRecipeBuilder fluids(SizedFluidIngredient l, SizedFluidIngredient r) {
        this.left = l;
        this.right = r;
        return getBuilder();
    }

    @Override
    public FrameGenRecipeBuilder input(SizedIngredient catalyst) {
        this.catalyst = catalyst;
        return getBuilder();
    }

}