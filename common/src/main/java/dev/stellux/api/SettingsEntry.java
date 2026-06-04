package dev.stellux.api;

public abstract class SettingsEntry<T> {

    public enum EntryType {
        TOGGLE,
        SLIDER_INT,
        SLIDER_FLOAT,
        COLOR,
        KEYBIND,
        DROPDOWN,
        LABEL
    }

    private final String id;
    private final String label;
    private final EntryType type;

    protected SettingsEntry(String id, String label, EntryType type) {
        this.id = id;
        this.label = label;
        this.type = type;
    }

    public String getId() { return id; }
    public String getLabel() { return label; }
    public EntryType getType() { return type; }

    public abstract T getValue();
    public abstract void setValue(T value);
}
