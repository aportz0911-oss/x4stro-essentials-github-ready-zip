package de.x4stro.essentials;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

public class MenuScreen extends ThemedScreen {
    private TextFieldWidget search;

    public MenuScreen(Screen parent) {
        super("4xstro Essentials", parent);
        this.panelW = 380;
        this.panelH = 240;
    }

    @Override
    protected String subtitle() {
        return "Credits: 4xstro";
    }

    @Override
    protected boolean showDivider() {
        return false;
    }

    private boolean matches(String label) {
        if (search == null) return true;
        String q = search.getText().trim().toLowerCase();
        return q.isEmpty() || label.toLowerCase().contains(q);
    }

    private void main(int x, int y, int w, int h, String label, ItemStack icon, Runnable r, java.util.function.Supplier<String> sub) {
        Tile t = tile(x, y, w, h, label, icon, r);
        if (sub != null) t.sub(sub);
        t.dim(() -> !matches(label));
    }

    @Override
    protected void build() {
        Config c = Config.get();
        int x0 = px + 14, w = 82, gap = 8, h = 58;
        int sy = py + 38;

        search = new TextFieldWidget(this.textRenderer, x0 + 24, sy + 1, 352 - 30, 20, Text.literal("Suche"));
        search.setDrawsBackground(false);
        search.setMaxLength(24);
        addDrawableChild(search);

        int y0 = py + 66;
        int y1 = y0 + h + 6;
        int[] cx = {x0, x0 + (w + gap), x0 + 2 * (w + gap), x0 + 3 * (w + gap)};

        main(cx[0], y0, w, h, "Drop-Schutz", new ItemStack(Items.BARRIER),
            () -> open(new DropScreen(this)),
            () -> (c.protectedItems.size() + c.protectedSlots.size()) + " gesperrt");
        main(cx[1], y0, w, h, "InvSee", new ItemStack(Items.PLAYER_HEAD),
            () -> open(new InvSeeScreen(this)), () -> onoff(c.invseeEnabled));
        main(cx[2], y0, w, h, "Effekte", new ItemStack(Items.POTION), () -> {
            c.hudEffects = !c.hudEffects;
            c.save();
        }, () -> onoff(c.hudEffects));
        main(cx[3], y0, w, h, "HUD", new ItemStack(Items.COMPASS),
            () -> open(new HudScreen(this)), () -> hudCount(c) + " aktiv");

        main(cx[0], y1, w, h, "Designs", new ItemStack(Items.PAINTING),
            () -> open(new ThemeScreen(this)), () -> Theme.current().name());
        main(cx[1], y1, w, h, "Farben", new ItemStack(Items.RED_DYE),
            () -> open(new ColorScreen(this)), () -> "Eigenes");
        main(cx[2], y1, w, h, "Todespunkt", new ItemStack(Items.SKELETON_SKULL), () -> {
            c.hudDeath = !c.hudDeath;
            c.save();
        }, () -> onoff(c.hudDeath));
        main(cx[3], y1, w, h, "Einstellungen", new ItemStack(Items.REDSTONE),
            () -> open(new SettingsScreen(this)), null);

        int yb = y1 + h + 8;
        tile(x0, yb, 172, 22, "Animationen", null, () -> {
            c.animations = !c.animations;
            c.save();
        }).sub(() -> onoff(c.animations));
        tile(x0 + 180, yb, 172, 22, "Mod aktiv", null, () -> {
            c.enabled = !c.enabled;
            c.save();
        }).sub(() -> onoff(c.enabled));

        tile(px + panelW - 26, py + 8, 16, 16, "X", null, this::close);
    }

    private static int hudCount(Config c) {
        int n = 0;
        if (c.hudArmor) n++;
        if (c.hudTotem) n++;
        if (c.hudEffects) n++;
        if (c.hudCoords) n++;
        if (c.hudDeath) n++;
        return n;
    }

    @Override
    protected void renderUnder(DrawContext ctx, Theme th) {
        int x = px + 14, y = py + 38;
        ctx.fill(x - 1, y - 1, x + 353, y + 23, 0x99000000 | (th.border() & 0xFFFFFF));
        ctx.fill(x, y, x + 352, y + 22, Theme.mix(th.bg(), 0x000000, 0f));
        ctx.fill(x, y, x + 352, y + 22, 0x1C000000 | (th.text() & 0xFFFFFF));
    }

    @Override
    protected void renderExtra(DrawContext ctx, int mx, int my, Theme th) {
        ctx.drawItem(new ItemStack(Items.SPYGLASS), px + 18, py + 41);
        if (search != null && search.getText().isEmpty() && !search.isFocused()) {
            ctx.drawTextWithShadow(this.textRenderer, Text.literal("Suche"), px + 14 + 24, py + 38 + 7,
                0x88000000 | (th.text() & 0xFFFFFF));
        }
        String key = X4stroClient.menuKey.getBoundKeyLocalizedText().getString();
        ctx.drawCenteredTextWithShadow(this.textRenderer,
            Text.literal("Menü-Taste: " + key + "   |   Version 0.2.0"),
            this.width / 2, py + 224, 0x99000000 | (th.text() & 0xFFFFFF));
    }
}
