package dev.stellux.api;

public final class LabelEntry extends SettingsEntry<String> {

    private final String text;

    private LabelEntry(String id, String text) {
        super(id, text, EntryType.LABEL);
        this.text = text;
    }

    public static LabelEntry of(String id, String text) {
        return new LabelEntry(id, text);
    }

    @Override
    public String getValue() { return text; }

    @Override
    public void setValue(String value) {}
}
