package de.x4stro.essentials;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public final class Hud {
    private Hud() {}

    private record Line(String text, int color, ItemStack icon) {}

    private static int pctColor(int pct) {
        if (pct >= 60) return 0xFF55FF55;
        if (pct >= 30) return 0xFFFFFF55;
        return 0xFFFF5555;
    }

    public static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || mc.options.hudHidden) return;
        Config c = Config.get();
        if (!c.enabled) return;
        ClientPlayerEntity p = mc.player;
        List<Line> lines = new ArrayList<>();

        if (c.hudArmor) {
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            String[] names = {"Helm", "Brust", "Hose", "Schuhe"};
            for (int i = 0; i < slots.length; i++) {
                ItemStack s = p.getEquippedStack(slots[i]);
                if (s.isEmpty() || !s.isDamageable()) continue;
                int max = s.getMaxDamage();
                int pct = (int) Math.round(100.0 * (max - s.getDamage()) / max);
                lines.add(new Line(names[i] + " " + pct + "%", pctColor(pct), s));
            }
        }

        if (c.hudTotem) {
            int count = 0;
            for (int i = 0; i < 36; i++) {
                if (p.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) count++;
            }
            if (p.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) count++;
            boolean inHand = p.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)
                || p.getMainHandStack().isOf(Items.TOTEM_OF_UNDYING);
            ItemStack icon = new ItemStack(Items.TOTEM_OF_UNDYING);
            if (count == 0) {
                lines.add(new Line("Keine Totems!", 0xFFFF5555, icon));
            } else if (!inHand) {
                lines.add(new Line("Totems: " + count + " (nicht in Hand)", 0xFFFFFF55, icon));
            } else {
                lines.add(new Line("Totems: " + count, 0xFF55FF55, icon));
            }
        }

        if (c.hudEffects) {
            int shown = 0;
            for (StatusEffectInstance e : p.getStatusEffects()) {
                if (shown++ >= 6) break;
                String name = Text.translatable(e.getTranslationKey()).getString();
                int secs = e.getDuration() < 0 ? -1 : e.getDuration() / 20;
                String time = secs < 0 ? "--" : (secs / 60) + ":" + String.format("%02d", secs % 60);
                lines.add(new Line(name + " " + (e.getAmplifier() + 1) + "  " + time, 0xFFFFFFFF, null));
            }
        }

        if (c.hudCoords) {
            lines.add(new Line("XYZ: " + p.getBlockX() + " " + p.getBlockY() + " " + p.getBlockZ(), 0xFFFFFFFF, null));
        }

        if (c.hudDeath && c.hasDeath) {
            String dim = mc.world.getRegistryKey().getValue().toString();
            String dimShort = c.deathDim.contains(":") ? c.deathDim.substring(c.deathDim.indexOf(':') + 1) : c.deathDim;
            String txt = "Tod: " + (int) c.deathX + " " + (int) c.deathY + " " + (int) c.deathZ;
            if (dim.equals(c.deathDim)) {
                double dx = p.getX() - c.deathX;
                double dy = p.getY() - c.deathY;
                double dz = p.getZ() - c.deathZ;
                txt += "  (" + (int) Math.sqrt(dx * dx + dy * dy + dz * dz) + "m)";
            } else {
                txt += "  [" + dimShort + "]";
            }
            lines.add(new Line(txt, 0xFFFF8888, new ItemStack(Items.SKELETON_SKULL)));
        }

        if (lines.isEmpty()) return;

        Theme t = Theme.current();
        int pad = 4;
        int maxW = 0;
        int totalH = 0;
        for (Line l : lines) {
            int w = mc.textRenderer.getWidth(l.text()) + (l.icon() != null ? 18 : 0);
            maxW = Math.max(maxW, w);
            totalH += l.icon() != null ? 18 : 11;
        }
        int boxW = maxW + pad * 2 + 2;
        int boxH = totalH + pad * 2;

        int sw = mc.getWindow().getScaledWidth();
        int sh = mc.getWindow().getScaledHeight();
        int x = (c.hudPos % 2 == 0) ? 6 : sw - 6 - boxW;
        int y = (c.hudPos < 2) ? 40 : sh - 50 - boxH;

        ctx.fill(x, y, x + boxW, y + boxH, 0x99000000);
        ctx.fill(x, y, x + 2, y + boxH, t.accent());

        int ly = y + pad;
        for (Line l : lines) {
            int tx = x + pad + 2;
            if (l.icon() != null) {
                ctx.drawItem(l.icon(), tx, ly);
                ctx.drawTextWithShadow(mc.textRenderer, l.text(), tx + 18, ly + 4, l.color());
                ly += 18;
            } else {
                ctx.drawTextWithShadow(mc.textRenderer, l.text(), tx, ly, l.color());
                ly += 11;
            }
        }
    }
}
