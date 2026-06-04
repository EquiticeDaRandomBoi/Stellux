package dev.stellux.fabric;

import dev.stellux.api.*;
import dev.stellux.config.StelluxConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

import java.util.List;

public class StelluxFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        StelluxConfig.init(FabricLoader.getInstance().getConfigDir());

        if (FabricLoader.getInstance().isDevelopmentEnvironment() || Boolean.getBoolean("stellux.demo")) {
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
