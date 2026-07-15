package net.thirtytwelve.mixin;

import net.thirtytwelve.BlacklistChecker;
import net.thirtytwelve.LockItemsConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "org.anti_ad.mc.ipnext.item.ItemStackExtensionsKt", remap = false)
public class ItemTransferMixin {

    @Inject(
        method = "transferNTo(Lorg/anti_ad/mc/ipnext/item/MutableItemStack;" +
                 "Lorg/anti_ad/mc/ipnext/item/MutableItemStack;I)V",
        at = @At("HEAD"),
        cancellable = true,
        remap = false
    )
    private static void onTransferNTo(@Coerce Object source, @Coerce Object dest, int n, CallbackInfo ci) {
        if (LockItemsConfig.isEmpty()) return;
        Object itemType = BlacklistChecker.getItemType(source);
        if (itemType != null && BlacklistChecker.isBlacklisted(itemType)) {
            ci.cancel();
        }
    }
}