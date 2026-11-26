package com.synergy.machines.api.machine.recipe.recipe_input;

import java.util.List;

import com.devdyna.cakesticklib.api.recipe.recipeInput.handler.TypeInputHandler;
import com.devdyna.cakesticklib.api.utils.x;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

//TODO move to api

//TODO API : FluidResources and ItemResources as input params
public record dualwithItem(FluidStack left, FluidStack right, ItemStack item) implements TypeInputHandler {

    public static dualwithItem of(FluidStack l, FluidStack r, ItemStack b) {
        return new dualwithItem(l, r, b);
    }

    public static dualwithItem of(Fluid l, FluidStack r, ItemStack b) {
        return of(x.fluid(l), r, b);
    }

    public static dualwithItem of(Fluid l, FluidStack r, ItemLike b) {
        return of(l, r, x.item(b));
    }

    public static dualwithItem of(FluidStack l, Fluid r, ItemStack b) {
        return of(l, x.fluid(r), b);
    }

    public static dualwithItem of(FluidStack l, Fluid r, ItemLike b) {
        return of(l, r, x.item(b));
    }

    public static dualwithItem of(FluidStack l, FluidStack r, ItemLike b) {
        return of(l, r, x.item(b));
    }

    @Override
    public ItemStack getItem(int s) {
        return List.of(left.getFluidType().getBucket(left), right.getFluidType().getBucket(right), item).get(s);
    }

    @Override
    public int size() {
        return 3;
    }

    @Override
    public List<Integer> getFluidIndexes() {
        return List.of(0, 1);
    }

    @Override
    public List<Integer> getItemIndexes() {
        return List.of(2);
    }

}
