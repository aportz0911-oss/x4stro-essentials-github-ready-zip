package de.x4stro.essentials;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class X4stroClient implements ClientModInitializer {
    public static final String MOD_ID = "x4stro_essentials";

    public static KeyBinding menuKey;
    public static KeyBinding invseeKey;
    public static KeyBinding protectKey;

    private double lastX, lastY, lastZ;
    private String lastDim = "";
    private boolean deathHandled = false;

    @Override
    public void onInitializeClient() {
        Config.load();

        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of(MOD_ID, "main"));

        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key." + MOD_ID + ".menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, category));
        invseeKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key." + MOD_ID + ".invsee", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_V, category));
        protectKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key." + MOD_ID + ".protect", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, category));

        ClientTickEvents.START_CLIENT_TICK.register(this::onStartTick);
        ClientTickEvents.END_CLIENT_TICK.register(this::onEndTick);
        HudRenderCallback.EVENT.register((ctx, tickCounter) -> Hud.render(ctx));
    }

    /** Läuft vor dem normalen Tick: schluckt die Drop-Taste, wenn das gehaltene Item geschützt ist. */
    private void onStartTick(MinecraftClient client) {
        if (client.player == null || client.currentScreen != null) return;
        Config cfg = Config.get();
        if (!cfg.enabled || !cfg.dropProtect) return;
        if (Protection.heldProtected(client.player)) {
            boolean pressed = false;
            while (client.options.dropKey.wasPressed()) {
                pressed = true;
            }
            if (pressed) {
                client.player.sendMessage(Text.literal("\u00A7cDieses Item ist gegen Droppen gesch\u00FCtzt."), true);
            }
        }
    }

    private void onEndTick(MinecraftClient client) {
        if (client.player == null || client.world == null) return;
        Config cfg = Config.get();

        // Todespunkt merken
        if (client.currentScreen instanceof DeathScreen) {
            if (!deathHandled) {
                deathHandled = true;
                cfg.hasDeath = true;
                cfg.deathX = lastX;
                cfg.deathY = lastY;
                cfg.deathZ = lastZ;
                cfg.deathDim = lastDim;
                cfg.save();
                client.player.sendMessage(Text.literal("\u00A7cTodespunkt gespeichert: "
                    + (int) lastX + " " + (int) lastY + " " + (int) lastZ), false);
            }
        } else {
            deathHandled = false;
            if (client.player.getHealth() > 0f) {
                lastX = client.player.getX();
                lastY = client.player.getY();
                lastZ = client.player.getZ();
                lastDim = client.world.getRegistryKey().getValue().toString();
            }
        }

        // Menü
        while (menuKey.wasPressed()) {
            if (client.currentScreen == null) client.setScreen(new MenuScreen(null));
        }

        // Gehaltenes Item sperren/entsperren
        while (protectKey.wasPressed()) {
            ItemStack held = client.player.getMainHandStack();
            if (client.currentScreen != null) continue;
            if (held.isEmpty()) {
                client.player.sendMessage(Text.literal("\u00A7cKein Item in der Hand."), true);
            } else {
                boolean now = Protection.toggleItem(held);
                client.player.sendMessage(Text.literal(now
                    ? "\u00A7aGesch\u00FCtzt: " + held.getName().getString()
                    : "\u00A7eSchutz entfernt: " + held.getName().getString()), true);
            }
        }

        // InvSee
        while (invseeKey.wasPressed()) {
            if (!cfg.enabled || !cfg.invseeEnabled || client.currentScreen != null) continue;
            PlayerEntity target = findTarget(client, cfg.invseeRange);
            if (target == null) {
                client.player.sendMessage(Text.literal("\u00A7cKein Spieler im Blick."), true);
            } else {
                String cmd = cfg.invseeCommand.isBlank() ? "invsee" : cfg.invseeCommand;
                client.player.networkHandler.sendChatCommand(cmd + " " + target.getName().getString());
            }
        }
    }

    /** Spieler, auf den du am genauesten zielst (innerhalb der Reichweite). */
    private static PlayerEntity findTarget(MinecraftClient client, int range) {
        PlayerEntity me = client.player;
        Vec3d eye = me.getEyePos();
        Vec3d look = me.getRotationVec(1.0f).normalize();
        PlayerEntity best = null;
        double bestDot = -2;
        for (PlayerEntity p : client.world.getPlayers()) {
            if (p == me) continue;
            Vec3d to = p.getBoundingBox().getCenter().subtract(eye);
            double dist = to.length();
            if (dist > range || dist < 0.1) continue;
            double dot = look.dotProduct(to.normalize());
            double tol = Math.max(Math.toRadians(3.0), Math.atan(0.8 / dist));
            if (dot >= Math.cos(tol) && dot > bestDot) {
                bestDot = dot;
                best = p;
            }
        }
        return best;
    }
}
