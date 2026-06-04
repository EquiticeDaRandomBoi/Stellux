package dev.stellux.gui.widget;

import dev.stellux.api.SettingsEntry;
import dev.stellux.api.SliderEntry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;

public class SliderWidget<T extends Number> extends AbstractSettingsWidget {

    private static final int SW = 96, SH = 6;
    private static final int TRACK = 0xFF2A2A3C;
    private static final int FILL  = 0xFF6650EE;
    private static final int KNOB  = 0xFFCCCCEE;

    private final SliderEntry<T> slider;

    public SliderWidget(SliderEntry<T> entry, int x, int y, int width, int height) {
        super(entry, x, y, width, height);
        this.slider = entry;
    }

    @Override
    public void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.text(Minecraft.getInstance().font, slider.getLabel(), getX() + 2, getY() + (height - 8) / 2, isHovered ? 0xFFDDDDFF : 0xFFAAAAAF);

        int sx = getX() + width - SW - 2;
        int sy = getY() + (height - SH) / 2;

        // track background
        g.fill(sx, sy, sx + SW, sy + SH, TRACK);
        // filled portion
        int filled = (int) (computeRatio() * SW);
        if (filled > 0) g.fill(sx, sy, sx + filled, sy + SH, FILL);
        // knob
        int kx = sx + filled - 3;
        g.fill(kx, sy - 2, kx + 6, sy + SH + 2, KNOB);

        // value label above knob
        String val = formatValue();
        int vw = Minecraft.getInstance().font.width(val);
        g.text(Minecraft.getInstance().font, val, getX() + width - SW - 2 - vw - 4, getY() + (height - 8) / 2, 0xFF888899);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean focused) { updateValue(event.x()); }

    @Override
    protected void onDrag(MouseButtonEvent event, double dx, double dy) { updateValue(event.x()); }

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
        int sx = getX() + width - SW - 2;
        float r = (float) Math.clamp((mouseX - sx) / SW, 0.0, 1.0);
        double mn = slider.getMin().doubleValue(), mx = slider.getMax().doubleValue(), raw = mn + r * (mx - mn);
        if (slider.getType() == SettingsEntry.EntryType.SLIDER_FLOAT)
            ((SliderEntry<Float>) slider).setValue((float) raw);
        else
            ((SliderEntry<Integer>) slider).setValue((int) Math.round(raw));
    }
}
