package net.gigabit101.rebornstorage.packet;

import com.refinedmods.refinedstorage.api.network.INetwork;
import com.refinedmods.refinedstorage.api.network.security.Permission;
import com.refinedmods.refinedstorage.util.WorldUtils;
import net.gigabit101.rebornstorage.blockentities.BlockEntityMultiCrafter;
import net.gigabit101.rebornstorage.multiblocks.MultiBlockCrafter;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.network.NetworkHooks;

import java.util.function.Supplier;

public class PacketGui {
    private final int page;
    private final BlockPos blockPos;

    public PacketGui(int page, BlockPos blockPos) {
        this.page = page;
        this.blockPos = blockPos;
    }

    public static void encode(PacketGui packetGui, PacketBuffer buf) {
        buf.writeInt(packetGui.page);
        buf.writeBlockPos(packetGui.blockPos);
    }

    public static PacketGui decode(PacketBuffer buf) {
        return new PacketGui(buf.readInt(), buf.readBlockPos());
    }

    public static class Handler {
        public static void handle(final PacketGui message, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() ->
            {
                ServerPlayerEntity player = ctx.get().getSender();
                if (player == null) return;

                if (message.page < 0 || player.distanceToSqr(message.blockPos.getX() + 0.5D, message.blockPos.getY() + 0.5D, message.blockPos.getZ() + 0.5D) > 64.0D) {
                    return;
                }

                TileEntity blockEntity = player.getLevel().getBlockEntity(message.blockPos);
                if (!(blockEntity instanceof BlockEntityMultiCrafter)) {
                    return;
                }

                BlockEntityMultiCrafter tile = (BlockEntityMultiCrafter) blockEntity;
                MultiBlockCrafter multiblock = tile.getMultiBlock();
                if (multiblock == null || !multiblock.isAssembled()) {
                    return;
                }

                INetwork network = tile.getNode().getNetwork();
                if (network != null && !network.getSecurityManager().hasPermission(Permission.MODIFY, player)) {
                    WorldUtils.sendNoPermissionMessage(player);
                    return;
                }

                if (message.page > 0) {
                    if (message.page > multiblock.invs.size()) {
                        return;
                    }
                    if (multiblock.currentPage != message.page) {
                        multiblock.currentPage = message.page;
                        TileEntity saveDelegate = player.getLevel().getBlockEntity(multiblock.getReferenceCoord());
                        if (saveDelegate != null) {
                            saveDelegate.setChanged();
                        }
                    }
                }

                openGUI(player, tile);
            });
            ctx.get().setPacketHandled(true);
        }

        public static void openGUI(ServerPlayerEntity player, BlockEntityMultiCrafter tile) {
            NetworkHooks.openGui(player, tile, tile.getBlockPos());
        }
    }
}
