Stellux is a client-side settings menu library for Minecraft 1.21.x. It gives any mod a clean, consistent place to put its config options without making players hunt through separate screens or files.

A small **Stellux** button sits in the bottom-right corner of the main menu and the pause screen. Clicking it opens a full-screen panel with a scrollable mod list on the left and that mod's settings on the right.

## Features

- Works with Fabric and NeoForge
- Supports toggles, sliders (int and float), color pickers, keybinds, dropdowns, and section labels
- Settings save automatically to `config/stellux/<modid>.json`
- Zero required dependencies beyond Fabric API

## For mod developers

Register your mod during client init:

```java
StelluxAPI.register(
    ModRegistration.builder("mymod", "My Mod")
        .entry(ToggleEntry.of("enabled", "Enable Feature",
            () -> MyConfig.enabled, v -> MyConfig.enabled = v))
        .entry(SliderEntry.ofInt("speed", "Speed", 1, 20,
            () -> MyConfig.speed, v -> MyConfig.speed = v))
        .build()
);
```

Full documentation is on [GitHub](https://github.com/yourname/stellux).
