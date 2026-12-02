package com.synergy.machines.api.machine;

import static com.synergy.machines.Main.MODULE_ID;

import javax.annotation.Nullable;

import com.devdyna.cakesticklib.api.gui.BaseScreen;
import com.devdyna.cakesticklib.api.primitive.Pos;
import com.devdyna.cakesticklib.api.primitive.Size;
import com.devdyna.cakesticklib.api.upgrades.ScreenUpgradable;
import com.devdyna.cakesticklib.api.utils.ClientUtils;
import com.devdyna.cakesticklib.api.utils.UpgradeSlotBuilder;
import com.devdyna.cakesticklib.api.utils.x;
import com.synergy.machines.api.DebugButton;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

public abstract class BaseMachineScreen<T extends BaseMachineMenu> extends BaseScreen<T>
                implements MachineWidgets<T>, ScreenUpgradable {

        // TODO add a toggle on config?
        private boolean DEBUG = false;

        public BaseMachineScreen(T menu, Inventory playerInventory, Component title) {
                super(menu, playerInventory, title);
        }

        @Override
        public T getMenu() {
                return super.getMenu();
        }

        @Override
        protected void init() {

                super.init();

                DEBUG = false;

                var button = new DebugButton(getLeftPos() + 176, getTopPos() + 83 + 5,
                                21, 21,
                                b -> {
                                        DEBUG = !DEBUG;
                                        ((DebugButton) b).update(DEBUG);

                                        ((DebugButton) b).updateTooltip((DEBUG ? "active" : "deactive"));
                                });

                button.updateTooltip((DEBUG ? "active" : "deactive"));

                addRenderableWidget(button);

        }

        @Override
        protected void containerTick() {
                super.containerTick();
                var be = this.menu.getBlockEntity();
                if (be == null || be.getLevel() == null)
                        return;

                be.setChanged();

                if (!be.getLevel().isClientSide())
                        be.getLevel().sendBlockUpdated(
                                        be.getBlockPos(),
                                        be.getBlockState(),
                                        be.getBlockState(),
                                        3);

        }

        @Override
        public Identifier background() {
                return null;
        }

        @Override
        @Nullable
        public Identifier arrow() {
                return null;
        }

        @Override
        public Font getFont() {
                return font;
        }

        @Override
        public boolean getDebug() {
                return DEBUG;
        }

        @Override
        public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float a) {
                extractBaseBackground(guiGraphics, mouseX, mouseY, a);

                if (enableLeftLabel(mouseX, mouseY))
                        renderLeftLabel(guiGraphics);

                renderRightLabel(guiGraphics, 172, 0, mouseX, mouseY);

                renderMachineInventory(guiGraphics, 0, 0, mouseX, mouseY);

                this.renderArrow(guiGraphics);

                renderTickProgress(guiGraphics, getTickDelayPos().getX(), getTickDelayPos().getY(), mouseX, mouseY);
                renderEnergyStorage(guiGraphics, getEnergyStoragePos().getX(), getEnergyStoragePos().getY(), mouseX,
                                mouseY);
                renderUpgradeSlots(guiGraphics, 172, 0, mouseX, mouseY);
        }

        public boolean enableLeftLabel(int x, int y) {
                return false;
        }

        private void extractBaseBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
                if (this.isInGameUi()) {
                        this.extractTransparentBackground(graphics);
                } else {
                        if (this.minecraft.level == null)
                                this.extractPanorama(graphics, a);

                        this.extractBlurredBackground(graphics);
                        this.extractMenuBackground(graphics);
                }

                this.minecraft.gui.extractDeferredSubtitles();
        }

        @Override
        protected int getScaledArrowProgress() {
                return menu.getScaledArrowProgress();
        }

        @Override
        protected boolean whenAnimateArrow() {
                return menu.isCrafting();
        }

        @Override
        protected void renderArrow(GuiGraphicsExtractor guiGraphics) {

                guiGraphics.blit(RenderPipelines.GUI_TEXTURED,
                                x.rl(MODULE_ID, "textures/gui/container/progress/off.png"),
                                this.getLeftPos() + 73, this.getTopPos() + 35,
                                0, 0,
                                24, 16,
                                24, 16);

                if (whenAnimateArrow()) {
                        guiGraphics.blit(RenderPipelines.GUI_TEXTURED,
                                        x.rl(MODULE_ID, "textures/gui/container/progress/on.png"),
                                        this.getLeftPos() + 73, this.getTopPos() + 35,
                                        0, 0,
                                        getScaledArrowProgress(), 16,
                                        24, 16);
                }
        }

        @Override
        public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {

                this.extractContents(graphics, mouseX, mouseY, a);
                NeoForge.EVENT_BUS.post(new ScreenEvent.Render.Foreground(this, graphics, mouseX, mouseY, a));
                this.extractCarriedItem(graphics, mouseX, mouseY);
                this.extractSnapbackItem(graphics);

                if (!DEBUG) {
                        this.extractTooltip(graphics, mouseX, mouseY);
                        renderToolTips(graphics, mouseX, mouseY, true);

                        // TODO API : fluid and energy colors are inverted!

                        //TODO API : holding stats doesn't show when hovering an item
                
                        //TODO API : add to the holding stats a title "Preview" and when capped [max 4]
                }

        }

        

        // TODO API : invert default value and condition on renderToolTips to be !false
        @Override
        public boolean hideStatsWhenHoldUpgrade() {
                return true;
        }

        @Override
        protected void extractLabels(GuiGraphicsExtractor graphics, int xm, int ym) {
                graphics.text(this.font, this.title,
                                this.titleLabelX + getContainerTitlePos().getX(),
                                this.titleLabelY + getContainerTitlePos().getY(),
                                ClientUtils.defaultToolTipColor.getRGB(), false);
        }

        /**
         * default: [57, 0]
         */
        public Size getContainerTitlePos() {
                return Size.of(57, 0);
        }

        /**
         * default: [68, 70]
         */
        public Size getTickDelayPos() {
                return Size.of(68, 70);
        }

        /**
         * default: [8, 5]
         */
        public Size getEnergyStoragePos() {
                return Size.of(8, 5);
        }

        @Override
        public UpgradeSlotBuilder getSlotBuilder() {
                return UpgradeSlotBuilder
                                .of()
                                .set(BaseMachineBE.SLOT_UPGRADE_1, menu.getSlot(BaseMachineBE.SLOT_UPGRADE_1).getItem(),
                                                Pos.of(getLeftPos() + 179, getTopPos() + 7)
                                                                .setSize(18, 18))
                                .set(BaseMachineBE.SLOT_UPGRADE_2, menu.getSlot(BaseMachineBE.SLOT_UPGRADE_2).getItem(),
                                                Pos.of(getLeftPos() + 179, getTopPos() + 7 + 18)
                                                                .setSize(18, 18))
                                .set(BaseMachineBE.SLOT_UPGRADE_3, menu.getSlot(BaseMachineBE.SLOT_UPGRADE_3).getItem(),
                                                Pos.of(getLeftPos() + 179, getTopPos() + 7 + 18 + 18)
                                                                .setSize(18, 18))
                                .set(BaseMachineBE.SLOT_UPGRADE_4, menu.getSlot(BaseMachineBE.SLOT_UPGRADE_4).getItem(),
                                                Pos.of(getLeftPos() + 179, getTopPos() + 7 + 18 + 18 + 18)
                                                                .setSize(18, 18));
        }

        @Override
        public boolean enableScreenUsage() {
                return true;
        }

        public Pos getScreenUsage() {
                return Pos.of(-30, -10).setSize(32 + 172 + 30 + 30, 86 + 20 + 10 + 20);
        }

        @Override
        protected boolean hasClickedOutside(double mx, double my, int xo, int yo) {
                return super.hasClickedOutside(mx, my, xo, yo)
                                && !Pos.of(172 + xo, yo).setSize(32, 86).test(mx, my)
                                && (enableLeftLabel((int) mx, (int) my)
                                                ? !Pos.of(xo - 30, yo).setSize(32, 86).test(mx, my)
                                                : true);
        }

}
