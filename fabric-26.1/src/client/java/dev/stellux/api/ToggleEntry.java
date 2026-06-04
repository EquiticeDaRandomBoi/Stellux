package dev.stellux.api;

import java.util.function.Consumer;
import java.util.function.Supplier;

public final class ToggleEntry extends SettingsEntry<Boolean> {

    private final Supplier<Boolean> getter;
    private final Consumer<Boolean> setter;

    private ToggleEntry(String id, String label, Supplier<Boolean> getter, Consumer<Boolean> setter) {
        super(id, label, EntryType.TOGGLE);
        this.getter = getter;
        this.setter = setter;
    }

    public static ToggleEntry of(String id, String label, Supplier<Boolean> getter, Consumer<Boolean> setter) {
        return new ToggleEntry(id, label, getter, setter);
    }

    @Override
    public Boolean getValue() { return getter.get(); }

    @Override
    public void setValue(Boolean value) { setter.accept(value); }
}
