package com.synergy.machines.compat.jei.categories;

import com.devdyna.cakesticklib.api.compat.jei.JEIFluidTankHelper;
import com.devdyna.cakesticklib.api.primitive.Size;
import com.devdyna.cakesticklib.api.utils.x;
import com.synergy.machines.api.MachineType;
import com.synergy.machines.compat.jei.categories.api.BaseMachineRecipeCategory;
import com.synergy.machines.init.builders.melter.recipe.MelterRecipeType;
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

public class MelterCategory extends BaseMachineRecipeCategory<MelterRecipeType> {

        public MelterCategory(IGuiHelper h) {
                super(h);
        }

        public static final IRecipeType<RecipeHolder<MelterRecipeType>> TYPE = IRecipeType
                        .create(zMachines.ELECTRIC_MELTER.recipe().getType());

        @Override
        public IRecipeType<RecipeHolder<MelterRecipeType>> getRecipeType() {
                return TYPE;
        }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, MelterRecipeType recipe, IFocusGroup focuses) {

                builder.addInputSlot(2, 5).addItemStacks(x.getItemStacksFromIngredient(recipe.getInput()));

                JEIFluidTankHelper.of()
                                .fluid(recipe.getFluid().create())
                                .offset(74, 21)
                                .build((x, y) -> builder.addOutputSlot(x, y));

        }

        @Override
        public Size tickPos(MelterRecipeType recipe) {
                return Size.of(24, -2);
        }

        @Override
        public Size getRecipeArrowXY() {
                return Size.of(29, 6);
        }

        @Override
        public Size setXY() {
                return Size.of(96, 28);
        }

        @Override
        public MachineType<? extends Block, ? extends BlockEntity, ? extends AbstractContainerMenu, ? extends Recipe<?>> getMachine() {
                return zMachines.ELECTRIC_MELTER;
        }

}
