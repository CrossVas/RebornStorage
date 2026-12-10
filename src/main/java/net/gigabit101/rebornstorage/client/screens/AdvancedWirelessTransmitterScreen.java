package net.gigabit101.rebornstorage.client.screens;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.refinedmods.refinedstorage.RS;
import com.refinedmods.refinedstorage.screen.BaseScreen;
import com.refinedmods.refinedstorage.screen.widget.sidebutton.RedstoneModeSideButton;
import com.refinedmods.refinedstorage.tile.NetworkNodeTile;
import net.gigabit101.rebornstorage.containers.AdvancedWirelessTransmitterContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.text.ITextComponent;

public class AdvancedWirelessTransmitterScreen extends BaseScreen<AdvancedWirelessTransmitterContainer> {
    AdvancedWirelessTransmitterContainer container;

    public AdvancedWirelessTransmitterScreen(AdvancedWirelessTransmitterContainer containerMenu, PlayerInventory inventory, ITextComponent title) {
        super(containerMenu, 211, 137, inventory, title);
        this.container = containerMenu;
    }

    @Override
    public void onPostInit(int i, int i1) {
        addSideButton(new RedstoneModeSideButton(this, NetworkNodeTile.REDSTONE_MODE));
    }

    @Override
    public void tick(int i, int i1) {
    }

    @Override
    public void renderBackground(MatrixStack poseStack, int x, int y, int i2, int i3) {
        bindTexture(RS.ID, "gui/wireless_transmitter.png");
        blit(poseStack, x, y, 0, 0, imageWidth, imageHeight);
    }

    @Override
    public void renderForeground(MatrixStack poseStack, int i, int i1) {
        renderString(poseStack, 7, 7, title.getString());
        renderString(poseStack, 28, 25, I18n.get("gui.refinedstorage.wireless_transmitter.distance", container.getTile() != null ? container.getTile().getNode().getRange() : 0));
        renderString(poseStack, 7, 43, I18n.get("container.inventory"));
    }
}
