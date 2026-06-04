package dev.stellux.gui.widget;

import dev.stellux.api.KeybindEntry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import org.lwjgl.glfw.GLFW;

public class KeybindWidget extends AbstractSettingsWidget {

    private final KeybindEntry keybind;
    private boolean listening = false;

    public KeybindWidget(KeybindEntry entry, int x, int y, int width, int height) {
        super(entry, x, y, width, height);
        this.keybind = entry;
    }

    @Override
    public void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.text(Minecraft.getInstance().font, keybind.getLabel(), getX() + 2, getY() + (height - 8) / 2, isHovered ? 0xFFDDDDFF : 0xFFAAAAAF);

        String name = listening ? "Press a key..." : resolveKeyName();
        int bw = Minecraft.getInstance().font.width(name) + 12;
        int bx = getX() + width - bw - 2;
        int by = getY() + 1;

        int bgColor = listening ? 0xFF3D1E5E : (isHovered ? 0xFF252535 : 0xFF1C1C28);
        g.fill(bx, by, bx + bw, by + height - 2, bgColor);
        g.horizontalLine(bx, bx + bw - 1, by, listening ? 0xFF6650EE : 0xFF333344);
        g.horizontalLine(bx, bx + bw - 1, by + height - 2, listening ? 0xFF6650EE : 0xFF333344);
        g.verticalLine(bx, by, by + height - 2, listening ? 0xFF6650EE : 0xFF333344);
        g.verticalLine(bx + bw - 1, by, by + height - 2, listening ? 0xFF6650EE : 0xFF333344);
        g.text(Minecraft.getInstance().font, name, bx + 6, by + (height - 2 - 8) / 2, listening ? 0xFFCCAAFF : 0xFFBBBBCC);
    }

    private String resolveKeyName() {
        String n = GLFW.glfwGetKeyName(keybind.getValue(), 0);
        if (n != null) return n.toUpperCase();
        return switch (keybind.getValue()) {
            case GLFW.GLFW_KEY_SPACE -> "SPACE";
            case GLFW.GLFW_KEY_ESCAPE -> "ESC";
            case GLFW.GLFW_KEY_LEFT_SHIFT, GLFW.GLFW_KEY_RIGHT_SHIFT -> "SHIFT";
            case GLFW.GLFW_KEY_LEFT_CONTROL, GLFW.GLFW_KEY_RIGHT_CONTROL -> "CTRL";
            case GLFW.GLFW_KEY_LEFT_ALT, GLFW.GLFW_KEY_RIGHT_ALT -> "ALT";
            default -> "KEY " + keybind.getValue();
        };
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean focused) {
        listening = !listening;
        playButtonClickSound(Minecraft.getInstance().getSoundManager());
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (!listening) return false;
        if (event.key() == GLFW.GLFW_KEY_ESCAPE) { listening = false; return true; }
        keybind.setValue(event.key());
        listening = false;
        return true;
    }

    public boolean isListening() { return listening; }
}
