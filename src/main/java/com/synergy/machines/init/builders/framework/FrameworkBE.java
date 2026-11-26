package com.synergy.machines.init.builders.framework;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;

import com.devdyna.cakesticklib.api.aspect.logic.ResourceRestricted;
import com.devdyna.cakesticklib.api.primitive.Ticker;
import com.devdyna.cakesticklib.api.recipe.recipeInput.ItemInput;
import com.devdyna.cakesticklib.api.utils.FluidUtils;
import com.devdyna.cakesticklib.setup.registry.LibHandlers;
import com.synergy.machines.api.machine.BaseMachineBE;
import com.synergy.machines.api.machine.BaseMachineMenu;
import com.synergy.machines.api.machine.recipe.recipe_input.dualwithItem;
import com.synergy.machines.init.types.zMachines;
import com.synergy.machines.init.types.zRecipeTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;

public class FrameworkBE extends BaseMachineBE implements ResourceRestricted.Fluid {

    public static final int INPUT_SLOT = 4;
    public static final int CATALYST_SLOT = 5;

    public static final int MACHINE_1 = 6;
    public static final int MACHINE_2 = 7;
    public static final int MACHINE_3 = 8;
    public static final int MACHINE_4 = 9;
    public static final int MACHINE_5 = 10;

    public static final int OUTPUT_1 = 11;
    public static final int OUTPUT_2 = 12;
    public static final int OUTPUT_3 = 13;
    public static final int OUTPUT_4 = 14;
    public static final int OUTPUT_5 = 15;

    public static final List<Integer> MACHINE_SLOTS = List.of(
            MACHINE_1, MACHINE_2, MACHINE_3,
            MACHINE_4, MACHINE_5);

    public static final List<Integer> OUTPUT_SLOTS = List.of(
            OUTPUT_1, OUTPUT_2, OUTPUT_3,
            OUTPUT_4, OUTPUT_5);

    public FrameworkBE(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
    }

    @Override
    public int getMachineSlots() {
        return 16;
    }

    public FrameworkBE(BlockPos pos, BlockState blockState) {
        this(zMachines.FRAMEWORK.blockentity().get(), pos, blockState);
    }

    @Override
    @Nullable
    public AbstractContainerMenu createMenu(int i, Inventory inventory, Player player) {
        return new FrameworkMenu(i, inventory, this, this.getContainerData());
    }

    public static final int EXTRA_DATA_SIZE = 2;

    public static final int FRAMEWORK_FLUID_DATA_SIZE = FLUID_DATA_SIZE * 2;

    @Override
    public ContainerData getContainerData() {
        return new ContainerData() {

            @Override
            public int getCount() {
                return ENERGY_DATA_SIZE + PROGRESS_DATA_SIZE + EXTRA_DATA_SIZE + FRAMEWORK_FLUID_DATA_SIZE;
            }

            @Override
            public int get(int i) {

                var fluid = ((ResourceRestricted.Fluid) FrameworkBE.this);

                return switch (i) {
                    case BaseMachineMenu.PROGRESS_INDEX -> getProgress();
                    case BaseMachineMenu.MAX_PROGRESS_INDEX -> getMaxProgress();
                    case BaseMachineMenu.STORED_ENERGY_INDEX -> getEnergyStorage().getAmountAsInt();
                    case BaseMachineMenu.MAX_ENERGY_INDEX -> getMaxEnergy();
                    case BaseMachineMenu.RECIPE_ENERGY_USAGE -> getEnergyUsage();

                    case 5 -> fluid.getFluidStorage().getAmountAsInt(0);
                    case 6 -> fluid.getTankCapacity();
                    case 7 -> FluidUtils.getFluidToID(fluid.getAsStack(0));

                    case 8 -> fluid.getFluidStorage().getAmountAsInt(1);
                    case 9 -> fluid.getTankCapacity();
                    case 10 -> FluidUtils.getFluidToID(fluid.getAsStack(1));

                    case FrameworkMenu.MAX_GEN_PROGRESS_INDEX -> getGen() == null ? 0 : getGen().max();
                    case FrameworkMenu.GEN_PROGRESS_INDEX -> getGen() == null ? 0 : getGen().value();

                    default -> 0;
                };

            }

            @Override
            public void set(int index, int value) {
            }
        };
    }

    public ItemStack getInput() {
        return getStackInSlot(INPUT_SLOT);
    }

    public ItemStack getCatalyst() {
        return getStackInSlot(CATALYST_SLOT);
    }

    @Override
    public List<Integer> getInputSlotIndex() {
        return List.of(INPUT_SLOT);
    }

    @Override
    public List<Integer> getOutputSlotIndex() {
        return OUTPUT_SLOTS;
    }

    // TODO config
    public static final int BASE_FE_COST = 100;
    public static final int BASE_TICK_DELAY = 40;

    private List<CachedRecipe> result = new ArrayList<>(Collections.nCopies(5, null));

    private record CachedRecipe(int source, int consume, ItemStackTemplate result) {

    }

    private Ticker generator = null;

    public Ticker getGen() {
        return generator;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        output.putInt("gen_progress", generator == null ? 0 : generator.value());
        super.saveAdditional(output);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        if (generator != null)
            input.getInt("gen_progress").ifPresent(generator::setValue);
        super.loadAdditional(input);
    }

    private int processGen() {

        if (getFluidStorage() == null)
            return 0;

        for (var t = 0; t < getFluidStorage().size(); t++)
            if (getFluidStorage().getResource(t).isEmpty())
                return 0;

        if (getItemStorage() == null)
            return 0;

        var stream = getRecipeStream(level, zRecipeTypes.FRAMEWORK_GENERATOR,
                dualwithItem.of(getAsStack(0), getAsStack(1), getCatalyst()));

        if (stream == null)
            return 0;

        // prioritize recipes with catalysts != null
        var r = stream
                .sorted((a, b) -> Boolean.compare(
                        b.value().getCatalyst() != null && !b.value().getCatalyst().ingredient().isEmpty(),
                        a.value().getCatalyst() != null && !a.value().getCatalyst().ingredient().isEmpty()))
                .findFirst();

        var recipe = r.get().value();

        if (!checkSlot(getInput(), recipe.getOutput().create()))
            return 0;

        if (generator == null)
            generator = Ticker.of(calculateMaxProgress(recipe.getTime()));

        if (generator.commit()) {
            updateResource(ItemResource.of(recipe.getOutput()), INPUT_SLOT, recipe.getOutput().count(), false);
            generator = null;
        }

        return recipe.getEnergy();

    }

    @Override
    public boolean init() {

        var gen = processGen(); // TODO rework to make it less wanky

        if (gen == 0)
            generator = null;

        var fe = gen + BASE_FE_COST;

        if (getInput().isEmpty())
            return cancel();

        if (getStackInSlot(MACHINE_1).isEmpty())
            return cancel();

        int i = 0;
        var tick = BASE_TICK_DELAY;

        result = new ArrayList<>(Collections.nCopies(5, null));

        while (i < MACHINE_SLOTS.size() && !getStackInSlot(MACHINE_SLOTS.get(i)).isEmpty()) {

            var index = (i == 0 ? INPUT_SLOT : OUTPUT_SLOTS.get(i - 1));
            var input = getStackInSlot(index);
            var machine = getStackInSlot(MACHINE_SLOTS.get(i));
            var output = getStackInSlot(OUTPUT_SLOTS.get(i));

            var r = getRecipes(level, zMachines.FRAMEWORK,
                    new ItemInput.dual(input, machine));

            if (r.isEmpty())
                break;

            var recipe = r.get().value();

            if (!checkSlot(output, recipe.getOutput().create()))
                break;

            result.set(i, new CachedRecipe(index,
                    recipe.getInput().count(), recipe.getOutput()));

            fe += recipe.getEnergy();
            tick += recipe.getTime();
            i++;
        }

        if (i == 0)
            return cancel();

        enableProgress();

        if (!calculateAndConsumeFE(fe))
            return cancel();

        update(true);

        setMaxProgress(calculateMaxProgress(tick));

        return true;
    }

    @Override
    public boolean cancel() {
        result = new ArrayList<>(Collections.nCopies(5, null));
        return super.cancel();
    }

    @Override
    public void onContentsChanged(int i, ItemStack c) {
        cancel();
        super.onContentsChanged(i, c);
    }

    @Override
    public void result() {

        if (result != null && !result.isEmpty()) {

            for (var i = 0; i < result.size(); i++) {
                if (result.get(i) == null)
                    continue;

                var cache = result.get(i);

                updateResource(ItemResource.of(cache.result()), OUTPUT_SLOTS.get(i), cache.result().count(), false);
                updateResource(getItemStorage().getResource(cache.source()), cache.source(), cache.consume(), true);
            }

        }

    }

    @Override
    public FluidStacksResourceHandler getFluidStorage() {
        return getData(LibHandlers.FLUID_STORAGE);
    }

    @Override
    public int getTankCapacity() {
        return 1000;
    }

    @Override
    public int getTanks() {
        return 2;
    }

}
