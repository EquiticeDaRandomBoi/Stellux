package dev.stellux.api;

import java.util.function.Consumer;
import java.util.function.Supplier;

public final class SliderEntry<T extends Number> extends SettingsEntry<T> {

    private final T min;
    private final T max;
    private final Supplier<T> getter;
    private final Consumer<T> setter;

    private SliderEntry(String id, String label, EntryType type, T min, T max, Supplier<T> getter, Consumer<T> setter) {
        super(id, label, type);
        this.min = min;
        this.max = max;
        this.getter = getter;
        this.setter = setter;
    }

    public static SliderEntry<Integer> ofInt(String id, String label, int min, int max,
            Supplier<Integer> getter, Consumer<Integer> setter) {
        return new SliderEntry<>(id, label, EntryType.SLIDER_INT, min, max, getter, setter);
    }

    public static SliderEntry<Float> ofFloat(String id, String label, float min, float max,
            Supplier<Float> getter, Consumer<Float> setter) {
        return new SliderEntry<>(id, label, EntryType.SLIDER_FLOAT, min, max, getter, setter);
    }

    public T getMin() { return min; }
    public T getMax() { return max; }

    @Override
    public T getValue() { return getter.get(); }

    @Override
    public void setValue(T value) { setter.accept(value); }
}
