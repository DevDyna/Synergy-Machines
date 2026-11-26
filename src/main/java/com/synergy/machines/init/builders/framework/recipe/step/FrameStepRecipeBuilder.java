package com.synergy.machines.init.builders.framework.recipe.step;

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
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import com.devdyna.cakesticklib.api.recipe.recipeBuilder.*;
import com.devdyna.cakesticklib.api.utils.x;

public class FrameStepRecipeBuilder extends BaseMachineRecipeBuilder<FrameStepRecipeBuilder>
        implements ItemAttach.Input.ItemCounted<FrameStepRecipeBuilder>,
        ItemAttach.Output.SimpleOutputItem<FrameStepRecipeBuilder> {

    private SizedIngredient machine;
    private SizedIngredient input;
    private ItemStackTemplate output;

    private FrameStepRecipeBuilder(HolderLookup.Provider p) {
        super(p);
        this.criteria = new LinkedHashMap<String, Criterion<?>>();
        this.energy = 10;
        this.ticks = 20;
    }

    public static FrameStepRecipeBuilder of(HolderLookup.Provider p) {
        return new FrameStepRecipeBuilder(p);
    }

    @Override
    public Recipe<?> createRecipe() {
        return new FrameStepRecipeType(ticks, energy, input, machine, output);
    }

    @Override
    public MachineType<? extends BaseMachineBlock, ? extends BaseMachineBE, ? extends BaseMachineMenu, ? extends BaseMachineRecipeType<? extends RecipeInput>> getMachine() {
        return zMachines.FRAMEWORK;
    }

    public FrameStepRecipeBuilder machine(
            MachineType<? extends BaseMachineBlock, ? extends BaseMachineBE, ? extends BaseMachineMenu, ? extends BaseMachineRecipeType<? extends RecipeInput>> machine) {
        return machine(machine.item().get(), 1);
    }

    public FrameStepRecipeBuilder machine(SizedIngredient machine) {
        this.machine = machine;
        return getBuilder();
    }

    public FrameStepRecipeBuilder machine(ItemLike machine) {
        return machine(x.itemSized(machine));
    }

    public FrameStepRecipeBuilder machine(ItemLike machine, int count) {
        return machine(x.itemSized(machine, count));
    }

    @Override
    public FrameStepRecipeBuilder getBuilder() {
        return this;
    }

    @Override
    public FrameStepRecipeBuilder output(ItemStackTemplate output) {
        this.output = output;
        return getBuilder();
    }

    @Override
    public FrameStepRecipeBuilder input(SizedIngredient input) {
        this.input = input;
        return getBuilder();
    }

    @Override
    public String defineID() {
        return "/step/"+x.name(output) + "_from_" + x.name(input);
    }

}