package com.synergy.machines.compat.jei.categories;

import static com.synergy.machines.Main.MODULE_ID;

import java.util.List;

import com.devdyna.cakesticklib.api.primitive.Size;
import com.devdyna.cakesticklib.api.utils.x;
import com.devdyna.cakesticklib.setup.mixin.SingleItemRecipeMixin;
import com.synergy.machines.Config;
import com.synergy.machines.api.MachineType;
import com.synergy.machines.compat.jei.categories.api.BaseMachineRecipeCategory;
import com.synergy.machines.init.builders.framework.recipe.step.FrameStepRecipeType;
import com.synergy.machines.init.builders.furnace.ElectricFurnaceBE;
import com.synergy.machines.init.types.zMachines;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

//TODO IMP : rework to make it a tree-style?
public class FrameworkStepCategory extends BaseMachineRecipeCategory<FrameStepRecipeType> {

    public FrameworkStepCategory(IGuiHelper h) {
        super(h);
    }

    public static final IRecipeType<RecipeHolder<FrameStepRecipeType>> TYPE = IRecipeType
            .create(zMachines.FRAMEWORK.recipe().getType());

    @Override
    public IRecipeType<RecipeHolder<FrameStepRecipeType>> getRecipeType() {
        return TYPE;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, FrameStepRecipeType recipe, IFocusGroup focuses) {

        builder.addInputSlot(2, 21).addItemStacks(x.getItemStacksFromIngredient(recipe.getInput()));
        builder.addSlot(RecipeIngredientRole.CRAFTING_STATION, 35, 2)
                .addItemStacks(x.getItemStacksFromIngredient(recipe.getCatalyst()));
        builder.addOutputSlot(74, 22).add(recipe.getOutput());

    }

    @Override
    public Size tickPos(FrameStepRecipeType recipe) {
        return Size.of(24, 40);
    }

    @Override
    public Size getRecipeArrowXY() {
        return Size.of(29, 22);
    }

    @Override
    public Size setXY() {
        return Size.of(96, 44);
    }

    @Override
    public MachineType<? extends Block, ? extends BlockEntity, ? extends AbstractContainerMenu, ? extends Recipe<?>> getMachine() {
        return zMachines.FRAMEWORK;
    }

    @Override
    public Identifier setBackGround() {
        return x.rl(MODULE_ID, "textures/gui/jei/" + getMachine().id() + "_step.png");
    }

    @Override
    public String getTraslationKey() {
        return MODULE_ID + ".jei." + getMachine().id() + ".step";
    }

    public static List<RecipeHolder<FrameStepRecipeType>> fromSmelting(List<RecipeHolder<SmeltingRecipe>> h) {
        return h.stream()
                .map(s -> new RecipeHolder<FrameStepRecipeType>(
                        ResourceKey.create(Registries.RECIPE, x.rl(
                                MODULE_ID,
                                zMachines.FRAMEWORK.id()
                                        + "_generated_"
                                        + s.id().identifier()
                                                .getPath()
                                                .replace("/",
                                                        ""))),
                        FrameStepRecipeType.of(
                                ElectricFurnaceBE
                                        .getCalculatedDelay(
                                                s.value().cookingTime(),
                                                Config.Framework.DISABLE_VANILLA_TICK_REDUCER
                                                        .get(),
                                                Config.Framework.VANILLA_MIN_TICK_DELAY
                                                        .get(),
                                                Config.Framework.VANILLA_PERCENTUAGE_TICK_DELAY
                                                        .get()),
                                Config.Framework.VANILLA_FE_COST
                                        .get(),
                                x.itemSized(s.value().input()),
                                x.itemSized(zMachines.ELECTRIC_FURNACE.item().get()), ((SingleItemRecipeMixin) s
                                        .value())
                                        .getResult())))
                .toList();

    }

}
