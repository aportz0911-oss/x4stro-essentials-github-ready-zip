package de.x4stro.essentials;

import java.util.List;

/** Ein Design: Farben (ARGB) plus Wetter-Effekt. Neue Designs einfach in PRESETS ergänzen. */
public record Theme(String name, Effect effect, int bg, int border, int text, int accent, int skyTop, int skyBottom) {

    public enum Effect {
        NONE("Keiner"), SNOW("Schnee"), WIND("Wind"), STORM("Sturm"), SUN("Sonne"),
        PETALS("Blüten"), BUBBLES("Blasen"), FIREFLIES("Leuchten"), EMBERS("Funken"), STARS("Sterne");

        public final String label;

        Effect(String label) {
            this.label = label;
        }
    }

    public static final List<Theme> PRESETS = List.of(
        new Theme("Snowy",  Effect.SNOW,     0xB41E2A3A, 0xFF9CC9E8, 0xFFEAF6FF, 0xFF7FD6FF, 0x60A8C8E8, 0x60E8F4FF),
        new Theme("Windy",  Effect.WIND,     0xB4203530, 0xFF8FD3C0, 0xFFEFFFFA, 0xFFB8F2E6, 0x6080B0A0, 0x60D0F0E0),
        new Theme("Stormy", Effect.STORM,    0xB41A1D2B, 0xFF6C7A99, 0xFFE6EAF5, 0xFFFFE066, 0x80202838, 0x80465068),
        new Theme("Sunny",  Effect.SUN,      0xB4FFF1CC, 0xFFFFB02E, 0xFF3A2A00, 0xFFE8590C, 0x6087CEEB, 0x60FFE6A8),
        new Theme("Sakura", Effect.PETALS,   0xB4281A2E, 0xFFB57EDC, 0xFFFFFFFF, 0xFFFF8AD8, 0x50402060, 0x50A04080),
        new Theme("Ocean",  Effect.BUBBLES,  0xB40B1F33, 0xFF2E86DE, 0xFFE8F4FF, 0xFF48DBFB, 0x600A3D62, 0x6001A3A4),
        new Theme("Forest", Effect.FIREFLIES,0xB4102418, 0xFF2ECC71, 0xFFEAFFF1, 0xFFA8E063, 0x60103018, 0x60204028),
        new Theme("Lava",   Effect.EMBERS,   0xB4301008, 0xFFE74C3C, 0xFFFFF0EA, 0xFFFFA502, 0x60300800, 0x60801800),
        new Theme("Dark",   Effect.STARS,     0xC8151515, 0xFF555555, 0xFFFFFFFF, 0xFF55FFFF, 0x40000000, 0x40000000),
        new Theme("Light",  Effect.NONE,     0xC8F2F2F2, 0xFF888888, 0xFF202020, 0xFF2D6CDF, 0x30FFFFFF, 0x30FFFFFF)
    );

    /** Anzahl aller Designs inklusive "Eigenes". */
    public static int count() {
        return PRESETS.size() + 1;
    }

    public static Theme custom() {
        Config c = Config.get();
        Effect[] all = Effect.values();
        Effect e = all[Math.floorMod(c.customEffect, all.length)];
        return new Theme("Eigenes", e,
            0xB4000000 | (c.customBg & 0xFFFFFF),
            0xFF000000 | (c.customBorder & 0xFFFFFF),
            0xFF000000 | (c.customText & 0xFFFFFF),
            0xFF000000 | (c.customAccent & 0xFFFFFF),
            0x50000000 | (c.customAccent & 0xFFFFFF),
            0x50000000 | (c.customBg & 0xFFFFFF));
    }

    public static Theme at(int i) {
        if (i >= 0 && i < PRESETS.size()) return PRESETS.get(i);
        return custom();
    }

    public static Theme current() {
        return at(Config.get().theme);
    }

    /** Kachel-Hintergrund (undurchsichtig). */
    public int tile() {
        return mix(bg, text, 0.10f);
    }

    public int tileHover() {
        return mix(bg, accent, 0.35f);
    }

    public static int mix(int a, int b, float t) {
        int r = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        int g = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        int bl = (int) ((a & 255) * (1 - t) + (b & 255) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }
}
