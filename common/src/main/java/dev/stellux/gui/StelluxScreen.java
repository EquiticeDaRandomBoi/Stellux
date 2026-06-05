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

    // colors
    private static final int BG      = 0xF2101014;
    private static final int SIDEBAR = 0xFF14141A;
    private static final int BORDER  = 0xFF222230;
    private static final int ACCENT  = 0xFF6650EE;
    private static final int SEL_BG  = 0xFF1C1C2C;
    private static final int ROW_HVR = 0xFF181820;
    private static final int TXT_HI  = 0xFFEEEEFF;
    private static final int TXT_MID = 0xFFAAAAAF;
    private static final int TXT_DIM = 0xFF66667A;

    // layout
    private static final int LEFT_W   = 172;
    private static final int HEADER_H = 42;
    private static final int PAD      = 10;
    private static final int ROW_H    = 26;
    private static final int ENTRY_H  = 22;
    private static final int ENTRY_GAP = 3;
    private static final int SCROLLBAR_W = 4;

    private final Screen parent;
    private final List<ModRegistration> mods = new ArrayList<>();
    private int selectedIndex = 0;

    // settings widgets are managed manually (not added to Screen's renderable list)
    // so we can apply scissor and scroll correctly
    private final List<AbstractSettingsWidget> settingsWidgets = new ArrayList<>();
    private int settingsScrollOffset = 0;

    public StelluxScreen(Screen parent) {
        super(Component.literal("Stellux"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        mods.clear();
        mods.addAll(StelluxAPI.getRegistry().values());
        for (ModRegistration reg : mods) StelluxConfig.load(reg);

        settingsScrollOffset = 0;
        rebuildSettingsWidgets();

        // Close button lives in the header — no overlap with settings content
        addRenderableWidget(
            Button.builder(Component.literal("Close"), btn -> onClose())
                .pos(width - 58 - PAD, (HEADER_H - 20) / 2)
                .size(58, 20)
                .build()
        );
    }

    // --- scroll helpers ---

    private int totalSettingsHeight() {
        if (mods.isEmpty()) return 0;
        int n = mods.get(selectedIndex).getEntries().size();
        return n * (ENTRY_H + ENTRY_GAP) - ENTRY_GAP;
    }

    private int panelH() {
        return height - HEADER_H;
    }

    private int maxScroll() {
        return Math.max(0, totalSettingsHeight() - panelH() + PAD * 2);
    }

    private void clampScroll() {
        settingsScrollOffset = Math.max(0, Math.min(settingsScrollOffset, maxScroll()));
    }

    // --- widget management ---

    private void rebuildSettingsWidgets() {
        settingsWidgets.clear();
        setFocused(null);
        if (mods.isEmpty()) return;

        clampScroll();

        ModRegistration reg = mods.get(selectedIndex);
        int px = LEFT_W + PAD;
        int pw = width - px - PAD - SCROLLBAR_W - 2;
        int topClip = HEADER_H;
        int bottomClip = height;

        int y = HEADER_H + PAD - settingsScrollOffset;
        for (SettingsEntry<?> entry : reg.getEntries()) {
            // only create widget if it overlaps the visible panel
            if (y + ENTRY_H > topClip && y < bottomClip) {
                settingsWidgets.add(SettingsWidgetFactory.create(entry, px, y, pw, ENTRY_H));
            }
            y += ENTRY_H + ENTRY_GAP;
        }
    }

    // --- render ---

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, BG);
        drawSidebar(g, mouseX, mouseY);
        drawHeader(g);
        g.vLine(LEFT_W, 0, height, BORDER);

        // scissor the settings area so scrolled-out widgets don't bleed into the header or off-screen
        g.enableScissor(LEFT_W + 1, HEADER_H, width, height);
        int smx = (mouseX > LEFT_W && mouseY > HEADER_H) ? mouseX : -9999;
        int smy = (mouseX > LEFT_W && mouseY > HEADER_H) ? mouseY : -9999;
        for (AbstractSettingsWidget w : settingsWidgets) {
            w.render(g, smx, smy, delta);
        }
        g.disableScissor();

        drawScrollbar(g);

        // render screen-level widgets (Close button) — these are NOT scissored
        super.render(g, mouseX, mouseY, delta);
    }

    private void drawSidebar(GuiGraphics g, int mouseX, int mouseY) {
        g.fill(0, 0, LEFT_W, height, SIDEBAR);
        g.fill(0, 0, LEFT_W, HEADER_H, 0xFF101018);
        g.drawString(font, "Stellux", PAD, (HEADER_H - 8) / 2, ACCENT);
        g.fill(0, HEADER_H - 1, LEFT_W, HEADER_H, BORDER);

        if (mods.isEmpty()) {
            g.drawString(font, "No mods registered", PAD, HEADER_H + PAD, TXT_DIM);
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
            int col = sel ? TXT_HI : (hov ? TXT_MID : 0xFF888899);
            g.drawString(font, mods.get(i).getDisplayName(), PAD + 6, y + (ROW_H - 8) / 2, col);
            y += ROW_H;
        }
    }

    private void drawHeader(GuiGraphics g) {
        g.fill(LEFT_W + 1, 0, width, HEADER_H, 0xFF0D0D12);
        g.fill(LEFT_W + 1, HEADER_H - 1, width, HEADER_H, BORDER);
        if (!mods.isEmpty()) {
            g.drawString(font, mods.get(selectedIndex).getDisplayName(), LEFT_W + PAD + 2, (HEADER_H - 8) / 2, TXT_HI);
        } else {
            g.drawString(font, "No mods found", LEFT_W + PAD + 2, (HEADER_H - 8) / 2, TXT_DIM);
            int cx = (LEFT_W + width) / 2, cy = height / 2;
            g.drawCenteredString(font, "No mods are registered with Stellux yet.", cx, cy - 10, TXT_DIM);
            g.drawCenteredString(font, "Call StelluxAPI.register(...) in your mod init.", cx, cy + 4, 0xFF444455);
        }
    }

    private void drawScrollbar(GuiGraphics g) {
        int max = maxScroll();
        if (max <= 0) return;

        int trackX = width - SCROLLBAR_W - 2;
        int trackTop = HEADER_H + 2;
        int trackH = height - HEADER_H - 4;

        g.fill(trackX, trackTop, trackX + SCROLLBAR_W, trackTop + trackH, 0xFF1A1A28);

        float ratio = (float) settingsScrollOffset / max;
        int thumbH = Math.max(20, trackH * panelH() / (totalSettingsHeight() + PAD * 2));
        int thumbY = trackTop + (int) (ratio * (trackH - thumbH));
        g.fill(trackX, thumbY, trackX + SCROLLBAR_W, thumbY + thumbH, 0xFF6650EE);
    }

    // --- input ---

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean focused) {
        double mx = event.x(), my = event.y();

        // sidebar mod selection
        if (mx >= 0 && mx < LEFT_W && my >= HEADER_H) {
            int y = HEADER_H + 4;
            for (int i = 0; i < mods.size(); i++) {
                if (my >= y && my < y + ROW_H) {
                    if (selectedIndex != i) {
                        selectedIndex = i;
                        settingsScrollOffset = 0;
                        rebuildSettingsWidgets();
                    }
                    return true;
                }
                y += ROW_H;
            }
            return true; // absorb clicks in sidebar even on empty space
        }

        // settings panel — only route if click is below header
        if (mx > LEFT_W && my > HEADER_H) {
            // open dropdowns get priority
            for (AbstractSettingsWidget w : settingsWidgets) {
                if (w instanceof DropdownWidget<?> dw && dw.isOpen()) {
                    if (dw.mouseClicked(event, focused)) return true;
                    dw.close();
                    return true;
                }
            }
            // normal widget dispatch
            for (AbstractSettingsWidget w : settingsWidgets) {
                if (w.mouseClicked(event, focused)) {
                    setFocused(w);
                    return true;
                }
            }
        }

        // header widgets (Close button etc)
        return super.mouseClicked(event, focused);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (getFocused() instanceof AbstractSettingsWidget w) {
            return w.mouseDragged(event, dx, dy);
        }
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (getFocused() instanceof AbstractSettingsWidget w) {
            return w.mouseReleased(event);
        }
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double hScroll, double vScroll) {
        if (mx > LEFT_W && my > HEADER_H) {
            settingsScrollOffset -= (int) (vScroll * 12);
            clampScroll();
            rebuildSettingsWidgets();
            return true;
        }
        return false;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (getFocused() instanceof AbstractSettingsWidget w) {
            return w.keyPressed(event);
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean charTyped(net.minecraft.client.input.CharacterEvent event) {
        if (getFocused() instanceof AbstractSettingsWidget w) {
            return w.charTyped(event);
        }
        return super.charTyped(event);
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
