package dev.stellux.api;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class DropdownEntry<T> extends SettingsEntry<T> {

    private final List<T> options;
    private final Supplier<T> getter;
    private final Consumer<T> setter;

    private DropdownEntry(String id, String label, List<T> options, Supplier<T> getter, Consumer<T> setter) {
        super(id, label, EntryType.DROPDOWN);
        this.options = List.copyOf(options);
        this.getter = getter;
        this.setter = setter;
    }

    public static <T> DropdownEntry<T> of(String id, String label, List<T> options,
            Supplier<T> getter, Consumer<T> setter) {
        return new DropdownEntry<>(id, label, options, getter, setter);
    }

    public static <E extends Enum<E>> DropdownEntry<E> ofEnum(String id, String label, Class<E> enumClass,
            Supplier<E> getter, Consumer<E> setter) {
        return new DropdownEntry<>(id, label, List.of(enumClass.getEnumConstants()), getter, setter);
    }

    public List<T> getOptions() { return options; }

    @Override
    public T getValue() { return getter.get(); }

    @Override
    public void setValue(T value) { setter.accept(value); }
}
