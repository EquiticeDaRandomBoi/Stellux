# Stellux

Stellux is a client-side settings menu library for Minecraft 1.21.x. It gives any mod a clean, consistent place to put its configuration options without making users hunt through separate screens or config files.

When Stellux is installed, a small **Stellux** button appears in the bottom-right corner of both the main menu and the pause screen. Clicking it opens a full-screen panel with a mod list on the left and that mod's settings on the right.

---

## Supported loaders

- Fabric 0.16+ with Fabric API
- NeoForge 21.4+

---

## For players

Install Stellux like any other mod. Any mod that registers with Stellux will show up in the list automatically. Your settings are saved per-mod to `config/stellux/<modid>.json`.

---

## For mod developers

Add Stellux as a dependency and register your mod during client init. If Stellux is not installed, wrap your registration call in a try/catch or an optional dependency check so your mod still loads fine.

### Dependency (Fabric, gradle.properties)

```
stellux_version=1.0.0
```

```groovy
// build.gradle
modCompileOnlyApi "dev.stellux:stellux-fabric:${stellux_version}"
```

### Registration example

Call `StelluxAPI.register(...)` inside your client initializer:

```java
import dev.stellux.api.*;

public class MyModClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        StelluxAPI.register(
            ModRegistration.builder("mymod", "My Mod")
                .icon(ResourceLocation.fromNamespaceAndPath("mymod", "textures/gui/icon.png"))
                .entry(LabelEntry.of("general_header", "General"))
                .entry(ToggleEntry.of(
                    "enable_feature",
                    "Enable Feature",
                    () -> MyConfig.enableFeature,
                    value -> {
                        MyConfig.enableFeature = value;
                        MyConfig.save();
                    }
                ))
                .entry(SliderEntry.ofInt(
                    "particle_count",
                    "Particle Count",
                    0, 100,
                    () -> MyConfig.particleCount,
                    value -> {
                        MyConfig.particleCount = value;
                        MyConfig.save();
                    }
                ))
                .entry(SliderEntry.ofFloat(
                    "opacity",
                    "Opacity",
                    0.0f, 1.0f,
                    () -> MyConfig.opacity,
                    value -> {
                        MyConfig.opacity = value;
                        MyConfig.save();
                    }
                ))
                .entry(LabelEntry.of("visuals_header", "Visuals"))
                .entry(ColorEntry.of(
                    "highlight_color",
                    "Highlight Color",
                    () -> MyConfig.highlightColor,
                    value -> {
                        MyConfig.highlightColor = value;
                        MyConfig.save();
                    }
                ))
                .entry(DropdownEntry.ofEnum(
                    "render_mode",
                    "Render Mode",
                    RenderMode.class,
                    () -> MyConfig.renderMode,
                    value -> {
                        MyConfig.renderMode = value;
                        MyConfig.save();
                    }
                ))
                .entry(KeybindEntry.of(
                    "toggle_key",
                    "Toggle Key",
                    () -> MyConfig.toggleKey,
                    value -> {
                        MyConfig.toggleKey = value;
                        MyConfig.save();
                    }
                ))
                .build()
        );
    }
}
```

### Available entry types

| Entry class | What it renders |
|---|---|
| `LabelEntry` | Section header / divider |
| `ToggleEntry` | On/off switch |
| `SliderEntry.ofInt` | Integer slider with min/max |
| `SliderEntry.ofFloat` | Float slider with min/max |
| `ColorEntry` | Color swatch with hex input |
| `DropdownEntry.ofEnum` | Enum picker |
| `DropdownEntry.of(List)` | Custom list picker |
| `KeybindEntry` | Click to capture a key |

### Graceful fallback

Stellux is an optional dependency. Wrap registration in a check so your mod works when Stellux is absent:

```java
// Fabric example using FabricLoader
if (FabricLoader.getInstance().isModLoaded("stellux")) {
    StelluxRegistration.register(); // call your registration code here
}
```

---

## Building

```
./gradlew :fabric:build
./gradlew :neoforge:build
```

Jars land in `fabric/build/libs/` and `neoforge/build/libs/`.

---

## License

MIT
