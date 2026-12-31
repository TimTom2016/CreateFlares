package com.timtom2016.create_flares;

import com.timtom2016.create_flares.content.RetrieverStorageOutline;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import com.timtom2016.create_flares.ponder.FlaresPonderPlugin;
import net.createmod.ponder.foundation.PonderIndex;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = CreateFlares.MODID, dist = Dist.CLIENT)
public class CreateFlaresClient {
    public CreateFlaresClient(IEventBus modEventBus, ModContainer container) {
        CreateFlaresPartialModels.init();
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> RetrieverStorageOutline.tick());
        modEventBus.addListener(FMLClientSetupEvent.class, event -> PonderIndex.addPlugin(new FlaresPonderPlugin()));
    }
}