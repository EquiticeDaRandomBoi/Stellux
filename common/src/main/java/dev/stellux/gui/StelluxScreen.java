package dev.stellux.gui;

import dev.stellux.api.*;
import dev.stellux.config.StelluxConfig;
import dev.stellux.gui.widget.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class StelluxScreen extends Screen {

    private static final int LEFT_W = 160;
    private static final int HEADER_H = 36;
    private static final int PAD = 6;
    private static final int ENTRY_H = 24;

    private final Screen parent;
    private final List<ModRegistration> mods = new ArrayList<>();
    private int selectedIndex = 0;
    private final List<AbstractSettingsWidget> settingsWidgets = new ArrayList<>();

    public StelluxScreen(Screen parent) {
        super(Component.literal("Stellux"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        mods.clear();
        mods.addAll(StelluxAPI.getRegistry().values());
        for (ModRegistration reg : mods) StelluxConfig.load(reg);
        rebuildSettingsWidgets();

        addRenderableWidget(
            Button.builder(Component.literal("Done"), btn -> onClose())
                .pos(width - 64 - PAD, height - 20 - PAD)
                .size(64, 20)
                .build()
        );
    }

    private void rebuildSettingsWidgets() {
        settingsWidgets.forEach(this::removeWidget);
        settingsWidgets.clear();
        setFocused(null);
        if (mods.isEmpty()) return;

        ModRegistration reg = mods.get(selectedIndex);
        int panelX = LEFT_W + PAD * 2;
        int panelW = width - panelX - PAD;
        int y = HEADER_H + PAD;

        for (SettingsEntry<?> entry : reg.getEntries()) {
            AbstractSettingsWidget w = SettingsWidgetFactory.create(entry, panelX, y, panelW, ENTRY_H);
            settingsWidgets.add(w);
            addRenderableWidget(w);
            y += ENTRY_H + 2;
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        renderBackground(g, mouseX, mouseY, delta);
        renderLeftPanel(g, mouseX, mouseY);
        renderRightHeader(g);
        super.render(g, mouseX, mouseY, delta);
    }

    private void renderLeftPanel(GuiGraphics g, int mouseX, int mouseY) {
        g.fill(0, 0, LEFT_W, height, 0xCC1A1A2E);
        g.drawString(font, "Stellux", PAD, PAD, 0xFF9999FF);
        g.hLine(0, LEFT_W, HEADER_H - 2, 0xFF444466);
        int y = HEADER_H + PAD;
        for (int i = 0; i < mods.size(); i++) {
            boolean sel = i == selectedIndex;
            if (sel) g.fill(0, y - 2, LEFT_W - 1, y + 14, 0x99334466);
            g.drawString(font, mods.get(i).getDisplayName(), PAD + 2, y, sel ? 0xFF9999FF : 0xFFCCCCCC);
            y += 18;
        }
    }

    private void renderRightHeader(GuiGraphics g) {
        g.fill(LEFT_W + PAD, 0, width, HEADER_H, 0xCC0D0D1A);
        if (!mods.isEmpty())
            g.drawString(font, mods.get(selectedIndex).getDisplayName() + " Settings", LEFT_W + PAD * 2, PAD, 0xFFFFFFFF);
        g.hLine(LEFT_W + PAD, width, HEADER_H - 2, 0xFF444466);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean focused) {
        double mx = event.x(), my = event.y();

        // Left panel mod selection
        if (mx >= 0 && mx < LEFT_W) {
            int y = HEADER_H + PAD;
            for (int i = 0; i < mods.size(); i++) {
                if (my >= y - 2 && my < y + 14) {
                    if (selectedIndex != i) {
                        selectedIndex = i;
                        rebuildSettingsWidgets();
                    }
                    return true;
                }
                y += 18;
            }
        }

        // Open dropdowns need to intercept any click first
        for (AbstractSettingsWidget w : settingsWidgets) {
            if (w instanceof DropdownWidget<?> dw && dw.isOpen()) {
                if (dw.mouseClicked(event, focused)) return true;
            }
        }

        boolean handled = super.mouseClicked(event, focused);

        // After click, set focus for keyboard-capturing widgets
        for (AbstractSettingsWidget w : settingsWidgets) {
            if (w.isMouseOver(mx, my)) {
                if (w instanceof KeybindWidget || w instanceof ColorWidget) setFocused(w);
                break;
            }
        }

        return handled;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        for (ModRegistration reg : mods) StelluxConfig.save(reg);
        minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return parent != null && parent.isPauseScreen();
    }
}
