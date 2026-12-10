package net.gigabit101.rebornstorage.blockentities;

import com.refinedmods.refinedstorage.tile.NetworkNodeTile;
import com.refinedmods.refinedstorage.tile.data.TileDataParameter;
import net.gigabit101.rebornstorage.init.ModBlocks;
import net.gigabit101.rebornstorage.nodes.AdvancedWirelessTransmitterNode;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BlockEntityAdvancedWirelessTransmitter extends NetworkNodeTile<AdvancedWirelessTransmitterNode> {
    public static final TileDataParameter<Integer, BlockEntityAdvancedWirelessTransmitter> RANGE = new TileDataParameter<>(DataSerializers.INT, 0, (t) -> t.getNode().getRange());

    public BlockEntityAdvancedWirelessTransmitter() {
        super(ModBlocks.ADVANCED_WIRELESS_TRANSMITTER.get());
        this.dataManager.addWatchedParameter(RANGE);
    }

    @Override
    public AdvancedWirelessTransmitterNode createNode(World level, BlockPos blockPos) {
        return new AdvancedWirelessTransmitterNode(level, blockPos);
    }
}
