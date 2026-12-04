package com.synergy.machines.init.builders.framework;

import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.fluids.FluidStack;

public class FrameworkRenderState extends BlockEntityRenderState {
    public BlockModelRenderState[] frame = new BlockModelRenderState[8];
    public FluidStack[] fluid = new FluidStack[2];

    public Direction dir = Direction.NORTH;

    public FrameworkRenderState() {

        for (var i = 0; i < 2; i++)
            fluid[i] = FluidStack.EMPTY;

        for (var i = 0; i < 8; i++)
            frame[i] = new BlockModelRenderState();

    }

}