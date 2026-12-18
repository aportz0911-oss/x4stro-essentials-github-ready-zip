package de.x4stro.essentials;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("x4stro_essentials.json");
    private static Config instance;

    // Allgemein
    public boolean enabled = true;
    public boolean animations = true;
    public int theme = 4;

    // Eigenes Design (RGB ohne Alpha)
    public int customBg = 0x1B1B2F;
    public int customBorder = 0x7F5AF0;
    public int customText = 0xFFFFFF;
    public int customAccent = 0x2CB67D;
    public int customEffect = 1;

    // InvSee
    public boolean invseeEnabled = true;
    public String invseeCommand = "invsee";
    public int invseeRange = 20;

    // Drop-Schutz
    public boolean dropProtect = true;
    public boolean protectBySlot = false;
    public List<String> protectedItems = new ArrayList<>();
    public List<Integer> protectedSlots = new ArrayList<>();

    // HUD
    public boolean hudArmor = true;
    public boolean hudTotem = true;
    public boolean hudEffects = false;
    public boolean hudCoords = false;
    public boolean hudDeath = true;
    public int hudPos = 0;

    // Todespunkt
    public boolean hasDeath = false;
    public double deathX, deathY, deathZ;
    public String deathDim = "";

    public static Config get() {
        if (instance == null) load();
        return instance;
    }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                instance = GSON.fromJson(Files.readString(FILE), Config.class);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (instance == null) instance = new Config();
        instance.fix();
    }

    public static void reset() {
        instance = new Config();
        instance.save();
    }

    private void fix() {
        if (protectedItems == null) protectedItems = new ArrayList<>();
        if (protectedSlots == null) protectedSlots = new ArrayList<>();
        if (theme < 0 || theme >= Theme.count()) theme = 0;
        if (invseeCommand == null || invseeCommand.isBlank()) invseeCommand = "invsee";
        invseeRange = Math.max(3, Math.min(60, invseeRange));
        hudPos = Math.floorMod(hudPos, 4);
        if (deathDim == null) deathDim = "";
    }

    public int getCustom(int i) {
        return switch (i) {
            case 0 -> customBg;
            case 1 -> customBorder;
            case 2 -> customText;
            default -> customAccent;
        };
    }

    public void setCustom(int i, int v) {
        v &= 0xFFFFFF;
        switch (i) {
            case 0 -> customBg = v;
            case 1 -> customBorder = v;
            case 2 -> customText = v;
            default -> customAccent = v;
        }
    }

    public void save() {
        try {
            Files.writeString(FILE, GSON.toJson(this));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
