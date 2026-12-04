package com.synergy.machines.init.builders.alloy_smelter;

import java.util.List;
import java.util.Optional;

import javax.annotation.Nullable;

import com.synergy.machines.api.machine.BaseMachineBE;
import com.synergy.machines.api.recipeinputs.BiItemInput;
import com.synergy.machines.init.builders.alloy_smelter.recipe.AlloySmelterRecipeType;
import com.synergy.machines.init.types.zMachines;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.transfer.item.ItemResource;

public class AlloySmelterBE extends BaseMachineBE {

    public static final int INPUT_SLOT = 4;
    public static final int OUTPUT_SLOT = 5;
    public static final int SECONDARY_INPUT = 6;

    public AlloySmelterBE(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
    }

    @Override
    public int getMachineSlots() {
        return 7;
    }

    public AlloySmelterBE(BlockPos pos, BlockState blockState) {
        this(zMachines.ALLOY_SMELTER.blockentity().get(), pos, blockState);
    }

    @Override
    @Nullable
    public AbstractContainerMenu createMenu(int i, Inventory inventory, Player player) {
        return new AlloySmelterMenu(i, inventory, this, getContainerData());
    }

    @Override
    public List<Integer> getInputSlotIndex() {
        return List.of(INPUT_SLOT, SECONDARY_INPUT);
    }

    public ItemStack getOutput() {
        return getStackInSlot(OUTPUT_SLOT);
    }

    @Override
    public List<Integer> getOutputSlotIndex() {
        return List.of(OUTPUT_SLOT);
    }

    public int getInput() {
        return invertedRecipe
                ? INPUT_SLOT
                : SECONDARY_INPUT;
    }

    public int getSecondaryInput() {
        return invertedRecipe
                ? SECONDARY_INPUT
                : INPUT_SLOT;
    }

    Optional<RecipeHolder<AlloySmelterRecipeType>> saved_recipe = Optional.empty();
    boolean invertedRecipe = false;

    @Override
    public boolean init() {

        if (getStackInSlot(INPUT_SLOT).isEmpty() || getStackInSlot(SECONDARY_INPUT).isEmpty())
            return cancel();

        enableProgress();

        saved_recipe = getRecipes(level, zMachines.ALLOY_SMELTER,
                new BiItemInput(getStackInSlot(getInput()), getStackInSlot(getSecondaryInput())));

        if (saved_recipe.isEmpty()) {
            invertedRecipe = !invertedRecipe;
            return cancel();
        }

        var recipe = saved_recipe.get().value();

        if (!checkSlot(getStackInSlot(OUTPUT_SLOT), recipe.getOutputItem().create()))
            return cancel();

        if (!calculateAndConsumeFE(recipe.getEnergy()))
            return cancel();

        update(true);

        setMaxProgress(calculateMaxProgress(recipe.getTime()));

        return true;
    }

    @Override
    public void result() {

        var recipe = saved_recipe.get().value();

        updateResource(ItemResource.of(recipe.getOutputItem()), OUTPUT_SLOT,
                recipe.getOutputItem().count(), false);

        updateResource(getItemStorage().getResource(getInput()), getInput(),
                recipe.getLeftItem().count(), true);

        updateResource(getItemStorage().getResource(getSecondaryInput()), getSecondaryInput(),
                recipe.getRightItem().count(), true);

    }

}
