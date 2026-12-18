package de.x4stro.essentials;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class ColorScreen extends ThemedScreen {
    private static final String[] NAMES = {"Hintergrund", "Rahmen", "Text", "Akzent"};
    private final TextFieldWidget[] hex = new TextFieldWidget[4];
    private boolean updating = false;

    public ColorScreen(Screen parent) {
        super("Farben", parent);
        this.panelW = 400;
        this.panelH = 244;
    }

    @Override
    protected String subtitle() {
        return "Eigenes Design bearbeiten";
    }

    private static String hex(int v) {
        return String.format("#%06X", v & 0xFFFFFF);
    }

    private static Integer parse(String s) {
        s = s.trim();
        if (s.startsWith("#")) s = s.substring(1);
        if (s.length() != 6) return null;
        try {
            return Integer.parseInt(s, 16);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void adjust(int row, int k, int delta) {
        Config c = Config.get();
        int sh = 16 - 8 * k;
        int v = c.getCustom(row);
        int ch = Math.max(0, Math.min(255, ((v >> sh) & 255) + delta));
        v = (v & ~(255 << sh)) | (ch << sh);
        c.setCustom(row, v);
        c.save();
        updating = true;
        hex[row].setText(hex(v));
        updating = false;
    }

    @Override
    protected void build() {
        Config c = Config.get();
        String[] ch = {"R", "G", "B"};

        for (int r = 0; r < 4; r++) {
            final int row = r;
            int y = py + 46 + r * 30;

            TextFieldWidget f = new TextFieldWidget(this.textRenderer, px + 118, y + 1, 64, 20, Text.literal(NAMES[r]));
            f.setMaxLength(7);
            f.setText(hex(c.getCustom(r)));
            f.setChangedListener(s -> {
                if (updating) return;
                Integer v = parse(s);
                if (v != null) {
                    c.setCustom(row, v);
                    c.save();
                }
            });
            addDrawableChild(f);
            hex[r] = f;

            for (int k = 0; k < 3; k++) {
                final int kk = k;
                tile(px + 190 + (k * 2) * 28, y, 26, 22, ch[k] + "-", null, () -> adjust(row, kk, -16));
                tile(px + 190 + (k * 2 + 1) * 28, y, 26, 22, ch[k] + "+", null, () -> adjust(row, kk, 16));
            }
        }

        tile(px + 14, py + 180, 180, 24, "Effekt", null, () -> {
            c.customEffect = (Math.floorMod(c.customEffect, Theme.Effect.values().length) + 1) % Theme.Effect.values().length;
            c.save();
        }).sub(() -> Theme.custom().effect().label);

        tile(px + 206, py + 180, 180, 24, "Design aktivieren", null, () -> {
            c.theme = Theme.PRESETS.size();
            c.save();
        }).selected(() -> c.theme == Theme.PRESETS.size());

        tile(px + panelW / 2 - 50, py + 212, 100, 22, "Zurück", null, this::close);
    }

    @Override
    protected void renderExtra(DrawContext ctx, int mx, int my, Theme th) {
        Config c = Config.get();
        for (int r = 0; r < 4; r++) {
            int y = py + 46 + r * 30;
            ctx.drawTextWithShadow(this.textRenderer, Text.literal(NAMES[r]), px + 14, y + 7, th.text());
            ctx.fill(px + 90, y, px + 112, y + 22, th.border());
            ctx.fill(px + 91, y + 1, px + 111, y + 21, 0xFF000000 | (c.getCustom(r) & 0xFFFFFF));
        }
    }
}
