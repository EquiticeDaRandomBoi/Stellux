package dev.stellux.gui.widget;

import dev.stellux.api.LabelEntry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.MouseButtonEvent;

public class LabelWidget extends AbstractSettingsWidget {

    public LabelWidget(LabelEntry entry, int x, int y, int width, int height) {
        super(entry, x, y, width, height);
    }

    @Override
    public void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
        String text = entry.getLabel().toUpperCase();
        int ty = getY() + height - 10;
        g.drawString(Minecraft.getInstance().font, text, getX() + 2, ty, 0xFF6650EE);
        g.hLine(getX() + Minecraft.getInstance().font.width(text) + 6, getX() + width, ty + 3, 0xFF252530);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean focused) {}
}
