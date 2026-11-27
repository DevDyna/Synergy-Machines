package com.synergy.machines.compat.jei.categories;

import com.devdyna.cakesticklib.CakeStickLib;
import com.devdyna.cakesticklib.api.compat.jei.JEIFluidTankHelper;
import com.devdyna.cakesticklib.api.primitive.Size;
import com.devdyna.cakesticklib.api.utils.x;
import com.synergy.machines.api.MachineType;
import com.synergy.machines.compat.jei.categories.api.BaseMachineRecipeCategory;
import com.synergy.machines.init.builders.caster.recipe.CasterRecipeType;
import com.synergy.machines.init.types.zMachines;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

public class CasterCategory extends BaseMachineRecipeCategory<CasterRecipeType> {

        public CasterCategory(IGuiHelper h) {
                super(h);
        }

        public static final IRecipeType<RecipeHolder<CasterRecipeType>> TYPE = IRecipeType
                        .create(zMachines.CASTING_FACTORY.recipe().getType());

        @Override
        public IRecipeType<RecipeHolder<CasterRecipeType>> getRecipeType() {
                return TYPE;
        }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, CasterRecipeType recipe, IFocusGroup focuses) {

                if (recipe.getMold() != null && !x.getItemStacksFromIngredient(recipe.getMold()).isEmpty()) {
                        var item = builder.addInputSlot(2 + 21, 5)
                                        .addItemStacks(x.getItemStacksFromIngredient(recipe.getMold()));

                        if (!recipe.consumeCatalyst())
                                item.addRichTooltipCallback(
                                                (v, t) -> t.add(Component.translatable(
                                                                CakeStickLib.MODULE_ID + ".ui.dont_consume")));
                }

                builder.addOutputSlot(81 + 21, 5).add(recipe.getOutput());

                JEIFluidTankHelper.of()
                                .fluid(recipe.getFluid())
                                .offset(3, 21)
                                .build((x, y) -> builder.addInputSlot(x, y));

        }

        @Override
        public Size tickPos(CasterRecipeType recipe) {
                return Size.of(24 + 21, -2);
        }

        @Override
        public Size getRecipeArrowXY() {
                return Size.of(29 + 21, 6);
        }

        @Override
        public Size setXY() {
                return Size.of(124, 28);
        }

        @Override
        public MachineType<? extends Block, ? extends BlockEntity, ? extends AbstractContainerMenu, ? extends Recipe<?>> getMachine() {
                return zMachines.CASTING_FACTORY;
        }

}
