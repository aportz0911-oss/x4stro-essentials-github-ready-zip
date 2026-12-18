package de.x4stro.essentials;

import net.minecraft.client.gui.screen.Screen;

public class ThemeScreen extends ThemedScreen {

    public ThemeScreen(Screen parent) {
        super("Designs", parent);
        this.panelW = 380;
        this.panelH = 254;
    }

    @Override
    protected String subtitle() {
        return "Design wählen";
    }

    @Override
    protected void build() {
        Config c = Config.get();
        int w = 112, h = 38, gapX = 8, pitchY = 44;
        int x0 = px + (panelW - (3 * w + 2 * gapX)) / 2;
        int y0 = py + 46;

        for (int i = 0; i < Theme.count(); i++) {
            final int idx = i;
            Theme t = Theme.at(i);
            int x = x0 + (i % 3) * (w + gapX);
            int y = y0 + (i / 3) * pitchY;
            tile(x, y, w, h, t.name(), null, () -> {
                c.theme = idx;
                c.save();
            }).sub(() -> t.effect().label).theme(t).selected(() -> c.theme == idx);
        }

        tile(px + panelW / 2 - 50, py + 222, 100, 22, "Zurück", null, this::close);
    }
}
