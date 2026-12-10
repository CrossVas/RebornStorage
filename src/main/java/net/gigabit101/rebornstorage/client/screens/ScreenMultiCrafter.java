package net.gigabit101.rebornstorage.client.screens;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.gigabit101.rebornstorage.containers.ContainerMultiCrafter;
import net.gigabit101.rebornstorage.multiblocks.MultiBlockCrafter;
import net.gigabit101.rebornstorage.packet.PacketGui;
import net.gigabit101.rebornstorage.packet.PacketHandler;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;


public class ScreenMultiCrafter extends ContainerScreen<ContainerMultiCrafter> {
    ScreenBuilder builder = new ScreenBuilder();
    MultiBlockCrafter crafter;
    ContainerMultiCrafter containerMultiCrafter;
    public static int maxSlotsPerPage = 78;
    Button buttonNext;
    Button buttonBack;

    public ScreenMultiCrafter(ContainerMultiCrafter containerMultiCrafter, PlayerInventory playerInventory, ITextComponent title) {
        super(containerMultiCrafter, playerInventory, title);
        this.imageWidth = 250;
        this.imageHeight = 240;
        this.inventoryLabelY = 130;
        this.containerMultiCrafter = containerMultiCrafter;
        this.crafter = containerMultiCrafter.crafter;
    }

    @Override
    protected void init() {
        super.init();
        buttonNext = new Button(this.leftPos + 209, this.topPos + 172, 20, 20, new StringTextComponent(">"), button -> changePage(1));
        buttonBack = new Button(this.leftPos + 13, this.topPos + 172, 20, 20, new StringTextComponent("<"), button -> changePage(-1));

        addButton(buttonBack);
        addButton(buttonNext);

        updateButtons();
    }

    private void changePage(int direction) {
        if (crafter == null || crafter.invs == null || crafter.invs.isEmpty()) {
            return;
        }

        boolean shift = Screen.hasShiftDown();
        int amount = shift ? 10 : 1;
        int next = crafter.currentPage + direction * amount;

        crafter.currentPage = Math.max(1, Math.min(next, crafter.invs.size()));

        if (containerMultiCrafter != null && containerMultiCrafter.blockPos != null) {
            PacketHandler.sendToServer(new PacketGui(crafter.currentPage, containerMultiCrafter.blockPos));
        }

        updateButtons();
    }

    private void updateButtons() {
        if (buttonBack == null || buttonNext == null || crafter == null || crafter.invs == null) {
            return;
        }

        buttonBack.active = crafter.currentPage > 1;
        buttonNext.active = crafter.currentPage < crafter.invs.size();
    }

    @Override
    protected void renderLabels(MatrixStack matrixStack, int mouseX, int mouseY) {
        this.font.draw(matrixStack, this.title, (float) this.titleLabelX, (float) this.titleLabelY, 4210752);
        this.font.draw(matrixStack, this.inventory.getName(), (float) this.inventoryLabelX, (float) this.inventoryLabelY, 4210752);
    }

    @Override
    public void render(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(matrixStack);
        super.render(matrixStack, mouseX, mouseY, partialTicks);
        this.renderTooltip(matrixStack, mouseX, mouseY);

        if (crafter != null && crafter.invs != null) {
            this.font.draw(matrixStack, new StringTextComponent("Page " + crafter.currentPage + " of " + crafter.invs.size()), leftPos + 10, topPos + 224, 4210752);
        }

        if ((buttonNext != null && buttonNext.isMouseOver(mouseX, mouseY)) || (buttonBack != null && buttonBack.isMouseOver(mouseX, mouseY))) {
            renderTooltip(matrixStack, new StringTextComponent("Hold <Left-Shift> to increment by 10"), mouseX, mouseY);
        }
    }

    @Override
    protected void renderBg(MatrixStack matrixStack, float partialTicks, int x, int y) {
        builder.drawDefaultBackground(this, matrixStack, leftPos, topPos, getXSize(), getYSize(), 256, 256);
        builder.drawPlayerSlots(this, matrixStack, leftPos + getXSize() / 2, topPos + 140, true, 256, 256);

        if (crafter != null && crafter.invs != null && !crafter.invs.isEmpty() && crafter.currentPage >= 1 && crafter.currentPage <= crafter.invs.size()) {
            drawSlots(13, 6, maxSlotsPerPage, matrixStack);
        }
    }

    public void drawSlots(int col, int rows, int max, MatrixStack matrixStack) {
        int i = 0;

        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < col; x++) {
                i++;
                if (i <= max) {
                    builder.drawSlot(this, matrixStack, leftPos + 8 + x * 18, topPos + 20 + y * 18, 256, 256);
                }
            }
        }
    }
}
