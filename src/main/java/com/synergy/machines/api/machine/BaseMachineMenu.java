package com.synergy.machines.api.machine;

import com.devdyna.cakesticklib.api.attachments.blockentity.ResourceRestricted;
import com.devdyna.cakesticklib.api.gui.BaseMenu;
import com.devdyna.cakesticklib.api.utils.FluidUtils;
import com.devdyna.cakesticklib.api.utils.SlotBuilder;
import com.devdyna.cakesticklib.api.utils.SlotBuilder.ResourceType;
import com.devdyna.cakesticklib.api.utils.x;
import com.mojang.logging.LogUtils;
import com.synergy.machines.Config;
import com.synergy.machines.api.MachineType;
import com.synergy.machines.api.machine.recipe.BaseMachineRecipeType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

public abstract class BaseMachineMenu extends BaseMenu {

    public static final int PROGRESS_INDEX = 0;
    public static final int MAX_PROGRESS_INDEX = 1;
    public static final int STORED_ENERGY_INDEX = 2;
    public static final int MAX_ENERGY_INDEX = 3;
    public static final int RECIPE_ENERGY_USAGE = 4;

    protected final ContainerData data;
    protected final Level level;
    protected final BaseMachineBE blockEntity;

    public static class DataStorage {

        public static final SimpleContainerData simple() {
            return new SimpleContainerData(BaseMachineBE.PROGRESS_DATA_SIZE + BaseMachineBE.ENERGY_DATA_SIZE);
        }

        public static final SimpleContainerData fluid(int tanks) {
            return new SimpleContainerData(BaseMachineBE.PROGRESS_DATA_SIZE + BaseMachineBE.ENERGY_DATA_SIZE
                    + (tanks * BaseMachineBE.FLUID_DATA_SIZE));
        }

    }

    protected BaseMachineMenu(MenuType<?> menuType, int containerId, BlockEntity be, Inventory inv,
            ContainerData data) {
        super(menuType, containerId, be);
        this.blockEntity = (BaseMachineBE) be;
        this.level = inv.player.level();
        this.data = data;

        addMachineUpgradeSlot(blockEntity.getItemStorage(), BaseMachineBE.SLOT_UPGRADE_1, 180, 8);
        addMachineUpgradeSlot(blockEntity.getItemStorage(), BaseMachineBE.SLOT_UPGRADE_2, 180, 26);
        addMachineUpgradeSlot(blockEntity.getItemStorage(), BaseMachineBE.SLOT_UPGRADE_3, 180, 44);
        addMachineUpgradeSlot(blockEntity.getItemStorage(), BaseMachineBE.SLOT_UPGRADE_4, 180, 62);

        addDataSlots(data);
        addPlayerSlots(inv);

    }

    @Override
    public BlockEntity getBlockEntity() {
        return blockEntity;
    }

    public ContainerData getData() {
        return data;
    }

    public boolean isCrafting() {
        return isCrafting(data.get(PROGRESS_INDEX));
    }

    public boolean isCrafting(int index) {
        return index > 0;
    }

    public int getScaledArrowProgress() {
        return getScaledProgress(24);
    }

    public int getScaledProgress(int texture_size, int max, int value) {
        int progress = value;
        int maxProgress = max;
        return maxProgress != 0 && progress != 0
                ? progress * texture_size / maxProgress
                : 0;
    }

    public int getScaledProgress(int size) {
        return getScaledProgress(size, data.get(MAX_PROGRESS_INDEX), data.get(PROGRESS_INDEX));
    }

    public int getEnergyStored() {
        blockEntity.setChanged();
        return data.get(STORED_ENERGY_INDEX);
    }

    public int getEnergyUsage() {
        return data.get(RECIPE_ENERGY_USAGE);
    }

    public int getMaxEnergy() {
        return data.get(MAX_ENERGY_INDEX);
    }

    public int getFluidAmount(int i) {
        return (blockEntity instanceof ResourceRestricted.Fluid) ? data.get(
                BaseMachineBE.BASE_MACHINE_INDEX
                        + i * BaseMachineBE.FLUID_DATA_SIZE)
                : 0;
    }

    public int getMaxFluidAmount(int i) {
        return (blockEntity instanceof ResourceRestricted.Fluid) ? data.get(
                BaseMachineBE.BASE_MACHINE_INDEX + i * BaseMachineBE.FLUID_DATA_SIZE + 1)
                : 0;
    }

    public Fluid getFluid(int i) {
        return (blockEntity instanceof ResourceRestricted.Fluid)
                ? FluidUtils.getFluidFromID(data.get(BaseMachineBE.BASE_MACHINE_INDEX
                        + i * BaseMachineBE.FLUID_DATA_SIZE + 2))
                : null;
    }

    public FluidStack getFluidStack(int i) {
        return (getBlockEntity() instanceof ResourceRestricted.Fluid)
                ? x.fluid(getFluid(i), getFluidAmount(i))
                : null;
    }

    public Level getLevel() {
        return level;
    }

    public int getRemainProgress() {
        return isCrafting()
                ? getMaxProgress() - getProgress()
                : 0;
    }

    public int getMaxProgress() {
        return data.get(MAX_PROGRESS_INDEX);
    }

    public int getProgress() {
        return data.get(PROGRESS_INDEX);
    }

    public abstract MachineType<? extends BaseMachineBlock, ? extends BaseMachineBE, ? extends BaseMachineMenu, ? extends BaseMachineRecipeType<?>> getMachine();

    /*
     * 0-3 upgrades
     * 4-30 inventory
     * 31-39 hotbar
     * 40+ machine slots (SlotBuilder)
     */

    // <?> -> player
    private ItemStack moveToInventory(ItemStack item, Slot slot, Player player) {
        var copy = item.copy();

        // <?> -> inv
        if (moveItemStackTo(item, 4, 31, false)) {
            slot.onTake(player, item);
            return copy;
        }

        // <?> -> hotbar
        if (moveItemStackTo(item, 31, 40, false)) {
            slot.onTake(player, item);
            return copy;
        }

        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {

        var item = baseQuickMoveStack(player, index);

        if (item.isEmpty())
            return ItemStack.EMPTY;

        var slot = this.slots.get(index);

        // upgrades -> inventory (no machine)
        if (index >= 0 && index <= 3)
            return moveToInventory(item, slot, player);

        // player inv -> <?>
        if (index >= 4 && index <= 39) {
            var copy = item.copy();

            // player -> upgrades
            if (moveItemStackTo(item, 0, 3 + 1, true)) {
                slot.onTake(player, item);
                return copy;
            }

            // player -> machine
            for (var i = 0; i < getSlots().get().size(); i++) {
                if (getSlots().get(i).equals(ResourceType.INPUT) || getSlots().get(i).equals(ResourceType.BUFFER))
                    if (moveItemStackTo(item, 40 + i, 40 + 1 + i, true)) {
                        slot.onTake(player, item);
                        return copy;
                    }
            }

            // inv -> hotbar
            if (index >= 4 && index <= 30) {
                if (moveItemStackTo(item, 31, 39 + 1, true)) {
                    slot.onTake(player, item);
                    return copy;
                }
            }

            // hotbar -> inv
            if (index >= 31 && index <= 39) {
                if (moveItemStackTo(item, 4, 30 + 1, true)) {
                    slot.onTake(player, item);
                    return copy;
                }
            }
        }

        // machine -> <?>
        if (index >= 40) {
            if (!getSlots().get(index - 40).equals(SlotBuilder.ResourceType.NONE))
                return moveToInventory(item, slot, player);
        }

        return ItemStack.EMPTY;

    }

    protected ItemStack baseQuickMoveStack(Player player, int index) {
        // TODO maybe visual?
        if (Config.MACHINE_SLOT_LOGGING.get())
            LogUtils.getLogger()
                    .info("##SLOT LOGGING## gui: " + index + (index - 36 <= 0 ? "" : " machine : " + (index - 36)));

        if (index < 0 || index >= this.slots.size())
            return ItemStack.EMPTY;

        var slot = this.slots.get(index);

        if (!slot.hasItem())
            return ItemStack.EMPTY;

        var item = slot.getItem();
        return item;
    }

    public abstract SlotBuilder getSlots();

}
