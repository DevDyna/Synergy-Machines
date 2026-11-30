package com.synergy.machines.init.builders.framework;

import java.util.List;
import com.devdyna.cakesticklib.api.client.utils.FluidRenderHelper;
import com.devdyna.cakesticklib.api.utils.x;
import com.mojang.blaze3d.vertex.PoseStack;
import com.synergy.machines.init.types.zBlocks;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

public class FrameworkRenderer<BE extends FrameworkBE> implements BlockEntityRenderer<BE, FrameworkRenderState> {

    private final BlockModelResolver blockmodels;

    public FrameworkRenderer(BlockEntityRendererProvider.Context ctx) {
        this.blockmodels = ctx.blockModelResolver();
    }

    @Override
    public FrameworkRenderState createRenderState() {
        return new FrameworkRenderState();
    }

    @Override
    public void extractRenderState(BE be, FrameworkRenderState state, float partialTicks, Vec3 cameraPosition,
            CrumblingOverlay overlay) {

        BlockEntityRenderState.extractBase(be, state, overlay);

        var storage = be.getItemStorage();
        var tanks = be.getFluidStorage();

        state.dir = be.getBlockState().getValue(FrameworkBlock.FACING);

        if (tanks != null)
            for (var i = 0; i < 2; i++) {
                state.fluid[i] = tanks.getResource(i).toStack(1);
                blockmodels.update(state.frame[i],
                        ((BlockItem) x.item(Blocks.GLASS).getItem()).getBlock().defaultBlockState(),
                        BlockDisplayContext.create());
            }

        if (storage != null) {

            var item = storage.getResource(FrameworkBE.CATALYST_SLOT).toStack();

            if (!item.isEmpty()) {
                if (!(item.getItem() instanceof BlockItem))
                    item = x.item(zBlocks.MACHINE_FRAME.get());

                blockmodels.update(state.frame[FrameworkBE.CATALYST_SLOT - 3],
                        ((BlockItem) item.getItem()).getBlock().defaultBlockState(),
                        BlockDisplayContext.create());
            }

            for (var index : FrameworkBE.MACHINE_SLOTS) {
                item = storage.getResource(index).toStack();
                if (!item.isEmpty()) {
                    if (!(item.getItem() instanceof BlockItem))
                        item = x.item(zBlocks.MACHINE_FRAME.get());

                    blockmodels.update(state.frame[index - 3],
                            ((BlockItem) item.getItem()).getBlock().defaultBlockState(),
                            BlockDisplayContext.create());
                }

            }
        }

    }

    /**
     * 0-1 : fluids<br/>
     * <br/>
     * 2 : catalyst<br/>
     * <br/>
     * 3-7 : machines
     */

    private List<float[]> mapping = List.of(
            new float[] { 2f, 9f, 9f },
            new float[] { 2f, 9f, 2f },
            new float[] { 2f, 2f, 9f },
            new float[] { 2f, 2f, 2f },
            new float[] { 9f, 2f, 2f },
            new float[] { 9f, 2f, 9f },
            new float[] { 9f, 9f, 9f },
            new float[] { 9f, 9f, 2f });

    @Override
    public void submit(FrameworkRenderState state, PoseStack stack, SubmitNodeCollector collector,
            CameraRenderState camera) {

        if (state == null)
            return;

        if (state.frame != null && state.frame.length > 0)
            for (var i = 0; i < state.frame.length; i++)
                if (state.frame[i] != null) {

                    var offset = mapping.get(i);

                    var pose = switch (state.dir) {
                        case NORTH -> new float[] { offset[0], offset[1], offset[2] };
                        case SOUTH -> new float[] { 16f - offset[0] - 5f, offset[1], 16f - offset[2] - 5f };
                        case EAST -> new float[] { 16f - offset[2] - 5f, offset[1], offset[0] };
                        case WEST -> new float[] { offset[2], offset[1], 16f - offset[0] - 5f };
                        default -> new float[] { offset[0], offset[1], offset[2] };
                    };

                    stack.pushPose();
                    stack.translate(pose[0] / 16f, pose[1] / 16f, pose[2] / 16f);
                    stack.scale(5f / 16f, 5f / 16f, 5f / 16f);
                    state.frame[i].submit(stack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
                    stack.popPose();

                    if (i < 2)
                        if (state.fluid != null && state.fluid.length > 0)
                            if (state.fluid[i] != null && !state.fluid[i].isEmpty())
                                FluidRenderHelper.of()
                                        .textureAndColor(state.fluid[i])
                                        .modify(p -> {
                                            p.translate(pose[0] / 16f, pose[1] / 16f, pose[2] / 16f);
                                            p.scale(5f / 16f, 5f / 16f, 5f / 16f);
                                        })
                                        .amount(1f)
                                        .build(stack, collector, state.lightCoords);

                }

    }

}