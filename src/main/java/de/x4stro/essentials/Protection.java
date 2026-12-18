package de.x4stro.essentials;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.screen.slot.Slot;

/** Entscheidet, ob ein Item/Slot gegen Droppen geschützt ist. */
public final class Protection {
    private Protection() {}

    public static String id(ItemStack s) {
        return Registries.ITEM.getId(s.getItem()).toString();
    }

    private static boolean active() {
        Config c = Config.get();
        return c.enabled && c.dropProtect;
    }

    public static boolean itemProtected(ItemStack s) {
        if (!active() || s.isEmpty()) return false;
        return Config.get().protectedItems.contains(id(s));
    }

    public static boolean slotProtected(int index) {
        if (!active()) return false;
        return Config.get().protectedSlots.contains(index);
    }

    /** Ist das aktuell gehaltene Hotbar-Item geschützt (nach Typ oder Slot)? */
    public static boolean heldProtected(PlayerEntity p) {
        ItemStack main = p.getMainHandStack();
        if (main.isEmpty()) return false;
        if (itemProtected(main)) return true;
        PlayerInventory inv = p.getInventory();
        for (int i = 0; i < 9; i++) {
            if (inv.getStack(i) == main) return slotProtected(i);
        }
        return false;
    }

    /** Würde das Rauswerfen aus diesem Slot blockiert? */
    public static boolean slotThrowBlocked(Slot slot, PlayerEntity p) {
        ItemStack s = slot.getStack();
        if (s.isEmpty() || !active()) return false;
        if (itemProtected(s)) return true;
        return slot.inventory == p.getInventory() && slotProtected(slot.getIndex());
    }

    /** Schaltet den Schutz für den Item-Typ um. Gibt den neuen Zustand zurück (true = geschützt). */
    public static boolean toggleItem(ItemStack s) {
        Config c = Config.get();
        String id = id(s);
        boolean now;
        if (c.protectedItems.contains(id)) {
            c.protectedItems.remove(id);
            now = false;
        } else {
            c.protectedItems.add(id);
            now = true;
        }
        c.save();
        return now;
    }
}
