package de.x4stro.essentials;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

public class DropScreen extends ThemedScreen {
    private static final int SZ = 24;
    private static final int PITCH = 26;
    private int gx, gy;

    public DropScreen(Screen parent) {
        super("Drop-Schutz", parent);
        this.panelW = 380;
        this.panelH = 236;
    }

    @Override
    protected String subtitle() {
        return "Drop-Schutz";
    }

    private int[] pos(int i) {
        if (i < 9) return new int[]{gx + i * PITCH, gy + 3 * PITCH + 6};
        int j = i - 9;
        return new int[]{gx + (j % 9) * PITCH, gy + (j / 9) * PITCH};
    }

    @Override
    protected void build() {
        Config c = Config.get();
        tile(px + 14, py + 44, 172, 22, "Schutz", null, () -> {
            c.dropProtect = !c.dropProtect;
            c.save();
        }).sub(() -> onoff(c.dropProtect));

        tile(px + 194, py + 44, 172, 22, "Auswahl", null, () -> {
            c.protectBySlot = !c.protectBySlot;
            c.save();
        }).sub(() -> c.protectBySlot ? "Slot" : "Item-Typ");

        gx = px + (panelW - (9 * PITCH - 2)) / 2;
        gy = py + 88;
        for (int i = 0; i < 36; i++) {
            int[] p = pos(i);
            final int idx = i;
            hit(p[0], p[1], SZ, SZ, () -> click(idx));
        }

        tile(px + 14, py + 204, 172, 22, "Alle aufheben", null, () -> {
            c.protectedItems.clear();
            c.protectedSlots.clear();
            c.save();
        });
        tile(px + 194, py + 204, 172, 22, "Zurück", null, this::close);
    }

    private void click(int i) {
        if (this.client == null || this.client.player == null) return;
        Config c = Config.get();
        if (!c.protectBySlot) {
            ItemStack s = this.client.player.getInventory().getStack(i);
            if (s.isEmpty()) return;
            Protection.toggleItem(s);
        } else {
            Integer boxed = i;
            if (c.protectedSlots.contains(boxed)) c.protectedSlots.remove(boxed);
            else c.protectedSlots.add(boxed);
            c.save();
        }
    }

    @Override
    protected void renderExtra(DrawContext ctx, int mx, int my, Theme th) {
        if (this.client == null || this.client.player == null) return;
        Config c = Config.get();
        String hint = c.protectBySlot
            ? "Klicke Slots an: dieser Platz wird gesperrt."
            : "Klicke ein Item an: alle Items dieser Art werden gesperrt.";
        Text hintText = Text.literal(hint);

        for (int i = 0; i < 36; i++) {
            int[] p = pos(i);
            int x = p[0], y = p[1];
            ItemStack s = this.client.player.getInventory().getStack(i);
            boolean protItem = !s.isEmpty() && c.protectedItems.contains(Protection.id(s));
            boolean protSlot = c.protectedSlots.contains(i);
            boolean prot = protItem || protSlot;
            boolean hover = mx >= x && mx < x + SZ && my >= y && my < y + SZ;

            ctx.fill(x - 1, y - 1, x + SZ + 1, y + SZ + 1, prot ? 0xFFE04040 : (hover ? th.accent() : th.border()));
            ctx.fill(x, y, x + SZ, y + SZ, hover ? th.tileHover() : th.tile());
            if (!s.isEmpty()) ctx.drawItem(s, x + 2, y + 2);

            if (prot) {
                int lx = x + SZ - 8, ly = y + 1;
                ctx.fill(lx + 1, ly, lx + 5, ly + 1, 0xFFDDDDDD);
                ctx.fill(lx + 1, ly + 1, lx + 2, ly + 3, 0xFFDDDDDD);
                ctx.fill(lx + 4, ly + 1, lx + 5, ly + 3, 0xFFDDDDDD);
                ctx.fill(lx, ly + 3, lx + 6, ly + 7, 0xFFFFC400);
            }
            if (hover) {
                String name = s.isEmpty() ? "Leer (Slot " + i + ")" : s.getName().getString();
                hintText = Text.literal(name + (prot ? "  (gesperrt)" : ""));
            }
        }
        ctx.drawCenteredTextWithShadow(this.textRenderer, hintText, this.width / 2, py + 72, th.text());
    }
}
