package com.synergy.machines.compat.jei.categories;

import com.devdyna.cakesticklib.api.compat.jei.JEIFluidTankHelper;
import com.devdyna.cakesticklib.api.primitive.Size;
import com.devdyna.cakesticklib.api.utils.x;
import com.synergy.machines.api.MachineType;
import com.synergy.machines.compat.jei.categories.api.BaseMachineRecipeCategory;
import com.synergy.machines.init.builders.extractor.recipe.ExtractorRecipeType;
import com.synergy.machines.init.types.zMachines;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

public class ExtractorCategory extends BaseMachineRecipeCategory<ExtractorRecipeType> {

        public ExtractorCategory(IGuiHelper h) {
                super(h);
        }

        public static final IRecipeType<RecipeHolder<ExtractorRecipeType>> TYPE = IRecipeType
                        .create(zMachines.EXTRACTOR.recipe().getType());

        @Override
        public IRecipeType<RecipeHolder<ExtractorRecipeType>> getRecipeType() {
                return TYPE;
        }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, ExtractorRecipeType recipe, IFocusGroup focuses) {

                builder.addInputSlot(2, 5).addItemStacks(x.getItemStacksFromIngredient(recipe.getInput()));
                if (recipe.getOutput() != null)
                        builder.addOutputSlot(81, 5).add(recipe.getOutput().item());

                if (recipe.getFluid() != null)
                        JEIFluidTankHelper.of()
                                        .fluid(recipe.getFluid().create())
                                        .offset(102, 21)
                                        .build((x, y) -> builder.addOutputSlot(x, y));

        }

        @Override
        public void draw(ExtractorRecipeType recipe, IRecipeSlotsView recipeSlotsView, GuiGraphicsExtractor guiGraphics,
                        double mouseX, double mouseY) {
                super.draw(recipe, recipeSlotsView, guiGraphics, mouseX, mouseY);

                if (recipe.getOutput() != null)
                        renderChanceText(guiGraphics, recipe.getOutput().chance(), 65, 10);

        }

        @Override
        public Size tickPos(ExtractorRecipeType recipe) {
                return Size.of(24, -2);
        }

        @Override
        public Size getRecipeArrowXY() {
                return Size.of(29, 6);
        }

        @Override
        public Size setXY() {
                return Size.of(124, 28);
        }

        @Override
        public MachineType<? extends Block, ? extends BlockEntity, ? extends AbstractContainerMenu, ? extends Recipe<?>> getMachine() {
                return zMachines.EXTRACTOR;
        }

}
