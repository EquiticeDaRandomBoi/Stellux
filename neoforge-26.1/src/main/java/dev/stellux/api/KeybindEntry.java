package dev.stellux.api;

import java.util.function.Consumer;
import java.util.function.Supplier;

public final class KeybindEntry extends SettingsEntry<Integer> {

    private final Supplier<Integer> getter;
    private final Consumer<Integer> setter;

    private KeybindEntry(String id, String label, Supplier<Integer> getter, Consumer<Integer> setter) {
        super(id, label, EntryType.KEYBIND);
        this.getter = getter;
        this.setter = setter;
    }

    public static KeybindEntry of(String id, String label, Supplier<Integer> getter, Consumer<Integer> setter) {
        return new KeybindEntry(id, label, getter, setter);
    }

    @Override
    public Integer getValue() { return getter.get(); }

    @Override
    public void setValue(Integer value) { setter.accept(value); }
}
