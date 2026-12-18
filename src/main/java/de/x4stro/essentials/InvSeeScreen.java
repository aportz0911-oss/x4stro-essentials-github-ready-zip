package de.x4stro.essentials;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

public class InvSeeScreen extends ThemedScreen {

    public InvSeeScreen(Screen parent) {
        super("InvSee", parent);
        this.panelW = 380;
        this.panelH = 240;
    }

    @Override
    protected String subtitle() {
        return "InvSee";
    }

    @Override
    protected void build() {
        Config c = Config.get();

        tile(px + 14, py + 46, 352, 26, "InvSee-Taste", new ItemStack(Items.PLAYER_HEAD), () -> {
            c.invseeEnabled = !c.invseeEnabled;
            c.save();
        }).sub(() -> onoff(c.invseeEnabled));

        TextFieldWidget f = new TextFieldWidget(this.textRenderer, px + 14, py + 100, 200, 20, Text.literal("Befehl"));
        f.setMaxLength(32);
        f.setText(c.invseeCommand);
        f.setChangedListener(s -> {
            String v = s.trim();
            if (v.startsWith("/")) v = v.substring(1);
            c.invseeCommand = v.isEmpty() ? "invsee" : v;
            c.save();
        });
        addDrawableChild(f);

        tile(px + 14, py + 148, 40, 24, "-", null, () -> {
            c.invseeRange = Math.max(3, c.invseeRange - 3);
            c.save();
        });
        tile(px + 60, py + 148, 40, 24, "+", null, () -> {
            c.invseeRange = Math.min(60, c.invseeRange + 3);
            c.save();
        });

        tile(px + panelW / 2 - 50, py + panelH - 30, 100, 22, "Zurück", null, this::close);
    }

    @Override
    protected void renderExtra(DrawContext ctx, int mx, int my, Theme th) {
        Config c = Config.get();
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("Befehl (ohne /):"), px + 14, py + 88, th.text());
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("Reichweite:"), px + 14, py + 136, th.text());
        ctx.drawTextWithShadow(this.textRenderer, Text.literal(c.invseeRange + " Blöcke"), px + 110, py + 156, th.accent());

        String key = X4stroClient.invseeKey.getBoundKeyLocalizedText().getString();
        ctx.drawTextWithShadow(this.textRenderer,
            Text.literal("Taste: " + key + "  (zielen und drücken sendet /" + c.invseeCommand + " Name)"),
            px + 14, py + 184, th.text());
        ctx.drawTextWithShadow(this.textRenderer,
            Text.literal("Taste ändern: Optionen > Steuerung > 4xstro Essentials"),
            px + 14, py + 196, th.accent());
    }
}
