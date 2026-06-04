package dev.stellux.gui.widget;

import dev.stellux.api.SettingsEntry;
import dev.stellux.api.SliderEntry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.MouseButtonEvent;

public class SliderWidget<T extends Number> extends AbstractSettingsWidget {

    private static final int SW = 100;
    private static final int SH = 8;
    private final SliderEntry<T> slider;

    public SliderWidget(SliderEntry<T> entry, int x, int y, int width, int height) {
        super(entry, x, y, width, height);
        this.slider = entry;
    }

    @Override
    public void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.drawString(Minecraft.getInstance().font, slider.getLabel(), getX() + 2, getY() + (height - 8) / 2, isHovered ? 0xFFFFFFFF : 0xFFCCCCCC);
        int sx = getX() + width - SW - 4;
        int sy = getY() + (height - SH) / 2;
        g.fill(sx, sy, sx + SW, sy + SH, 0xFF444444);
        int kx = sx + (int) (computeRatio() * (SW - 8));
        g.fill(kx, sy - 2, kx + 8, sy + SH + 2, 0xFF9999FF);
        String val = formatValue();
        int vw = Minecraft.getInstance().font.width(val);
        g.drawString(Minecraft.getInstance().font, val, sx + SW / 2 - vw / 2, getY() + (height - 8) / 2, 0xFFFFFFFF);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean focused) {
        updateValue(event.x());
    }

    @Override
    protected void onDrag(MouseButtonEvent event, double dx, double dy) {
        updateValue(event.x());
    }

    @Override
    public void onRelease(MouseButtonEvent event) {
        playButtonClickSound(Minecraft.getInstance().getSoundManager());
    }

    private float computeRatio() {
        double v = slider.getValue().doubleValue(), mn = slider.getMin().doubleValue(), mx = slider.getMax().doubleValue();
        return mx <= mn ? 0 : (float) ((v - mn) / (mx - mn));
    }

    private String formatValue() {
        return slider.getType() == SettingsEntry.EntryType.SLIDER_FLOAT
            ? String.format("%.2f", slider.getValue().floatValue())
            : String.valueOf(slider.getValue().intValue());
    }

    @SuppressWarnings("unchecked")
    private void updateValue(double mouseX) {
        int sx = getX() + width - SW - 4;
        float ratio = (float) Math.clamp((mouseX - sx) / SW, 0.0, 1.0);
        double mn = slider.getMin().doubleValue(), mx = slider.getMax().doubleValue();
        double raw = mn + ratio * (mx - mn);
        if (slider.getType() == SettingsEntry.EntryType.SLIDER_FLOAT)
            ((SliderEntry<Float>) slider).setValue((float) raw);
        else
            ((SliderEntry<Integer>) slider).setValue((int) Math.round(raw));
    }
}
