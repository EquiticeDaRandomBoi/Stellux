package dev.stellux.gui.widget;

import dev.stellux.api.ToggleEntry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;

public class ToggleWidget extends AbstractSettingsWidget {

    private static final int TW = 32, TH = 12;
    private static final int ON  = 0xFF6650EE;
    private static final int OFF = 0xFF333345;

    private final ToggleEntry toggle;

    public ToggleWidget(ToggleEntry entry, int x, int y, int width, int height) {
        super(entry, x, y, width, height);
        this.toggle = entry;
    }

    @Override
    public void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        int labelColor = isHovered ? 0xFFDDDDFF : 0xFFAAAAAF;
        g.text(Minecraft.getInstance().font, toggle.getLabel(), getX() + 2, getY() + (height - 8) / 2, labelColor);

        int tx = getX() + width - TW - 2;
        int ty = getY() + (height - TH) / 2;
        boolean on = toggle.getValue();

        // track
        g.fill(tx, ty, tx + TW, ty + TH, on ? ON : OFF);
        // track border
        g.horizontalLine(tx, tx + TW - 1, ty, on ? 0xFF8875FF : 0xFF555568);
        g.horizontalLine(tx, tx + TW - 1, ty + TH - 1, on ? 0xFF8875FF : 0xFF555568);
        g.verticalLine(tx, ty, ty + TH, on ? 0xFF8875FF : 0xFF555568);
        g.verticalLine(tx + TW - 1, ty, ty + TH, on ? 0xFF8875FF : 0xFF555568);
        // knob
        int kx = on ? tx + TW - TH + 1 : tx + 1;
        g.fill(kx, ty + 1, kx + TH - 2, ty + TH - 1, 0xFFEEEEFF);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean focused) {
        toggle.setValue(!toggle.getValue());
        playButtonClickSound(Minecraft.getInstance().getSoundManager());
    }
}
