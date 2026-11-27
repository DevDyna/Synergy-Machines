package com.synergy.machines.compat.jei.categories;

import com.devdyna.cakesticklib.api.primitive.Size;
import com.devdyna.cakesticklib.api.utils.x;
import com.synergy.machines.api.MachineType;
import com.synergy.machines.compat.jei.categories.api.BaseMachineRecipeCategory;
import com.synergy.machines.init.builders.macerator.recipe.MaceratorRecipeType;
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

public class MaceratorCategory extends BaseMachineRecipeCategory<MaceratorRecipeType> {

        public MaceratorCategory(IGuiHelper h) {
                super(h);
        }

        public static final IRecipeType<RecipeHolder<MaceratorRecipeType>> TYPE = IRecipeType
                        .create(zMachines.MACERATOR.recipe().getType());

        @Override
        public IRecipeType<RecipeHolder<MaceratorRecipeType>> getRecipeType() {
                return TYPE;
        }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, MaceratorRecipeType recipe, IFocusGroup focuses) {

                builder.addInputSlot(2, 14).addItemStacks(x.getItemStacksFromIngredient(recipe.getInput()));

                if (recipe.getOutput() != null)
                        builder.addOutputSlot(74, 6).add(recipe.getOutput());

                if (recipe.getSecondaryOutput() != null)
                        builder.addOutputSlot(74, 31).add(recipe.getSecondaryOutput().item());

        }

        @Override
        public void draw(MaceratorRecipeType recipe, IRecipeSlotsView recipeSlotsView, GuiGraphicsExtractor guiGraphics,
                        double mouseX, double mouseY) {
                super.draw(recipe, recipeSlotsView, guiGraphics, mouseX, mouseY);

                if (recipe.getSecondaryOutput() != null)
                        renderChanceText(guiGraphics, recipe.getSecondaryOutput().chance(), 60, 36);
        }

        @Override
        public Size tickPos(MaceratorRecipeType recipe) {
                return Size.of(22, 2);
        }

        @Override
        public Size getRecipeArrowXY() {
                return Size.of(29, 15);
        }

        @Override
        public Size setXY() {
                return Size.of(96, 49);
        }

        @Override
        public MachineType<? extends Block, ? extends BlockEntity, ? extends AbstractContainerMenu, ? extends Recipe<?>> getMachine() {
                return zMachines.MACERATOR;
        }

}
