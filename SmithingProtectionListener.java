package org.ago106.templatelocker.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.ago106.templatelocker.TemplateLocker;
import org.ago106.templatelocker.commands.CommandHandler;
import org.ago106.templatelocker.utils.Utils;

public class SmithingProtectionListener implements Listener {

    private static final String LOCKED_LORE_PREFIX = "§7Template locked by: ";
    private static final String OWNER_KEY = "TemplateLockerOwner";

    @EventHandler
    public void onSmithingUse(InventoryClickEvent e) {
        if (e.getClickedInventory() == null || e.getCurrentItem() == null) return;
        if (e.getView().getType() != InventoryType.SMITHING) return;

        ItemStack item = e.getCurrentItem();
        if (!isSmithingTemplate(item)) return;

        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;

        if (isLocked(item, meta)) {
            e.setCancelled(true);
            e.getWhoClicked().sendMessage(TemplateLocker.getInstance().getConfigManager().getColoredMessage("cannot_use_locked"));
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