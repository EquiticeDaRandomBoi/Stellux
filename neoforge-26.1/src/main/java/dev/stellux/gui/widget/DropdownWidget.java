package dev.stellux.gui.widget;

import dev.stellux.api.DropdownEntry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;

import java.util.List;

public class DropdownWidget<T> extends AbstractSettingsWidget {

    private final DropdownEntry<T> dropdown;
    private boolean open = false;

    public DropdownWidget(DropdownEntry<T> entry, int x, int y, int width, int height) {
        super(entry, x, y, width, height);
        this.dropdown = entry;
    }

    @Override
    public void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.text(Minecraft.getInstance().font, dropdown.getLabel(), getX() + 2, getY() + (height - 8) / 2, isHovered ? 0xFFDDDDFF : 0xFFAAAAAF);

        String cur = dropdown.getValue().toString();
        int bw = Math.max(72, Minecraft.getInstance().font.width(cur) + 20);
        int bx = getX() + width - bw - 2;
        int by = getY() + 1;

        g.fill(bx, by, bx + bw, by + height - 2, open ? 0xFF252535 : 0xFF1C1C28);
        g.horizontalLine(bx, bx + bw - 1, by, 0xFF333344);
        g.horizontalLine(bx, bx + bw - 1, by + height - 2, open ? 0xFF6650EE : 0xFF333344);
        g.verticalLine(bx, by, by + height - 2, 0xFF333344);
        g.verticalLine(bx + bw - 1, by, by + height - 2, 0xFF333344);
        g.text(Minecraft.getInstance().font, cur, bx + 5, by + (height - 2 - 8) / 2, 0xFFCCCCEE);
        g.text(Minecraft.getInstance().font, open ? "^" : "v", bx + bw - 9, by + (height - 2 - 8) / 2, 0xFF666677);

        if (open) {
            List<T> opts = dropdown.getOptions();
            int dy = getY() + height + 1;
            g.fill(bx, dy, bx + bw, dy + opts.size() * (height - 2), 0xFF1A1A28);
            g.horizontalLine(bx, bx + bw - 1, dy, 0xFF333344);
            g.verticalLine(bx, dy, dy + opts.size() * (height - 2), 0xFF333344);
            g.verticalLine(bx + bw - 1, dy, dy + opts.size() * (height - 2), 0xFF333344);
            for (int i = 0; i < opts.size(); i++) {
                int oy = dy + i * (height - 2);
                boolean hov = mouseX >= bx && mouseX < bx + bw && mouseY >= oy && mouseY < oy + (height - 2);
                if (hov) g.fill(bx + 1, oy, bx + bw - 1, oy + height - 2, 0xFF252535);
                g.text(Minecraft.getInstance().font, opts.get(i).toString(), bx + 5, oy + ((height - 2) - 8) / 2, hov ? 0xFFDDDDFF : 0xFFAAAAAF);
            }
            g.horizontalLine(bx, bx + bw - 1, dy + opts.size() * (height - 2), 0xFF333344);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean focused) {
        int bw = Math.max(72, Minecraft.getInstance().font.width(dropdown.getValue().toString()) + 20);
        int bx = getX() + width - bw - 2;
        if (open) {
            List<T> opts = dropdown.getOptions();
            int dy = getY() + height + 1;
            for (int i = 0; i < opts.size(); i++) {
                int oy = dy + i * (height - 2);
                if (event.x() >= bx && event.x() < bx + bw && event.y() >= oy && event.y() < oy + (height - 2)) {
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
