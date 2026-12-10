package net.gigabit101.rebornstorage.containers;

import com.refinedmods.refinedstorage.api.network.INetwork;
import com.refinedmods.refinedstorage.api.network.security.Permission;
import net.gigabit101.rebornstorage.RebornStorage;
import net.gigabit101.rebornstorage.client.SlotFiltered;
import net.gigabit101.rebornstorage.init.ModContainers;
import net.gigabit101.rebornstorage.multiblocks.MultiBlockCrafter;
import net.gigabit101.rebornstorage.blockentities.BlockEntityMultiCrafter;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.network.PacketBuffer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.items.IItemHandler;


public class ContainerMultiCrafter extends ContainerBase {
    public MultiBlockCrafter crafter;
    public BlockPos blockPos;
    public int patternSlotCount;

    public ContainerMultiCrafter(int id, PlayerInventory playerInv, PacketBuffer extraData) {
        this(id, playerInv, getTile(playerInv, extraData));
    }

    private static BlockEntityMultiCrafter getTile(PlayerInventory playerInv, PacketBuffer extraData) {
        BlockPos pos = extraData.readBlockPos();
        TileEntity tileEntity = playerInv.player.level.getBlockEntity(pos);
        if (!(tileEntity instanceof BlockEntityMultiCrafter)) {
            throw new IllegalStateException("No multiblock crafter at " + pos);
        }
        return (BlockEntityMultiCrafter) tileEntity;
    }

    public ContainerMultiCrafter(int id, PlayerInventory playerInv, BlockEntityMultiCrafter multiBlockCrafter) {
        super(ModContainers.MULTI_CRAFTER_CONTAINER.get(), id);
        World level = playerInv.player.level;
        crafter = RebornStorage.getMultiBlock(level, multiBlockCrafter.getBlockPos());
        if (level.isClientSide) {
            if (crafter == null) {
                RebornStorage.logger.error("multiblock is null on client");
                return;
            }
            if (crafter.invs.isEmpty()) {
                RebornStorage.logger.error("invs.isEmpty");
                return;
            }
        }

        this.blockPos = multiBlockCrafter.getBlockPos();
        if (crafter != null && !crafter.invs.isEmpty()) {
            if (crafter.currentPage > 0 && crafter.currentPage <= crafter.invs.size() && !crafter.invs.isEmpty() && crafter.invs.size() > 0) {
                drawSlotsForPage(crafter.getInvForPage(crafter.currentPage));
            } else {
                if (!playerInv.player.level.isClientSide) {
                    RebornStorage.logger.error("currentPage is out of bounds, Resetting to 1");
                    crafter.currentPage = 1;
                }
            }
        }
        drawPlayersInv(playerInv, 45, 141);
        drawPlayersHotBar(playerInv, 45, 199);
    }

    public void drawSlotsForPage(IItemHandler handler) {
        if (handler == null) return;
        if (handler.getSlots() == 0) return;
        patternSlotCount = handler.getSlots();
        int i = 0;
        for (int l = 0; l < 6; ++l) {
            for (int j1 = 0; j1 < 13; ++j1) {
                this.addSlot(new SlotFiltered(handler, i, 9 + j1 * 18, 21 + l * 18));
                i++;
            }
        }
    }

    @Override
    public boolean stillValid(PlayerEntity player) {
        if (blockPos == null || player.distanceToSqr(blockPos.getX() + 0.5D, blockPos.getY() + 0.5D, blockPos.getZ() + 0.5D) > 64.0D) {
            return false;
        }

        TileEntity tileEntity = player.level.getBlockEntity(blockPos);
        if (!(tileEntity instanceof BlockEntityMultiCrafter)) {
            return false;
        }

        BlockEntityMultiCrafter tile = (BlockEntityMultiCrafter) tileEntity;
        MultiBlockCrafter multiblock = tile.getMultiBlock();
        if (multiblock == null || !multiblock.isAssembled()) {
            return false;
        }

        INetwork network = tile.getNode().getNetwork();
        return network == null || network.getSecurityManager().hasPermission(Permission.MODIFY, player);
    }
}
