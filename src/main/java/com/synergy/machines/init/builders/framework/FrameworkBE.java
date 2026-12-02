package com.synergy.machines.init.builders.framework;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import javax.annotation.Nullable;

import com.devdyna.cakesticklib.api.aspect.logic.ResourceRestricted;
import com.devdyna.cakesticklib.api.aspect.logic.SynchedClient;
import com.devdyna.cakesticklib.api.primitive.Ticker;
import com.devdyna.cakesticklib.api.recipe.recipeInput.ItemInput;
import com.devdyna.cakesticklib.api.utils.FluidUtils;
import com.devdyna.cakesticklib.setup.mixin.SingleItemRecipeMixin;
import com.devdyna.cakesticklib.setup.registry.LibHandlers;
import com.synergy.machines.Config;
import com.synergy.machines.api.machine.BaseMachineBE;
import com.synergy.machines.api.machine.BaseMachineMenu;
import com.synergy.machines.api.machine.recipe.recipe_input.dualwithItem;
import com.synergy.machines.init.builders.furnace.ElectricFurnaceBE;
import com.synergy.machines.init.types.zMachines;
import com.synergy.machines.init.types.zRecipeTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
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

public class FrameworkBE extends BaseMachineBE implements ResourceRestricted.Fluid, SynchedClient {

    public static final int TANK_LEFT = 0;
    public static final int TANK_RIGHT = 1;

    public static final int INPUT_SLOT = 4;
    public static final int ADDON_SLOT = 5;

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

    @Override
    protected void saveAdditional(ValueOutput output) {
        output.putInt("gen_progress", gen == null ? 0 : gen.value());
        super.saveAdditional(output);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        if (gen != null)
            input.getInt("gen_progress").ifPresent(gen::setValue);
        super.loadAdditional(input);
    }

    public FrameworkBE(BlockPos pos, BlockState blockState) {
        this(zMachines.FRAMEWORK.blockentity().get(), pos, blockState);
    }

    @Override
    public boolean cancel() {
        cached = new ArrayList<>(Collections.nCopies(5, null));
        return super.cancel();
    }

    @Override
    public void onContentsChanged(int i, ItemStack c) {
        cancel();
        update();
        if (fe != 0)
            fe = 0;
        super.onContentsChanged(i, c);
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

                    case 5 -> fluid.getFluidStorage().getAmountAsInt(TANK_LEFT);
                    case 6 -> fluid.getTankCapacity();
                    case 7 -> FluidUtils.getFluidToID(fluid.getAsStack(TANK_LEFT));

                    case 8 -> fluid.getFluidStorage().getAmountAsInt(TANK_RIGHT);
                    case 9 -> fluid.getTankCapacity();
                    case 10 -> FluidUtils.getFluidToID(fluid.getAsStack(TANK_RIGHT));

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

    public ItemStack getAddonSlot() {
        return getStackInSlot(ADDON_SLOT);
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

    private List<CachedRecipe> cached = new ArrayList<>(Collections.nCopies(5, null));

    private record CachedRecipe(int source, int consume, ItemStackTemplate result) {

    }

    private Ticker gen = null;

    public Ticker getGen() {
        return gen;
    }

    private int processGen() {

        if (getFluidStorage() == null)
            return resetGen();

        for (var t = 0; t < getFluidStorage().size(); t++)
            if (getFluidStorage().getResource(t).isEmpty())
                return resetGen();

        if (getItemStorage() == null)
            return resetGen();

        var stream = getRecipeStream(level, zRecipeTypes.FRAMEWORK_GENERATOR,
                dualwithItem.of(getAsStack(0), getAsStack(1), getAddonSlot()));

        if (stream == null)
            return resetGen();

        // prioritize recipes with catalysts != null
        var r = stream
                .sorted((a, b) -> Boolean.compare(
                        b.value().getCatalyst() != null && !b.value().getCatalyst().ingredient().isEmpty(),
                        a.value().getCatalyst() != null && !a.value().getCatalyst().ingredient().isEmpty()))
                .findFirst();

        if (r.isEmpty())
            return resetGen();

        var recipe = r.get().value();

        if (!checkSlot(getInput(), recipe.getOutput().create()))

            return resetGen();

        if (gen == null)
            gen = Ticker.of(calculateMaxProgress(recipe.getTime()));

        if (!calculateAndConsumeFE(recipe.getEnergy()+Config.Framework.BASE_FE_COST.get(), true))
            return resetGen();

        if (gen.commit()) {
            updateResource(ItemResource.of(recipe.getOutput()), INPUT_SLOT, recipe.getOutput().count(), false);
            gen = null;
        }

        return recipe.getEnergy();

    }

    private int resetGen() {
        if (gen != null)
            gen = null;
        return 0;
    }

    private int fe = 0;

    @Override
    public boolean init() {

        if (getInput().isEmpty())
            return cancel();

        if (getStackInSlot(MACHINE_1).isEmpty())
            return cancel();

        int i = 0;
        var tick = Config.Framework.BASE_TICK_DELAY.get();

        cached = new ArrayList<>(Collections.nCopies(5, null));

        while (i < MACHINE_SLOTS.size() && !getStackInSlot(MACHINE_SLOTS.get(i)).isEmpty()) {

            var index = (i == 0 ? INPUT_SLOT : OUTPUT_SLOTS.get(i - 1));
            var recipe = getMultiRecipe(getStackInSlot(index), getStackInSlot(MACHINE_SLOTS.get(i)));

            if (recipe == null)
                break;

            if (!checkSlot(getStackInSlot(OUTPUT_SLOTS.get(i)), recipe.result().create().copy()))
                break;

            cached.set(i, new CachedRecipe(index, recipe.consume(), recipe.result()));

            fe += recipe.fe();
            tick += recipe.ticks();
            i++;
        }

        if (i == 0)
            return cancel();

        enableProgress();

        if (!calculateAndConsumeFE(fe, true))
            return cancel();

        update(true);

        setMaxProgress(calculateMaxProgress(tick));

        return true;
    }

    @Override
    public void tickBoth() {
        fe = Config.Framework.BASE_FE_COST.get();
        var consumed = processGen();
        super.tickServer();
        setEnergyUsed(calculateFEUsage(fe+consumed));
    }

    @Override
    public void result() {

        if (cached != null && !cached.isEmpty()) {

            for (var i = 0; i < cached.size(); i++) {
                if (cached.get(i) == null)
                    continue;

                var cache = cached.get(i);

                updateResource(ItemResource.of(cache.result()), OUTPUT_SLOTS.get(i), cache.result().count(), false);
                updateResource(getItemStorage().getResource(cache.source()), cache.source(), cache.consume(), true);
            }

        }

    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider p) {
        return saveWithoutMetadata(p);
    }

    @Override
    public void handleUpdateTag(ValueInput i) {
        loadAdditional(i);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        this.setChanged();
        update();
    }

    @Override
    public void update() {
        if (level instanceof ServerLevel server) {
            var chunk = server.getChunkAt(getBlockPos());
            if (Objects.requireNonNull(chunk.getLevel()).getChunkSource() instanceof ServerChunkCache cache)
                cache.chunkMap.getPlayers(chunk.getPos(), false)
                        .forEach(p -> p.connection.send(Objects.requireNonNull(getUpdatePacket())));
        }
    }

    @Override
    public void onDataPacket(Connection c, ValueInput i) {
        super.onDataPacket(c, i);
        loadAdditional(i);
    }

    @Override
    public void tickServer() {

    }

    private record MultiMachineRecipe(int ticks, int fe, int consume, ItemStackTemplate result) {
    }

    private MultiMachineRecipe getMultiRecipe(ItemStack input, ItemStack machine) {

        var framework = getRecipes(level, zMachines.FRAMEWORK,
                new ItemInput.dual(input, machine));

        var smelting = ElectricFurnaceBE.getSmeltingRecipes(level, input);

        if (!framework.isEmpty())
            return new MultiMachineRecipe(
                    framework.get().value().getTime(), framework.get().value().getEnergy(),
                    framework.get().value().getInput().count(), framework.get().value().getOutput());

        if (machine.is(zMachines.ELECTRIC_FURNACE.item().get())
                && !Config.Framework.DISABLE_VANILLA.get())
            if (!smelting.isEmpty())
                return new MultiMachineRecipe(
                        ElectricFurnaceBE.getCalculatedDelay(smelting.get().value().cookingTime(),
                                Config.Framework.DISABLE_VANILLA_TICK_REDUCER.get(),
                                Config.Framework.VANILLA_MIN_TICK_DELAY.get(),
                                Config.Framework.VANILLA_PERCENTUAGE_TICK_DELAY.get()),
                        Config.Framework.VANILLA_FE_COST.get(), 1,
                        ((SingleItemRecipeMixin) smelting.get().value()).getResult());

        return null;
    }

}
