package dev.stellux.gui.widget;

import dev.stellux.api.SettingsEntry;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

public abstract class AbstractSettingsWidget extends AbstractWidget {

    protected final SettingsEntry<?> entry;

    public AbstractSettingsWidget(SettingsEntry<?> entry, int x, int y, int width, int height) {
        super(x, y, width, height, Component.literal(entry.getLabel()));
        this.entry = entry;
    }

    @Override
    protected abstract void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta);

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
