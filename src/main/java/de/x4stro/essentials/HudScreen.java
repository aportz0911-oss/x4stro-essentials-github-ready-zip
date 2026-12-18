package de.x4stro.essentials;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

public class HudScreen extends ThemedScreen {
    private static final String[] POS = {"Links oben", "Rechts oben", "Links unten", "Rechts unten"};

    public HudScreen(Screen parent) {
        super("HUD", parent);
        this.panelW = 380;
        this.panelH = 232;
    }

    @Override
    protected String subtitle() {
        return "HUD-Anzeigen";
    }

    @Override
    protected void build() {
        Config c = Config.get();
        int w = 172, h = 30;
        int xl = px + 14, xr = px + 194;
        int y0 = py + 46, pitch = 38;

        tile(xl, y0, w, h, "Rüstung", new ItemStack(Items.NETHERITE_CHESTPLATE), () -> {
            c.hudArmor = !c.hudArmor;
            c.save();
        }).sub(() -> onoff(c.hudArmor));

        tile(xr, y0, w, h, "Totems", new ItemStack(Items.TOTEM_OF_UNDYING), () -> {
            c.hudTotem = !c.hudTotem;
            c.save();
        }).sub(() -> onoff(c.hudTotem));

        tile(xl, y0 + pitch, w, h, "Effekte", new ItemStack(Items.POTION), () -> {
            c.hudEffects = !c.hudEffects;
            c.save();
        }).sub(() -> onoff(c.hudEffects));

        tile(xr, y0 + pitch, w, h, "Koordinaten", new ItemStack(Items.COMPASS), () -> {
            c.hudCoords = !c.hudCoords;
            c.save();
        }).sub(() -> onoff(c.hudCoords));

        tile(xl, y0 + 2 * pitch, w, h, "Todespunkt", new ItemStack(Items.SKELETON_SKULL), () -> {
            c.hudDeath = !c.hudDeath;
            c.save();
        }).sub(() -> onoff(c.hudDeath));

        tile(xr, y0 + 2 * pitch, w, h, "Position", new ItemStack(Items.MAP), () -> {
            c.hudPos = (c.hudPos + 1) % 4;
            c.save();
        }).sub(() -> POS[Math.floorMod(c.hudPos, 4)]);

        tile(px + panelW / 2 - 50, py + 200, 100, 22, "Zurück", null, this::close);
    }

    @Override
    protected void renderExtra(DrawContext ctx, int mx, int my, Theme th) {
        ctx.drawCenteredTextWithShadow(this.textRenderer,
            Text.literal("Der Todespunkt wird beim Sterben automatisch gespeichert."),
            this.width / 2, py + 170, th.text());
        ctx.drawCenteredTextWithShadow(this.textRenderer,
            Text.literal("Die Anzeige passt sich dem Design an."),
            this.width / 2, py + 182, th.accent());
    }
}
