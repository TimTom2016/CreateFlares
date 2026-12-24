package com.timtom2016.create_flares;

import com.timtom2016.create_flares.CreateFlares;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = CreateFlares.MODID, dist = Dist.CLIENT)
public class CreateFlaresClient {
    public CreateFlaresClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }
}