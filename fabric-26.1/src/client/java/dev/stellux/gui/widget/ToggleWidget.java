package dev.stellux.gui.widget;

import dev.stellux.api.ToggleEntry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;

public class ToggleWidget extends AbstractSettingsWidget {

    private static final int TW = 36, TH = 14;
    private final ToggleEntry toggle;

    public ToggleWidget(ToggleEntry entry, int x, int y, int width, int height) {
        super(entry, x, y, width, height);
        this.toggle = entry;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.text(Minecraft.getInstance().font, toggle.getLabel(), getX() + 2, getY() + (height - 8) / 2, isHovered ? 0xFFFFFFFF : 0xFFCCCCCC);
        int tx = getX() + width - TW - 4, ty = getY() + (height - TH) / 2;
        boolean on = toggle.getValue();
        g.fill(tx, ty, tx + TW, ty + TH, on ? 0xFF44AA44 : 0xFF666666);
        int kx = on ? tx + TW - TH : tx;
        g.fill(kx + 1, ty + 1, kx + TH - 1, ty + TH - 1, 0xFFFFFFFF);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean focused) {
        toggle.setValue(!toggle.getValue());
        playButtonClickSound(Minecraft.getInstance().getSoundManager());
    }
}
