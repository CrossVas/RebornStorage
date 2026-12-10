package net.gigabit101.rebornstorage.blocks;

import com.refinedmods.refinedstorage.api.network.node.INetworkNode;
import com.refinedmods.refinedstorage.api.network.node.INetworkNodeManager;
import com.refinedmods.refinedstorage.api.util.Action;
import com.refinedmods.refinedstorage.apiimpl.API;
import net.gigabit101.rebornstorage.blockentities.BlockEntityMultiCrafter;
import net.gigabit101.rebornstorage.nodes.CraftingNode;
import net.gigabit101.rebornstorage.packet.PacketGui;
import net.gigabit101.rebornstorage.packet.PacketHandler;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;


public class BlockMultiCrafter extends Block {

    public BlockMultiCrafter() {
        super(Properties.of(Material.METAL).strength(2.0F));
    }

    @Override
    public BlockRenderType getRenderShape(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Override
    public boolean hasTileEntity(BlockState state) {
        return true;
    }

    @Nullable
    @Override
    public TileEntity createTileEntity(BlockState state, IBlockReader world) {
        return new BlockEntityMultiCrafter();
    }

    @Override
    public ActionResultType use(BlockState blockState, World level, BlockPos blockPos, PlayerEntity player, Hand hand, BlockRayTraceResult blockHitResult) {
        TileEntity tileEntity = level.getBlockEntity(blockPos);
        if (!(tileEntity instanceof BlockEntityMultiCrafter)) {
            return ActionResultType.FAIL;
        }

        BlockEntityMultiCrafter tile = (BlockEntityMultiCrafter) tileEntity;
        if (tile.getMultiblockController() != null) {
            if (!tile.getMultiblockController().isAssembled()) {
                if (tile.getMultiblockController().getLastValidationException() != null) {
                    if (player.getItemInHand(hand).isEmpty()) {
                        if (level.isClientSide) {
                            player.sendMessage(new StringTextComponent(tile.getMultiblockController().getLastValidationException().getMessage()), Util.NIL_UUID);
                        }

                        return ActionResultType.SUCCESS;
                    }
                }
            } else {
                if (level.isClientSide) {
                    PacketHandler.sendToServer(new PacketGui(0, blockPos));
                }

                return ActionResultType.SUCCESS;
            }

            return ActionResultType.SUCCESS;
        }

        return super.use(blockState, level, blockPos, player, hand, blockHitResult);
    }

    @Override
    public void setPlacedBy(World level, BlockPos blockPos, BlockState blockState, @Nullable LivingEntity livingEntity, ItemStack itemStack) {
        super.setPlacedBy(level, blockPos, blockState, livingEntity, itemStack);

        if (!level.isClientSide) {
            API.instance().getNetworkNodeManager((ServerWorld) level).getNode(blockPos);
        }
    }

    @Override
    public void onRemove(BlockState blockState, World level, BlockPos blockPos, BlockState blockState2, boolean moving) {
        if (blockState.getBlock() != blockState2.getBlock()) {
            TileEntity tileEntity = level.getBlockEntity(blockPos);

            if (tileEntity instanceof BlockEntityMultiCrafter) {
                BlockEntityMultiCrafter tile = (BlockEntityMultiCrafter) tileEntity;
                if (tile.getMultiBlock() != null) {
                    tile.getMultiBlock().detachBlock(tile, false);
                }
            }

            if (!level.isClientSide) {
                INetworkNodeManager manager = API.instance().getNetworkNodeManager((ServerWorld) level);
                INetworkNode node = manager.getNode(blockPos);

                if (node instanceof CraftingNode) {
                    CraftingNode craftingNode = (CraftingNode) node;
                    if (craftingNode.patterns != null) {
                        for (int i = 0; i < craftingNode.patterns.getSlots(); i++) {
                            ItemStack stack = craftingNode.patterns.getStackInSlot(i);

                            if (!stack.isEmpty()) {
                                InventoryHelper.dropItemStack(level, blockPos.getX(), blockPos.getY(), blockPos.getZ(), stack);
                            }
                        }
                    }
                }

                if (node != null && node.getNetwork() != null) {
                    node.getNetwork().getCraftingManager().invalidate();
                    node.getNetwork().markDirty();
                    node.getNetwork().getNodeGraph().invalidate(Action.PERFORM, level, blockPos);
                }

                manager.removeNode(blockPos);
                manager.markForSaving();
            }

            level.removeBlockEntity(blockPos);
        }

        super.onRemove(blockState, level, blockPos, blockState2, moving);
    }
}

