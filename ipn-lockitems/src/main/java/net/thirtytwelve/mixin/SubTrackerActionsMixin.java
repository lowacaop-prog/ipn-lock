package net.thirtytwelve.mixin;

import net.thirtytwelve.BlacklistChecker;
import net.thirtytwelve.LockItemsConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Mixin(targets = "org.anti_ad.mc.ipnext.inventory.action.SubTrackerActionsKt", remap = false)
public class SubTrackerActionsMixin {

    @Unique
    private static Method cachedGetSlots;

    @Redirect(
        method = "sort(Lorg/anti_ad/mc/ipnext/inventory/data/MutableSubTracker;" +
                 "Lorg/anti_ad/mc/ipnext/item/rule/Rule;" +
                 "Lorg/anti_ad/mc/ipnext/config/PostAction;ZII)V",
        at = @At(
            value = "INVOKE",
            target = "Lorg/anti_ad/mc/ipnext/inventory/data/MutableSubTracker;getSlots()Ljava/util/List;"
        ),
        remap = false
    )
    private static List<?> redirectGetSlots(@Coerce Object tracker) {
        try {
            if (cachedGetSlots == null)
                cachedGetSlots = tracker.getClass().getMethod("getSlots");
            List<?> slots = (List<?>) cachedGetSlots.invoke(tracker);
            if (LockItemsConfig.isEmpty()) return slots;

            List<Object> filtered = new ArrayList<>(slots.size());
            for (Object slot : slots) {
                Object itemType = BlacklistChecker.getItemType(slot);
                if (itemType == null || !BlacklistChecker.isBlacklisted(itemType)) {
                    filtered.add(slot);
                }
            }
            return filtered.size() == slots.size() ? slots : filtered;
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }
}