package org.ago106.templatelocker.commands;

import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.ago106.templatelocker.TemplateLocker;
import org.ago106.templatelocker.utils.Utils;

import java.util.*;

public class CommandHandler implements CommandExecutor {

    private static final String LOCKED_LORE_PREFIX = "§7Template locked by: ";
    private static final String OWNER_KEY = "TemplateLockerOwner";

    public static final Set<Material> SMITHING_TEMPLATES = Set.of(
            Material.BOLT_ARMOR_TRIM_SMITHING_TEMPLATE,
            Material.COAST_ARMOR_TRIM_SMITHING_TEMPLATE,
            Material.EYE_ARMOR_TRIM_SMITHING_TEMPLATE,
            Material.DUNE_ARMOR_TRIM_SMITHING_TEMPLATE,
            Material.FLOW_ARMOR_TRIM_SMITHING_TEMPLATE,
            Material.HOST_ARMOR_TRIM_SMITHING_TEMPLATE,
            Material.NETHERITE_UPGRADE_SMITHING_TEMPLATE,
            Material.RAISER_ARMOR_TRIM_SMITHING_TEMPLATE,
            Material.RIB_ARMOR_TRIM_SMITHING_TEMPLATE,
            Material.SENTRY_ARMOR_TRIM_SMITHING_TEMPLATE,
            Material.SHAPER_ARMOR_TRIM_SMITHING_TEMPLATE,
            Material.SILENCE_ARMOR_TRIM_SMITHING_TEMPLATE,
            Material.SNOUT_ARMOR_TRIM_SMITHING_TEMPLATE,
            Material.SPIRE_ARMOR_TRIM_SMITHING_TEMPLATE,
            Material.TIDE_ARMOR_TRIM_SMITHING_TEMPLATE,
            Material.VEX_ARMOR_TRIM_SMITHING_TEMPLATE,
            Material.WARD_ARMOR_TRIM_SMITHING_TEMPLATE,
            Material.WAYFINDER_ARMOR_TRIM_SMITHING_TEMPLATE,
            Material.WILD_ARMOR_TRIM_SMITHING_TEMPLATE
    );

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player p)) {
            sender.sendMessage(TemplateLocker.getInstance().getConfigManager().getColoredMessage("not_player"));
            return true;
        }

        ItemStack item = p.getInventory().getItemInMainHand();

        if (!isSmithingTemplate(item)) {
            p.sendMessage(TemplateLocker.getInstance().getConfigManager().getColoredMessage("no_template_in_hand"));
            return true;
        }

        switch (cmd.getName().toLowerCase()) {
            case "lock":
                if (!p.hasPermission("templatelocker.lock")) {
                    p.sendMessage(TemplateLocker.getInstance().getConfigManager().getColoredMessage("no_permission_lock"));
                    return true;
                }

                if (getOwner(item) != null) {
                    p.sendMessage(TemplateLocker.getInstance().getConfigManager().getColoredMessage("already_locked"));
                    return true;
                }

                lockTemplate(p, item);
                // Исправлено: используем getColoredMessage для единообразия
                p.sendMessage(TemplateLocker.getInstance().getConfigManager().getColoredMessage("locked_success").replace("%player%", p.getName()));
                break;

            case "unlock":
                if (!p.hasPermission("templatelocker.unlock")) {
                    p.sendMessage(TemplateLocker.getInstance().getConfigManager().getColoredMessage("no_permission_unlock"));
                    return true;
                }
                if (!unlockTemplate(p, item)) {
                    p.sendMessage(TemplateLocker.getInstance().getConfigManager().getColoredMessage("not_owner"));
                } else {
                    p.sendMessage(TemplateLocker.getInstance().getConfigManager().getColoredMessage("unlocked_success"));
                }
                break;
        }
        return true;
    }

    private void lockTemplate(Player p, ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        List<String> lore = meta.hasLore() ? new ArrayList<>(meta.getLore()) : new ArrayList<>();
        String lockedLoreWithName = LOCKED_LORE_PREFIX + p.getName();
        if (!lore.contains(lockedLoreWithName)) {
            lore.add(lockedLoreWithName);
            meta.setLore(lore);
        }
        meta.getPersistentDataContainer().set(Utils.key(OWNER_KEY), PersistentDataType.STRING, p.getName());
        item.setItemMeta(meta);
    }

    private boolean unlockTemplate(Player p, ItemStack item) {
        String owner = getOwner(item);
        if (owner == null) return false;
        if (owner.equals(p.getName()) || p.hasPermission("templatelocker.admin")) {
            ItemMeta meta = item.getItemMeta();
            List<String> lore = meta.getLore();
            if (lore != null) {
                lore.removeIf(line -> line.startsWith(LOCKED_LORE_PREFIX));
                meta.setLore(lore.isEmpty() ? null : lore);
            }
            meta.getPersistentDataContainer().remove(Utils.key(OWNER_KEY));
            item.setItemMeta(meta);
            return true;
        }
        return false;
    }

    private String getOwner(ItemStack item) {
        if (item == null) return null;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return null;
        var pdc = meta.getPersistentDataContainer();
        return pdc.has(Utils.key(OWNER_KEY), PersistentDataType.STRING)
                ? pdc.get(Utils.key(OWNER_KEY), PersistentDataType.STRING)
                : null;
    }

    public boolean isSmithingTemplate(ItemStack item) {
        return item != null && SMITHING_TEMPLATES.contains(item.getType());
    }
}