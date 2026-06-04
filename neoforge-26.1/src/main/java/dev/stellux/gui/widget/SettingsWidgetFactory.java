package dev.stellux.gui.widget;

import dev.stellux.api.*;

public final class SettingsWidgetFactory {

    private SettingsWidgetFactory() {}

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static AbstractSettingsWidget create(SettingsEntry<?> entry, int x, int y, int width, int height) {
        return switch (entry.getType()) {
            case TOGGLE -> new ToggleWidget((ToggleEntry) entry, x, y, width, height);
            case SLIDER_INT, SLIDER_FLOAT -> new SliderWidget((SliderEntry) entry, x, y, width, height);
            case COLOR -> new ColorWidget((ColorEntry) entry, x, y, width, height);
            case KEYBIND -> new KeybindWidget((KeybindEntry) entry, x, y, width, height);
            case DROPDOWN -> new DropdownWidget((DropdownEntry) entry, x, y, width, height);
            case LABEL -> new LabelWidget((LabelEntry) entry, x, y, width, height);
        };
    }
}
