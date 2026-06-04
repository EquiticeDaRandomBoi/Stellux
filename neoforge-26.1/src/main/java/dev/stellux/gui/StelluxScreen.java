package dev.stellux.gui;

import dev.stellux.api.*;
import dev.stellux.config.StelluxConfig;
import dev.stellux.gui.widget.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class StelluxScreen extends Screen {

    private static final int BG        = 0xF2101014;
    private static final int SIDEBAR   = 0xFF14141A;
    private static final int BORDER    = 0xFF222230;
    private static final int ACCENT    = 0xFF6650EE;
    private static final int SEL_BG    = 0xFF1C1C2C;
    private static final int ROW_HVR   = 0xFF181820;
    private static final int TXT_HI    = 0xFFEEEEFF;
    private static final int TXT_MID   = 0xFFAAAAAF;
    private static final int TXT_DIM   = 0xFF66667A;

    private static final int LEFT_W  = 172;
    private static final int HEADER_H = 42;
    private static final int PAD      = 10;
    private static final int ROW_H    = 26;
    private static final int ENTRY_H  = 22;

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
            Button.builder(Component.literal("Close"), btn -> onClose())
                .pos(width - 58 - 6, height - 24 - 6)
                .size(58, 20)
                .build()
        );
    }

    private void rebuildSettingsWidgets() {
        settingsWidgets.forEach(this::removeWidget);
        settingsWidgets.clear();
        setFocused(null);
        if (mods.isEmpty()) return;

        ModRegistration reg = mods.get(selectedIndex);
        int px = LEFT_W + PAD;
        int pw = width - px - PAD;
        int y = HEADER_H + PAD;

        for (SettingsEntry<?> entry : reg.getEntries()) {
            AbstractSettingsWidget w = SettingsWidgetFactory.create(entry, px, y, pw, ENTRY_H);
            settingsWidgets.add(w);
            addRenderableWidget(w);
            y += ENTRY_H + 3;
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, BG);
        drawSidebar(g, mouseX, mouseY);
        drawHeader(g);
        g.verticalLine(LEFT_W, 0, height, BORDER);
        super.extractRenderState(g, mouseX, mouseY, delta);
    }

    private void drawSidebar(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        g.fill(0, 0, LEFT_W, height, SIDEBAR);

        // title row
        g.fill(0, 0, LEFT_W, HEADER_H, 0xFF101018);
        g.text(font, "Stellux", PAD, (HEADER_H - 8) / 2, ACCENT);
        g.fill(0, HEADER_H - 1, LEFT_W, HEADER_H, BORDER);

        if (mods.isEmpty()) {
            g.text(font, "No mods registered", PAD, HEADER_H + PAD, TXT_DIM);
            return;
        }

        int y = HEADER_H + 4;
        for (int i = 0; i < mods.size(); i++) {
            boolean sel = i == selectedIndex;
            boolean hov = mouseX >= 0 && mouseX < LEFT_W && mouseY >= y && mouseY < y + ROW_H;

            if (sel) {
                g.fill(0, y, LEFT_W, y + ROW_H, SEL_BG);
                g.fill(0, y, 3, y + ROW_H, ACCENT);
            } else if (hov) {
                g.fill(0, y, LEFT_W, y + ROW_H, ROW_HVR);
            }

            int color = sel ? TXT_HI : (hov ? TXT_MID : 0xFF888899);
            g.text(font, mods.get(i).getDisplayName(), PAD + 6, y + (ROW_H - 8) / 2, color);
            y += ROW_H;
        }
    }

    private void drawHeader(GuiGraphicsExtractor g) {
        g.fill(LEFT_W + 1, 0, width, HEADER_H, 0xFF0D0D12);
        g.fill(LEFT_W + 1, HEADER_H - 1, width, HEADER_H, BORDER);

        if (!mods.isEmpty()) {
            String name = mods.get(selectedIndex).getDisplayName();
            g.text(font, name, LEFT_W + PAD + 2, (HEADER_H - 8) / 2, TXT_HI);
        } else {
            g.text(font, "No mods found", LEFT_W + PAD + 2, (HEADER_H - 8) / 2, TXT_DIM);
        }

        if (mods.isEmpty()) {
            int cx = (LEFT_W + width) / 2, cy = height / 2;
            String msg = "No mods are registered with Stellux yet.";
            g.centeredText(font, msg, cx, cy - 10, TXT_DIM);
            g.centeredText(font, "Add StelluxAPI.register(...) in your mod's client init.", cx, cy + 4, 0xFF444455);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean focused) {
        double mx = event.x(), my = event.y();

        if (mx >= 0 && mx < LEFT_W && my >= HEADER_H) {
            int y = HEADER_H + 4;
            for (int i = 0; i < mods.size(); i++) {
                if (my >= y && my < y + ROW_H) {
                    if (selectedIndex != i) {
                        selectedIndex = i;
                        rebuildSettingsWidgets();
                    }
                    return true;
                }
                y += ROW_H;
            }
        }

        for (AbstractSettingsWidget w : settingsWidgets) {
            if (w instanceof DropdownWidget<?> dw && dw.isOpen()) {
                if (dw.mouseClicked(event, focused)) return true;
            }
        }

        boolean handled = super.mouseClicked(event, focused);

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
