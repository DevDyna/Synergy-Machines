package com.synergy.machines.init.builders.alloy_smelter.recipe;

import java.util.LinkedHashMap;
import com.synergy.machines.api.MachineType;
import com.synergy.machines.api.machine.*;
import com.synergy.machines.api.machine.recipe.BaseMachineRecipeBuilder;
import com.synergy.machines.api.machine.recipe.BaseMachineRecipeType;
import com.synergy.machines.init.types.zMachines;
import com.devdyna.cakesticklib.api.recipe.recipeBuilder.*;
import com.devdyna.cakesticklib.api.utils.x;

import net.minecraft.advancements.Criterion;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

public class AlloySmelterRecipeBuilder extends BaseMachineRecipeBuilder<AlloySmelterRecipeBuilder>
        implements ItemAttach.Input.DoubleItemCounted<AlloySmelterRecipeBuilder>,
        ItemAttach.Output.SimpleOutputItem<AlloySmelterRecipeBuilder> {

    private SizedIngredient right;
    private SizedIngredient left;
    private ItemStackTemplate output;

    private AlloySmelterRecipeBuilder(HolderLookup.Provider p) {
        super(p);
        this.criteria = new LinkedHashMap<String, Criterion<?>>();
    }

    public static AlloySmelterRecipeBuilder of(HolderLookup.Provider p) {
        return new AlloySmelterRecipeBuilder(p);
    }

    @Override
    public Recipe<?> createRecipe() {
        return new AlloySmelterRecipeType(ticks, energy, right, left, output);
    }

    @Override
    public MachineType<? extends BaseMachineBlock, ? extends BaseMachineBE, ? extends BaseMachineMenu, ? extends BaseMachineRecipeType<? extends RecipeInput>> getMachine() {
        return zMachines.ALLOY_SMELTER;
    }

    @Override
    public AlloySmelterRecipeBuilder getBuilder() {
        return this;
    }

    @Override
    public AlloySmelterRecipeBuilder output(ItemStackTemplate output) {
        this.output = output;
        return getBuilder();
    }

    @Override
    public AlloySmelterRecipeBuilder inputs(SizedIngredient right, SizedIngredient left) {
        this.right = right;
        this.left = left;
        return getBuilder();
    }

    @Override
    public String defineID() {
        return x.name(output) + "_from_" + x.name(right) + x.name(left);
    }

}
