package dev.stellux.api;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Entry point other mods use to register settings with Stellux.
 *
 * <pre>{@code
 * StelluxAPI.register(
 *     ModRegistration.builder("mymod", "My Mod")
 *         .icon(Identifier.fromNamespaceAndPath("mymod", "textures/gui/icon.png"))
 *         .entry(ToggleEntry.of("enabled", "Enable Feature", () -> MyConfig.enabled, v -> MyConfig.enabled = v))
 *         .entry(SliderEntry.ofInt("speed", "Speed", 1, 20, () -> MyConfig.speed, v -> MyConfig.speed = v))
 *         .build()
 * );
 * }</pre>
 */
public final class StelluxAPI {

    private static final Map<String, ModRegistration> REGISTRY = new LinkedHashMap<>();

    private StelluxAPI() {}

    public static void register(ModRegistration registration) {
        if (registration == null) throw new IllegalArgumentException("registration cannot be null");
        REGISTRY.put(registration.getModId(), registration);
    }

    public static Map<String, ModRegistration> getRegistry() {
        return Collections.unmodifiableMap(REGISTRY);
    }

    public static boolean isRegistered(String modId) {
        return REGISTRY.containsKey(modId);
    }
}
