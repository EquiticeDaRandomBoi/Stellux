package dev.stellux.gui.widget;

import dev.stellux.api.DropdownEntry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.MouseButtonEvent;

import java.util.List;

public class DropdownWidget<T> extends AbstractSettingsWidget {

    private static final int BW = 100;
    private final DropdownEntry<T> dropdown;
    private boolean open = false;

    public DropdownWidget(DropdownEntry<T> entry, int x, int y, int width, int height) {
        super(entry, x, y, width, height);
        this.dropdown = entry;
    }

    @Override
    public void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.drawString(Minecraft.getInstance().font, dropdown.getLabel(), getX() + 2, getY() + (height - 8) / 2, isHovered ? 0xFFFFFFFF : 0xFFCCCCCC);
        int bx = getX() + width - BW - 4, by = getY() + 2;
        g.fill(bx, by, bx + BW, by + height - 4, 0xFF333355);
        g.drawString(Minecraft.getInstance().font, dropdown.getValue().toString() + " v", bx + 4, by + (height - 4 - 8) / 2, 0xFFFFFFFF);
        if (open) {
            List<T> opts = dropdown.getOptions();
            for (int i = 0; i < opts.size(); i++) {
                int dy = getY() + height + i * 14;
                boolean hov = mouseX >= bx && mouseX < bx + BW && mouseY >= dy && mouseY < dy + 14;
                g.fill(bx, dy, bx + BW, dy + 14, hov ? 0xFF444466 : 0xFF222244);
                g.drawString(Minecraft.getInstance().font, opts.get(i).toString(), bx + 4, dy + 3, 0xFFCCCCCC);
            }
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean focused) {
        int bx = getX() + width - BW - 4;
        if (open) {
            List<T> opts = dropdown.getOptions();
            for (int i = 0; i < opts.size(); i++) {
                int dy = getY() + height + i * 14;
                if (event.x() >= bx && event.x() < bx + BW && event.y() >= dy && event.y() < dy + 14) {
                    dropdown.setValue(opts.get(i));
                    open = false;
                    playButtonClickSound(Minecraft.getInstance().getSoundManager());
                    return true;
                }
            }
            open = false;
            return true;
        }
        return super.mouseClicked(event, focused);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean focused) {
        open = true;
        playButtonClickSound(Minecraft.getInstance().getSoundManager());
    }

    public boolean isOpen() { return open; }
}
