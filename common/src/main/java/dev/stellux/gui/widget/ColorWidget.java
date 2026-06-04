package dev.stellux.gui.widget;

import dev.stellux.api.ColorEntry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import org.lwjgl.glfw.GLFW;

public class ColorWidget extends AbstractSettingsWidget {

    private static final int SWATCH = 14;
    private final ColorEntry colorEntry;
    private boolean editing = false;
    private StringBuilder hexInput = new StringBuilder();

    public ColorWidget(ColorEntry entry, int x, int y, int width, int height) {
        super(entry, x, y, width, height);
        this.colorEntry = entry;
    }

    @Override
    public void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.drawString(Minecraft.getInstance().font, colorEntry.getLabel(), getX() + 2, getY() + (height - 8) / 2, isHovered ? 0xFFFFFFFF : 0xFFCCCCCC);
        int sx = getX() + width - SWATCH - 4;
        int sy = getY() + (height - SWATCH) / 2;
        g.fill(sx - 1, sy - 1, sx + SWATCH + 1, sy + SWATCH + 1, 0xFFAAAAAA);
        g.fill(sx, sy, sx + SWATCH, sy + SWATCH, colorEntry.getValue() | 0xFF000000);
        if (editing) {
            String display = "#" + hexInput + (hexInput.length() < 6 ? "_" : "");
            g.fill(getX() + width - 86, getY() + 2, sx - 2, getY() + height - 2, 0xFF222244);
            g.drawString(Minecraft.getInstance().font, display, getX() + width - 84, getY() + (height - 8) / 2, 0xFFFFFFFF);
        }
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean focused) {
        if (editing) {
            applyHex();
            editing = false;
        } else {
            hexInput = new StringBuilder(String.format("%06X", colorEntry.getValue() & 0xFFFFFF));
            editing = true;
        }
        playButtonClickSound(Minecraft.getInstance().getSoundManager());
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (!editing) return false;
        int key = event.key();
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) { applyHex(); editing = false; return true; }
        if (key == GLFW.GLFW_KEY_ESCAPE) { editing = false; return true; }
        if (key == GLFW.GLFW_KEY_BACKSPACE && hexInput.length() > 0) { hexInput.deleteCharAt(hexInput.length() - 1); return true; }
        return false;
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (!editing || hexInput.length() >= 6) return false;
        char c = (char) event.codepoint();
        if ("0123456789abcdefABCDEF".indexOf(c) >= 0) {
            hexInput.append(c);
            if (hexInput.length() == 6) applyHex();
            return true;
        }
        return false;
    }

    public boolean isEditing() { return editing; }

    private void applyHex() {
        try {
            String s = hexInput.toString();
            while (s.length() < 6) s += "0";
            colorEntry.setValue((int) Long.parseLong(s.substring(0, 6), 16));
        } catch (NumberFormatException ignored) {}
    }
}
