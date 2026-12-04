package com.synergy.machines.compat.jei.categories;

import static com.synergy.machines.Main.MODULE_ID;

import com.devdyna.cakesticklib.api.compat.jei.JEIFluidTankHelper;
import com.devdyna.cakesticklib.api.primitive.Size;
import com.devdyna.cakesticklib.api.utils.x;
import com.synergy.machines.api.MachineType;
import com.synergy.machines.compat.jei.categories.api.BaseMachineRecipeCategory;
import com.synergy.machines.init.builders.framework.recipe.generator.FrameGenRecipeType;
import com.synergy.machines.init.types.zMachines;
import com.synergy.machines.init.types.zRecipeTypes;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

public class FrameworkGenCategory extends BaseMachineRecipeCategory<FrameGenRecipeType> {

    public FrameworkGenCategory(IGuiHelper h) {
        super(h);
    }

    public static final IRecipeType<RecipeHolder<FrameGenRecipeType>> TYPE = IRecipeType
            .create(zRecipeTypes.FRAMEWORK_GENERATOR.getType());

    @Override
    public IRecipeType<RecipeHolder<FrameGenRecipeType>> getRecipeType() {
        return TYPE;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, FrameGenRecipeType recipe, IFocusGroup focuses) {

        JEIFluidTankHelper.of().fluid(recipe.getFluidLeft())
                .offset(2, 18)
                .build((x, y) -> builder.addInputSlot(x, y));

        JEIFluidTankHelper.of().fluid(recipe.getFluidRight())
                .offset(2, 40)
                .build((x, y) -> builder.addInputSlot(x, y));

        if (recipe.getCatalyst() != null)
            builder.addInputSlot(24, 13).addItemStacks(x.getItemStacksFromIngredient(recipe.getCatalyst())).setStandardSlotBackground();

        builder.addOutputSlot(82, 17 - 4).add(recipe.getOutput());

    }

    @Override
    public Size tickPos(FrameGenRecipeType recipe) {
        return Size.of(44, 34);
    }

    @Override
    public Size setXY() {
        return Size.of(104, 42);
    }

    @Override
    public MachineType<? extends Block, ? extends BlockEntity, ? extends AbstractContainerMenu, ? extends Recipe<?>> getMachine() {
        return zMachines.FRAMEWORK;
    }

    @Override
    public Size getRecipeArrowXY() {
        return Size.of(24 + 19, 17 - 4);
    }

    @Override
    public Identifier setBackGround() {
        return x.rl(MODULE_ID, "textures/gui/jei/" + getMachine().id() + "_gen.png");
    }

    @Override
    public String getTraslationKey() {
        return MODULE_ID + ".jei." + getMachine().id() + ".gen";
    }

}
