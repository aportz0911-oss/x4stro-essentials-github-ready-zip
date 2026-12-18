package de.x4stro.essentials;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/** Basis für alle Menü-Seiten: Panel, Wetter-Hintergrund und Glas-Kacheln im Design des Spielers. */
public abstract class ThemedScreen extends Screen {
    protected final Screen parent;
    protected int panelW = 380;
    protected int panelH = 240;
    protected int px, py;
    private final List<Tile> tiles = new ArrayList<>();

    protected ThemedScreen(String title, Screen parent) {
        super(Text.literal(title));
        this.parent = parent;
    }

    protected abstract void build();

    protected abstract String subtitle();

    protected void renderExtra(DrawContext ctx, int mx, int my, Theme th) {
    }

    /** Wird im Hintergrund gezeichnet (unter den Widgets), z. B. für Suchleisten. */
    protected void renderUnder(DrawContext ctx, Theme th) {
    }

    protected boolean showDivider() {
        return true;
    }

    @Override
    protected void init() {
        tiles.clear();
        px = (this.width - panelW) / 2;
        py = Math.max(2, (this.height - panelH) / 2);
        build();
    }

    /** Unsichtbare Klickfläche (die Optik zeichnen wir selbst). */
    protected void hit(int x, int y, int w, int h, Runnable r) {
        addDrawableChild(ButtonWidget.builder(Text.empty(), b -> r.run()).dimensions(x, y, w, h).build());
    }

    protected Tile tile(int x, int y, int w, int h, String label, ItemStack icon, Runnable onClick) {
        Tile t = new Tile(x, y, w, h, label, icon);
        tiles.add(t);
        hit(x, y, w, h, onClick);
        return t;
    }

    protected void open(Screen s) {
        if (this.client != null) this.client.setScreen(s);
    }

    protected static String onoff(boolean b) {
        return b ? "AN" : "AUS";
    }

    private static void flower(DrawContext ctx, int x, int y) {
        ctx.fill(x + 3, y, x + 7, y + 4, 0xFFFFC2E2);
        ctx.fill(x, y + 3, x + 4, y + 7, 0xFFFF9ECB);
        ctx.fill(x + 6, y + 3, x + 10, y + 7, 0xFFFF9ECB);
        ctx.fill(x + 3, y + 6, x + 7, y + 10, 0xFFFFC2E2);
        ctx.fill(x + 4, y + 4, x + 6, y + 6, 0xFFFFE066);
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.renderBackground(ctx, mouseX, mouseY, delta);
        Theme t = Theme.current();
        Config c = Config.get();

        int ba = c.animations ? 0x90 + (int) (0x6F * (0.5 + 0.5 * Math.sin(System.currentTimeMillis() / 600.0))) : 0xCC;
        ctx.fill(px - 1, py - 1, px + panelW + 1, py + panelH + 1, (ba << 24) | (t.border() & 0xFFFFFF));
        ctx.fill(px, py, px + panelW, py + panelH, t.bg());
        Weather.render(ctx, this.width, this.height, t, c.animations, px, py, panelW, panelH);

        int w1 = this.textRenderer.getWidth("4xstro ");
        int w2 = this.textRenderer.getWidth("Essentials");
        int sx = this.width / 2 - (w1 + w2) / 2;
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("4xstro "), sx, py + 10, t.accent());
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("Essentials"), sx + w1, py + 10, t.text());
        ctx.drawCenteredTextWithShadow(this.textRenderer, Text.literal(subtitle()),
            this.width / 2, py + 23, 0xAA000000 | (t.text() & 0xFFFFFF));
        if (showDivider()) ctx.fill(px + 12, py + 36, px + panelW - 12, py + 37, 0x99000000 | (t.border() & 0xFFFFFF));

        if (t.effect() == Theme.Effect.PETALS) {
            flower(ctx, px + 10, py + 10);
            flower(ctx, px + panelW - 44, py + 10);
        }
        renderUnder(ctx, t);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        Theme th = Theme.current();
        for (Tile t : tiles) drawTile(ctx, t, th, mouseX, mouseY);
        renderExtra(ctx, mouseX, mouseY, th);
    }

    private void drawTile(DrawContext ctx, Tile t, Theme cur, int mx, int my) {
        Theme u = t.override != null ? t.override : cur;
        boolean hover = mx >= t.x && mx < t.x + t.w && my >= t.y && my < t.y + t.h;
        boolean sel = t.selected != null && t.selected.getAsBoolean();
        boolean dimmed = t.dim != null && t.dim.getAsBoolean();

        int rgbBorder = u.border() & 0xFFFFFF;
        int rgbAcc = u.accent() & 0xFFFFFF;
        int rgbText = u.text() & 0xFFFFFF;

        if (sel) ctx.fill(t.x - 2, t.y - 2, t.x + t.w + 2, t.y + t.h + 2, 0xFF000000 | rgbAcc);
        ctx.fill(t.x - 1, t.y - 1, t.x + t.w + 1, t.y + t.h + 1,
            (hover || sel) ? (0xFF000000 | rgbAcc) : (0x99000000 | rgbBorder));
        ctx.fill(t.x, t.y, t.x + t.w, t.y + t.h, Theme.mix(u.bg(), 0x000000, 0f));
        ctx.fill(t.x, t.y, t.x + t.w, t.y + t.h, hover ? (0x55000000 | rgbAcc) : (0x1C000000 | rgbText));

        int textCol = dimmed ? (0x55000000 | rgbText) : (0xFF000000 | rgbText);
        int accCol = dimmed ? (0x55000000 | rgbAcc) : (0xFF000000 | rgbAcc);

        String subText = t.sub != null ? t.sub.get() : null;
        int cx = t.x + t.w / 2;

        if (t.h >= 44) {
            if (t.icon != null && !dimmed) ctx.drawItem(t.icon, cx - 8, t.y + 7);
            ctx.drawCenteredTextWithShadow(this.textRenderer, Text.literal(t.label), cx, t.y + 28, textCol);
            if (subText != null && !subText.isEmpty()) {
                ctx.drawCenteredTextWithShadow(this.textRenderer, Text.literal(subText), cx, t.y + 40, accCol);
            }
        } else {
            int ty = t.y + (t.h - 8) / 2;
            int tx = t.x + 8;
            if (t.icon != null) {
                if (!dimmed) ctx.drawItem(t.icon, t.x + 5, t.y + (t.h - 16) / 2);
                tx = t.x + 27;
            }
            if (t.icon == null && (subText == null || subText.isEmpty())) {
                ctx.drawCenteredTextWithShadow(this.textRenderer, Text.literal(t.label), cx, ty, textCol);
            } else {
                ctx.drawTextWithShadow(this.textRenderer, Text.literal(t.label), tx, ty, textCol);
            }
            if (subText != null && !subText.isEmpty()) {
                int sw = this.textRenderer.getWidth(subText);
                ctx.drawTextWithShadow(this.textRenderer, Text.literal(subText), t.x + t.w - 8 - sw, ty, accCol);
            }
        }
    }

    @Override
    public void close() {
        if (this.client != null) this.client.setScreen(parent);
    }

    protected static final class Tile {
        final int x, y, w, h;
        final String label;
        final ItemStack icon;
        Supplier<String> sub;
        BooleanSupplier selected;
        BooleanSupplier dim;
        Theme override;

        Tile(int x, int y, int w, int h, String label, ItemStack icon) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.label = label;
            this.icon = icon;
        }

        public Tile sub(Supplier<String> s) {
            this.sub = s;
            return this;
        }

        public Tile selected(BooleanSupplier s) {
            this.selected = s;
            return this;
        }

        public Tile dim(BooleanSupplier s) {
            this.dim = s;
            return this;
        }

        public Tile theme(Theme t) {
            this.override = t;
            return this;
        }
    }
}
