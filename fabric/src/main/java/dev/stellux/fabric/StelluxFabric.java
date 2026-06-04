package dev.stellux.fabric;

import dev.stellux.config.StelluxConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public class StelluxFabric implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        StelluxConfig.init(FabricLoader.getInstance().getConfigDir());
    }
}
