package com.synergy.machines.init.builders.framework;

import com.devdyna.cakesticklib.api.primitive.Range;
import com.devdyna.cakesticklib.api.utils.SlotBuilder;
import com.devdyna.cakesticklib.api.utils.SlotBuilder.ResourceType;
import com.synergy.machines.api.MachineType;
import com.synergy.machines.api.machine.BaseMachineBE;
import com.synergy.machines.api.machine.BaseMachineBlock;
import com.synergy.machines.api.machine.BaseMachineMenu;
import com.synergy.machines.api.machine.recipe.BaseMachineRecipeType;
import com.synergy.machines.init.types.zMachines;
import com.synergy.machines.init.types.zTags;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

public class FrameworkMenu extends BaseMachineMenu {

    public static final int MAX_GEN_PROGRESS_INDEX = 11;
    public static final int GEN_PROGRESS_INDEX = 12;

    public FrameworkMenu(int c, Inventory i, FriendlyByteBuf d) {
        this(c, i, i.player.level().getBlockEntity(d.readBlockPos()),
                new SimpleContainerData(BaseMachineBE.PROGRESS_DATA_SIZE + BaseMachineBE.ENERGY_DATA_SIZE
                        + FrameworkBE.EXTRA_DATA_SIZE + FrameworkBE.FRAMEWORK_FLUID_DATA_SIZE));
    }

    public FrameworkMenu(int i, Inventory inv, BlockEntity be, ContainerData data) {
        super(zMachines.FRAMEWORK.menu().get(), i, be, inv, data);

        // addMachineSlot(blockEntity.getItemStorage(),
        // FrameworkBE.GENERATOR_UPGRADE_SLOT, 1, 20 + 43, 8);

        addMachineInputSlot(blockEntity.getItemStorage(), FrameworkBE.INPUT_SLOT, 43, 8);

        addMachineSlot(s -> s.is(zTags.Items.ADDONS), blockEntity.getItemStorage(), FrameworkBE.ADDON_SLOT, 1,
                43 + 27, 8);

        for (var slot : FrameworkBE.MACHINE_SLOTS)
            addMachineSlot(blockEntity.getItemStorage(), slot, 1,
                    43 + (FrameworkBE.MACHINE_SLOTS.indexOf(slot) * 27),
                    35);

        for (var slot : FrameworkBE.OUTPUT_SLOTS)
            addMachineOutputSlot(blockEntity.getItemStorage(), slot,
                    43 + (FrameworkBE.OUTPUT_SLOTS.indexOf(slot) * 27),
                    60);

        // TODO animated machine slots?
        // machine cards?
    }

    public int getGenProgress() {
        return getData().get(GEN_PROGRESS_INDEX);
    }

    public int getMaxGenProgress() {
        return getData().get(MAX_GEN_PROGRESS_INDEX);
    }

    public int getRemainGenProgress() {
        return isCrafting(data.get(GEN_PROGRESS_INDEX))
                ? getMaxGenProgress() - getGenProgress()
                : 0;
    }

    @Override
    public MachineType<? extends BaseMachineBlock, ? extends BaseMachineBE, ? extends BaseMachineMenu, ? extends BaseMachineRecipeType<?>> getMachine() {
        return zMachines.FRAMEWORK;
    }

    @Override
    public SlotBuilder getSlots() {
        return SlotBuilder.of(blockEntity.getMachineSlots())
                .set(FrameworkBE.INPUT_SLOT - 4, ResourceType.INPUT)
                .set(FrameworkBE.ADDON_SLOT - 4, ResourceType.INPUT)
                .setAll(ResourceType.BUFFER, Range.of(2, 6 + 1))
                .setAll(ResourceType.OUTPUT, Range.of(7, 11 + 1));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {

        var item = baseQuickMoveStack(player, index);

        if (item.isEmpty())
            return ItemStack.EMPTY;

        var slot = this.slots.get(index);

        var addon = FrameworkBE.ADDON_SLOT + 36;

        // player inv -> <?>
        if (index >= 4 && index <= 39) {
            var copy = item.copy();

            // player -> addon slot

            if (moveItemStackTo(item, addon, addon + 1, true)) {
                slot.onTake(player, item);
                return copy;
            }

        }

        return super.quickMoveStack(player, index);
    }

}
