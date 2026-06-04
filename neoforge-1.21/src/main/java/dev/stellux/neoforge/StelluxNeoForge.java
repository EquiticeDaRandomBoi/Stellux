package dev.stellux.neoforge;

import dev.stellux.api.*;
import dev.stellux.config.StelluxConfig;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;

import java.util.List;

@Mod(value = "stellux", dist = Dist.CLIENT)
public class StelluxNeoForge {
    public StelluxNeoForge(IEventBus modBus, ModContainer container) {
        StelluxConfig.init(FMLPaths.CONFIGDIR.get());

        if (Boolean.getBoolean("stellux.demo")) {
            StelluxAPI.register(
                ModRegistration.builder("stellux_demo", "Example Mod")
                    .entry(LabelEntry.of("general", "General"))
                    .entry(ToggleEntry.of("show_hud", "Show HUD overlay",
                        () -> true, v -> {}))
                    .entry(SliderEntry.ofInt("render_distance", "Particle count",
                        0, 64, () -> 24, v -> {}))
                    .entry(SliderEntry.ofFloat("opacity", "Background opacity",
                        0.0f, 1.0f, () -> 0.75f, v -> {}))
                    .entry(LabelEntry.of("visuals", "Visuals"))
                    .entry(ColorEntry.of("color", "Highlight color",
                        () -> 0x6650EE, v -> {}))
                    .entry(DropdownEntry.of("quality", "Render quality",
                        List.of("Fast", "Balanced", "Fancy"), () -> "Balanced", v -> {}))
                    .entry(LabelEntry.of("controls", "Controls"))
                    .entry(KeybindEntry.of("toggle", "Toggle overlay",
                        () -> 79, v -> {}))
                    .build()
            );
        }
    }
}
