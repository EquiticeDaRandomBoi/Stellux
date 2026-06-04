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
    protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.text(Minecraft.getInstance().font, keybind.getLabel(), getX() + 2, getY() + (height - 8) / 2, isHovered ? 0xFFFFFFFF : 0xFFCCCCCC);
        String name = listening ? "> Press a key <" : GLFW.glfwGetKeyName(keybind.getValue(), 0);
        if (name == null) name = "Key " + keybind.getValue();
        int bw = 80, bx = getX() + width - bw - 4, by = getY() + 2;
        g.fill(bx, by, bx + bw, by + height - 4, listening ? 0xFFAA4444 : (isHovered ? 0xFF555577 : 0xFF333355));
        int nw = Minecraft.getInstance().font.width(name);
        g.text(Minecraft.getInstance().font, name, bx + bw / 2 - nw / 2, by + (height - 4 - 8) / 2, 0xFFFFFFFF);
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
        keybind.setValue(event.key()); listening = false; return true;
    }

    public boolean isListening() { return listening; }
}
