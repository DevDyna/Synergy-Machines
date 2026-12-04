package com.synergy.machines.compat.jei.categories;

import static com.synergy.machines.Main.MODULE_ID;

import java.util.List;

import com.devdyna.cakesticklib.api.primitive.Size;
import com.devdyna.cakesticklib.api.utils.x;
import com.devdyna.cakesticklib.setup.mixin.SingleItemRecipeMixin;
import com.synergy.machines.Config;
import com.synergy.machines.api.MachineType;
import com.synergy.machines.compat.jei.categories.api.BaseMachineRecipeCategory;
import com.synergy.machines.init.builders.furnace.ElectricFurnaceBE;
import com.synergy.machines.init.builders.furnace.recipe.ElectricFurnaceRecipeType;
import com.synergy.machines.init.types.zMachines;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

public class ElectricFurnaceCategory extends BaseMachineRecipeCategory<ElectricFurnaceRecipeType> {

        public ElectricFurnaceCategory(IGuiHelper h) {
                super(h);
        }

        public static final IRecipeType<RecipeHolder<ElectricFurnaceRecipeType>> TYPE = IRecipeType
                        .create(zMachines.ELECTRIC_FURNACE.recipe().getType());

        @Override
        public IRecipeType<RecipeHolder<ElectricFurnaceRecipeType>> getRecipeType() {
                return TYPE;
        }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, ElectricFurnaceRecipeType recipe, IFocusGroup focuses) {

                builder.addInputSlot(2, 5).addItemStacks(x.getItemStacksFromIngredient(recipe.getInput()));
                builder.addOutputSlot(74, 6).add(recipe.getOutput());

        }

        @Override
        public Size tickPos(ElectricFurnaceRecipeType recipe) {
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
                return zMachines.ELECTRIC_FURNACE;
        }

        public static List<RecipeHolder<ElectricFurnaceRecipeType>> fromSmelting(List<RecipeHolder<SmeltingRecipe>> h) {
                return h.stream()
                                .map(s -> new RecipeHolder<ElectricFurnaceRecipeType>(
                                                ResourceKey.create(Registries.RECIPE, x.rl(
                                                                MODULE_ID,
                                                                zMachines.ELECTRIC_FURNACE.id()
                                                                                + "_generated_"
                                                                                + s.id().identifier()
                                                                                                .getPath()
                                                                                                .replace("/",
                                                                                                                ""))),
                                                ElectricFurnaceRecipeType.of(
                                                                ElectricFurnaceBE
                                                                                .getCalculatedDelay(
                                                                                                s.value().cookingTime(),
                                                                                                Config.ElectricFurnace.DISABLE_VANILLA_TICK_REDUCER
                                                                                                                .get(),
                                                                                                Config.ElectricFurnace.VANILLA_MIN_TICK_DELAY
                                                                                                                .get(),
                                                                                                Config.ElectricFurnace.VANILLA_PERCENTUAGE_TICK_DELAY
                                                                                                                .get()),
                                                                Config.ElectricFurnace.VANILLA_FE_COST
                                                                                .get(),
                                                                x.itemSized(s.value().input()),
                                                                ((SingleItemRecipeMixin) s
                                                                                .value())
                                                                                .getResult())))
                                .toList();

        }

}
