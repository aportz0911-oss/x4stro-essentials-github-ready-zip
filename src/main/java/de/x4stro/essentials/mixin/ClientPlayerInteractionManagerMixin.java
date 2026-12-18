package de.x4stro.essentials.mixin;

import de.x4stro.essentials.Protection;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Blockiert Droppen im Inventar (Q über einem Slot oder Klick ausserhalb des Fensters). */
@Mixin(ClientPlayerInteractionManager.class)
public class ClientPlayerInteractionManagerMixin {

    @Inject(method = "clickSlot", at = @At("HEAD"), cancellable = true, require = 0)
    private void x4stro$blockDrops(int syncId, int slotId, int button, SlotActionType actionType,
                                   PlayerEntity player, CallbackInfo ci) {
        boolean block = false;

        if (actionType == SlotActionType.THROW) {
            if (slotId >= 0 && slotId < player.currentScreenHandler.slots.size()) {
                Slot slot = player.currentScreenHandler.slots.get(slotId);
                block = Protection.slotThrowBlocked(slot, player);
            }
        } else if (actionType == SlotActionType.PICKUP && slotId == -999) {
            ItemStack cursor = player.currentScreenHandler.getCursorStack();
            block = Protection.itemProtected(cursor);
        }

        if (block) {
            ci.cancel();
            player.sendMessage(Text.literal("\u00A7cDieses Item ist gegen Droppen gesch\u00FCtzt."), true);
        }
    }
}
