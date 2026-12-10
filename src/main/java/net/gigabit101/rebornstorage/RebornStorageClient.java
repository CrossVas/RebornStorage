package net.gigabit101.rebornstorage;

import com.refinedmods.refinedstorage.apiimpl.API;
import com.refinedmods.refinedstorage.screen.KeyInputListener;
import net.gigabit101.rebornstorage.client.KeyBindings;
import net.gigabit101.rebornstorage.containers.ContainerMultiCrafter;
import net.gigabit101.rebornstorage.core.multiblock.events.MultiblockClientTickHandler;
import net.gigabit101.rebornstorage.init.ModBlocks;
import net.gigabit101.rebornstorage.init.ModItems;
import net.gigabit101.rebornstorage.init.ModScreens;
import net.gigabit101.rebornstorage.packet.PacketChangeMode;
import net.gigabit101.rebornstorage.packet.PacketHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.RenderTypeLookup;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class RebornStorageClient {
    @SubscribeEvent
    public static void clientInit(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ModScreens.init();
            MinecraftForge.EVENT_BUS.register(new MultiblockClientTickHandler());
            MinecraftForge.EVENT_BUS.addListener(RebornStorageClient::onKeyInput);
            RenderTypeLookup.setRenderLayer(ModBlocks.BLOCK_ADVANCED_WIRELESS_TRANSMITTER.get(), RenderType.cutout());
            ClientRegistry.registerKeyBinding(KeyBindings.OPEN_WIRELESS_CRAFTING_GRID);
            ClientRegistry.registerKeyBinding(KeyBindings.MODE_SWITCH_WIRELESS_CRAFTING_GRID);

            API.instance().addPatternRenderHandler(pattern -> {
                Minecraft minecraft = Minecraft.getInstance();

                if (minecraft.player == null || !(minecraft.player.containerMenu instanceof ContainerMultiCrafter)) {
                    return false;
                }

                ContainerMultiCrafter container = (ContainerMultiCrafter) minecraft.player.containerMenu;

                for (int i = 0; i < container.patternSlotCount; i++) {
                    if (container.getSlot(i).getItem() == pattern) {
                        return true;
                    }
                }

                return false;
            });
        });
    }

    public static void onKeyInput(InputEvent.KeyInputEvent event) {
        if (Minecraft.getInstance().player != null) {
            if (KeyBindings.OPEN_WIRELESS_CRAFTING_GRID.consumeClick()) {
                KeyInputListener.findAndOpen(ModItems.WIRELESS_GRID.get(), ModItems.CREATIVE_WIRELESS_GRID.get());
            }
            if (KeyBindings.MODE_SWITCH_WIRELESS_CRAFTING_GRID.consumeClick() && event.getAction() == 1) {
                PacketHandler.sendToServer(new PacketChangeMode());
            }
        }
    }

    @SubscribeEvent
    public static void textureStitch(TextureStitchEvent.Pre event) {
        event.addSprite(new ResourceLocation(Constants.MOD_ID, "items/grid"));
    }
}
