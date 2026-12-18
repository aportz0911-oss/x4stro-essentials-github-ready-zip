package de.x4stro.essentials;

import net.minecraft.client.gui.DrawContext;

/** Animierte Wetter-Effekte hinter dem Menü (nur Rechtecke, keine Texturen). */
public final class Weather {
    private Weather() {}

    private static float rnd(int i, int salt) {
        int x = i * 73856093 ^ salt * 19349663;
        x ^= x >>> 13;
        x *= 0x5bd1e995;
        x ^= x >>> 15;
        return (x & 0xFFFFFF) / (float) 0x1000000;
    }

    private static int argb(int a, int rgb) {
        return (Math.max(0, Math.min(255, a)) << 24) | (rgb & 0xFFFFFF);
    }

    private static void r(DrawContext c, int x, int y, int w, int h, int col) {
        c.fill(x, y, x + w, y + h, col);
    }

    private static float sn(float v) {
        return (float) Math.sin(v);
    }

    public static void render(DrawContext ctx, int w, int h, Theme t, boolean animate, int px, int py, int pw, int ph) {
        ctx.fillGradient(0, 0, w, h, t.skyTop(), t.skyBottom());
        float time = animate ? (System.currentTimeMillis() % 3_600_000L) / 1000f : 4f;
        switch (t.effect()) {
            case SNOW -> snow(ctx, w, h, time, px, py, pw);
            case WIND -> wind(ctx, w, h, time);
            case STORM -> storm(ctx, w, h, time, animate);
            case SUN -> sun(ctx, w, h, time, px + pw / 2, py + ph / 2);
            case PETALS -> petals(ctx, w, h, time);
            case BUBBLES -> ocean(ctx, w, h, time);
            case FIREFLIES -> forest(ctx, w, h, time);
            case EMBERS -> lava(ctx, w, h, time);
            case STARS -> stars(ctx, w, h, time);
            default -> { }
        }
    }

    // ---------------------------------------------------------------- SNOW
    private static void flake(DrawContext c, int x, int y, int size, int col) {
        if (size <= 1) {
            r(c, x, y, 1, 1, col);
        } else if (size == 2) {
            r(c, x, y - 1, 1, 3, col);
            r(c, x - 1, y, 3, 1, col);
        } else {
            r(c, x, y - 2, 1, 5, col);
            r(c, x - 2, y, 5, 1, col);
            r(c, x - 1, y - 1, 1, 1, col);
            r(c, x + 1, y - 1, 1, 1, col);
            r(c, x - 1, y + 1, 1, 1, col);
            r(c, x + 1, y + 1, 1, 1, col);
        }
    }

    private static void snow(DrawContext ctx, int w, int h, float time, int px, int py, int pw) {
        for (int i = 0; i < 60; i++) {
            float sp = 12f + rnd(i, 1) * 14f;
            float y = (rnd(i, 4) * h + time * sp) % h;
            float x = (rnd(i, 3) * w + sn(time * 0.5f + i) * 8f + w) % w;
            flake(ctx, (int) x, (int) y, 1, argb(0x40 + (int) (rnd(i, 5) * 0x40), 0xFFFFFF));
        }
        for (int i = 0; i < 40; i++) {
            int j = i + 100;
            float sp = 24f + rnd(j, 1) * 22f;
            float y = (rnd(j, 4) * h + time * sp) % h;
            float x = (rnd(j, 3) * w + sn(time * 0.8f + j) * 12f + w) % w;
            flake(ctx, (int) x, (int) y, 2, argb(0x70 + (int) (rnd(j, 5) * 0x50), 0xFFFFFF));
        }
        for (int i = 0; i < 18; i++) {
            int j = i + 200;
            float sp = 46f + rnd(j, 1) * 40f;
            float y = (rnd(j, 4) * h + time * sp) % h;
            float x = (rnd(j, 3) * w + sn(time * 1.1f + j) * 18f + w) % w;
            flake(ctx, (int) x, (int) y, 3, argb(0xB0 + (int) (rnd(j, 5) * 0x4F), 0xFFFFFF));
        }
        for (int x = 0; x < w; x += 4) {
            int hg = 6 + (int) (3 * Math.sin(x * 0.05) + 2 * Math.sin(x * 0.13 + 1));
            r(ctx, x, h - hg, 4, hg, argb(0xD8, 0xF4FAFF));
        }
        for (int i = 0; i < 10; i++) {
            float p = sn(time * 2f + i * 1.9f);
            if (p > 0.6f) {
                int x = (int) (rnd(i, 31) * w);
                r(ctx, x, h - 8, 1, 1, argb(0xFF, 0xFFFFFF));
                r(ctx, x - 1, h - 8, 3, 1, argb(0x90, 0xFFFFFF));
            }
        }
        for (int x = px; x < px + pw; x += 3) {
            int b = 1 + (int) (rnd(x / 3, 41) * 3);
            r(ctx, x, py - 1 - b, 3, b + 1, argb(0xF0, 0xFFFFFF));
        }
    }

    // ---------------------------------------------------------------- WIND
    private static void wind(DrawContext ctx, int w, int h, float time) {
        float gust = Math.max(0f, sn(time * 0.9f));
        for (int i = 0; i < 6; i++) {
            float sp = 10f + rnd(i, 1) * 14f;
            int len = 120 + (int) (rnd(i, 2) * 140);
            float x = ((rnd(i, 3) * (w + len) + time * sp) % (w + len)) - len;
            int y = (int) (h * (0.05f + 0.5f * rnd(i, 4)));
            r(ctx, (int) x, y, len, 3, argb(0x16, 0xFFFFFF));
            r(ctx, (int) x + len / 6, y - 2, len * 2 / 3, 2, argb(0x12, 0xFFFFFF));
        }
        for (int i = 0; i < 40; i++) {
            int len = 30 + (int) (rnd(i, 1) * 80);
            float sp = 240f + rnd(i, 2) * 360f;
            float y0 = rnd(i, 3) * h;
            float x = ((rnd(i, 4) * (w + len) + time * sp) % (w + len)) - len;
            int y = (int) (y0 + sn(time * 2f + i) * 5f);
            int a = 0x30 + (int) (rnd(i, 5) * 0x40) + (int) (gust * 0x30);
            int c1 = argb(a, 0xFFFFFF);
            r(ctx, (int) x, y, len, 1, c1);
            if (i % 4 == 0) {
                int cx = (int) x + len;
                r(ctx, cx, y - 2, 4, 1, c1);
                r(ctx, cx + 3, y - 2, 1, 4, c1);
                r(ctx, cx, y + 1, 4, 1, c1);
            }
        }
        int[] leaf = {0x8BC34A, 0xC8A25A, 0xE08A2E, 0x6FA03A};
        for (int i = 0; i < 16; i++) {
            float sp = 150f + rnd(i, 11) * 170f;
            float x = ((rnd(i, 12) * (w + 20) + time * sp) % (w + 20)) - 10;
            float y = rnd(i, 13) * h + sn(time * 3f + i * 1.7f) * 16f;
            boolean flip = ((int) (time * 4f + i)) % 2 == 0;
            int col = argb(0xC0, leaf[i % 4]);
            if (flip) r(ctx, (int) x, (int) y, 3, 2, col);
            else r(ctx, (int) x, (int) y, 2, 3, col);
        }
        for (int i = 0; i < 30; i++) {
            float sp = 260f + rnd(i, 21) * 200f;
            float x = ((rnd(i, 22) * (w + 10) + time * sp) % (w + 10)) - 5;
            r(ctx, (int) x, (int) (rnd(i, 23) * h), 1, 1, argb(0x50, 0xD8C8A0));
        }
    }

    // ---------------------------------------------------------------- STORM
    private static void storm(DrawContext ctx, int w, int h, float time, boolean animate) {
        ctx.fill(0, 0, w, h, argb(0x18 + (int) (0x10 * sn(time * 0.6f)), 0x000010));
        for (int i = 0; i < 7; i++) {
            float sp = 6f + rnd(i, 1) * 8f;
            int cw = 110 + (int) (rnd(i, 2) * 80);
            float x = ((rnd(i, 3) * (w + cw) + time * sp) % (w + cw)) - cw;
            int y = (int) (rnd(i, 4) * h * 0.16f);
            r(ctx, (int) x, y, cw, 14, argb(0x80, 0x222A38));
            r(ctx, (int) x + 12, y - 8, cw - 40, 8, argb(0x80, 0x222A38));
            r(ctx, (int) x + 30, y - 13, cw / 3, 5, argb(0x80, 0x222A38));
        }
        for (int i = 0; i < 170; i++) {
            float sp = 560f + rnd(i, 1) * 320f;
            float y = (rnd(i, 2) * h + time * sp) % h;
            float x = (rnd(i, 3) * w - y * 0.18f - sn(time * 0.4f) * 12f + w * 2) % w;
            r(ctx, (int) x, (int) y, 1, 5, argb(0x70, 0x9FB8E0));
            r(ctx, (int) x - 1, (int) y + 5, 1, 4, argb(0x50, 0x9FB8E0));
        }
        for (int i = 0; i < 26; i++) {
            float ph = (time * 1.4f + rnd(i, 6) * 5f) % 1f;
            int x = (int) (rnd(i, 7) * w);
            int y = h - 4 - (int) (rnd(i, 8) * 26);
            int rad = (int) (ph * 7);
            r(ctx, x - rad, y, rad * 2 + 1, 1, argb((int) (0x70 * (1f - ph)), 0xCFE0FF));
        }
        if (!animate) return;
        float cyc = time % 9f;
        int bolt = (int) (time / 9f);
        float f = 0f;
        if (cyc < 0.15f) f = 1f - cyc / 0.15f;
        else if (cyc > 0.28f && cyc < 0.38f) f = 0.5f * (1f - (cyc - 0.28f) / 0.1f);
        if (f > 0f) {
            ctx.fill(0, 0, w, h, argb((int) (0x38 * f), 0xFFFFFF));
            if (cyc < 0.15f) {
                int segs = 9;
                int segH = (h / 2) / segs;
                int bx = (int) (w * (0.15f + 0.7f * rnd(bolt, 7)));
                int bx2 = bx;
                int by2 = 0;
                int col = argb((int) (0xE0 * f), 0xFFFFE0);
                for (int k = 0; k < segs; k++) {
                    int nx = bx + (int) ((rnd(bolt * 31 + k, 8) - 0.5f) * 22f);
                    int y0 = k * segH;
                    r(ctx, Math.min(bx, nx), y0, Math.abs(nx - bx) + 3, 3, col);
                    r(ctx, nx, y0, 3, segH + 2, col);
                    bx = nx;
                    if (k == 4) {
                        bx2 = nx;
                        by2 = y0 + segH;
                    }
                }
                for (int k = 0; k < 4; k++) {
                    int nx = bx2 + 5 + (int) (rnd(bolt * 17 + k, 9) * 9f);
                    int y0 = by2 + k * segH;
                    r(ctx, bx2, y0, nx - bx2 + 2, 2, col);
                    r(ctx, nx, y0, 2, segH + 1, col);
                    bx2 = nx;
                }
            }
        }
    }

    // ---------------------------------------------------------------- SUN
    private static void sun(DrawContext ctx, int w, int h, float time, int pcx, int pcy) {
        int cx = (int) (w * 0.82f);
        int cy = (int) (h * 0.16f);
        int[] radii = {96, 74, 54, 38, 26};
        for (int k = 0; k < radii.length; k++) {
            int rr = radii[k];
            int a = 0x14 + k * 0x0A + (int) (sn(time * 1.2f + k) * 5);
            r(ctx, cx - rr, cy - rr, rr * 2, rr * 2, argb(a, 0xFFE08A));
        }
        for (int k = 0; k < 12; k++) {
            double ang = Math.toRadians(k * 30) + time * 0.15f;
            for (int d = 44; d <= 80; d += 7) {
                int x = cx + (int) (Math.cos(ang) * d);
                int y = cy + (int) (Math.sin(ang) * d);
                r(ctx, x, y, 3, 3, argb(0x80, 0xFFF2A0));
            }
        }
        r(ctx, cx - 13, cy - 13, 26, 26, argb(0xF0, 0xFFE066));
        for (int k = 0; k < 3; k++) {
            float tt = 0.25f + 0.22f * k;
            int fx = cx + (int) ((pcx - cx) * tt);
            int fy = cy + (int) ((pcy - cy) * tt);
            int sz = 8 + k * 6;
            r(ctx, fx - sz / 2, fy - sz / 2, sz, sz, argb(0x16, 0xFFF2A0));
        }
        for (int c = 0; c < 6; c++) {
            float sp = 8f + rnd(c, 1) * 10f;
            int x = (int) (((rnd(c, 2) * (w + 160) + time * sp) % (w + 160)) - 80);
            int y = (int) (h * (0.10f + 0.55f * rnd(c, 3)));
            r(ctx, x, y, 60, 10, argb(0x88, 0xFFFFFF));
            r(ctx, x + 10, y - 6, 35, 6, argb(0x88, 0xFFFFFF));
            r(ctx, x + 20, y - 10, 18, 4, argb(0x88, 0xFFFFFF));
        }
        for (int i = 0; i < 24; i++) {
            float p = 0.5f + 0.5f * sn(time * 1.6f + i * 2.3f);
            int x = (int) (rnd(i, 51) * w);
            int y = (int) (rnd(i, 52) * h * 0.6f);
            int a = 0x20 + (int) (0xA0 * p);
            r(ctx, x, y - 1, 1, 3, argb(a, 0xFFFFFF));
            r(ctx, x - 1, y, 3, 1, argb(a, 0xFFFFFF));
        }
        for (int i = 0; i < 4; i++) {
            float x = ((rnd(i, 61) * (w + 40) + time * 30f) % (w + 40)) - 20;
            int y = (int) (h * (0.20f + 0.3f * rnd(i, 62)) + sn(time * 0.8f + i) * 6f);
            int fl = (int) (sn(time * 6f + i) * 2f);
            int col = argb(0xC0, 0x2A2A3A);
            r(ctx, (int) x - 4, y + fl, 3, 1, col);
            r(ctx, (int) x + 1, y + fl, 3, 1, col);
            r(ctx, (int) x - 1, y + 1, 2, 1, col);
        }
    }

    // ---------------------------------------------------------------- SAKURA
    private static void petals(DrawContext ctx, int w, int h, float time) {
        for (int i = 0; i < 8; i++) {
            int x = (int) (rnd(i, 71) * w + sn(time * 0.3f + i) * 20f);
            int y = (int) (rnd(i, 72) * h + sn(time * 0.25f + i * 1.3f) * 14f);
            int sz = 18 + (int) (rnd(i, 73) * 28);
            r(ctx, x, y, sz, sz, argb(0x0C + (int) (0x06 * sn(time + i)), 0xFFB7DD));
        }
        for (int i = 0; i < 60; i++) {
            float sp = 18f + rnd(i, 1) * 32f;
            float y = (rnd(i, 2) * h + time * sp) % h;
            float x = (rnd(i, 3) * w + sn(time * 1.1f + i * 1.7f) * 28f + time * 10f) % w;
            int size = 2 + (int) (rnd(i, 4) * 3);
            boolean flip = ((int) (time * 2f + i)) % 2 == 0;
            int rgb = (i % 3 == 0) ? 0xFFA8D0 : (i % 3 == 1) ? 0xFF9ECB : 0xFFC2E2;
            int col = argb(0xCC, rgb);
            if (flip) r(ctx, (int) x, (int) y, size + 1, size, col);
            else r(ctx, (int) x, (int) y, size, size + 1, col);
            if (size >= 4) r(ctx, (int) x + 1, (int) y + 1, 1, 1, argb(0x90, 0xFFFFFF));
        }
    }

    // ---------------------------------------------------------------- OCEAN
    private static void fish(DrawContext c, int x, int y, boolean right, int col) {
        r(c, x, y, 8, 4, col);
        if (right) {
            r(c, x - 3, y + 1, 3, 2, col);
            r(c, x + 6, y + 1, 1, 1, 0xFF000000);
        } else {
            r(c, x + 8, y + 1, 3, 2, col);
            r(c, x + 1, y + 1, 1, 1, 0xFF000000);
        }
    }

    private static void ocean(DrawContext ctx, int w, int h, float time) {
        for (int k = 0; k < 5; k++) {
            float bx = w * (0.1f + 0.2f * k) + sn(time * 0.4f + k) * 18f;
            for (int y = 0; y < h; y += 3) {
                int x = (int) (bx + y * 0.35f);
                int a = (int) (0x1E * (1f - (float) y / h));
                r(ctx, x, y, 14 + k * 3, 3, argb(a, 0xBFF3FF));
            }
        }
        for (int i = 0; i < 40; i++) {
            float sp = 14f + rnd(i, 1) * 26f;
            int size = 3 + (int) (rnd(i, 2) * 5);
            int y = (int) (h - ((rnd(i, 3) * h + time * sp) % h));
            int x = (int) (rnd(i, 4) * w + sn(time * 1.2f + i) * 8f);
            int c = argb(0x80, 0x9BE7FF);
            r(ctx, x, y, size, 1, c);
            r(ctx, x, y + size - 1, size, 1, c);
            r(ctx, x, y, 1, size, c);
            r(ctx, x + size - 1, y, 1, size, c);
            r(ctx, x + 1, y + 1, 1, 1, argb(0xC0, 0xFFFFFF));
        }
        for (int i = 0; i < 3; i++) {
            float sp = 24f + rnd(i, 1) * 26f;
            boolean right = i % 2 == 0;
            float fx = ((rnd(i, 2) * (w + 60) + time * sp) % (w + 60)) - 30;
            if (!right) fx = w - fx;
            int fy = (int) (h * (0.35f + 0.4f * rnd(i, 3)) + sn(time * 1.5f + i) * 6f);
            fish(ctx, (int) fx, fy, right, (i % 2 == 0) ? 0xFFFFB347 : 0xFFFF7AA8);
        }
        for (int i = 0; i < 16; i++) {
            int sx = (int) (i * (w / 15f));
            for (int k = 0; k < 6; k++) {
                int off = (int) (sn(time * 1.3f + i + k * 0.6f) * 3f);
                r(ctx, sx + off, h - 4 - k * 5, 2, 5, argb(0xB0, 0x2E9E5B));
            }
        }
    }

    // ---------------------------------------------------------------- FOREST
    private static void forest(DrawContext ctx, int w, int h, float time) {
        for (int i = 0; i < 5; i++) {
            float sp = 5f + rnd(i, 1) * 6f;
            int len = 200 + (int) (rnd(i, 2) * 120);
            float x = ((rnd(i, 3) * (w + len) + time * sp) % (w + len)) - len;
            int y = h - 30 - (int) (rnd(i, 4) * 40);
            r(ctx, (int) x, y, len, 8, argb(0x12, 0xCFEFD0));
        }
        for (int i = 0; i < w / 38 + 1; i++) {
            int tx = i * 38 + (int) (rnd(i, 50) * 20);
            int col = argb(0xA0, 0x0A2412);
            r(ctx, tx - 1, h - 6, 2, 6, col);
            r(ctx, tx - 7, h - 12, 14, 6, col);
            r(ctx, tx - 5, h - 18, 10, 6, col);
            r(ctx, tx - 3, h - 24, 6, 6, col);
            r(ctx, tx - 1, h - 28, 2, 4, col);
        }
        for (int i = 0; i < 36; i++) {
            int x = (int) (rnd(i, 1) * w + sn(time * 0.5f + i) * 30f);
            int y = (int) (rnd(i, 2) * h + Math.cos(time * 0.4f + i * 1.3f) * 20f);
            float pulse = 0.5f + 0.5f * sn(time * 2f + i * 2f);
            r(ctx, x - 2, y - 2, 6, 6, argb((int) (0x18 + 0x20 * pulse), 0xE6FF7A));
            r(ctx, x, y, 2, 2, argb((int) (0x60 + 0x9F * pulse), 0xF4FFB0));
        }
        for (int i = 0; i < 14; i++) {
            float sp = 16f + rnd(i, 81) * 22f;
            float y = (rnd(i, 82) * h + time * sp) % h;
            float x = (rnd(i, 83) * w + sn(time * 1.2f + i) * 20f + w) % w;
            boolean flip = ((int) (time * 3f + i)) % 2 == 0;
            int col = argb(0xC0, (i % 2 == 0) ? 0x7CB342 : 0xE0902E);
            if (flip) r(ctx, (int) x, (int) y, 3, 2, col);
            else r(ctx, (int) x, (int) y, 2, 3, col);
        }
    }

    // ---------------------------------------------------------------- LAVA
    private static void lava(DrawContext ctx, int w, int h, float time) {
        float pulse = 0.5f + 0.5f * sn(time * 1.4f);
        r(ctx, 0, h - 16, w, 16, argb(0x30 + (int) (0x20 * pulse), 0xFF4500));
        r(ctx, 0, h - 6, w, 6, argb(0x50 + (int) (0x30 * pulse), 0xFF7A18));
        for (int k = 0; k < 4; k++) {
            for (int x = 0; x < w; x += 6) {
                int y = h - 30 - k * 14 + (int) (Math.sin(x * 0.04 + time * 2f + k) * 4);
                r(ctx, x, y, 6, 1, argb(0x14, 0xFFD08A));
            }
        }
        for (int i = 0; i < 70; i++) {
            float sp = 30f + rnd(i, 1) * 60f;
            float y = h - ((rnd(i, 3) * h + time * sp) % h);
            float x = rnd(i, 4) * w + sn(time * 1.5f + i * 2f) * 10f;
            float flick = 0.7f + 0.3f * sn(time * 8f + i);
            int a = (int) (0xD0 * (y / h) * flick);
            int size = 1 + (int) (rnd(i, 2) * 2);
            r(ctx, (int) x, (int) y, size, size, argb(a, (i % 2 == 0) ? 0xFF7A18 : 0xFFC857));
        }
        for (int i = 0; i < 25; i++) {
            float sp = 14f + rnd(i, 91) * 16f;
            float y = (rnd(i, 92) * h + time * sp) % h;
            float x = (rnd(i, 93) * w + sn(time + i) * 12f + w) % w;
            r(ctx, (int) x, (int) y, 1, 1, argb(0x50, 0x6B6B6B));
        }
        for (int i = 0; i < 6; i++) {
            float p = (time * 0.8f + rnd(i, 95) * 3f) % 1f;
            int x = (int) (rnd(i, 96) * w);
            int size = 1 + (int) (p * 5);
            r(ctx, x, h - 8 - (int) (p * 6), size, size, argb((int) (0xB0 * (1f - p)), 0xFFC857));
        }
    }

    // ---------------------------------------------------------------- STARS
    private static void stars(DrawContext ctx, int w, int h, float time) {
        for (int i = 0; i < 90; i++) {
            int x = (int) (rnd(i, 1) * w);
            int y = (int) (rnd(i, 2) * h);
            float tw = 0.5f + 0.5f * sn(time * (1f + rnd(i, 3) * 2f) + i);
            int a = 0x30 + (int) (0xC0 * tw);
            int col = argb(a, (i % 3 == 0) ? 0xCFE2FF : 0xFFFFFF);
            if (rnd(i, 4) > 0.9f) flake(ctx, x, y, 2, col);
            else r(ctx, x, y, 1, 1, col);
        }
        float cyc = time % 7f;
        if (cyc < 0.9f) {
            float p = cyc / 0.9f;
            int sx = (int) (w * (0.15f + 0.5f * rnd((int) (time / 7f), 61)) + p * 180f);
            int sy = (int) (h * 0.1f + p * 110f);
            for (int k = 0; k < 10; k++) {
                r(ctx, sx - k * 2, sy - k, 2, 1, argb((int) (0xE0 * (1f - k / 10f) * (1f - p)), 0xFFFFFF));
            }
        }
    }
}
