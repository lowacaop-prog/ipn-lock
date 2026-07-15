package net.thirtytwelve;

import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

import java.lang.reflect.Method;

public class BlacklistChecker {

    private static Method slotGetItemType;
    private static Method itemTypeGetItem;
    private static Method itemTypeGetTag;

    public static Object getItemType(Object slot) {
        try {
            if (slotGetItemType == null)
                slotGetItemType = slot.getClass().getMethod("getItemType");
            return slotGetItemType.invoke(slot);
        } catch (Exception e) {
            return null;
        }
    }

    public static boolean isBlacklisted(Object itemType) {
        try {
            if (itemTypeGetItem == null) {
                Class<?> cls = itemType.getClass();
                itemTypeGetItem = cls.getMethod("getItem");
                itemTypeGetTag  = cls.getMethod("getTag");
            }

            Item item = (Item) itemTypeGetItem.invoke(itemType);
            DataComponentMap tag = (DataComponentMap) itemTypeGetTag.invoke(itemType);

            Identifier key = BuiltInRegistries.ITEM.getKey(item);
            if (key != null && LockItemsConfig.isItemIdBlacklisted(key.toString())) return true;

            String vanillaName = Language.getInstance().getOrDefault(item.getDescriptionId());
            if (LockItemsConfig.isDisplayNameBlacklisted(vanillaName)) return true;

            Component customName = tag.get(DataComponents.CUSTOM_NAME);
            if (customName != null && LockItemsConfig.isDisplayNameBlacklisted(customName.getString()))
                return true;

        } catch (Exception ignored) {
        }
        return false;
    }
}