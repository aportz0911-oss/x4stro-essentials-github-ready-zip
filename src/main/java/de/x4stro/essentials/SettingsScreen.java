package de.x4stro.essentials;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

public class SettingsScreen extends ThemedScreen {
    private boolean armed = false;

    public SettingsScreen(Screen parent) {
        super("Einstellungen", parent);
        this.panelW = 380;
        this.panelH = 232;
    }

    @Override
    protected String subtitle() {
        return "Einstellungen";
    }

    @Override
    protected void build() {
        Config c = Config.get();

        tile(px + 14, py + 46, 352, 26, "Animationen", new ItemStack(Items.FIREWORK_ROCKET), () -> {
            c.animations = !c.animations;
            c.save();
        }).sub(() -> onoff(c.animations));

        tile(px + 14, py + 78, 352, 26, "Mod aktiv", new ItemStack(Items.LEVER), () -> {
            c.enabled = !c.enabled;
            c.save();
        }).sub(() -> onoff(c.enabled));

        tile(px + 14, py + 110, 352, 26, "Alles zurücksetzen", new ItemStack(Items.TNT), () -> {
            if (!armed) {
                armed = true;
            } else {
                Config.reset();
                open(new SettingsScreen(parent));
            }
        }).sub(() -> armed ? "Sicher? Nochmal klicken" : "");

        tile(px + panelW / 2 - 50, py + 200, 100, 22, "Zurück", null, this::close);
    }

    private static String keyName(net.minecraft.client.option.KeyBinding k) {
        return k.getBoundKeyLocalizedText().getString();
    }

    @Override
    protected void renderExtra(DrawContext ctx, int mx, int my, Theme th) {
        int x = px + 14;
        ctx.drawTextWithShadow(this.textRenderer,
            Text.literal("Menü-Taste: " + keyName(X4stroClient.menuKey)), x, py + 148, th.text());
        ctx.drawTextWithShadow(this.textRenderer,
            Text.literal("InvSee-Taste: " + keyName(X4stroClient.invseeKey)), x, py + 160, th.text());
        ctx.drawTextWithShadow(this.textRenderer,
            Text.literal("Schutz für gehaltenes Item: " + keyName(X4stroClient.protectKey)), x, py + 172, th.text());
        ctx.drawTextWithShadow(this.textRenderer,
            Text.literal("Tasten ändern: Optionen > Steuerung > 4xstro Essentials"), x, py + 186, th.accent());
    }
}
