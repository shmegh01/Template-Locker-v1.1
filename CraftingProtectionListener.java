package org.ago106.templatelocker.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.ago106.templatelocker.TemplateLocker;
import org.ago106.templatelocker.commands.CommandHandler;
import org.ago106.templatelocker.utils.Utils;

public class CraftingProtectionListener implements Listener {

    private static final String LOCKED_LORE_PREFIX = "§7Template locked by: ";
    private static final String OWNER_KEY = "TemplateLockerOwner";

    @EventHandler
    public void onCraft(PrepareItemCraftEvent e) {
        ItemStack result = e.getRecipe() != null ? e.getRecipe().getResult() : null;
        if (result == null || !isSmithingTemplate(result)) return;

        for (ItemStack ingredient : e.getInventory().getMatrix()) {
            if (ingredient != null && isSmithingTemplate(ingredient)) {
                ItemMeta meta = ingredient.getItemMeta();
                if (meta == null) continue;

                if (isLocked(ingredient, meta)) {
                    e.getInventory().setResult(null);
                    if (!e.getViewers().isEmpty()) {
                        e.getViewers().get(0).sendMessage(TemplateLocker.getInstance().getConfigManager().getColoredMessage("cannot_copy_locked"));
                    }
                    return;
                }
            }
        }
    }

    private boolean isLocked(ItemStack item, ItemMeta meta) {
        if (meta.hasLore() && meta.getLore().stream().anyMatch(line -> line.startsWith(LOCKED_LORE_PREFIX))) {
            return true;
        }
        return meta.getPersistentDataContainer().has(Utils.key(OWNER_KEY), PersistentDataType.STRING);
    }

    private boolean isSmithingTemplate(ItemStack item) {
        return item != null && CommandHandler.SMITHING_TEMPLATES.contains(item.getType());
    }
}