package mythicbotany.item;

import baubles.api.BaublesApi;
import baubles.api.cap.IBaublesItemHandler;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import vazkii.botania.common.item.ModItems;
import java.lang.reflect.Method;

/** Honors the disable toggle used by Botania forks without requiring it in stock Botania. */
final class LokiRingHooks {
    private static final Method ACTIVE_METHOD = findActiveMethod();

    private LokiRingHooks() { }

    static ItemStack findActiveRing(EntityPlayer player) {
        IBaublesItemHandler baubles = BaublesApi.getBaublesHandler(player);
        if (baubles != null) {
            for (int slot = 0; slot < baubles.getSlots(); slot++) {
                ItemStack stack = baubles.getStackInSlot(slot);
                if (stack.getItem() == ModItems.lokiRing && isActive(stack)) {
                    return stack;
                }
            }
        }
        return ItemStack.EMPTY;
    }

    private static boolean isActive(ItemStack stack) {
        if (ACTIVE_METHOD != null) {
            try {
                return Boolean.TRUE.equals(ACTIVE_METHOD.invoke(stack.getItem(), stack));
            } catch (ReflectiveOperationException | SecurityException ignored) {
                return false;
            }
        }
        return true;
    }

    private static Method findActiveMethod() {
        try {
            Class<?> baubleBase = Class.forName(
                    "vazkii.botania.common.item.equipment.bauble.ItemBaubleBase");
            Method method = baubleBase.getDeclaredMethod("isActive", ItemStack.class);
            method.setAccessible(true);
            return method;
        } catch (ReflectiveOperationException | SecurityException ignored) {
            return null;
        }
    }
}
