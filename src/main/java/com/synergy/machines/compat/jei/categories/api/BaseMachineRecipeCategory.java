package com.synergy.machines.compat.jei.categories.api;

import static com.synergy.machines.Main.MODULE_ID;

import com.devdyna.cakesticklib.api.compat.jei.BaseRecipeCategory;
import com.devdyna.cakesticklib.api.primitive.Size;
import com.devdyna.cakesticklib.api.utils.ClientUtils;
import com.devdyna.cakesticklib.api.utils.ColorUtils;
import com.devdyna.cakesticklib.api.utils.x;
import com.synergy.machines.api.MachineType;
import com.synergy.machines.api.machine.recipe.BaseMachineRecipeType;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

public abstract class BaseMachineRecipeCategory<R extends BaseMachineRecipeType<?>> extends BaseRecipeCategory<R> {
    @Deprecated
    protected IDrawableAnimated arrow;

    public BaseMachineRecipeCategory(IGuiHelper h) {
        super(h);
        
        // this.arrow = helper
        // .drawableBuilder(getArrowSprite(),
        // 0, 0, getArrowSize().getX(), getArrowSize().getY())
        // .setTextureSize(getArrowSize().getX(), getArrowSize().getY())
        // .buildAnimated(getArrowSpeed(),
        // IDrawableAnimated.StartDirection.LEFT, false);
    }

    @Deprecated
    public Identifier getArrowSprite() {
        return x.mcLoc("textures/gui/sprites/container/furnace/burn_progress.png");
    }

    @Deprecated
    public Size getArrowSize() {
        return Size.of(24, 16);
    }

    /**
     * ticks based
     */
    @Deprecated
    public int getArrowSpeed() {
        return 60;
    }

    public abstract MachineType<? extends Block, ? extends BlockEntity, ? extends AbstractContainerMenu, ? extends Recipe<?>> getMachine();

    @Override
    public ItemLike getIconItem() {
        return getMachine().item().get();
    }

    @Override
    public String getTraslationKey() {
        return MODULE_ID + ".jei." + getMachine().id();
    }

    @Override
    public Identifier setBackGround() {
        return x.rl(MODULE_ID, "textures/gui/jei/" + getMachine().id() + ".png");
    }

    @Override
    public void draw(R recipe, IRecipeSlotsView recipeSlotsView, GuiGraphicsExtractor guiGraphics, double mouseX,
            double mouseY) {
        super.draw(recipe, recipeSlotsView, guiGraphics, mouseX, mouseY);
        // arrow.draw(guiGraphics, getRecipeArrowXY().getX(),
        // getRecipeArrowXY().getY());
    }

    @Deprecated
    public Size getRecipeArrowXY() {
        return Size.of(29, 22);
    }

    public boolean enableTimerRender(R recipe) {
        return true;
    }

    public int tickValue(R recipe) {
        return recipe.getTime();
    }

    public int tickColor(R recipe) {
        return ColorUtils.WHITE.WHITE.getRGB();
    }

    public void renderChanceText(GuiGraphicsExtractor guiGraphics, float value, int xo, int yo) {
        drawCenteredString(guiGraphics, font, Component.literal(((int) (value * 100)) + "%"), xo, yo,
                ClientUtils.defaultToolTipColor.getRGB(), false);
    }

}
