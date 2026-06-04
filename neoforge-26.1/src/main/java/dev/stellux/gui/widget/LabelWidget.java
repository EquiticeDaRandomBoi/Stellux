package dev.stellux.gui.widget;

import dev.stellux.api.LabelEntry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;

public class LabelWidget extends AbstractSettingsWidget {

    public LabelWidget(LabelEntry entry, int x, int y, int width, int height) {
        super(entry, x, y, width, height);
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.horizontalLine(getX(), getX() + width, getY() + height - 1, 0xFF555566);
        g.text(Minecraft.getInstance().font, entry.getLabel(), getX() + 2, getY() + (height - 8) / 2, 0xFFAAAAAA);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean focused) {}
}
