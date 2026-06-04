package dev.stellux.api;

import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ModRegistration {

    private final String modId;
    private final String displayName;
    private final Identifier icon;
    private final List<SettingsEntry<?>> entries;

    private ModRegistration(Builder builder) {
        this.modId = builder.modId;
        this.displayName = builder.displayName;
        this.icon = builder.icon;
        this.entries = Collections.unmodifiableList(new ArrayList<>(builder.entries));
    }

    public String getModId() { return modId; }
    public String getDisplayName() { return displayName; }
    public Identifier getIcon() { return icon; }
    public List<SettingsEntry<?>> getEntries() { return entries; }

    public static Builder builder(String modId, String displayName) {
        return new Builder(modId, displayName);
    }

    public static final class Builder {
        private final String modId;
        private final String displayName;
        private Identifier icon;
        private final List<SettingsEntry<?>> entries = new ArrayList<>();

        private Builder(String modId, String displayName) {
            if (modId == null || modId.isBlank()) throw new IllegalArgumentException("modId required");
            if (displayName == null || displayName.isBlank()) throw new IllegalArgumentException("displayName required");
            this.modId = modId;
            this.displayName = displayName;
        }

        public Builder icon(Identifier icon) {
            this.icon = icon;
            return this;
        }

        public Builder entry(SettingsEntry<?> entry) {
            this.entries.add(entry);
            return this;
        }

        public Builder entries(List<SettingsEntry<?>> entries) {
            this.entries.addAll(entries);
            return this;
        }

        public ModRegistration build() {
            return new ModRegistration(this);
        }
    }
}
