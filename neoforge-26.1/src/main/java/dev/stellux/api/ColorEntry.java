package dev.stellux.api;

import java.util.function.Consumer;
import java.util.function.Supplier;

public final class ColorEntry extends SettingsEntry<Integer> {

    private final boolean allowAlpha;
    private final Supplier<Integer> getter;
    private final Consumer<Integer> setter;

    private ColorEntry(String id, String label, boolean allowAlpha, Supplier<Integer> getter, Consumer<Integer> setter) {
        super(id, label, EntryType.COLOR);
        this.allowAlpha = allowAlpha;
        this.getter = getter;
        this.setter = setter;
    }

    public static ColorEntry of(String id, String label, Supplier<Integer> getter, Consumer<Integer> setter) {
        return new ColorEntry(id, label, false, getter, setter);
    }

    public static ColorEntry ofWithAlpha(String id, String label, Supplier<Integer> getter, Consumer<Integer> setter) {
        return new ColorEntry(id, label, true, getter, setter);
    }

    public boolean allowsAlpha() { return allowAlpha; }

    @Override
    public Integer getValue() { return getter.get(); }

    @Override
    public void setValue(Integer value) { setter.accept(value); }
}
