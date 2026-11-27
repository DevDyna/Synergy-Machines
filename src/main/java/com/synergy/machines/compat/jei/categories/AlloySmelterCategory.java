package com.synergy.machines.compat.jei.categories;

import com.devdyna.cakesticklib.api.primitive.Size;
import com.devdyna.cakesticklib.api.utils.x;
import com.synergy.machines.api.MachineType;
import com.synergy.machines.compat.jei.categories.api.BaseMachineRecipeCategory;
import com.synergy.machines.init.builders.alloy_smelter.recipe.AlloySmelterRecipeType;
import com.synergy.machines.init.types.zMachines;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

public class AlloySmelterCategory extends BaseMachineRecipeCategory<AlloySmelterRecipeType> {

    public AlloySmelterCategory(IGuiHelper h) {
        super(h);
    }

    public static final IRecipeType<RecipeHolder<AlloySmelterRecipeType>> TYPE = IRecipeType
            .create(zMachines.ALLOY_SMELTER.recipe().getType());

    @Override
    public IRecipeType<RecipeHolder<AlloySmelterRecipeType>> getRecipeType() {
        return TYPE;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, AlloySmelterRecipeType recipe, IFocusGroup focuses) {

        builder.addInputSlot(2, 5).addItemStacks(x.getItemStacksFromIngredient(recipe.getLeftItem()));
        builder.addInputSlot(22, 5).addItemStacks(x.getItemStacksFromIngredient(recipe.getRightItem()));
        builder.addOutputSlot(87, 6).add(recipe.getOutputItem());

    }

    @Override
    public Size tickPos(AlloySmelterRecipeType recipe) {
        return Size.of(40, -2);
    }

    @Override
    public Size getRecipeArrowXY() {
        return Size.of(43-1, 6);
    }

    @Override
    public Size setXY() {
        return Size.of(109, 28);
    }

    @Override
    public MachineType<? extends Block, ? extends BlockEntity, ? extends AbstractContainerMenu, ? extends Recipe<?>> getMachine() {
        return zMachines.ALLOY_SMELTER;
    }

}
