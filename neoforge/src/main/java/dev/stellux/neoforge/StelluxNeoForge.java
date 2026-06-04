package dev.stellux.neoforge;

import dev.stellux.config.StelluxConfig;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;

@Mod(value = "stellux", dist = Dist.CLIENT)
public class StelluxNeoForge {

    public StelluxNeoForge(IEventBus modBus, ModContainer container) {
        StelluxConfig.init(FMLPaths.CONFIGDIR.get());
    }
}
